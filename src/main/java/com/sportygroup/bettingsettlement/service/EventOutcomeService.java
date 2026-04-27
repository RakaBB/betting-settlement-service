package com.sportygroup.bettingsettlement.service;

import com.sportygroup.bettingsettlement.dto.EventOutcomeRequest;
import com.sportygroup.bettingsettlement.messaging.kafka.EventOutcomeKafkaProducer;
import com.sportygroup.bettingsettlement.messaging.model.EventOutcomeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EventOutcomeService {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeService.class);

    private final EventOutcomeKafkaProducer kafkaProducer;

    public EventOutcomeService(EventOutcomeKafkaProducer kafkaProducer) {
        this.kafkaProducer = kafkaProducer;
    }

    public void publishEventOutcome(EventOutcomeRequest request) {
        log.info("Publishing event outcome: eventId={}, eventName={}, eventWinnerId={}",
            request.eventId(), request.eventName(), request.eventWinnerId());

        EventOutcomeMessage message = new EventOutcomeMessage(
            request.eventId(),
            request.eventName(),
            request.eventWinnerId()
        );

        kafkaProducer.send(message);
    }
}
