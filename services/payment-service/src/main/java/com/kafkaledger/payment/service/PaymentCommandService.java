package com.kafkaledger.payment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kafkaledger.payment.api.dto.AuthorizeRequest;
import com.kafkaledger.payment.api.dto.CaptureRequest;
import com.kafkaledger.payment.api.dto.RefundRequest;
import com.kafkaledger.payment.db.PaymentRepository;
import com.kafkaledger.payment.domain.PaymentStatus;
import com.kafkaledger.payment.event.EventEnvelope;
import com.kafkaledger.payment.event.PaymentEventType;
import com.kafkaledger.payment.event.payload.PaymentAuthorizedPayload;
import com.kafkaledger.payment.event.payload.PaymentCapturedPayload;
import com.kafkaledger.payment.event.payload.PaymentRefundedPayload;
import com.kafkaledger.payment.outbox.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentCommandService {

    private static final String TOPIC = "payments.events";
    private static final int ENVELOPE_VERSION = 1;

    private final PaymentRepository payments;
    private final OutboxRepository outbox;
    private final ObjectMapper mapper;

    public PaymentCommandService(PaymentRepository payments, OutboxRepository outbox, ObjectMapper mapper) {
        this.payments = payments;
        this.outbox = outbox;
        this.mapper = mapper;
    }

    /**
     * Authorize:
     * - upsert payment state
     * - insert outbox event
     * ✅ one DB transaction
     */
    @Transactional
    public void authorize(String paymentId, AuthorizeRequest req, String correlationId) {
        validateAuthorize(req);

        payments.upsert(paymentId, req.accountId(), req.amount(), req.currency(), PaymentStatus.AUTHORIZED);

        var eventId = UUID.randomUUID();
        var payload = new PaymentAuthorizedPayload(paymentId, req.amount(), req.currency(), Instant.now());

        var envelope = new EventEnvelope<>(
                eventId,
                PaymentEventType.PaymentAuthorizedV1.name(),
                ENVELOPE_VERSION,
                Instant.now(),
                paymentId,
                req.accountId(),
                correlationId,
                null,
                payload
        );

        outbox.insert(eventId, TOPIC, req.accountId(), toJson(envelope), null);
    }

    @Transactional
    public void capture(String paymentId, CaptureRequest req, String correlationId) {
        var row = payments.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("payment not found: " + paymentId));

        if (!PaymentStatus.AUTHORIZED.name().equals(row.status())) {
            throw new IllegalStateException("payment must be AUTHORIZED to capture");
        }

        var captureAmount = (req != null && req.amount() != null) ? req.amount() : row.amount();
        if (captureAmount.signum() <= 0) throw new IllegalArgumentException("amount must be > 0");

        // Full capture only: must match the authorized amount exactly
        if (captureAmount.compareTo(row.amount()) != 0) {
            throw new IllegalArgumentException("capture amount must equal authorized amount");
        }

        // Persist unchanged amount, only status changes
        payments.upsert(paymentId, row.accountId(), row.amount(), row.currency(), PaymentStatus.CAPTURED);

        var eventId = UUID.randomUUID();
        var payload = new PaymentCapturedPayload(paymentId, captureAmount, row.currency(), Instant.now());

        var envelope = new EventEnvelope<>(
                eventId,
                PaymentEventType.PaymentCapturedV1.name(),
                ENVELOPE_VERSION,
                Instant.now(),
                paymentId,
                row.accountId(),
                correlationId,
                null,
                payload
        );

        outbox.insert(eventId, TOPIC, row.accountId(), toJson(envelope), null);
    }

    @Transactional
    public void refund(String paymentId, RefundRequest req, String correlationId) {
        var row = payments.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("payment not found: " + paymentId));

        if (!PaymentStatus.CAPTURED.name().equals(row.status())) {
            throw new IllegalStateException("payment must be CAPTURED to refund");
        }

        var refundAmount = (req != null && req.amount() != null) ? req.amount() : row.amount();
        if (refundAmount.signum() <= 0) throw new IllegalArgumentException("amount must be > 0");

        payments.updateStatus(paymentId, PaymentStatus.REFUNDED);

        var eventId = UUID.randomUUID();
        var payload = new PaymentRefundedPayload(paymentId, refundAmount, row.currency(), Instant.now());

        var envelope = new EventEnvelope<>(
                eventId,
                PaymentEventType.PaymentRefundedV1.name(),
                ENVELOPE_VERSION,
                Instant.now(),
                paymentId,
                row.accountId(),
                correlationId,
                null,
                payload
        );

        outbox.insert(eventId, TOPIC, row.accountId(), toJson(envelope), null);
    }

    private void validateAuthorize(AuthorizeRequest req) {
        if (req == null) throw new IllegalArgumentException("body is required");
        if (req.accountId() == null || req.accountId().isBlank()) throw new IllegalArgumentException("accountId is required");
        if (req.amount() == null || req.amount().signum() <= 0) throw new IllegalArgumentException("amount must be > 0");
        if (req.currency() == null || req.currency().length() != 3) throw new IllegalArgumentException("currency must be ISO-3");
    }

    private String toJson(Object obj) {
        try {
            return mapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new IllegalStateException("failed to serialize event envelope", e);
        }
    }
}