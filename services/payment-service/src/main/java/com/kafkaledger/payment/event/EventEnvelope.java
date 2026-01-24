package com.kafkaledger.payment.event; // adjust package in ledger-service

import java.time.Instant;
import java.util.UUID;

/**
 * Generic event envelope used for all domain events published to Kafka.
 *
 * This envelope provides:
 *  - Strong versioning guarantees
 *  - Traceability across distributed systems
 *  - Stable partitioning keys
 *
 * IMPORTANT:
 *  The envelope is versioned independently from the payload.
 *  This allows payload schemas to evolve safely over time.
 */
public class EventEnvelope<T> {
    /**
     * Globally unique identifier for this event.
     *
     * Used for:
     *  - Idempotency
     *  - Deduplication
     *  - Audit trails
     */
    private UUID eventId;

    /**
     * Logical event type.
     *
     * Examples:
     *  - PaymentAuthorizedV1
     *  - PaymentCapturedV1
     *  - PaymentRefundedV1
     *
     * Intentionally a string to avoid tight coupling
     * between producers and consumers.
     */
    private String eventType;

    /**
     * Version of the envelope schema itself.
     *
     * NOT the payload version.
     * Allows changing envelope structure safely.
     */
    private int schemaVersion;

    /**
     * Time at which the event occurred in the domain.
     *
     * Must be set by the producer, not Kafka.
     */
    private Instant occurredAt;

    /**
     * Aggregate identifier (e.g. paymentId).
     *
     * Used to:
     *  - Rebuild aggregate state
     *  - Group related events
     */
    private String aggregateId;

    /**
     * Account identifier.
     *
     * Used as Kafka partition key to:
     *  - Preserve ordering per account
     *  - Avoid cross-account contention
     */
    private String accountId;

    /**
     * Correlation identifier.
     *
     * Used to trace a request across services
     * (API → payment → ledger → reporting).
     */
    private String correlationId;

    /**
     * Causation identifier.
     *
     * Points to the eventId that caused this event.
     * Enables causal chains and debugging.
     */
    private String causationId;

    /**
     * Domain-specific payload.
     *
     * Examples:
     *  - PaymentAuthorizedPayload
     *  - PaymentCapturedPayload
     */
    private T payload;

    // ---- Constructors ----
    public EventEnvelope() {
        // Require for JSON deserialization
    }

    public EventEnvelope(
            UUID eventId,
            String eventType,
            int schemaVersion,
            Instant occurredAt,
            String aggregateId,
            String accountId,
            String correlationId,
            String causationId,
            T payload
    ) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.schemaVersion = schemaVersion;
        this.occurredAt = occurredAt;
        this.aggregateId = aggregateId;
        this.accountId = accountId;
        this.correlationId = correlationId;
        this.causationId = causationId;
        this.payload = payload;
    }

    // ---- Getters / setters (omit for brevity or generate via Lombok later) ----

}
