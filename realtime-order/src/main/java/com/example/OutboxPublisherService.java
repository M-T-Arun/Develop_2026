
package com.example;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class OutboxPublisherService {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublisherService.class);

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaProducerService kafkaProducerService;

    public OutboxPublisherService(
            OutboxEventRepository outboxEventRepository,
            KafkaProducerService kafkaProducerService) {

        this.outboxEventRepository = outboxEventRepository;
        this.kafkaProducerService = kafkaProducerService;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        List<OutboxEvent> pendingEvents =
                outboxEventRepository
                        .findByStatusOrderByCreatedAtAsc("PENDING");

        if (pendingEvents.isEmpty()) {
            return;
        }

        log.info(
                "Found {} pending outbox events",
                pendingEvents.size()
        );

        for (OutboxEvent event : pendingEvents) {

            try {
                kafkaProducerService.sendOutboxEvent(
                        event.getOrderId(),
                        event.getPayload()
                );

                // Mark as published only after Kafka acknowledgement.
                event.setStatus("PUBLISHED");
                event.setPublishedAt(
                        java.time.LocalDateTime.now()
                );

                outboxEventRepository.save(event);

                log.info(
                        "Outbox event marked PUBLISHED. Order ID: {}",
                        event.getOrderId()
                );

            } catch (Exception e) {

                log.error(
                        "Could not publish outbox event. Order ID: {}. It will be retried in a later polling cycle.",
                        event.getOrderId(),
                        e
                );
            }
        }
    }
}
