package com.kubemanager.notification.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableKafka
@ConditionalOnProperty(name = "spring.kafka.bootstrap-servers")
public class NotificationKafkaConfig {
    // Kafka consumer configuration is provided by km-common-messaging KafkaConsumerConfig.
    // This class enables Kafka listener processing for this service.
}
