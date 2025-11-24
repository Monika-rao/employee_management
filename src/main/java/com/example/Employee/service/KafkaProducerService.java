package com.example.Employee.service;

import com.example.Employee.config.KafkaTopicConfig;
import com.example.Employee.dto.EmployeeCreatedEvent;
import com.example.Employee.dto.EmployeeDeletedEvent;
import com.example.Employee.dto.EmployeeUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * KAFKA PRODUCER SERVICE
 *
 * Responsible for publishing events to Kafka topics.
 * This service is called by EmployeeService when CRUD operations happen.
 */
@Service
public class KafkaProducerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publish employee created event
     *
     * @param event - Contains employee data
     */
    public void publishEmployeeCreatedEvent(EmployeeCreatedEvent event) {
        logger.info("📤 Publishing EmployeeCreatedEvent: {}", event.getEventId());

        // Send message to Kafka topic
        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                KafkaTopicConfig.EMPLOYEE_CREATED_TOPIC,     // Topic name
                event.getEmployeeId().toString(),             // Key (for partitioning)
                event                                         // Value (the event)
        );

        // Handle success/failure asynchronously
        future.whenComplete((result, exception) -> {
            if (exception == null) {
                logger.info("✅ Successfully sent message to topic: {} | Partition: {} | Offset: {}",
                        KafkaTopicConfig.EMPLOYEE_CREATED_TOPIC,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                logger.error("❌ Failed to send message to topic: {} | Error: {}",
                        KafkaTopicConfig.EMPLOYEE_CREATED_TOPIC,
                        exception.getMessage());
            }
        });
    }

    /**
     * Publish employee updated event
     *
     * @param event - Contains old and new employee data
     */
    public void publishEmployeeUpdatedEvent(EmployeeUpdatedEvent event) {
        logger.info("📤 Publishing EmployeeUpdatedEvent: {}", event.getEventId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                KafkaTopicConfig.EMPLOYEE_UPDATED_TOPIC,
                event.getEmployeeId().toString(),
                event
        );

        future.whenComplete((result, exception) -> {
            if (exception == null) {
                logger.info("✅ Successfully sent update event | Partition: {} | Offset: {}",
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                logger.error("❌ Failed to send update event: {}", exception.getMessage());
            }
        });
    }

    /**
     * Publish employee deleted event
     *
     * @param event - Contains employee ID and deletion reason
     */
    public void publishEmployeeDeletedEvent(EmployeeDeletedEvent event) {
        logger.info("📤 Publishing EmployeeDeletedEvent: {}", event.getEventId());

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(
                KafkaTopicConfig.EMPLOYEE_DELETED_TOPIC,
                event.getEmployeeId().toString(),
                event
        );

        future.whenComplete((result, exception) -> {
            if (exception == null) {
                logger.info("✅ Successfully sent delete event | Partition: {} | Offset: {}",
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                logger.error("❌ Failed to send delete event: {}", exception.getMessage());
            }
        });
    }
}