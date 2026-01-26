package com.kafkaledger.ledger.event.payload;

import java.math.BigDecimal;

public record PaymentRefundedPayload(
        String paymentId,
        BigDecimal amount,
        String currency,
        String refundedAt
) {}