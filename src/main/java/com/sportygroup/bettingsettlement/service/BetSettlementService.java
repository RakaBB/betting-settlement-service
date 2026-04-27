package com.sportygroup.bettingsettlement.service;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;
import com.sportygroup.bettingsettlement.messaging.model.BetSettlementMessage;
import com.sportygroup.bettingsettlement.repository.BetRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BetSettlementService {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementService.class);

    private final BetRepository betRepository;

    public BetSettlementService(BetRepository betRepository) {
        this.betRepository = betRepository;
    }

    @Transactional
    public void settle(BetSettlementMessage message) {
        log.info("Settling bet: betId={}, eventId={}, won={}",
            message.getBetId(), message.getEventId(), message.isWon());

        Bet bet = betRepository.findByBetId(message.getBetId())
            .orElseThrow(() -> {
                log.error("Bet not found: betId={}", message.getBetId());
                return new IllegalStateException("Bet not found: " + message.getBetId());
            });

        if (bet.getStatus() != BetStatus.PENDING) {
            log.warn("Bet {} already in status {} — skipping (idempotency guard)",
                bet.getBetId(), bet.getStatus());
            return;
        }

        BetStatus newStatus = message.isWon() ? BetStatus.WON : BetStatus.LOST;
        bet.setStatus(newStatus);
        betRepository.save(bet);

        log.info("Bet {} settled as {} (actualWinner={}, selectedWinner={}, settledAt={})",
            bet.getBetId(), newStatus,
            message.getActualWinnerId(), message.getSelectedWinnerId(), message.getSettledAt());
    }
}
