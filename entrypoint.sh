#!/bin/sh

# function use to read secrets
read_secret() {
    local secret_name=$1 #first argument
    local secret_file="/run/secrets/$secret_name"

    if [ -f "$secret_file" ]; then
        cat "$secret_file"
    else
        echo "Error: Secret $secret_name not found" >&2 # standard error flow (stderr)
        exit 1 # normal output (stdout)
    fi
}

# Export secrets as environment variables
export DB_USER=$(read_secret db_user)
export DB_PASSWORD=$(read_secret db_password)
export JWT_SECRET=$(read_secret jwt_secret)

echo "Secrets successfully loaded!"
echo "Starting authentication-service application..."

# Launch Spring Boot application
exec java -jar /app/authentication-service.jar