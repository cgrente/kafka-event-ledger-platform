# Contributing Guide

Thank you for your interest in contributing to **Kafka Event Ledger Platform (KELP)** 🙌

This project is intentionally opinionated and architecture-driven. Contributions are welcome, but **clarity, correctness, and consistency** matter more than speed.

---

## Philosophy

KELP is designed to demonstrate:
- Event-driven architecture
- Kafka-first thinking
- Finance-grade correctness (ordering, idempotency, traceability)
- Clean, explainable infrastructure

Please keep this mindset in mind when contributing.

---

## How to Contribute

### 1. Fork & Clone
```bash
git fork
git clone https://github.com/your-username/kafka-event-ledger-platform.git
cd kafka-event-ledger-platform
```

### 2. Create a Feature Branch
```bash
git checkout -b feature/my-change
```

### 3. Make Your Changes
- Follow existing code style and structure
- Prefer **small, focused commits**
- Add comments when behavior is non-obvious
- Update documentation if behavior or architecture changes

### 4. Run Locally
```bash
make up
```

Ensure:
- Kafka starts correctly
- Topics are created
- Services start without errors
- Metrics and tracing still work

### 5. Commit & Push
```bash
git commit -m "Explain what and why (not just what)"
git push origin feature/my-change
```

### 6. Open a Pull Request
In your PR description, please include:
- What problem this solves
- Why this approach was chosen
- Any trade-offs or follow-ups

---

## Code Style

### Java
- Java 21
- Prefer immutable objects
- Clear package boundaries
- No unnecessary frameworks or magic

### Kafka
- Explicit message keys
- Versioned event schemas
- No breaking changes without a new version

### Infrastructure
- Docker Compose must stay one-command runnable
- Scripts must be idempotent
- Prefer clarity over cleverness

---

## What Not to Do

- ❌ Introduce breaking changes silently
- ❌ Add enums that leak into event contracts
- ❌ Optimize prematurely
- ❌ Hide important behavior behind abstractions

---

## Questions

If you're unsure about a change:
- Open an issue
- Or start a discussion before coding

Thanks for helping make KELP better 🚀
