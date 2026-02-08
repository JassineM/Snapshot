#!/bin/bash

# ============================================================================
# Start Script for all WebX Microservices
# ============================================================================
# This script starts all services of the WebX application in parallel.
# Each service is started in a separate background process.
#
# Services and their ports:
# - webX:                    Port 8080 (Web App / CLI)
# - api-gateway:             Port 8081 (Spring Cloud Gateway)
# - error-handling-service:  Port 8091
# - google-auth-service:     Port 8082
# - user-management-service: Port 8083
# - grade-calculation:       Port 8084
# - tenant-service:          Port 8085
# - grade-capture-service:   Port 8086
# ============================================================================

echo "======================================"
echo "  Starting all WebX Microservices"
echo "======================================"
echo ""

# Function to check and free port
check_and_free_port() {
    local port=$1
    local service=$2
    if lsof -i :$port > /dev/null; then
        echo "⚠️  Port $port ($service) is already in use. Killing process..."
        kill -9 $(lsof -t -i :$port)
        sleep 1
    fi
}

# Function to start a service
start_service() {
    local service_name=$1
    local service_path=$2
    local log_dir=$3
    local port=$4
    
    check_and_free_port $port $service_name

    echo "[$service_name] Starting service..."
    cd "$service_path" || exit 1
    
    # Use Maven Wrapper to start the service
    # -DskipTests: Skip tests for faster startup
    ./mvnw spring-boot:run -DskipTests > "$log_dir/${service_name}.log" 2>&1 &
    
    # Save process PID
    echo $! > "$log_dir/${service_name}.pid"
    
    echo "[$service_name] Started with PID $(cat "$log_dir/${service_name}.pid")"
    
    # Return to root directory
    cd - > /dev/null || exit 1
}

# Create log directory if it doesn't exist
mkdir -p logs

# Save current directory
ROOT_DIR=$(pwd)

# Start all services
echo "Starting services in directory: $ROOT_DIR"
echo ""

# 1. WebX (Client/CLI) - Port 8080
# This service is commented out and must be started manually in a separate terminal
# to use the interactive Command Line Interface (CLI).
# To start it, run: cd webX && ./mvnw spring-boot:run
# start_service "webX" "$ROOT_DIR/webX" "$ROOT_DIR/logs" 8080

# 2. API Gateway - Port 8081
start_service "api-gateway" "$ROOT_DIR/api-gateway" "$ROOT_DIR/logs" 8081

# 3. Error Handling Service - Port 8091
start_service "error-handling-service" "$ROOT_DIR/error-handling-service" "$ROOT_DIR/logs" 8091

# 4. Google Auth Service - Port 8082
start_service "google-auth-service" "$ROOT_DIR/google-auth-service" "$ROOT_DIR/logs" 8082

# 5. User Management Service - Port 8083
start_service "user-management-service" "$ROOT_DIR/user-service/user-management-service" "$ROOT_DIR/logs" 8083

# 6. Grade Calculation Service - Port 8084
start_service "grade-calculation" "$ROOT_DIR/grade-calculation" "$ROOT_DIR/logs" 8084

# 7. Tenant Service - Port 8085
start_service "tenant-service" "$ROOT_DIR/tenant-service" "$ROOT_DIR/logs" 8085

# 8. Grade Capture Service - Port 8086
start_service "grade-capture-service" "$ROOT_DIR/grade-capture-service" "$ROOT_DIR/logs" 8086

echo ""
echo "======================================"
echo "  All services have been started!"
echo "======================================"
echo ""
echo "The services are now starting in the background."
echo "Logs are located in directory: ./logs/"
echo ""
echo "To stop the services, run:"
echo "  kill \$(cat logs/*.pid)"
echo ""
echo "To check the status:"
echo "  tail -f logs/<service-name>.log"
echo ""
echo "Service URLs:"
echo "  - webX:                    http://localhost:8080"
echo "  - api-gateway:             http://localhost:8081"
echo "  - error-handling-service:  http://localhost:8091"
echo "  - google-auth-service:     http://localhost:8082"
echo "  - user-management-service: http://localhost:8083"
echo "  - grade-calculation:       http://localhost:8084"
echo "  - tenant-service:          http://localhost:8085"
echo "  - grade-capture-service:   http://localhost:8086"
echo ""
