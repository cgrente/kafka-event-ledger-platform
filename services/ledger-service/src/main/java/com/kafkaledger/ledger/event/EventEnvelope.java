package com.kafkaledger.ledger.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

/**
 * Event contract (envelope) shared across services (duplicated for now).
 *
 * Strong signal:
 * - versioned envelope
 * - correlation / causation IDs
 * - partition key (accountId)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        int schemaVersion,
        Instant occurredAt,
        String aggregateId,
        String accountId,
        String correlationId,
        String causationId,
        T payload
) { }