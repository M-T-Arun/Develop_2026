
package com.example;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

@Service
public class OrderCreationService {

    private static final Logger log =
            LoggerFactory.getLogger(OrderCreationService.class);

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final JsonMapper objectMapper;

    public OrderCreationService(
            OrderRepository orderRepository,
            OutboxEventRepository outboxEventRepository,
            JsonMapper objectMapper) {

        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Order createOrder(OrderRequest request) {

        String orderId = UUID.randomUUID().toString();

        log.info("Starting transactional order creation. Order ID: {}",
                orderId);

        // 1. Create and save order
        Order order = new Order(
                orderId,
                request.getCustomerName(),
                request.getProduct(),
                request.getQuantity(),
                "CREATED"
        );

        orderRepository.save(order);

        log.info("Order saved inside transaction. Order ID: {}", orderId);

        try {
            // 2. Create Kafka event
            OrderEvent orderEvent = new OrderEvent(
                    orderId,
                    request.getProduct(),
                    request.getQuantity(),
                    request.getCustomerName(),
                    "CREATED"
            );

            // 3. Convert event to JSON
            String payload =
                    objectMapper.writeValueAsString(orderEvent);

            // 4. Save event in Outbox table
            OutboxEvent outboxEvent = new OutboxEvent(
                    UUID.randomUUID().toString(),
                    orderId,
                    payload
            );

            outboxEventRepository.save(outboxEvent);

            log.info(
                    "Outbox event saved with PENDING status. Order ID: {}",
                    orderId
            );

            return order;

        } catch (Exception e) {

            log.error(
                    "Failed to create outbox event. Order ID: {}",
                    orderId,
                    e
            );

            throw new IllegalStateException(
                    "Could not save order event to Outbox",
                    e
            );
        }
    }
}
