package com.kafkaledger.payment.event.payload;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentAuthorizedPayload(
        String paymentId,
        BigDecimal amount,
        String currency,
        Instant authorizedAt
) {}