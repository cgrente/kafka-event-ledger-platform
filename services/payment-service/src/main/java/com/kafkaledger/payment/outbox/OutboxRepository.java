package com.kafkaledger.payment.outbox;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class OutboxRepository {

    private final JdbcClient jdbc;

    public OutboxRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(UUID eventId, String topic, String key, String payloadJson, String headersJson) {
        jdbc.sql("""
                INSERT INTO outbox_events(event_id, topic, event_key, payload_json, headers_json, status, created_at)
                VALUES (:eid, :topic, :key, :payload, :headers, 'NEW', now())
                """)
                .param("eid", eventId)
                .param("topic", topic)
                .param("key", key)
                .param("payload", payloadJson)
                .param("headers", headersJson)
                .update();
    }

    public long backlogSize() {
        return jdbc.sql("SELECT COUNT(*) FROM outbox_events WHERE status = 'NEW'")
                .query(Long.class)
                .single();
    }

    /**
     * Batch read with SKIP LOCKED:
     * - safe for multiple publisher instances
     * - prevents double publish
     */
    public List<OutboxRow> lockNextBatch(int batchSize) {
        return jdbc.sql("""
                SELECT outbox_id, event_id, topic, event_key, payload_json
                FROM outbox_events
                WHERE status = 'NEW'
                ORDER BY created_at
                FOR UPDATE SKIP LOCKED
                LIMIT :limit
                """)
                .param("limit", batchSize)
                .query(OutboxRow.class)
                .list();
    }

    public void markSent(long outboxId) {
        jdbc.sql("""
                UPDATE outbox_events
                SET status = 'SENT', sent_at = now(), last_error = NULL
                WHERE outbox_id = :id
                """)
                .param("id", outboxId)
                .update();
    }

    public void markRetry(long outboxId, String error) {
        jdbc.sql("""
                UPDATE outbox_events
                SET retry_count = retry_count + 1,
                    last_error = :err
                WHERE outbox_id = :id
                """)
                .param("id", outboxId)
                .param("err", truncate(error, 2000))
                .update();
    }

    public void markFailed(long outboxId, String error) {
        jdbc.sql("""
                UPDATE outbox_events
                SET status = 'FAILED',
                    last_error = :err
                WHERE outbox_id = :id
                """)
                .param("id", outboxId)
                .param("err", truncate(error, 4000))
                .update();
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        return s.length() <= max ? s : s.substring(0, max);
    }

    public record OutboxRow(
            long outboxId,
            UUID eventId,
            String topic,
            String eventKey,
            String payloadJson
    ) {}
}