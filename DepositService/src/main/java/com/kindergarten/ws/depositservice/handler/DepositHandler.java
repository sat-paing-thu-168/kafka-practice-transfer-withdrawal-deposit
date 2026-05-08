package com.kindergarten.ws.depositservice.handler;

import com.kindergarten.ws.core.events.DepositRequestedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "deposit-money-topic", groupId = "amount-deposit-event")
public class DepositHandler {
    private static final Logger logger = LoggerFactory.getLogger(DepositHandler.class);

    @KafkaHandler
    public void handle(@Payload DepositRequestedEvent event) {
        logger.info("Received deposit event : {}", event);
    }
}
