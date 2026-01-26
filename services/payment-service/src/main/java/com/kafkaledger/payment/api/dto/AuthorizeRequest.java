package com.kafkaledger.payment.api.dto;

import java.math.BigDecimal;

/**
 * Authorize a payment.
 * - accountId is the partition key (Kafka key)
 * - amount must be > 0
 * - currency should be ISO-3 (e.g. USD)
 */
public record AuthorizeRequest(
        String accountId,
        BigDecimal amount,
        String currency
) {}