
package com.example;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.example.dto.ApiResponse;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:4200")
public class OrderController {

    private static final Logger log =
            LoggerFactory.getLogger(OrderController.class);

    private final OrderCreationService orderCreationService;
    private final OrderRepository orderRepository;

    public OrderController(
            OrderCreationService orderCreationService,
            OrderRepository orderRepository) {

        this.orderCreationService = orderCreationService;
        this.orderRepository = orderRepository;
    }

    // CREATE ORDER
    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> createOrder(
            @Valid @RequestBody OrderRequest request) {

        log.info("Order creation request received");

        // Save order and outbox event in one transaction
        Order order = orderCreationService.createOrder(request);

        String orderId = order.getOrderId();

        Map<String, String> responseData = new HashMap<>();
        responseData.put("orderId", orderId);
        responseData.put("status", "CREATED");

        ApiResponse<Map<String, String>> response =
                new ApiResponse<>(
                        true,
                        "Order created successfully. Event queued for Kafka publishing",
                        responseData
                );

        log.info(
                "Order and outbox event saved successfully. Order ID: {}",
                orderId
        );

        return ResponseEntity.accepted().body(response);
    }

    // GET ALL ORDERS
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {

        log.debug("Fetching all orders from MySQL");

        List<Order> orders = orderRepository.findAll();

        log.info("Retrieved {} orders", orders.size());

        return ResponseEntity.ok(orders);
    }

    // GET ORDER BY ID
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable String orderId) {

        log.debug("Fetching order. Order ID: {}", orderId);

        return orderRepository.findById(orderId)
                .map(order -> {
                    log.info("Order found. Order ID: {}", orderId);
                    return ResponseEntity.ok(order);
                })
                .orElseGet(() -> {
                    log.warn("Order not found. Order ID: {}", orderId);
                    return ResponseEntity.notFound().build();
                });
    }
}
