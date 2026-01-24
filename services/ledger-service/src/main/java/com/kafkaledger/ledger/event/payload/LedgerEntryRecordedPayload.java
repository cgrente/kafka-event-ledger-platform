package com.kafkaledger.ledger.event.payload;

import com.kafkaledger.ledger.LedgerServiceApplication;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents a finalized accounting entry recorded by the ledger.
 *
 * Ledger events are immutable facts used for:
 *  - Auditing
 *  - Reconciliation
 *  - Financial reporting
 */
public class LedgerEntryRecordedPayload {
    /**
     * ID of the originating aggregate (e.g. paymentId).
     */
    private String aggregateId;

    /**
     * Account affected by this ledger entry.
     */
    private String accountId;

    /**
     * Debit or credit amount.
     * Positive = credit, Negative = debit (or split into two entries).
     */
    private BigDecimal amount;

    /**
     * ISO currency code.
     */
    private String currency;

    /**
     * Accounting classification.
     * Examples: CASH, CLEARING, FEES, REVENUE
     */
    private String ledgerAccount;

    /**
     * When the ledger entry was recorded.
     */
    private Instant recordedAt;

    public LedgerEntryRecordedPayload() {}

    public LedgerEntryRecordedPayload(
       String aggregateId,
       String accountId,
       BigDecimal amount,
       String currency,
       String ledgerAccount,
       Instant recordedAt
    ) {
        this.aggregateId = aggregateId;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.ledgerAccount = ledgerAccount;
        this.recordedAt = recordedAt;
    }
    // getters / setters
}
