#!/bin/bash
set -euo pipefail

CASSANDRA_HOST=${CASSANDRA_HOST:-localhost}
CASSANDRA_PORT=${CASSANDRA_PORT:-9042}

echo "Waiting for Cassandra at ${CASSANDRA_HOST}:${CASSANDRA_PORT} to be ready..."
until cqlsh "${CASSANDRA_HOST}" "${CASSANDRA_PORT}" -e "DESCRIBE KEYSPACES" >/dev/null 2>&1; do
  echo "Cassandra is not ready yet. Waiting..."
  sleep 5
done

echo "Cassandra is ready. Creating keyspace and tables..."

# Create keyspace
cqlsh "${CASSANDRA_HOST}" "${CASSANDRA_PORT}" <<EOF
CREATE KEYSPACE IF NOT EXISTS order_keyspace
WITH replication = {'class':'SimpleStrategy','replication_factor':1};
EOF

# Wait a moment for keyspace to be created
sleep 2

# Create table
cqlsh "${CASSANDRA_HOST}" "${CASSANDRA_PORT}" <<EOF
USE order_keyspace;
DROP TABLE IF EXISTS orders_by_user_id;
CREATE TABLE orders_by_user_id (
  user_id bigint,
  id text,
  order_time timestamp,
  sku_code text,
  price decimal,
  quantity int,
  PRIMARY KEY (user_id, id)
);
EOF

echo "Cassandra initialization completed!"