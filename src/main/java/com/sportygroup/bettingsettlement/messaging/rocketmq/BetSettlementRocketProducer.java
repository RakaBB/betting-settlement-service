package com.sportygroup.bettingsettlement.messaging.rocketmq;

import com.sportygroup.bettingsettlement.messaging.model.BetSettlementMessage;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BetSettlementRocketProducer {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementRocketProducer.class);

    private final RocketMQTemplate rocketMQTemplate;
    private final String topic;

    public BetSettlementRocketProducer(
        RocketMQTemplate rocketMQTemplate,
        @Value("${app.rocketmq.bet-settlements-topic}") String topic
    ) {
        this.rocketMQTemplate = rocketMQTemplate;
        this.topic = topic;
    }

    public void send(BetSettlementMessage message) {
        log.info("Sending to RocketMQ — topic={}, betId={}", topic, message.getBetId());
        rocketMQTemplate.convertAndSend(topic, message);
        log.info("RocketMQ message sent — betId={}", message.getBetId());
    }
}
