package com.sportygroup.bettingsettlement.messaging.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * RocketMQ message: bet-settlements topic.
 * settledAt is an ISO-8601 string to avoid ObjectMapper timezone/module issues
 * between the Spring-configured mapper and RocketMQ's internal mapper.
 */
public class BetSettlementMessage {

    private final String betId;
    private final String eventId;
    private final String actualWinnerId;
    private final String selectedWinnerId;
    private final boolean won;
    private final String settledAt;

    @JsonCreator
    public BetSettlementMessage(
        @JsonProperty("betId")           String betId,
        @JsonProperty("eventId")         String eventId,
        @JsonProperty("actualWinnerId")  String actualWinnerId,
        @JsonProperty("selectedWinnerId") String selectedWinnerId,
        @JsonProperty("won")             boolean won,
        @JsonProperty("settledAt")       String settledAt
    ) {
        this.betId = betId;
        this.eventId = eventId;
        this.actualWinnerId = actualWinnerId;
        this.selectedWinnerId = selectedWinnerId;
        this.won = won;
        this.settledAt = settledAt;
    }

    public String getBetId()            { return betId; }
    public String getEventId()          { return eventId; }
    public String getActualWinnerId()   { return actualWinnerId; }
    public String getSelectedWinnerId() { return selectedWinnerId; }
    public boolean isWon()              { return won; }
    public String getSettledAt()        { return settledAt; }

    @Override
    public String toString() {
        return "BetSettlementMessage{betId='" + betId + "', eventId='" + eventId
            + "', won=" + won + ", settledAt='" + settledAt + "'}";
    }
}
