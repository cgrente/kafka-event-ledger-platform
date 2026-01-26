package com.kafkaledger.ledger.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kafkaledger.ledger.db.LedgerRepository;
import com.kafkaledger.ledger.event.EventEnvelope;
import com.kafkaledger.ledger.event.payload.PaymentCapturedPayload;
import com.kafkaledger.ledger.event.payload.PaymentRefundedPayload;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Service
public class LedgerEventConsumer {

    private final ObjectMapper mapper;
    private final LedgerRepository repo;

    public LedgerEventConsumer(ObjectMapper mapper, LedgerRepository repo) {
        this.mapper = mapper;
        this.repo = repo;
    }

    @KafkaListener(topics = "payments.events", groupId = "ledger-service")
    @Transactional
    public void handlePaymentEvent(String rawJson, Acknowledgment ack) throws Exception {

        EventEnvelope<JsonNode> env = mapper.readValue(
                rawJson,
                mapper.getTypeFactory().constructParametricType(EventEnvelope.class, JsonNode.class)
        );

        UUID eventId = env.eventId();
        if (eventId == null) throw new IllegalArgumentException("Missing eventId");
        if (env.accountId() == null || env.accountId().isBlank()) {
            throw new IllegalArgumentException("Missing accountId (partition key)");
        }

        // 1) DB idempotency FIRST
        boolean firstTime = repo.tryMarkProcessed(eventId);
        if (!firstTime) {
            ack.acknowledge();
            return;
        }

        // 2) ledger-impacting events
        switch (env.eventType()) {
            case "PaymentCapturedV1" -> {
                PaymentCapturedPayload p = mapper.convertValue(env.payload(), PaymentCapturedPayload.class);

                repo.insertLedgerEntry(
                        eventId,
                        env.accountId(),
                        p.paymentId(),
                        "DEBIT",
                        p.amount(),
                        p.currency(),
                        env.occurredAt()
                );

                repo.upsertBalance(env.accountId(), p.amount().negate(), p.currency());
            }
            case "PaymentRefundedV1" -> {
                PaymentRefundedPayload p = mapper.convertValue(env.payload(), PaymentRefundedPayload.class);

                repo.insertLedgerEntry(
                        eventId,
                        env.accountId(),
                        p.paymentId(),
                        "CREDIT",
                        p.amount(),
                        p.currency(),
                        env.occurredAt()
                );

                repo.upsertBalance(env.accountId(), p.amount(), p.currency());
            }
            default -> {
                // ignore PaymentAuthorizedV1 (no ledger movement)
            }
        }

        // 3) ACK only after commit succeeds
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                ack.acknowledge();
            }
        });
    }
}