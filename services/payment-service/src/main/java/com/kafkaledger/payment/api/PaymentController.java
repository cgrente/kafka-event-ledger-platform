package com.kafkaledger.payment.api;

import com.kafkaledger.payment.api.dto.AuthorizeRequest;
import com.kafkaledger.payment.api.dto.CaptureRequest;
import com.kafkaledger.payment.api.dto.RefundRequest;
import com.kafkaledger.payment.service.PaymentCommandService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Payment write API.
 *
 * Endpoints are command-style and always:
 *  - validate input
 *  - update payment state
 *  - insert outbox event (same DB transaction)
 */
@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentCommandService commands;

    public PaymentController(PaymentCommandService commands) {
        this.commands = commands;
    }

    @PostMapping("/{paymentId}/authorize")
    public ResponseEntity<Void> authorize(
            @PathVariable String paymentId,
            @RequestBody AuthorizeRequest req,
            @RequestHeader(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        commands.authorize(paymentId, req, correlationId);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{paymentId}/capture")
    public ResponseEntity<Void> capture(
            @PathVariable String paymentId,
            @RequestBody(required = false) CaptureRequest req,
            @RequestHeader(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        commands.capture(paymentId, req, correlationId);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Void> refund(
            @PathVariable String paymentId,
            @RequestBody(required = false) RefundRequest req,
            @RequestHeader(name = "X-Correlation-Id", required = false) String correlationId
    ) {
        commands.refund(paymentId, req, correlationId);
        return ResponseEntity.accepted().build();
    }
}