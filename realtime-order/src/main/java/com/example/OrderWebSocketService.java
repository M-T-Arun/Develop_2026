
package com.example;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderWebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public OrderWebSocketService(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;
    }

    public void sendOrderStatus(
            String orderId,
            String status,
            String message) {

        OrderStatusUpdate update =
                new OrderStatusUpdate(orderId, status, message);

        messagingTemplate.convertAndSend(
                "/topic/order-status",
                update
        );

        System.out.println(
                "WebSocket status sent: "
                + orderId + " -> " + status
        );
    }
}
