package com.kafkaledger.payment.event.payload;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Payload for PaymentAuthorizedV1 event.
 */
public class PaymentAuthorizedPayload {
    private String paymentId;
    private BigDecimal amount;
    private String currency;
    private Instant authorizedAt;

    public PaymentAuthorizedPayload() {}

    public PaymentAuthorizedPayload(
            String paymentId,
            BigDecimal amount,
            String currency,
            Instant authorizedAt
    ) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.authorizedAt = authorizedAt;
    }

    // getters / setters
}

