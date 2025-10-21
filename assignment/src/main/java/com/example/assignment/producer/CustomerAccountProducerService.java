package com.example.assignment.producer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerAccountProducerService {
    private final KafkaTemplate<String, String> kafkaTemplate = null;

    @Value("${kafka.topic.name}")
    private String topic;

    public void sendMessages() {
        for (int i = 1; i <= 5; i++) {
            String message = String.format("""
                {"customerId":"CUST%d","accountId":"ACC%d","name":"User%d","dateOfBirth":"2000-10-15","employeeId":null}
            """, i, i, i);
            kafkaTemplate.send(topic, message);
        }
    }
}
