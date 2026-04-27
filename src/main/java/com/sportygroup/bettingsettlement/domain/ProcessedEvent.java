package com.sportygroup.bettingsettlement.domain;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Records every eventId that has been fully dispatched to RocketMQ.
 * The unique constraint prevents the Kafka consumer from processing the same
 * event outcome twice — whether from Kafka redelivery or a duplicate API call.
 */
@Entity
@Table(
    name = "processed_events",
    uniqueConstraints = @UniqueConstraint(name = "uq_processed_event_id", columnNames = "eventId")
)
public class ProcessedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private Instant processedAt;

    public ProcessedEvent() {}

    public ProcessedEvent(String eventId) {
        this.eventId = eventId;
        this.processedAt = Instant.now();
    }

    public Long getId()            { return id; }
    public String getEventId()     { return eventId; }
    public Instant getProcessedAt(){ return processedAt; }
}
