#!/usr/bin/env bash
set -e

BOOTSTRAP="kafka:9092"

echo "Waiting for kafka to be ready at ${BOOTSTRAP}..."

# Wait until the broker responds
until /opt/kafka/bin/kafka-topics.sh --bootstrap-server "${BOOTSTRAP}" --list >/dev/null 2>&1; do
  echo "Kafka not ready yet, retrying..."
  sleep 2
done

echo "Creating kafka topics..."

# Main payment domain events topic
# All Payment* events are published here
/opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:9092 \
  --create \
  --if-not-exists \
  --topic payments.events \
  --partitions 6 \
  --replication-factor 1           # Single replica for local development

# Dead-letter topic for failed / poison messages
# Used when a consumer cannot safely process an event
/opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server kafka:9092 \
  --create \
  --if-not-exists \
  --topic payments.events.dlq \
  --partitions 3 \
  --replication-factor 1           # Single replica for local development

echo "Kafka topics created"