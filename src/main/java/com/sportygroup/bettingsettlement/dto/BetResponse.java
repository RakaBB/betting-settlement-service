package com.sportygroup.bettingsettlement.dto;

import com.sportygroup.bettingsettlement.domain.Bet;
import com.sportygroup.bettingsettlement.domain.BetStatus;

import java.math.BigDecimal;

public record BetResponse(
    String betId,
    String userId,
    String eventId,
    String eventMarketId,
    String eventWinnerId,
    BigDecimal betAmount,
    BetStatus status
) {
    public static BetResponse from(Bet bet) {
        return new BetResponse(
            bet.getBetId(),
            bet.getUserId(),
            bet.getEventId(),
            bet.getEventMarketId(),
            bet.getEventWinnerId(),
            bet.getBetAmount(),
            bet.getStatus()
        );
    }
}
