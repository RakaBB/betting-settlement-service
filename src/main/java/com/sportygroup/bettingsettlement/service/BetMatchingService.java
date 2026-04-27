package com.sportygroup.bettingsettlement.service;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;
import com.sportygroup.bettingsettlement.domain.ProcessedEvent;
import com.sportygroup.bettingsettlement.messaging.model.BetSettlementMessage;
import com.sportygroup.bettingsettlement.messaging.model.EventOutcomeMessage;
import com.sportygroup.bettingsettlement.messaging.rocketmq.BetSettlementRocketProducer;
import com.sportygroup.bettingsettlement.repository.BetRepository;
import com.sportygroup.bettingsettlement.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BetMatchingService {

    private static final Logger log = LoggerFactory.getLogger(BetMatchingService.class);

    private final BetRepository betRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final BetSettlementRocketProducer rocketProducer;

    public BetMatchingService(BetRepository betRepository,
                               ProcessedEventRepository processedEventRepository,
                               BetSettlementRocketProducer rocketProducer) {
        this.betRepository = betRepository;
        this.processedEventRepository = processedEventRepository;
        this.rocketProducer = rocketProducer;
    }

    /**
     * Entry point called by the Kafka consumer for every event-outcome message.
     *
     * Idempotency is two-layer:
     *   1. ProcessedEvent check here — blocks duplicate event processing at the Kafka level.
     *   2. Bet status check in BetSettlementService — catches any residual duplicates that
     *      reach RocketMQ before the ProcessedEvent row is committed.
     */
    @Transactional
    public void processEventOutcome(EventOutcomeMessage message) {
        String eventId = message.getEventId();

        if (processedEventRepository.existsByEventId(eventId)) {
            log.warn("Event {} already processed — skipping to prevent duplicate settlement", eventId);
            return;
        }

        List<Bet> pendingBets = betRepository.findByEventIdAndStatus(eventId, BetStatus.PENDING);
        log.info("Found {} PENDING bet(s) for eventId={}", pendingBets.size(), eventId);

        for (Bet bet : pendingBets) {
            boolean won = bet.getEventWinnerId().equals(message.getEventWinnerId());

            BetSettlementMessage settlementMessage = new BetSettlementMessage(
                bet.getBetId(),
                eventId,
                message.getEventWinnerId(),
                bet.getEventWinnerId(),
                won,
                Instant.now().toString()
            );

            log.info("Dispatching settlement for betId={}, selectedWinner={}, actualWinner={}, won={}",
                bet.getBetId(), bet.getEventWinnerId(), message.getEventWinnerId(), won);

            rocketProducer.send(settlementMessage);
        }

        // Recorded after dispatch so a crash before this point results in Kafka
        // redelivery rather than silently skipping bets forever.
        try {
            processedEventRepository.save(new ProcessedEvent(eventId));
            log.info("Event {} marked as processed — {} settlement message(s) dispatched",
                eventId, pendingBets.size());
        } catch (DataIntegrityViolationException e) {
            // Two threads raced and both passed the existsByEventId check; the
            // losing thread hits the unique constraint — safe to ignore because
            // the winning thread already dispatched the messages.
            log.warn("Concurrent processing race for eventId={} — ProcessedEvent already saved", eventId);
        }
    }
}
