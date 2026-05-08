package com.kindergarten.ws.transferservice.service.impl;

import com.kindergarten.ws.core.events.DepositRequestedEvent;
import com.kindergarten.ws.core.events.WithdrawalRequestedEvent;
import com.kindergarten.ws.transferservice.error.TransferServiceException;
import com.kindergarten.ws.transferservice.model.TransferEntity;
import com.kindergarten.ws.transferservice.model.TransferObj;
import com.kindergarten.ws.transferservice.repository.TransferRepository;
import com.kindergarten.ws.transferservice.service.TransferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;


@Service
public class TransferServiceImpl implements TransferService {
    private final Logger logger = LoggerFactory.getLogger(TransferServiceImpl.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Environment environment;
    private final RestTemplate restTemplate;
    private final TransferRepository transferRepository;

    public TransferServiceImpl(
            KafkaTemplate<String, Object> kafkaTemplate,
            Environment environment,
            RestTemplate restTemplate,
            TransferRepository transferRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.environment = environment;
        this.restTemplate = restTemplate;
        this.transferRepository = transferRepository;
    }

    @Transactional(value = "transactionManager")
    @Override
    public boolean transfer(TransferEntity transferEntity) {
        WithdrawalRequestedEvent withdrawalRequestedEvent = new WithdrawalRequestedEvent(transferEntity.getSenderId(), transferEntity.getRecipientId(), transferEntity.getAmount());
        DepositRequestedEvent depositRequestedEvent = new DepositRequestedEvent(transferEntity.getSenderId(), transferEntity.getRecipientId(), transferEntity.getAmount());

        TransferObj transferObj = new TransferObj();
        BeanUtils.copyProperties(transferEntity, transferObj);
        transferObj.setId(UUID.randomUUID().toString());

        try {
            transferRepository.save(transferObj);
            kafkaTemplate.send(environment.getProperty("withdraw-money-topic"), "withdraw-money-topic", withdrawalRequestedEvent);
            logger.info("Withdraw money event sent to kafka : {}", withdrawalRequestedEvent);

            callRemoteService();

            kafkaTemplate.send(environment.getProperty("deposit-money-topic"), "deposit-money-topic", depositRequestedEvent);
            logger.info("Deposit money event sent to kafka : {}", depositRequestedEvent);

        } catch (Exception e) {
            logger.error("Error while sending kafka event : {}", e.getMessage());
            throw new TransferServiceException(e);
        }
        return true;
    }


    private ResponseEntity<String> callRemoteService() throws Exception {
        String requestUrl = "http://localhost:8080";
        ResponseEntity<String> response = restTemplate.getForEntity(requestUrl, String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new Exception("Destination Microservices not available.");
        }
        logger.info("Received response from mock service: {}", response.getBody());

        return response;

    }
}
