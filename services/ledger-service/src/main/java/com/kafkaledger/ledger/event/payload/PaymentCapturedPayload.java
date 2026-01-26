package com.kafkaledger.ledger.event.payload;

import java.math.BigDecimal;

public record PaymentCapturedPayload(
        String paymentId,
        BigDecimal amount,
        String currency,
        String capturedAt
) {}