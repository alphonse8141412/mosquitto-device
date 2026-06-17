#!/usr/bin/env bash
# Script d'autotest end-to-end MQTT + API
# Usage: ./test_mqtt_end2end.sh [TOPIC]
# Par défaut TOPIC="sensors/68A034/data". Modifiez si nécessaire.

set -euo pipefail
TOPIC=${1:-sensors/68A034/data}
BASE_URL="http://localhost:8016/v1"
BROKER_NAME="test-broker"
BROKER_ADDRESS="209.38.68.161:1883"
MQTT_USER="invite"
MQTT_PASS="invite"
LOG_FILE="/home/alphonse/fall2_device_manager/device-manager/device-manager/logs/device-manager.log"

echo "Using topic: $TOPIC"

# 1) Create or update broker
echo "Creating broker $BROKER_NAME -> $BROKER_ADDRESS ..."
CREATE_RESP=$(curl -s -X POST "$BASE_URL/broker" -H "Content-Type: application/json" -d "{\"name\":\"$BROKER_NAME\",\"address\":\"$BROKER_ADDRESS\",\"username\":\"$MQTT_USER\",\"password\":\"$MQTT_PASS\",\"description\":\"autotest\"}")

echo "Broker creation response: $CREATE_RESP"
BROKER_ID=$(echo "$CREATE_RESP" | sed -n 's/.*"id"\s*:\s*\([0-9][0-9]*\).*/\1/p')
if [ -z "$BROKER_ID" ]; then
  echo "Broker creation did not return an id. Trying to find existing broker id by name..."
  LIST=$(curl -s "$BASE_URL/brokers?page=0&size=200")
  BROKER_ID=$(echo "$LIST" | sed -n "s/.*\"name\"\s*:\s*\"$BROKER_NAME\".*\"id\"\s*:\s*\([0-9][0-9]*\).*/\1/p")
fi

if [ -z "$BROKER_ID" ]; then
  echo "ERROR: Could not determine broker id. Abort. Response: $CREATE_RESP"
  exit 2
fi

echo "Broker id: $BROKER_ID"

# 2) Create topic bound to the broker
echo "Creating topic $TOPIC (IN) bound to broker id $BROKER_ID ..."
TOPIC_JSON=$(cat <<EOF
{
  "name":"$TOPIC",
  "type":"IN",
  "status":"ACTIVATED",
  "qos":1,
  "broker": { "id": $BROKER_ID }
}
EOF
)

TOPIC_RESP=$(curl -s -X POST "$BASE_URL/topic" -H "Content-Type: application/json" -d "$TOPIC_JSON")

echo "Topic creation response: $TOPIC_RESP"

# 3) Publish messages
echo "Publishing nested JSON (TopicMessage.value contains escaped JSON)..."
mosquitto_pub -h 209.38.68.161 -p 1883 -u "$MQTT_USER" -P "$MQTT_PASS" -t "$TOPIC" -q 1 -m '{"value":"{\"TEMP\":\"22.5\",\"HUM\":\"60\"}"}' || echo "mosquitto_pub failed (nested)"

sleep 1

echo "Publishing direct JSON (map)..."
mosquitto_pub -h 209.38.68.161 -p 1883 -u "$MQTT_USER" -P "$MQTT_PASS" -t "$TOPIC" -q 1 -m '{"TEMP":"22.6","HUM":"61"}' || echo "mosquitto_pub failed (direct)"

sleep 1

echo "Publishing plain text 'off' (fallback test)..."
mosquitto_pub -h 209.38.68.161 -p 1883 -u "$MQTT_USER" -P "$MQTT_PASS" -t "$TOPIC" -q 1 -m 'off' || echo "mosquitto_pub failed (plain)"

sleep 1

# 4) Tail logs for a short while and grep for our markers
if [ -f "$LOG_FILE" ]; then
  echo "Tailing logs ($LOG_FILE) for 15s and filtering for important lines..."
  timeout 15 tail -n 200 -F "$LOG_FILE" | grep --line-buffered -E "received message from topic|Interpreted plain payload|saved memory from topic" || true
else
  echo "Log file $LOG_FILE does not exist. Please check application logs path."
fi

echo "Done. If you didn't see 'saved memory from topic' in logs, check the application log for full stack traces and ensure device/topic mapping exists."

