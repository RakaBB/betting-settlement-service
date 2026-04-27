package com.sportygroup.bettingsettlement.messaging.rocketmq;

import com.sportygroup.bettingsettlement.messaging.model.BetSettlementMessage;
import com.sportygroup.bettingsettlement.service.BetSettlementService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RocketMQMessageListener(
    topic = "${app.rocketmq.bet-settlements-topic}",
    consumerGroup = "bet-settlement-consumer-group"
)
public class BetSettlementRocketConsumer implements RocketMQListener<BetSettlementMessage> {

    private static final Logger log = LoggerFactory.getLogger(BetSettlementRocketConsumer.class);

    private final BetSettlementService betSettlementService;

    public BetSettlementRocketConsumer(BetSettlementService betSettlementService) {
        this.betSettlementService = betSettlementService;
    }

    @Override
    public void onMessage(BetSettlementMessage message) {
        log.info("RocketMQ message received — betId={}, eventId={}, won={}",
            message.getBetId(), message.getEventId(), message.isWon());
        betSettlementService.settle(message);
    }
}
