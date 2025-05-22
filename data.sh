#!/bin/bash

# Container name
CONTAINER_NAME="groovetrail-postgres"

# DB credentials
DB_USER="groovetrail"
DB_NAME="groovetrail_db"

# Exec into the container and connect to the database
docker exec -it $CONTAINER_NAME psql -U $DB_USER -d $DB_NAME
