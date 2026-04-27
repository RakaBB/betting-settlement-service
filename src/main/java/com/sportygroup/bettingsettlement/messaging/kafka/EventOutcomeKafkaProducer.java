package com.sportygroup.bettingsettlement.messaging.kafka;

import com.sportygroup.bettingsettlement.messaging.model.EventOutcomeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class EventOutcomeKafkaProducer {

    private static final Logger log = LoggerFactory.getLogger(EventOutcomeKafkaProducer.class);

    private final KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate;
    private final String topic;

    public EventOutcomeKafkaProducer(
        KafkaTemplate<String, EventOutcomeMessage> kafkaTemplate,
        @Value("${app.kafka.event-outcomes-topic}") String topic
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void send(EventOutcomeMessage message) {
        log.info("Sending to Kafka — topic={}, key={}", topic, message.getEventId());

        CompletableFuture<SendResult<String, EventOutcomeMessage>> future =
            kafkaTemplate.send(topic, message.getEventId(), message);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Kafka send failed for eventId={}: {}", message.getEventId(), ex.getMessage(), ex);
            } else {
                log.info("Kafka message confirmed — eventId={}, partition={}, offset={}",
                    message.getEventId(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            }
        });
    }
}
