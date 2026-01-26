package com.kafkaledger.payment.db;

import com.kafkaledger.payment.domain.PaymentStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public class PaymentRepository {

    private final JdbcClient jdbc;

    public PaymentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<PaymentRow> findById(String paymentId) {
        return jdbc.sql("""
                SELECT payment_id, account_id, amount, currency, status
                FROM payments
                WHERE payment_id = :id
                """)
                .param("id", paymentId)
                .query(PaymentRow.class)
                .optional();
    }

    public void upsert(String paymentId, String accountId, BigDecimal amount, String currency, PaymentStatus status) {
        jdbc.sql("""
                INSERT INTO payments(payment_id, account_id, amount, currency, status)
                VALUES (:pid, :aid, :amt, :cur, :st)
                ON CONFLICT (payment_id)
                DO UPDATE SET
                    account_id = EXCLUDED.account_id,
                    amount = EXCLUDED.amount,
                    currency = EXCLUDED.currency,
                    status = EXCLUDED.status,
                    updated_at = now()
                """)
                .param("pid", paymentId)
                .param("aid", accountId)
                .param("amt", amount)
                .param("cur", currency)
                .param("st", status.name())
                .update();
    }

    public void updateStatus(String paymentId, PaymentStatus status) {
        jdbc.sql("""
                UPDATE payments
                SET status = :st, updated_at = now()
                WHERE payment_id = :pid
                """)
                .param("pid", paymentId)
                .param("st", status.name())
                .update();
    }

    public record PaymentRow(
            String paymentId,
            String accountId,
            BigDecimal amount,
            String currency,
            String status
    ) {}
}