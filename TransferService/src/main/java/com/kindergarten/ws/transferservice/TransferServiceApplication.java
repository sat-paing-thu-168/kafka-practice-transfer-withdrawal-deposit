package com.kindergarten.ws.transferservice;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class TransferServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransferServiceApplication.class, args);
    }

    @Bean
    RestTemplate restTemplate(){
        return new RestTemplate();
    }

    @Bean
    public ApplicationRunner initKafka(KafkaTemplate<String, Object> kafkaTemplate) {
        return args -> {
            kafkaTemplate.executeInTransaction(kt -> {
                // dummy send or no-op
                System.out.println("HEHE HAR HAR");
                return true;
            });
        };
    }

}
