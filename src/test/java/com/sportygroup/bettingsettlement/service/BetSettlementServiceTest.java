package com.sportygroup.bettingsettlement.service;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;
import com.sportygroup.bettingsettlement.messaging.model.BetSettlementMessage;
import com.sportygroup.bettingsettlement.repository.BetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BetSettlementServiceTest {

    @Mock
    private BetRepository betRepository;

    @InjectMocks
    private BetSettlementService betSettlementService;

    private Bet pendingBet(String betId, String selectedWinner) {
        return new Bet(betId, "user-1", "event-100", "market-1x2",
            selectedWinner, new BigDecimal("50.00"), BetStatus.PENDING);
    }

    private BetSettlementMessage message(String betId, boolean won) {
        return new BetSettlementMessage(betId, "event-100", "team-arsenal",
            won ? "team-arsenal" : "team-chelsea", won, Instant.now().toString());
    }

    @Test
    void settlesBetAsWon() {
        Bet bet = pendingBet("bet-001", "team-arsenal");
        when(betRepository.findByBetId("bet-001")).thenReturn(Optional.of(bet));

        betSettlementService.settle(message("bet-001", true));

        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
        verify(betRepository).save(bet);
    }

    @Test
    void settlesBetAsLost() {
        Bet bet = pendingBet("bet-002", "team-chelsea");
        when(betRepository.findByBetId("bet-002")).thenReturn(Optional.of(bet));

        betSettlementService.settle(message("bet-002", false));

        assertThat(bet.getStatus()).isEqualTo(BetStatus.LOST);
        verify(betRepository).save(bet);
    }

    @Test
    void skipsAlreadySettledBet() {
        Bet bet = pendingBet("bet-001", "team-arsenal");
        bet.setStatus(BetStatus.WON);
        when(betRepository.findByBetId("bet-001")).thenReturn(Optional.of(bet));

        betSettlementService.settle(message("bet-001", true));

        verify(betRepository, never()).save(any());
    }
}
