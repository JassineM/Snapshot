#!/bin/bash

# ============================================================================
# Stop Script for all WebX Microservices
# ============================================================================

LOG_DIR="logs"

echo "======================================"
echo "  Stopping WebX Microservices"
echo "======================================"
echo ""

if [ ! -d "$LOG_DIR" ]; then
    echo "❌ Logs directory not found. Are services running?"
    exit 0
fi

count=0

# Iterate over all PID files
for pid_file in "$LOG_DIR"/*.pid; do
    if [ -f "$pid_file" ]; then
        pid=$(cat "$pid_file")
        service_name=$(basename "$pid_file" .pid)
        
        if ps -p "$pid" > /dev/null; then
            echo "[$service_name] Stopping process $pid..."
            kill "$pid"
            # Wait a bit for graceful shutdown
            sleep 1
            # Check if still running
            if ps -p "$pid" > /dev/null; then
                 echo "[$service_name] Force killing process $pid..."
                 kill -9 "$pid"
            fi
            ((count++))
        else
            echo "[$service_name] Process $pid not found (already stopped)."
        fi
        # Remove PID file
        rm "$pid_file"
    fi
done

echo ""
echo "✅ Stopped/Cleaned up $count services."