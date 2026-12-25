
package com.example;

import com.example.repository.ProcessedEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class KafkaConsumerService {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaConsumerService.class);

    private final ObjectMapper objectMapper;
    private final OrderWebSocketService webSocketService;
    private final OrderRepository orderRepository;
    private final ProcessedEventRepository processedEventRepository;

    public KafkaConsumerService(
            ObjectMapper objectMapper,
            OrderWebSocketService webSocketService,
            OrderRepository orderRepository,
            ProcessedEventRepository processedEventRepository) {

        this.objectMapper = objectMapper;
        this.webSocketService = webSocketService;
        this.orderRepository = orderRepository;
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    @KafkaListener(
        topics = "order-events",
        groupId = "order-group"
    )
    public void consumeOrder(String message) {

        String orderId = "UNKNOWN";

        try {
            log.info("Kafka message received");

            JsonNode orderEvent = objectMapper.readTree(message);

            orderId = orderEvent.path("orderId").asText();

            if (orderId.isBlank()) {
                throw new IllegalArgumentException(
                    "Kafka event does not contain orderId"
                );
            }

            // Step 1: Check for duplicate event
            if (processedEventRepository.existsById(orderId)) {

                log.warn(
                    "Duplicate Kafka event detected. Skipping. Order ID: {}",
                    orderId
                );

                return;
            }

            // Step 2: Register event inside the current transaction.
            // Unique primary key protects against concurrent duplicates.
            ProcessedEvent processedEvent =
                    new ProcessedEvent(orderId);

            processedEventRepository.saveAndFlush(processedEvent);

            log.info(
                "New Kafka event registered. Order ID: {}",
                orderId
            );

            log.info(
                "Processing Kafka order event. Order ID: {}",
                orderId
            );

            // Step 3: Order received
            updateOrderStatus(
                orderId,
                "RECEIVED",
                "Order received by Kafka consumer"
            );

            demoDelay();

            // Step 4: Order processing
            updateOrderStatus(
                orderId,
                "PROCESSING",
                "Your order is being processed"
            );

            demoDelay();

            // Step 5: Order completed
            updateOrderStatus(
                orderId,
                "COMPLETED",
                "Your order has been processed successfully"
            );

            log.info(
                "Kafka order processing completed successfully. Order ID: {}",
                orderId
            );

        } catch (Exception e) {

            log.error(
                "Error processing Kafka order. Order ID: {}",
                orderId,
                e
            );

            throw new IllegalStateException(
                "Could not process order event",
                e
            );
        }
    }

    private void updateOrderStatus(
            String orderId,
            String status,
            String message) {

        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalStateException(
                "Order not found: " + orderId
            ));

        order.setStatus(status);

        orderRepository.save(order);

        log.info(
            "MySQL order status updated. Order ID: {}, Status: {}",
            orderId,
            status
        );

        webSocketService.sendOrderStatus(
            orderId,
            status,
            message
        );

        log.info(
            "WebSocket status notification sent. Order ID: {}, Status: {}",
            orderId,
            status
        );
    }

    private void demoDelay() {

        try {
            Thread.sleep(1500);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                "Order processing interrupted",
                e
            );
        }
    }
}
