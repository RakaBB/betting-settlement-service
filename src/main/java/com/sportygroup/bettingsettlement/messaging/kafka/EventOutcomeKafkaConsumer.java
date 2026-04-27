package com.sportygroup.bettingsettlement.messaging.kafka;

import com.sportygroup.bettingsettlement.messaging.model.EventOutcomeMessage;
import com.sportygroup.bettingsettlement.service.BetMatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class EventOutcomeKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeKafkaConsumer.class);

    private final BetMatchingService betMatchingService;

    public EventOutcomeKafkaConsumer(BetMatchingService betMatchingService) {
        this.betMatchingService = betMatchingService;
    }

    @KafkaListener(
        topics = "${app.kafka.event-outcomes-topic}",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "eventOutcomeListenerContainerFactory"
    )
    public void consume(@Payload EventOutcomeMessage message) {
        log.info("Kafka message received — eventId={}, eventWinnerId={}",
            message.getEventId(), message.getEventWinnerId());
        betMatchingService.processEventOutcome(message);
    }
}
