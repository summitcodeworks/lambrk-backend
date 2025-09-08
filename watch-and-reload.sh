#!/bin/bash

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${GREEN}🔍 Starting File Watcher for Hot Reload${NC}"
echo -e "${BLUE}This will monitor Java files and trigger recompilation${NC}"
echo ""

# Check if fswatch is installed (macOS)
if ! command -v fswatch &> /dev/null; then
    echo -e "${YELLOW}⚠️  fswatch not found. Installing...${NC}"
    if command -v brew &> /dev/null; then
        brew install fswatch
    else
        echo -e "${YELLOW}Please install fswatch manually: brew install fswatch${NC}"
        exit 1
    fi
fi

# Function to reload a service
reload_service() {
    local changed_file=$1
    local service=""
    
    # Determine which service to reload based on file path
    if [[ $changed_file == *"user-service"* ]]; then
        service="user-service"
    elif [[ $changed_file == *"api-gateway"* ]]; then
        service="api-gateway"
    elif [[ $changed_file == *"post-service"* ]]; then
        service="post-service"
    elif [[ $changed_file == *"chat-service"* ]]; then
        service="chat-service"
    elif [[ $changed_file == *"feed-service"* ]]; then
        service="feed-service"
    elif [[ $changed_file == *"monitoring-service"* ]]; then
        service="monitoring-service"
    fi
    
    if [ -n "$service" ]; then
        echo -e "${YELLOW}🔄 Detected change in $service: $changed_file${NC}"
        echo -e "${BLUE}DevTools will automatically restart the service...${NC}"
        
        # DevTools handles the restart automatically, but we can trigger a compile
        cd "microservices/$service"
        mvn compile -q
        cd ../..
    fi
}

# Watch for Java file changes
echo -e "${GREEN}🔄 Watching for Java file changes...${NC}"
echo -e "${YELLOW}Press Ctrl+C to stop${NC}"
echo ""

fswatch -r \
    --include=".*\.java$" \
    --include=".*\.yml$" \
    --include=".*\.yaml$" \
    --include=".*\.properties$" \
    --exclude=".*target/.*" \
    --exclude=".*\.git/.*" \
    microservices/ | while read file; do
    reload_service "$file"
done