#!/usr/bin/env bash
set -euo pipefail
# Script d'automatisation complet : reset db pwd (sudo), vérification/ajout des colonnes broker, démarrage app, création broker/topic, publication de 3 messages, tail logs
# Usage: ./run_mqtt_test.sh

BASE="/home/alphonse/fall2_device_manager/device-manager/device-manager"
LOG="$HOME/device-manager-start.log"
DB_USER="f40gda"
DB_NAME="F40GDA_DEVICE_MANAGER"
DB_PWD="Xdsu3cvXtczNRmVD"
BROKER_ADDR="209.38.68.161:1883"
BROKER_USER="invite"
BROKER_PWD="invite"
TOPIC="sensors/68A034/data"

if ! command -v psql >/dev/null 2>&1; then
  echo "psql n'est pas installé ou pas dans le PATH. Installez postgresql-client ou ajustez le PATH." >&2
  exit 1
fi

if ! command -v mosquitto_pub >/dev/null 2>&1; then
  echo "mosquitto_pub n'est pas installé ou pas dans le PATH. Installez mosquitto-clients." >&2
  # on continue quand même car API peut être testée
fi

echo "*** Resetting DB user password (requires sudo)..."
sudo -u postgres psql -c "ALTER USER ${DB_USER} WITH PASSWORD '${DB_PWD}';"

export PGPASSWORD="${DB_PWD}"

echo "*** Checking broker columns..."
psql -h localhost -U "${DB_USER}" -d "${DB_NAME}" -c "SELECT column_name FROM information_schema.columns WHERE table_name='broker' ORDER BY column_name;"

echo "*** Adding missing columns if necessary..."
psql -h localhost -U "${DB_USER}" -d "${DB_NAME}" -c "DO \$\$ BEGIN IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='broker' AND column_name='username') THEN ALTER TABLE broker ADD COLUMN username text; END IF; IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='broker' AND column_name='password') THEN ALTER TABLE broker ADD COLUMN password text; END IF; END\$\$;"

echo "*** Starting application..."
pkill -f 'spring-boot:run' || true
cd "${BASE}"
export SPRING_DATASOURCE_USERNAME="${DB_USER}"
export SPRING_DATASOURCE_PASSWORD="${DB_PWD}"
# Démarre en arrière-plan et redirige les logs
mvn -DskipTests spring-boot:run > "${LOG}" 2>&1 &
echo "Application started; logging to ${LOG}"
sleep 8

echo "*** Waiting for integration initialization (attente jusqu'à 60s)..."
for i in {1..60}; do
  if grep -q "start init client" "${LOG}" >/dev/null 2>&1; then
    echo "Integration flows initialized."
    break
  fi
  sleep 1
done

echo "*** Creating broker via API..."
curl -s -X POST 'http://localhost:8016/v1/broker' -H 'Content-Type: application/json' -d "{
  \"name\":\"remote-209-broker\",
  \"address\":\"${BROKER_ADDR}\",
  \"status\":\"ACTIVATED\",
  \"topics\":[],
  \"username\":\"${BROKER_USER}\",
  \"password\":\"${BROKER_PWD}\"
}" | jq . || true

echo "*** List brokers (find id to create topic)..."
curl -s 'http://localhost:8016/v1/broker' | jq . || true

read -p "Press Enter after you identified the broker id from the previous output..."

# Replace BROKER_ID below with the actual id returned by the API
BROKER_ID=22
echo "*** Creating topic (broker id=${BROKER_ID})..."
curl -s -X POST 'http://localhost:8016/v1/topic' -H 'Content-Type: application/json' -d "{
  \"name\":\"${TOPIC}\",
  \"type\":\"IN\",
  \"status\":\"ACTIVATED\",
  \"qos\":1,
  \"broker\":{\"id\":${BROKER_ID}}
}" | jq . || true

echo "*** Publishing nested JSON..."
mosquitto_pub -h ${BROKER_ADDR%:*} -p ${BROKER_ADDR##*:} -u ${BROKER_USER} -P ${BROKER_PWD} -t "${TOPIC}" -m '{"value":"{\"TEMP_SALON\":\"27.6\"}"}' || true
sleep 1
echo "*** Publishing direct JSON..."
mosquitto_pub -h ${BROKER_ADDR%:*} -p ${BROKER_ADDR##*:} -u ${BROKER_USER} -P ${BROKER_PWD} -t "${TOPIC}" -m '{"TEMP_SALON":"27.6"}' || true
sleep 1
echo "*** Publishing plain text..."
mosquitto_pub -h ${BROKER_ADDR%:*} -p ${BROKER_ADDR##*:} -u ${BROKER_USER} -P ${BROKER_PWD} -t "${TOPIC}" -m 'off' || true

echo "*** Tailing logs (Ctrl+C to stop) ***"
tail -n 400 -f "${LOG}"

