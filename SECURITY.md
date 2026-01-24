# Security Policy

## Supported Versions

This project is a **reference / educational platform** and not intended for production use as-is.

That said, security issues are still taken seriously.

| Version | Supported |
|--------|-----------|
| main   | ✅        |

---

## Reporting a Vulnerability

If you discover a security issue, please **do not open a public issue**.

Instead, report it responsibly by:

- Creating a **private security ticket** (preferred)
- Including a clear description of the issue
- Providing steps to reproduce, if possible
- Describing the potential impact and affected components

If the repository supports it, you may also use a **GitHub Security Advisory**.

We aim to review and respond to security reports as quickly as possible.

---

## Scope

### In scope

Examples of relevant security issues include:

- Sensitive data exposure (logs, events, metrics, configuration)
- Kafka misconfiguration leading to data leaks, cross-account access, or broken ordering guarantees
- Incorrect event partitioning or ordering that could cause financial inconsistency
- Insecure defaults in Docker, Kafka, or local infrastructure configuration
- Misuse of correlation IDs or event metadata leading to data confusion or traceability issues

### Out of scope

The following are considered out of scope:

- Authentication or authorization concerns (not implemented in this project)
- Issues caused by deploying or operating the project in a production environment
- Vulnerabilities in upstream dependencies unless they are misconfigured or misused in this repository

## Disclosure Process

1. Issue is reported privately
2. Maintainer acknowledges receipt
3. Fix or mitigation is prepared
4. Documentation is updated if needed
5. Issue may be disclosed publicly after resolution

---

## Notes

KELP intentionally runs:
- Kafka in PLAINTEXT
- Local-only credentials
- Simplified defaults

These choices are **explicit and documented** for learning purposes.

Do **not** deploy this project to production without:
- TLS
- Authentication
- Proper secret management
- Security review

---

Thank you for helping keep the project and its users safe 🔐
