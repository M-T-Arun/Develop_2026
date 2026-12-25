
package com.example;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import tools.jackson.databind.json.JsonMapper;

@Service
public class KafkaProducerService {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaProducerService.class);

    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper objectMapper;

    public KafkaProducerService(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendOrderEvent(OrderEvent orderEvent) {

        String orderId = orderEvent.getOrderId();

        try {
            // Convert Java object into JSON
            String message = objectMapper.writeValueAsString(orderEvent);

            log.info("Sending order event to Kafka. Order ID: {}",
                    orderId);

            // Send message and wait for broker acknowledgement
            SendResult<String, String> result =
                    kafkaTemplate.send(
                            TOPIC,
                            orderId,
                            message
                    ).get(10, TimeUnit.SECONDS);

            log.info(
                    "Kafka acknowledged order event. Order ID: {}, Topic: {}, Partition: {}, Offset: {}",
                    orderId,
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset()
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            log.error("Kafka publishing interrupted. Order ID: {}",
                    orderId, e);

            throw new IllegalStateException(
                    "Kafka publishing was interrupted for order: " + orderId,
                    e
            );

        } catch (ExecutionException | TimeoutException e) {

            log.error("Kafka publishing failed or timed out. Order ID: {}",
                    orderId, e);

            throw new IllegalStateException(
                    "Could not publish order event to Kafka: " + orderId,
                    e
            );

        } catch (Exception e) {

            log.error("Unexpected error while creating or publishing Kafka event. Order ID: {}",
                    orderId, e);

            throw new IllegalStateException(
                    "Could not create or publish order event: " + orderId,
                    e
            );
        }
    }
    

public void sendOutboxEvent(String orderId, String message) {

    try {
        log.info(
                "Publishing outbox event to Kafka. Order ID: {}",
                orderId
        );

        SendResult<String, String> result =
                kafkaTemplate.send(
                        TOPIC,
                        orderId,
                        message
                ).get(10, TimeUnit.SECONDS);

        log.info(
                "Outbox event published. Order ID: {}, Topic: {}, Partition: {}, Offset: {}",
                orderId,
                result.getRecordMetadata().topic(),
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset()
        );

    } catch (InterruptedException e) {

        Thread.currentThread().interrupt();

        throw new IllegalStateException(
                "Outbox publishing interrupted: " + orderId, e
        );

    } catch (ExecutionException | TimeoutException e) {

        throw new IllegalStateException(
                "Outbox publishing failed: " + orderId, e
        );
    }
}

}
