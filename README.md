# Kafka Event Ledger Platform (KELP)

![Kafka Event Ledger Platform](docs/images/kelp-preview.png)

A finance-grade, event-driven platform demonstrating **Kafka-based system design**,  
**ledger consistency**, and **production-style observability**.

This project focuses on **architecture correctness**, **ordering guarantees**,  
and **operational visibility** rather than feature completeness.

---

## Goals

This repository demonstrates how to design and operate a **Kafka-centric event system** suitable for:
- Financial systems
- Payment processing
- Ledger reconstruction
- High-accuracy, auditable workflows

Key design principles:
- Explicit event contracts
- Deterministic ordering
- Reproducible infrastructure
- Observability by default

---

## Architecture Overview

```
payment-service  -->  Kafka  -->  ledger-service
```

Supporting infrastructure:
- **Kafka** (single-node KRaft)
- **PostgreSQL** (ledger persistence)
- **Prometheus** (metrics)
- **Grafana** (dashboards)
- **Jaeger** (distributed tracing)

---

## Services

### payment-service
- Produces domain events such as:
    - `PaymentAuthorizedV1`
    - `PaymentCapturedV1`
    - `PaymentRefundedV1`
- Uses an explicit **event envelope**
- Emits metrics and traces

### ledger-service
- Consumes payment events
- Applies events in strict order
- Represents how a financial ledger would be built from events
- Emits metrics and traces

---

## Event Design

All Kafka messages follow a **versioned event envelope**.

Required fields:
- `eventId` (UUID)
- `eventType`
- `schemaVersion`
- `occurredAt`
- `aggregateId` (paymentId)
- `accountId` (partition key)
- `correlationId`
- `causationId`
- `payload`

---

## Kafka Topic Design

Topics:
- `payments.events`
- `payments.event.dlq`

Partitioning strategy:
```
message key = accountId
```

Guarantees strict ordering per account.

See ADR:
- `docs/ADR/0002-partitioning-by-account.md`

---

## Local Development

### Prerequisites
- Docker + Docker Compose
- Java 21
- Make

### Start infrastructure
```bash
make up
```

### Stop infrastructure
```bash
make down
```

### View logs
```bash
make logs
```

---

## Observability

- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000 (admin / admin)
- Jaeger: http://localhost:16686

Dashboards are committed to the repository.

---

## Architectural Decisions

This project uses **Architecture Decision Records (ADR)** to document key design choices.

- `docs/ADR/0001-topic-bootstrapper.md`
- `docs/ADR/0002-partitioning-by-account.md`

---

## Scope

This project is architecture-focused and intended as a reference / portfolio system.
It is not a production-ready payment processor.

---

## License

This project is licensed under the MIT License. See the LICENSE file for details.
