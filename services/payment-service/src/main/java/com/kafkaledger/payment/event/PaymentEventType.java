package com.kafkaledger.payment.event;

/**
 * Canonical list of payment-related event types.
 *
 * Event names are:
 *  - Explicit
 *  - Versioned
 *  - Append-only
 */
public enum PaymentEventType {

    PaymentAuthorizedV1,
    PaymentCapturedV1,
    PaymentRefundedV1
}
