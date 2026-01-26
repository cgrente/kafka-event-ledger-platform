package com.kafkaledger.payment.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Versioned event envelope (stable contract).
 *
 * Envelope version != payload version:
 * - envelope evolves rarely (infra contract)
 * - payload can evolve more often (business contract)
 */
public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        int schemaVersion,
        Instant occurredAt,
        String aggregateId,
        String accountId,       // partition key
        String correlationId,
        String causationId,
        T payload
) {}