package com.sportygroup.bettingsettlement.config;

import com.sportygroup.bettingsettlement.messaging.model.EventOutcomeMessage;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

@Configuration
public class KafkaConfig {

    private final KafkaProperties kafkaProperties;

    public KafkaConfig(KafkaProperties kafkaProperties) {
        this.kafkaProperties = kafkaProperties;
    }

    /**
     * Typed consumer factory for EventOutcomeMessage.
     * Configuring the deserializer explicitly avoids relying on spring.json.value.default.type
     * in application.yml, which would silently break the moment a second consumer type is added.
     */
    @Bean
    public ConsumerFactory<String, EventOutcomeMessage> eventOutcomeConsumerFactory() {
        JsonDeserializer<EventOutcomeMessage> deserializer = new JsonDeserializer<>(EventOutcomeMessage.class);
        deserializer.addTrustedPackages("*");
        deserializer.setUseTypeHeaders(false);
        return new DefaultKafkaConsumerFactory<>(
            kafkaProperties.buildConsumerProperties(null),
            new StringDeserializer(),
            deserializer
        );
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, EventOutcomeMessage> eventOutcomeListenerContainerFactory(
        ConsumerFactory<String, EventOutcomeMessage> eventOutcomeConsumerFactory
    ) {
        ConcurrentKafkaListenerContainerFactory<String, EventOutcomeMessage> factory =
            new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(eventOutcomeConsumerFactory);
        return factory;
    }

    /** Auto-creates the topic on startup if it does not already exist. */
    @Bean
    public NewTopic eventOutcomesTopic(@Value("${app.kafka.event-outcomes-topic}") String topicName) {
        return TopicBuilder.name(topicName).partitions(1).replicas(1).build();
    }
}
