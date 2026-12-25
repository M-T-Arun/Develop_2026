
package com.example;

import org.apache.kafka.common.TopicPartition;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.core.KafkaAdmin;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

import org.springframework.kafka.core.KafkaAdmin.NewTopics;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public NewTopics orderDeadLetterTopic() {

        return new NewTopics(
                TopicBuilder.name("order-events.DLT")
                        .partitions(1)
                        .replicas(1)
                        .build()
        );
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate) {

        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, exception) ->
                                new TopicPartition(
                                        record.topic() + ".DLT",
                                        0
                                )
                );

        // 3 retries, with a 2-second delay.
        FixedBackOff fixedBackOff =
                new FixedBackOff(2000L, 3L);

        return new DefaultErrorHandler(
                recoverer,
                fixedBackOff
        );
    }
}
	