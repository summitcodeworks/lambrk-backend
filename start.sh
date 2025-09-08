#!/bin/bash

echo "🚀 Starting Lambrk Microservices..."

# Get the absolute path of the script directory
SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" &> /dev/null && pwd )"
cd "$SCRIPT_DIR"

# Create logs directory and PIDs file
mkdir -p logs
touch pids.txt

# Function to start Docker if not running
start_docker() {
    if ! docker info >/dev/null 2>&1; then
        echo "🐳 Docker is not running. Starting Docker..."
        
        # Try different methods to start Docker based on OS
        if [[ "$OSTYPE" == "darwin"* ]]; then
            # macOS
            if [ -d "/Applications/Docker.app" ]; then
                echo "🚀 Starting Docker Desktop..."
                open -a Docker
                
                # Wait for Docker to start (up to 2 minutes)
                local max_attempts=60
                local attempt=0
                
                while [ $attempt -lt $max_attempts ]; do
                    if docker info >/dev/null 2>&1; then
                        echo "✅ Docker is now running!"
                        return 0
                    fi
                    
                    attempt=$((attempt + 1))
                    echo "   ⏳ Waiting for Docker to start... ($attempt/$max_attempts)"
                    sleep 2
                done
                
                echo "❌ Docker failed to start within 2 minutes"
                echo "💡 Please start Docker Desktop manually and try again"
                exit 1
            else
                echo "❌ Docker Desktop not found in /Applications/"
                echo "💡 Please install Docker Desktop or start Docker manually"
                exit 1
            fi
        else
            # Linux
            echo "🚀 Attempting to start Docker service..."
            if command -v systemctl >/dev/null 2>&1; then
                sudo systemctl start docker
                sleep 5
                
                if docker info >/dev/null 2>&1; then
                    echo "✅ Docker is now running!"
                    return 0
                fi
            fi
            
            echo "❌ Failed to start Docker automatically"
            echo "💡 Please start Docker manually:"
            echo "   sudo systemctl start docker  # or"
            echo "   sudo service docker start"
            exit 1
        fi
    else
        echo "✅ Docker is already running"
    fi
}

# Function to setup databases
setup_databases() {
    echo "🗄️ Setting up databases..."
    
    # Start Docker if not running
    start_docker
    
    # Stop existing containers if running
    docker stop lambrk-postgres lambrk-mongodb >/dev/null 2>&1 || true
    docker rm lambrk-postgres lambrk-mongodb >/dev/null 2>&1 || true
    
    # Start PostgreSQL
    echo "🐘 Starting PostgreSQL..."
    docker run -d \
        --name lambrk-postgres \
        -e POSTGRES_DB=postgres \
        -e POSTGRES_USER=postgres \
        -e POSTGRES_PASSWORD=password \
        -p 5432:5432 \
        postgres:15-alpine
    
    # Start MongoDB
    echo "🍃 Starting MongoDB..."
    docker run -d \
        --name lambrk-mongodb \
        -p 27017:27017 \
        mongo:7-jammy
    
    # Wait for databases
    echo "⏳ Waiting for databases to be ready..."
    sleep 10
    
    # Setup PostgreSQL tables
    if command -v psql >/dev/null 2>&1; then
        echo "📋 Creating PostgreSQL tables..."
        PGPASSWORD=password psql -h localhost -p 5432 -U postgres -d postgres -c "
            CREATE TABLE IF NOT EXISTS users (
                id BIGSERIAL PRIMARY KEY,
                email VARCHAR(255) UNIQUE NOT NULL,
                password_hash VARCHAR(255),
                username VARCHAR(255) UNIQUE NOT NULL,
                full_name VARCHAR(255),
                bio TEXT,
                avatar_url VARCHAR(500),
                google_id VARCHAR(255),
                auth_provider VARCHAR(20) DEFAULT 'LOCAL',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS followers (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL,
                follower_id BIGINT NOT NULL,
                followed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                UNIQUE(user_id, follower_id)
            );
            CREATE TABLE IF NOT EXISTS posts (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL,
                type VARCHAR(20) DEFAULT 'SHORT',
                content TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS comments (
                id BIGSERIAL PRIMARY KEY,
                post_id BIGINT NOT NULL,
                user_id BIGINT NOT NULL,
                content TEXT NOT NULL,
                parent_id BIGINT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS user_interactions (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL,
                post_id BIGINT NOT NULL,
                author_id BIGINT NOT NULL,
                type VARCHAR(20) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            INSERT INTO users (email, username, full_name, bio, auth_provider) 
            SELECT 'admin@lambrk.com', 'admin', 'Admin User', 'System administrator', 'LOCAL'
            WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@lambrk.com');
        " 2>/dev/null || echo "⚠️ PostgreSQL setup skipped (psql not found)"
    else
        echo "⚠️ PostgreSQL client not found, skipping table creation"
    fi
    
    # Setup MongoDB collections
    if command -v mongosh >/dev/null 2>&1; then
        echo "📋 Creating MongoDB collections..."
        sleep 5  # Wait a bit more for MongoDB to be ready
        mongosh --quiet --eval "
            use('chat_db');
            if (!db.messages.findOne()) {
                db.createCollection('messages');
                db.messages.createIndex({ 'senderId': 1 });
                db.messages.createIndex({ 'timestamp': -1 });
                print('✅ MongoDB collections created');
            }
        " 2>/dev/null || echo "⚠️ MongoDB setup skipped"
    else
        echo "⚠️ MongoDB client not found, skipping collection creation"
    fi
    
    echo "✅ Database setup completed"
}

# Function to check and kill processes on a port
kill_port() {
    local port=$1
    local service_name=$2
    
    echo "🔍 Checking port $port for existing processes..."
    
    # Find process using the port
    local pid=$(lsof -ti:$port)
    
    if [ -n "$pid" ]; then
        echo "⚠️  Found existing process on port $port (PID: $pid). Killing it..."
        kill -9 $pid 2>/dev/null
        sleep 2
        
        # Double check if process is killed
        if lsof -ti:$port > /dev/null 2>&1; then
            echo "❌ Failed to kill process on port $port"
            return 1
        else
            echo "✅ Successfully killed process on port $port"
        fi
    else
        echo "✅ Port $port is free"
    fi
    
    return 0
}

# Function to start a service
start_service() {
    local name=$1
    local port=$2
    
    # Kill any existing process on the port
    kill_port $port "$name"
    
    echo "🚀 Starting $name on port $port..."
    cd "$SCRIPT_DIR/microservices/$name"
    mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=$port" > "$SCRIPT_DIR/logs/$name.log" 2>&1 &
    local service_pid=$!
    echo $service_pid >> "$SCRIPT_DIR/pids.txt"
    echo "   📋 Started $name with PID: $service_pid"
    cd "$SCRIPT_DIR"
    sleep 8
}

# Function to start Eureka (special handling)
start_eureka() {
    local port=8761
    
    # Kill any existing process on the port
    kill_port $port "eureka-server"
    
    echo "🚀 Starting Eureka Server on port $port..."
    cd "$SCRIPT_DIR/microservices/eureka-server"
    mvn spring-boot:run > "$SCRIPT_DIR/logs/eureka.log" 2>&1 &
    local eureka_pid=$!
    echo $eureka_pid >> "$SCRIPT_DIR/pids.txt"
    echo "   📋 Started Eureka Server with PID: $eureka_pid"
    cd "$SCRIPT_DIR"
    sleep 15
}

# Function to start API Gateway (special handling)
start_gateway() {
    local port=8080
    
    # Kill any existing process on the port  
    kill_port $port "api-gateway"
    
    echo "🚀 Starting API Gateway on port $port..."
    cd "$SCRIPT_DIR/microservices/api-gateway"
    mvn spring-boot:run > "$SCRIPT_DIR/logs/gateway.log" 2>&1 &
    local gateway_pid=$!
    echo $gateway_pid >> "$SCRIPT_DIR/pids.txt"
    echo "   📋 Started API Gateway with PID: $gateway_pid"
    cd "$SCRIPT_DIR"
    sleep 8
}

# Clear PIDs file
> pids.txt

echo ""
echo "🧹 Cleaning up any existing processes..."

# Setup databases first
setup_databases

# Start services in order
echo ""
echo "1. Starting Eureka Server..."
start_eureka

echo ""
echo "2. Starting Business Services..."
start_service "user-service" "8081"
start_service "post-service" "8082" 
start_service "chat-service" "8083"
start_service "feed-service" "8084"

echo ""
echo "3. Starting API Gateway..."
start_gateway

echo ""
echo "4. Starting Monitoring Dashboard..."
start_service "monitoring-service" "9090"

# Function to check if service is responding
check_service_health() {
    local service_name=$1
    local port=$2
    local max_attempts=10
    local attempt=0
    
    echo "🔍 Checking $service_name health..."
    
    while [ $attempt -lt $max_attempts ]; do
        if curl -s http://localhost:$port/actuator/health > /dev/null 2>&1; then
            echo "✅ $service_name is healthy on port $port"
            return 0
        fi
        
        attempt=$((attempt + 1))
        echo "   ⏳ Attempt $attempt/$max_attempts - waiting for $service_name..."
        sleep 3
    done
    
    echo "❌ $service_name failed to respond on port $port (check logs/$service_name.log)"
    return 1
}

echo ""
echo "🎉 All services started! Performing health checks..."
echo ""

# Check service health
echo "🏥 Health Check Results:"
check_service_health "Eureka Server" "8761"
check_service_health "API Gateway" "8080" 
check_service_health "User Service" "8081"
check_service_health "Monitoring Dashboard" "9090"

echo ""
echo "📍 Service URLs:"
echo "  📊 Monitoring Dashboard: http://localhost:9090"
echo "  🔍 Eureka: http://localhost:8761"
echo "  🚪 Gateway: http://localhost:8080"
echo "  🔗 Users API: http://localhost:8080/api/users"
echo ""
echo "🗄️ Database URLs:"
echo "  🐘 PostgreSQL: localhost:5432/postgres (user: postgres, pass: password)"
echo "  🍃 MongoDB: localhost:27017/chat_db"
echo ""
echo "🚀 OPEN THE MONITORING DASHBOARD: http://localhost:9090"
echo ""
echo "📋 Process IDs saved in pids.txt"
echo "📄 Logs available in logs/ directory"
echo "🛑 To stop all services: ./stop.sh"
echo ""

# Count running processes
running_processes=$(wc -l < pids.txt | tr -d ' ')
echo "✅ Started $running_processes services successfully!"