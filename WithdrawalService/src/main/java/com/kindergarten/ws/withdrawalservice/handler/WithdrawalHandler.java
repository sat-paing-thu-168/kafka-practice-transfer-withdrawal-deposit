package com.kindergarten.ws.withdrawalservice.handler;

import com.kindergarten.ws.core.events.WithdrawalRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "withdraw-money-topic", groupId = "amount-withdrawal-event")
public class WithdrawalHandler {
    private final Logger logger = LoggerFactory.getLogger(WithdrawalHandler.class);

    @KafkaHandler
    public void handle(WithdrawalRequestedEvent withdrawalRequestedEvent) {
        logger.info("Received withdrawal event : {}", withdrawalRequestedEvent);
    }
}
