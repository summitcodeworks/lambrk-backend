#!/bin/bash

echo "🛑 Stopping all services..."

# Get the script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"

# Stop services using PIDs
if [ -f "$SCRIPT_DIR/pids.txt" ]; then
    while read -r pid; do
        if [ -n "$pid" ]; then
            kill $pid 2>/dev/null && echo "Stopped $pid"
        fi
    done < "$SCRIPT_DIR/pids.txt"
    rm "$SCRIPT_DIR/pids.txt"
fi

# Fallback - kill any remaining processes
pkill -f "spring-boot:run"

# Stop database containers
echo "🗄️ Stopping database containers..."
docker stop lambrk-postgres lambrk-mongodb >/dev/null 2>&1 || true
docker rm lambrk-postgres lambrk-mongodb >/dev/null 2>&1 || true

echo "✅ All services and databases stopped!"