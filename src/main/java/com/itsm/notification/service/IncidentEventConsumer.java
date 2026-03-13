package com.itsm.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

/**
 * Kafka Consumer — listens to incident events and dispatches notifications
 *
 * Topics consumed:
 *   - incident.created       → notify reporter + assigned group
 *   - incident.status.changed → notify stakeholders
 *   - incident.sla.breached  → alert managers + send escalation
 */
@Slf4j
@Service
public class IncidentEventConsumer {

    @KafkaListener(
        topics = "incident.created",
        groupId = "notification-service",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void onIncidentCreated(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment acknowledgment
    ) {
        try {
            log.info("[Notification] incident.created received - partition={} offset={}", partition, offset);
            // TODO: parse payload, lookup email, send via Azure Communication Services / SendGrid
            log.info("[Notification] Sending creation notification for payload: {}", message.substring(0, Math.min(100, message.length())));
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("[Notification] Failed to process incident.created: {}", ex.getMessage(), ex);
            // Do NOT acknowledge — message will be retried
        }
    }

    @KafkaListener(
        topics = "incident.status.changed",
        groupId = "notification-service"
    )
    public void onIncidentStatusChanged(
            @Payload String message,
            Acknowledgment acknowledgment
    ) {
        log.info("[Notification] incident.status.changed received");
        // TODO: send status update email to reporter and assigned agent
        acknowledgment.acknowledge();
    }

    @KafkaListener(
        topics = "incident.sla.breached",
        groupId = "notification-service"
    )
    public void onSlaBreached(
            @Payload String message,
            Acknowledgment acknowledgment
    ) {
        log.warn("[Notification] SLA BREACH EVENT received! Escalating...");
        // TODO: send urgent Slack message to managers + SMS to on-call
        acknowledgment.acknowledge();
    }
}
