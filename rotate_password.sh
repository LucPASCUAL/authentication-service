#!/bin/bash

# Use OpenSSL for generate a random 32-byte secret and encode it in Base64.
# The result is a secure, printable string suitable for passwords or JWT secrets.
NEW_PASSWORD=$(openssl rand -base64 32)
NEW_JWT_SECRET=$(openssl rand -base64 32)

echo -n "$NEW_PASSWORD" > secrets/db_password.txt
echo -n "$NEW_JWT_SECRET" > secrets/jwt_secret.txt

# Restart only the affected services (don't start linked service argument)
# -d: launches containers in detached mode (background).
# The container remains running even if we close the terminal.
docker-compose up -d --no-deps postgres authentication-service