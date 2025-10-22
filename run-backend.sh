#!/usr/bin/env bash
set -euo pipefail

docker compose up -d db
echo "Waiting for DB..."
sleep 5
docker compose up --build backend
