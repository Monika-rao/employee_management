package com.example.Employee.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * KAFKA TOPIC CONFIGURATION
 *
 * Defines Kafka topics that will be created automatically
 * when the application starts.
 */
@Configuration
public class KafkaTopicConfig {

    // Topic names as constants (best practice)
    public static final String EMPLOYEE_CREATED_TOPIC = "employee-created";
    public static final String EMPLOYEE_UPDATED_TOPIC = "employee-updated";
    public static final String EMPLOYEE_DELETED_TOPIC = "employee-deleted";

    /**
     * Creates topic for employee creation events
     */
    @Bean
    public NewTopic employeeCreatedTopic() {
        return TopicBuilder.name(EMPLOYEE_CREATED_TOPIC)
                .partitions(3)           // Number of partitions
                .replicas(1)             // Replication factor
                .build();
    }

    /**
     * Creates topic for employee update events
     */
    @Bean
    public NewTopic employeeUpdatedTopic() {
        return TopicBuilder.name(EMPLOYEE_UPDATED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    /**
     * Creates topic for employee deletion events
     */
    @Bean
    public NewTopic employeeDeletedTopic() {
        return TopicBuilder.name(EMPLOYEE_DELETED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}

