package com.kafkaledger.payment.api.dto;

import java.math.BigDecimal;

/**
 * Capture a payment.
 * Optional amount: if null => capture full authorized amount.
 */
public record CaptureRequest(
        BigDecimal amount
) {}