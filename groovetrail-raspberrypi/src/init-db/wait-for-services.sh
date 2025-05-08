#!/bin/sh

# Wait for Postgres
until pg_isready -h postgres-db -U groovetrail; do
  echo "Waiting for postgres-db..."
  sleep 2
done

# Wait for API health
until curl -f http://groovetrail-api:8000/health; do
  echo "Waiting for groovetrail-api..."
  sleep 2
done

echo "Dependencies are up. Running init-db script..."
exec python main.py  # or whatever the init logic is
