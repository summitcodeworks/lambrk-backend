#!/bin/bash

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${GREEN}🚀 Starting Lambrk Backend Services in Development Mode${NC}"
echo -e "${BLUE}📋 This will start all microservices with hot reload enabled${NC}"
echo ""

# Create logs directory if it doesn't exist
mkdir -p logs

# Function to start a service
start_service() {
    local service=$1
    local port=$2
    echo -e "${YELLOW}Starting $service on port $port...${NC}"
    cd microservices/$service
    nohup mvn spring-boot:run -Dspring-boot.run.profiles=dev > ../../logs/$service.log 2>&1 &
    echo $! > ../../logs/$service.pid
    cd ../..
    echo -e "${GREEN}✅ $service started (PID: $(cat logs/$service.pid))${NC}"
}

# Start services in dependency order
echo -e "${BLUE}🏗️  Starting infrastructure services...${NC}"
start_service "eureka-server" "8761"
sleep 5

echo -e "${BLUE}🏗️  Starting core services...${NC}"
start_service "api-gateway" "8080"
start_service "user-service" "8081"
sleep 3

echo -e "${BLUE}🏗️  Starting application services...${NC}"
start_service "post-service" "8082"
start_service "chat-service" "8083"
start_service "feed-service" "8084"
start_service "monitoring-service" "8085"

echo ""
echo -e "${GREEN}🎉 All services started successfully!${NC}"
echo -e "${BLUE}📊 Monitoring Dashboard: http://localhost:8085${NC}"
echo -e "${BLUE}🔧 API Gateway: http://localhost:8080${NC}"
echo -e "${BLUE}📝 Eureka Dashboard: http://localhost:8761${NC}"
echo ""
echo -e "${YELLOW}💡 Hot reload is enabled - changes to Java files will trigger automatic restarts${NC}"
echo -e "${YELLOW}📋 To stop all services, run: ./stop-dev.sh${NC}"
echo -e "${YELLOW}📋 To view logs: tail -f logs/<service-name>.log${NC}"
echo ""
echo -e "${GREEN}🔄 Watching for file changes...${NC}"