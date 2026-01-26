package com.kafkaledger.ledger.db;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Repository
public class LedgerRepository {

    private final JdbcClient jdbc;

    public LedgerRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * DB-level idempotency:
     * Insert eventId into processed_events.
     * - returns true if inserted (first time)
     * - returns false if already processed (duplicate)
     */
    public boolean tryMarkProcessed(UUID eventId) {
        int updated = jdbc.sql("""
                INSERT INTO processed_events(event_id, processed_at)
                VALUES (:eventId, :processedAt)
                ON CONFLICT (event_id) DO NOTHING
                """)
                .param("eventId", eventId)
                .param("processedAt", Instant.now())
                .update();

        return updated == 1;
    }

    public void insertLedgerEntry(
            UUID eventId,
            String accountId,
            String paymentId,
            String type,
            BigDecimal amount,
            String currency,
            Instant occurredAt
    ) {
        jdbc.sql("""
                INSERT INTO ledger_entries(event_id, account_id, payment_id, type, amount, currency, occurred_at)
                VALUES (:eventId, :accountId, :paymentId, :type, :amount, :currency, :occurredAt)
                """)
                .param("eventId", eventId)
                .param("accountId", accountId)
                .param("paymentId", paymentId)
                .param("type", type)
                .param("amount", amount)
                .param("currency", currency)
                .param("occurredAt", occurredAt)
                .update();
    }

    /**
     * Projection upsert:
     * - DEBIT  => balance - amount
     * - CREDIT => balance + amount
     */
    public void upsertBalance(String accountId, BigDecimal delta, String currency) {
        jdbc.sql("""
                INSERT INTO balance_projection(account_id, balance, currency, updated_at)
                VALUES (:accountId, :balance, :currency, now())
                ON CONFLICT (account_id)
                DO UPDATE SET
                    balance = balance_projection.balance + EXCLUDED.balance,
                    currency = EXCLUDED.currency,
                    updated_at = now()
                """)
                .param("accountId", accountId)
                .param("balance", delta) // delta stored in "balance" column for upsert math
                .param("currency", currency)
                .update();
    }
}