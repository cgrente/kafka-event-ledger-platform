# ADR 0002 — Kafka Partitioning by Account ID

## Status
Accepted

## Context
The system processes financial events related to payments and ledgers.
Correctness requires strict ordering for operations that affect the
same logical account (e.g. balances, holds, settlements).

Kafka provides ordering guarantees only within a partition.
Therefore, partition key selection is a critical architectural decision.

## Decision
Kafka messages are partitioned using:

`message key = accountId`

All events related to the same account are delivered in order to consumers.

This applies to:
- `payments.events`
- `payments.events.dlq` (key preserved for consistency, though strict ordering is less critical in DLQ)

## Rationale

### Why ordering matters in finance
- Payments must be applied in the exact sequence they occurred
- Out-of-order processing can cause:
    - Incorrect balances
    - Double spending
    - Reconciliation failures
- Ledger systems assume deterministic event ordering

### Why not `paymentId` as the partition key
While `paymentId` guarantees ordering per payment, it fails to guarantee:
- Ordering across multiple payments on the same account
- Correct aggregation of account-level state

In financial systems, accounts are the consistency boundary, not payments.

## Consequences
### Positive
- Strong consistency per account
- Deterministic ledger reconstruction
- Simplified consumer logic
- Scales horizontally across accounts

### Negative / Trade-offs
- All events for a single account go to the same partition
- Very large accounts could become “hot partitions”
- Requires careful account ID design in the domain model

## Alternatives Considered
- **paymentId as key**  
  ❌ Breaks account-level ordering

- **No key (round-robin)**  
  ❌ No ordering guarantees

- **Composite keys (accountId + type)**  
  ❌ Breaks ordering guarantees

## Notes
This decision aligns with common patterns in:
- Banking ledgers
- Payment processors
- Event-sourced financial systems