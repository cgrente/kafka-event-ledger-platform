package com.kafkaledger.payment.event.payload;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentCapturedPayload(
        String paymentId,
        BigDecimal amount,
        String currency,
        Instant capturedAt
) {}