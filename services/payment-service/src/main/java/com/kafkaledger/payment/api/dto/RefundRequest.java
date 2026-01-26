package com.kafkaledger.payment.api.dto;

import java.math.BigDecimal;

/**
 * Refund a payment.
 * Optional amount: if null => refund full captured amount.
 */
public record RefundRequest(
        BigDecimal amount
) {}