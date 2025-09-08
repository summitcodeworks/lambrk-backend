# Lambrk Backend - Microservices Architecture

A Spring Boot microservices-based social media backend application with service discovery, API gateway, and distributed architecture.

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway   │    │  Eureka Server  │
│   (Port 3000)   │────│   (Port 8080)   │────│   (Port 8761)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                    ┌───────────┼───────────┐
                    │           │           │
            ┌───────▼───┐ ┌─────▼────┐ ┌───▼──────┐
            │User Service│ │Post Svc  │ │Chat Svc  │
            │(Port 8081) │ │(Port 8082)│ │(Port 8083)│
            └────────────┘ └──────────┘ └──────────┘
                    │           │           │
            ┌───────▼───┐ ┌─────▼────┐ ┌───▼──────┐
            │Feed Service│ │PostgreSQL│ │  Redis   │
            │(Port 8084) │ │(Port 5432)│ │(Port 6379)│
            └────────────┘ └──────────┘ └──────────┘
```

## 🚀 Services

### Core Infrastructure
- **Eureka Server** (Port 8761) - Service Discovery
- **Config Server** (Port 8888) - Centralized Configuration
- **API Gateway** (Port 8080) - Single Entry Point

### Business Services
- **User Service** (Port 8081) - User management, authentication, followers
- **Post Service** (Port 8082) - Posts, comments, likes
- **Chat Service** (Port 8083) - Real-time messaging, groups
- **Feed Service** (Port 8084) - Personalized feeds, recommendations

### External Dependencies
- **PostgreSQL** (Port 5432) - Primary database
- **Redis** (Port 6379) - Caching and sessions
- **Apache Kafka** (Port 9092) - Event streaming

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.4.0
- **Cloud**: Spring Cloud 2024.0.0
- **Database**: PostgreSQL 15
- **Cache**: Redis 7
- **Message Broker**: Apache Kafka
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Security**: Spring Security + JWT
- **Build Tool**: Maven
- **Java Version**: 17

## 🚦 Prerequisites

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Git

## 🏁 Quick Start

### Option 1: Automated Setup (Recommended)
```bash
# Clone the repository
git clone <repository-url>
cd lambrk-backend

# Start all services
./start-dev.sh

# Stop all services
./stop-dev.sh
```

### Option 2: Manual Setup

1. **Start Infrastructure**
```bash
docker-compose up -d postgres redis zookeeper kafka
```

2. **Start Core Services**
```bash
# Terminal 1 - Eureka Server
cd microservices/eureka-server
mvn spring-boot:run

# Terminal 2 - Config Server  
cd microservices/config-server
mvn spring-boot:run
```

3. **Start Business Services**
```bash
# Terminal 3 - User Service
cd microservices/user-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Terminal 4 - Post Service
cd microservices/post-service  
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"

# Terminal 5 - Chat Service
cd microservices/chat-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8083"

# Terminal 6 - Feed Service
cd microservices/feed-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8084"

# Terminal 7 - API Gateway (Start last)
cd microservices/api-gateway
mvn spring-boot:run
```

## 📋 Service Endpoints

### API Gateway Routes
- **User Service**: `http://localhost:8080/api/users/**`
- **Post Service**: `http://localhost:8080/api/posts/**`
- **Chat Service**: `http://localhost:8080/api/chat/**`
- **Feed Service**: `http://localhost:8080/api/feeds/**`

### Direct Service Access
- **Eureka Dashboard**: http://localhost:8761
- **Config Server**: http://localhost:8888
- **User Service**: http://localhost:8081
- **Post Service**: http://localhost:8082  
- **Chat Service**: http://localhost:8083
- **Feed Service**: http://localhost:8084

## 🔧 Configuration

### Database Configuration
```yaml
# Each service connects to PostgreSQL
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/lambrk_db
    username: lambrk_user
    password: lambrk_pass
```

### Service Discovery
All services automatically register with Eureka Server at `http://localhost:8761/eureka/`

### API Gateway CORS
Configured for frontend at `http://localhost:3000`

## 🛡️ Security

### JWT Authentication
- **Secret**: Configurable via `jwt.secret`
- **Expiration**: 24 hours (86400000ms)
- **Public Endpoints**: `/api/users/register`, `/api/users/login`, `/actuator/**`

### OAuth2 Integration
User service supports Google OAuth2 login

## 📊 Monitoring & Health Checks

### Actuator Endpoints
- **Health**: `http://localhost:{port}/actuator/health`
- **Metrics**: `http://localhost:{port}/actuator/metrics`
- **Info**: `http://localhost:{port}/actuator/info`

### Logging
- Development logs: `logs/` directory
- Log level: DEBUG for com.lambrk packages

## 🔄 Development Workflow

### Building
```bash
# Build all services
mvn clean compile

# Build specific service
mvn clean compile -pl microservices/user-service
```

### Testing
```bash
# Run all tests
mvn test

# Run specific service tests
mvn test -pl microservices/user-service
```

### Hot Reload
Use Spring Boot DevTools for automatic restart during development.

## 🚨 Troubleshooting

### Common Issues

1. **Service Discovery Issues**
   - Ensure Eureka Server is running first
   - Check service registration at http://localhost:8761

2. **Database Connection**
   - Verify PostgreSQL is running: `docker ps`
   - Check connection: `docker exec -it lambrk-postgres psql -U lambrk_user -d lambrk_db`

3. **Port Conflicts**
   - Change ports in respective `application.yml` files
   - Update API Gateway routes accordingly

4. **Lombok Issues**
   - IDE: Install Lombok plugin
   - Build: Ensure annotation processing is enabled

### Logs Location
- **Automated setup**: `logs/` directory
- **Manual setup**: Console output

### Health Check Commands
```bash
# Check all services health
curl http://localhost:8761/actuator/health  # Eureka
curl http://localhost:8888/actuator/health  # Config Server  
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Post Service
curl http://localhost:8083/actuator/health  # Chat Service
curl http://localhost:8084/actuator/health  # Feed Service
```

## 📞 API Usage Examples

### User Registration
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "username": "testuser",
    "password": "password123",
    "fullName": "Test User"
  }'
```

### User Login
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com", 
    "password": "password123"
  }'
```

### Create Post (with JWT token)
```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Hello World!",
    "mediaUrls": []
  }'
```

## 🏗️ Project Structure

```
lambrk-backend/
├── microservices/
│   ├── eureka-server/           # Service Discovery
│   ├── config-server/           # Configuration Management  
│   ├── api-gateway/             # API Gateway
│   ├── user-service/            # User Management
│   ├── post-service/            # Posts & Comments
│   ├── chat-service/            # Messaging
│   └── feed-service/            # Feed Generation
├── docker-compose.yml           # Infrastructure Services
├── start-dev.sh                 # Automated Startup
├── stop-dev.sh                  # Automated Shutdown  
├── logs/                        # Application Logs
└── README.md                    # This file
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.