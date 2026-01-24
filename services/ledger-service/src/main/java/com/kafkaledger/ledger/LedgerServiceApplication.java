package com.kafkaledger.ledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Ledger Service.
 *
 * This Spring Boot application is responsible for:
 *  - Consuming Kafka events representing financial or domain actions
 *  - Persisting those events in an append-only ledger (audit trail)
 *  - Exposing operational metrics (Prometheus) and health checks
 *
 * The @SpringBootApplication annotation is a convenience annotation that:
 *  - Enables component scanning for this package and sub-packages
 *  - Enables Spring Boot auto-configuration
 *  - Marks this class as the primary configuration class
 *
 * NOTE:
 *  Package structure matters:
 *  Everything under `com.kafkaledger.ledger` will be discovered automatically.
 */
@SpringBootApplication
public class LedgerServiceApplication {

    /**
     * Application bootstrap method.
     *
     * This starts:
     *  - The embedded web server (Tomcat by default)
     *  - Spring's application context
     *  - Auto-configured Kafka consumers, metrics, and data sources
     *
     * Args are passed through to allow:
     *  - Spring profiles
     *  - JVM tuning flags
     *  - Environment-specific overrides
     */
    public static void main(String[] args) {
        SpringApplication.run(LedgerServiceApplication.class, args);
    }
}