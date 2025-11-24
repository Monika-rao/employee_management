package com.example.Employee.service;


import com.example.Employee.config.KafkaTopicConfig;
import com.example.Employee.dto.EmployeeCreatedEvent;
import com.example.Employee.dto.EmployeeDeletedEvent;
import com.example.Employee.dto.EmployeeUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * KAFKA CONSUMER SERVICE
 *
 * Listens to Kafka topics and processes incoming events.
 *
 * Use cases:
 * - Send email notifications when employee is created
 * - Update cache when employee is updated
 * - Log audit trail for deletions
 * - Trigger workflows in other microservices
 * - Sync data to data warehouse
 */
@Service
public class KafkaConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);

    /**
     * Listens to employee-created topic
     *
     * @KafkaListener automatically deserializes JSON to EmployeeCreatedEvent
     *
     * groupId: Consumers with same groupId share the workload
     * topics: Which topic(s) to listen to
     */
    @KafkaListener(
            topics = KafkaTopicConfig.EMPLOYEE_CREATED_TOPIC,
            groupId = "employee-service-group"
    )
    public void consumeEmployeeCreatedEvent(EmployeeCreatedEvent event) {
        logger.info("📥 Received EmployeeCreatedEvent: {}", event.getEventId());
        logger.info("   Employee ID: {}", event.getEmployeeId());
        logger.info("   Employee Name: {} {}",
                event.getEmployee().getFirstName(),
                event.getEmployee().getLastName());
        logger.info("   Email: {}", event.getEmployee().getEmail());

        // TODO: Add your business logic here
        // Examples:
        // - Send welcome email to new employee
        // - Create user account in authentication system
        // - Notify HR department
        // - Add to company directory
        // - Trigger onboarding workflow

        try {
            // Simulate sending welcome email
            sendWelcomeEmail(event.getEmployee().getEmail());
            logger.info("✅ Successfully processed EmployeeCreatedEvent");
        } catch (Exception e) {
            logger.error("❌ Error processing EmployeeCreatedEvent: {}", e.getMessage());
            // In production, you might want to:
            // - Retry the operation
            // - Send to dead letter queue
            // - Alert monitoring system
        }
    }

    /**
     * Listens to employee-updated topic
     */
    @KafkaListener(
            topics = KafkaTopicConfig.EMPLOYEE_UPDATED_TOPIC,
            groupId = "employee-service-group"
    )
    public void consumeEmployeeUpdatedEvent(EmployeeUpdatedEvent event) {
        logger.info("📥 Received EmployeeUpdatedEvent: {}", event.getEventId());
        logger.info("   Employee ID: {}", event.getEmployeeId());

        // Log what changed
        if (!event.getOldData().getSalary().equals(event.getNewData().getSalary())) {
            logger.info("   Salary changed: {} → {}",
                    event.getOldData().getSalary(),
                    event.getNewData().getSalary());
        }
        if (!event.getOldData().getDepartment().equals(event.getNewData().getDepartment())) {
            logger.info("   Department changed: {} → {}",
                    event.getOldData().getDepartment(),
                    event.getNewData().getDepartment());
        }

        // TODO: Add your business logic here
        // Examples:
        // - Update cache
        // - Sync to reporting database
        // - Notify relevant teams of changes
        // - Update access permissions if department changed
        // - Trigger salary adjustment workflow

        logger.info("✅ Successfully processed EmployeeUpdatedEvent");
    }

    /**
     * Listens to employee-deleted topic
     */
    @KafkaListener(
            topics = KafkaTopicConfig.EMPLOYEE_DELETED_TOPIC,
            groupId = "employee-service-group"
    )
    public void consumeEmployeeDeletedEvent(EmployeeDeletedEvent event) {
        logger.info("📥 Received EmployeeDeletedEvent: {}", event.getEventId());
        logger.info("   Employee ID: {}", event.getEmployeeId());
        logger.info("   Reason: {}", event.getReason());

        // TODO: Add your business logic here
        // Examples:
        // - Revoke access to systems
        // - Archive employee data
        // - Notify relevant departments
        // - Trigger offboarding workflow
        // - Remove from mailing lists
        // - Audit log the deletion

        logger.info("✅ Successfully processed EmployeeDeletedEvent");
    }

    /**
     * Simulates sending a welcome email
     * In production, you'd integrate with actual email service (SendGrid, AWS SES, etc.)
     */
    private void sendWelcomeEmail(String email) {
        logger.info("📧 Sending welcome email to: {}", email);
        // Simulate email sending delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("📧 Welcome email sent successfully!");
    }
}
