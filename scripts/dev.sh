#!/usr/bin/env bash
# Local run on one port: builds the frontend into the backend, starts Spring Boot and opens an ngrok tunnel.
# PostgreSQL must already be running locally. Usage: scripts/dev.sh   (Ctrl+C stops everything)
set -euo pipefail
cd "$(dirname "$0")/.."

PROFILE="${SPRING_PROFILES_ACTIVE:-demo}"
PORT=8080

echo "==> Frontend build"
cd frontend
if [ ! -d node_modules ]; then
  npm ci
fi
npm run build
cd ..

echo "==> Backend (profile: $PROFILE)"
./mvnw -q spring-boot:run -Dspring-boot.run.profiles="$PROFILE" &
BACKEND_PID=$!
trap 'kill "$BACKEND_PID" 2>/dev/null || true' EXIT

until curl -s -o /dev/null "http://localhost:$PORT/"; do
  if ! kill -0 "$BACKEND_PID" 2>/dev/null; then
    echo "Backend did not start, see the log above" >&2
    exit 1
  fi
  sleep 2
done
echo "==> Backend is up on http://localhost:$PORT"

echo "==> ngrok"
if [ -n "${NGROK_DOMAIN:-}" ]; then
  ngrok http --url="$NGROK_DOMAIN" "$PORT"
else
  ngrok http "$PORT"
fi
