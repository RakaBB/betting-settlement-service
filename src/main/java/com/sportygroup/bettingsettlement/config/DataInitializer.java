package com.sportygroup.bettingsettlement.config;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;
import com.sportygroup.bettingsettlement.repository.BetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final BetRepository betRepository;

    public DataInitializer(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    @Override
    public void run(String... args) {
        List<Bet> bets = List.of(
            // event-100 — Arsenal vs Chelsea
            // bets on team-arsenal → WON when eventWinnerId=team-arsenal
            new Bet("bet-001", "user-1", "event-100", "market-1x2", "team-arsenal", new BigDecimal("25.00"),  BetStatus.PENDING),
            new Bet("bet-002", "user-2", "event-100", "market-1x2", "team-arsenal", new BigDecimal("50.00"),  BetStatus.PENDING),
            new Bet("bet-003", "user-3", "event-100", "market-1x2", "team-arsenal", new BigDecimal("10.00"),  BetStatus.PENDING),
            new Bet("bet-004", "user-4", "event-100", "market-1x2", "team-arsenal", new BigDecimal("100.00"), BetStatus.PENDING),
            // bets on team-chelsea → LOST when eventWinnerId=team-arsenal
            new Bet("bet-005", "user-5", "event-100", "market-1x2", "team-chelsea", new BigDecimal("30.00"),  BetStatus.PENDING),
            new Bet("bet-006", "user-6", "event-100", "market-1x2", "team-chelsea", new BigDecimal("75.00"),  BetStatus.PENDING),
            new Bet("bet-007", "user-7", "event-100", "market-1x2", "team-chelsea", new BigDecimal("15.00"),  BetStatus.PENDING),
            // event-200 — Barcelona vs Real Madrid (should remain PENDING after settling event-100)
            new Bet("bet-008", "user-8",  "event-200", "market-1x2", "team-barcelona",  new BigDecimal("40.00"), BetStatus.PENDING),
            new Bet("bet-009", "user-9",  "event-200", "market-1x2", "team-realmadrid", new BigDecimal("60.00"), BetStatus.PENDING),
            new Bet("bet-010", "user-10", "event-200", "market-1x2", "team-barcelona",  new BigDecimal("20.00"), BetStatus.PENDING)
        );

        betRepository.saveAll(bets);

        log.info("=======================================================");
        log.info("DataInitializer: seeded {} bets", bets.size());
        log.info("  event-100 (Arsenal vs Chelsea):");
        log.info("    bet-001..004 on team-arsenal  → will be WON");
        log.info("    bet-005..007 on team-chelsea  → will be LOST");
        log.info("  event-200 (Barcelona vs Real Madrid):");
        log.info("    bet-008..010                  → stay PENDING");
        log.info("-------------------------------------------------------");
        log.info("Settle event-100:");
        log.info("  POST /api/event-outcomes");
        log.info("  Body: {{\"eventId\":\"event-100\",\"eventName\":\"Arsenal vs Chelsea\",\"eventWinnerId\":\"team-arsenal\"}}");
        log.info("=======================================================");
    }
}
