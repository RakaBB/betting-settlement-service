package com.sportygroup.bettingsettlement.messaging.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Kafka message: event-outcomes topic.
 * Uses @JsonCreator so deserialization works regardless of whether parameter
 * names are compiled in — important because RocketMQ uses its own ObjectMapper
 * that may not have ParameterNamesModule registered.
 */
public class EventOutcomeMessage {

    private final String eventId;
    private final String eventName;
    private final String eventWinnerId;

    @JsonCreator
    public EventOutcomeMessage(
        @JsonProperty("eventId")       String eventId,
        @JsonProperty("eventName")     String eventName,
        @JsonProperty("eventWinnerId") String eventWinnerId
    ) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventWinnerId = eventWinnerId;
    }

    public String getEventId()       { return eventId; }
    public String getEventName()     { return eventName; }
    public String getEventWinnerId() { return eventWinnerId; }

    @Override
    public String toString() {
        return "EventOutcomeMessage{eventId='" + eventId + "', eventName='" + eventName
            + "', eventWinnerId='" + eventWinnerId + "'}";
    }
}
