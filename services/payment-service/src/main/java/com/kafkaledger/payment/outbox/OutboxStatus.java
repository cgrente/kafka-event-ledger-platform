package com.kafkaledger.payment.outbox;

public enum OutboxStatus {
    NEW,
    SENT,
    FAILED
}
