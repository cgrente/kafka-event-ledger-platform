package com.kafkaledger.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Payment Service.
 *
 * This service is responsible for:
 *  - Handling payment-related commands (e.g. create / authorize / capture)
 *  - Publishing immutable domain events to Kafka
 *  - Acting as the system-of-record for payment intent state transitions
 *
 * The Payment Service follows a command-driven model:
 *  - Commands mutate local state
 *  - Events are emitted for downstream consumers (ledger, reporting, etc.)
 *
 * The @SpringBootApplication annotation:
 *  - Enables component scanning for this package and sub-packages
 *  - Enables Spring Boot auto-configuration
 *  - Marks this class as the primary configuration entry point
 *
 * NOTE:
 *  Package boundaries are intentional.
 *  Everything under `com.kafkaledger.payment` belongs exclusively
 *  to the payment domain and is isolated from other services.
 */
@EnableScheduling
@SpringBootApplication
public class PaymentServiceApplication {

    /**
     * Application bootstrap method.
     *
     * This starts:
     *  - The embedded HTTP server
     *  - The Spring application context
     *  - Kafka producers, metrics, and tracing instrumentation
     *
     * Command-line arguments are forwarded to allow:
     *  - Spring profiles
     *  - Environment-specific configuration
     *  - JVM and runtime overrides
     */
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}