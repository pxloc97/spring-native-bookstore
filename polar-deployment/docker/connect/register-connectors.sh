#!/usr/bin/env bash
# Registers the Debezium outbox connectors with Kafka Connect.
# Prereq: `docker compose up -d` (polar-kafka-connect healthy on :8083).
set -euo pipefail

CONNECT_URL="${CONNECT_URL:-http://localhost:8083}"
DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "Waiting for Kafka Connect at ${CONNECT_URL} ..."
for ((attempt = 1; attempt <= 30; attempt++)); do
  if curl -sf --max-time 2 "${CONNECT_URL}/connectors" >/dev/null; then
    break
  fi
  if ((attempt == 30)); then
    echo "Kafka Connect did not become ready." >&2
    exit 1
  fi
  sleep 2
done

for cfg in order-outbox-connector inventory-outbox-connector catalog-outbox-connector; do
  echo "Registering ${cfg} ..."
  curl --fail-with-body --show-error --silent --max-time 30 -X PUT \
    -H "Content-Type: application/json" \
    --data "$(jq '.config' "${DIR}/${cfg}.json")" \
    "${CONNECT_URL}/connectors/${cfg}/config" >/dev/null
  echo "  ok"
done

echo "Done. Status: ${CONNECT_URL}/connectors?expand=status"
