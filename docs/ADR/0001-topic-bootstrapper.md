# ADR 0001 — Kafka Topic Bootstrapper via Docker Compose

## Status
Accepted

## Context
This platform relies on Apache Kafka for inter-service communication.
Kafka topics must exist before producers and consumers start, otherwise
services may fail at runtime or silently misbehave.

In local development and onboarding scenarios, we want:
- A single command to start the entire system
- No manual Kafka CLI steps required
- Topic definitions to be version-controlled alongside the codebase

## Decision
We introduce a dedicated **Kafka topic bootstrapper container** (`kafka-init`)
executed via Docker Compose.

This container:
- Uses the same Kafka image as the broker
- Waits for Kafka to become reachable
- Creates required topics using `kafka-topics.sh`
- Exits after successful execution
- Is idempotent (`--if-not-exists`)

Topics are defined in a shell script committed to the repository.

## Consequences
### Positive
- `docker compose up` fully initializes infrastructure
- New developers can start the system without Kafka knowledge
- Topic definitions are reviewable and versioned
- Eliminates hidden setup steps

### Negative / Trade-offs
- Topic creation logic lives outside application code
- More complex Docker Compose setup
- Not suitable for production (infra-as-code should be used there)

## Alternatives Considered
- **Manual CLI topic creation**  
  ❌ Not reproducible, error-prone

- **Spring auto-topic creation**  
  ❌ Implicit, broker-dependent, unsafe for finance-grade systems

- **Terraform / infra pipelines**  
  ❌ Overkill for local development

## Notes
This pattern is intentionally limited to **local development and demos**.
Production topic management must be handled by infrastructure tooling.