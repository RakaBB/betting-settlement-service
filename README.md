# Betting Settlement Service

Spring Boot service for settling sports bets via Kafka and RocketMQ. Built for the Sporty Group backend assignment.

---

## How it works

An operator POSTs an event result to the REST API. That kicks off an async chain:

```
POST /api/event-outcomes
        |
        v
  Kafka topic: event-outcomes   (one message per event, key = eventId)
        |
        v
  BetMatchingService            (finds all PENDING bets for that eventId)
        |
        v
  RocketMQ topic: bet-settlements  (one message per bet)
        |
        v
  BetSettlementService          (sets each bet to WON or LOST)
        |
        v
  H2 database
```

Kafka handles the fan-out - one event outcome triggers N settlement messages. RocketMQ handles the per-bet delivery, where retry and ordering per bet matter more than throughput. The two brokers serve different concerns, which is why they're separate.

---

## Running it

You need Java 21, Maven, and Docker.

**Before the first run, copy the env file:**

```bash
cp .env.example .env
```

Open `.env` and read the comment — it tells you what to set based on your machine. On Apple Silicon there's an extra Docker Desktop step required.

```bash
# start Kafka + RocketMQ
docker compose up -d

# give the brokers ~15 seconds to fully initialize, then
mvn spring-boot:run
```

On startup, 10 bets are seeded automatically. The logs will tell you exactly what's in the database and what curl command to run.

---

## Testing the flow

Check bets before - all should be PENDING:

```bash
curl -s http://localhost:8080/api/bets | jq '.[].status'
```

Trigger settlement for event-100:

```bash
curl -s -X POST http://localhost:8080/api/event-outcomes \
  -H "Content-Type: application/json" \
  -d '{"eventId":"event-100","eventName":"Arsenal vs Chelsea","eventWinnerId":"team-arsenal"}'
```

Wait a couple seconds (Kafka → RocketMQ round-trip), then check again:

```bash
curl -s http://localhost:8080/api/bets | jq '.[] | {betId, eventId, status}'
```

Expected result:
- `bet-001` through `bet-004` picked `team-arsenal` → **WON**
- `bet-005` through `bet-007` picked `team-chelsea` → **LOST**
- `bet-008` through `bet-010` are for `event-200`, untouched → **PENDING**

Hit the same endpoint twice to verify idempotency — statuses won't change on the second call.

---

## Other endpoints

- `GET /api/bets/{betId}` - single bet
- `GET /swagger-ui.html` - full API docs
- `GET /h2-console` - database browser, JDBC URL `jdbc:h2:mem:betsdb`

---

## Troubleshooting

**Bets stay PENDING after the POST**

The RocketMQ broker takes a few seconds to register with the nameserver. If you hit the API immediately after `docker compose up`, the broker may not be ready yet. Check:

```bash
docker compose logs rocketmq-broker | grep registered
```

You should see something like `The broker broker-a registered in namesrv`. If that line isn't there, wait a bit longer.

**Broker advertising its Docker-internal IP**

The app runs on the host and needs to reach the broker through Docker's port mapping. `docker/broker.conf` sets `brokerIP1=127.0.0.1` for this. If you're seeing connection errors to a `172.x.x.x` address, the conf file probably isn't being mounted — double-check the volume path in `docker-compose.yml`.

**"No route info of this topic"**

Topics are auto-created on first use (`autoCreateTopicEnable=true` in `broker.conf`). If this error shows up, the broker likely isn't fully registered yet. Give it another few seconds.

**Apple Silicon (M1/M2/M3/M4) — RocketMQ crashes on startup**

`apache/rocketmq` has no native ARM64 image. Docker Desktop has two emulation modes for running amd64 images: Rosetta 2 (stable) and QEMU (unstable). The JVM inside the container hard-crashes under QEMU with a SIGSEGV. You need Rosetta.

Enable it in Docker Desktop → Settings → General → **"Use Rosetta for x86/amd64 emulation on Apple Silicon"** → Apply & Restart.

`ROCKETMQ_PLATFORM` in `.env` tells Compose which platform to request - with Rosetta enabled, `linux/amd64` routes through Rosetta instead of QEMU. On AMD64 Linux it's a no-op.

**Port conflicts** - app runs on 8080, Kafka on 9092, Zookeeper on 2181, RocketMQ nameserver on 9876, broker on 10909/10911.

---

## Notes

H2 is used purely for convenience - no setup, no teardown. In a real service this would be Postgres with proper migrations.

Message models use `@JsonCreator` rather than being records. RocketMQ's message converter instantiates its own `ObjectMapper` without Spring's configuration, so relying on compiled parameter names for deserialization isn't safe.
