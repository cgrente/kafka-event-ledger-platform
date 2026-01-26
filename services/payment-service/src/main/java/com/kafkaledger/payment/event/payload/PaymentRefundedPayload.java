package com.kafkaledger.payment.event.payload;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentRefundedPayload(
        String paymentId,
        BigDecimal amount,
        String currency,
        Instant refundedAt
) {}