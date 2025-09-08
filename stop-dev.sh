#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}🛑 Stopping all Lambrk Backend Services...${NC}"
echo ""

# Function to stop a service
stop_service() {
    local service=$1
    if [ -f "logs/$service.pid" ]; then
        local pid=$(cat logs/$service.pid)
        if ps -p $pid > /dev/null 2>&1; then
            echo -e "${YELLOW}Stopping $service (PID: $pid)...${NC}"
            kill $pid
            # Wait for graceful shutdown
            sleep 2
            if ps -p $pid > /dev/null 2>&1; then
                echo -e "${RED}Force killing $service...${NC}"
                kill -9 $pid
            fi
            echo -e "${GREEN}✅ $service stopped${NC}"
        else
            echo -e "${YELLOW}⚠️  $service was not running${NC}"
        fi
        rm -f logs/$service.pid
    else
        echo -e "${YELLOW}⚠️  No PID file found for $service${NC}"
    fi
}

# Stop services in reverse order
stop_service "monitoring-service"
stop_service "feed-service"
stop_service "chat-service"
stop_service "post-service"
stop_service "user-service"
stop_service "api-gateway"
stop_service "eureka-server"

# Also kill any remaining Spring Boot processes
echo -e "${YELLOW}Cleaning up any remaining Java processes...${NC}"
pkill -f "spring-boot:run"
pkill -f "mvn.*spring-boot"

echo ""
echo -e "${GREEN}🎉 All services stopped successfully!${NC}"
echo -e "${YELLOW}📋 Logs are preserved in the logs/ directory${NC}"