# Enterprise-Level Social Network Backend Requirements Document

## 1. Introduction

### 1.1 Purpose
This document outlines the functional and non-functional requirements for the backend of an enterprise-level social network application. The backend will be built using Spring Boot, structured as microservices, and will expose RESTful APIs for standard operations and WebSockets for real-time features. It will integrate with a frontend application, handling user authentication, content posting, social interactions, real-time chatting, and personalized feeds.

The system aims to support scalable, secure, and performant operations for a large user base, with enterprise-grade features like logging, monitoring, and integration with external services (e.g., Google OAuth).

### 1.2 Scope

**Core Features**: User management, posting/content management, real-time chat, profiles, followers/following, personalized home feeds ("For You" and "Following").

**Technologies**: Spring Boot (v3.x), Microservices architecture, REST APIs (using Spring Web), WebSockets (using Spring WebSocket), JWT for authentication, OAuth2 for Google login.

**Exclusions**: Frontend implementation, database schema details (assumed to be handled in implementation), payment integrations, advanced analytics.

**Assumptions**:
- Database: PostgreSQL for relational data; Redis for caching and WebSocket sessions.
- Deployment: Containerized (Docker) with Kubernetes for orchestration.
- Security: HTTPS enforced, rate limiting, input validation.
- Photo Handling: Integration with cloud storage (e.g., AWS S3) for photos, with limits up to 10 per post.

### 1.3 Architecture Overview

**Microservices Breakdown**:
- **API Gateway Service**: Central entry point for all REST requests and WebSocket connections. Handles routing, authentication, load balancing, and logging.
- **User Service**: Manages user accounts, authentication, profiles, followers/following.
- **Post Service**: Handles creation, retrieval, and interaction with posts (long/short, comments, photos).
- **Chat Service**: Manages real-time messaging, group creation, and WebSocket-based chat.
- **Feed Service**: Generates personalized feeds for "For You" (algorithmic recommendations) and "Following" (chronological from followed users).

**Communication**:
- Inter-service: REST or gRPC for synchronous calls; Kafka for asynchronous events (e.g., post notifications).
- Frontend Integration: REST APIs for CRUD operations; WebSockets for real-time updates (e.g., chat messages, live feeds).

**Logging and Monitoring**: Use Spring Boot Actuator, SLF4J with Logback for logging requests/responses and user device info (e.g., User-Agent, IP address).

**Security**: JWT tokens for session management; OAuth2 Client for Google login.

## 2. Functional Requirements

### 2.1 User Management (User Service)

#### Account Creation:
- **REST Endpoint**: `POST /api/users/register`
- **Request Body**: `{ "email": string, "password": string, "username": string, "fullName": string }`
- **Validation**: Email uniqueness, password strength (min 8 chars, hashed with BCrypt).
- **Response**: 201 Created with JWT token.

#### Login with Email/Password:
- **REST Endpoint**: `POST /api/users/login`
- **Request Body**: `{ "email": string, "password": string }`
- **Response**: 200 OK with JWT token and user profile summary.

#### Google Login:
- **REST Endpoint**: `POST /api/users/google-login`
- **Integration**: Use Spring Security OAuth2 to handle Google authorization code flow.
- **Request**: Authorization code from Google redirect.
- **Response**: JWT token; auto-create account if email not registered.

#### Profile Management:
- `GET /api/users/{userId}/profile`: Retrieve profile (username, bio, posts count, followers count, following count).
- `PUT /api/users/profile`: Update profile (bio, avatar URL).

#### Followers/Following:
- `POST /api/users/{userId}/follow`: Follow a user (event published to Kafka for notifications).
- `DELETE /api/users/{userId}/unfollow`: Unfollow.
- `GET /api/users/{userId}/followers`: List followers (paginated).
- `GET /api/users/{userId}/following`: List following (paginated).

### 2.2 Post Management (Post Service)

#### Create Post:
- **REST Endpoint**: `POST /api/posts`
- **Request Body**: `{ "type": "short" | "long", "content": string, "photoUrls": array<string> (max 10) }`
- **Validation**: Auth required; photo URLs from S3 upload (separate endpoint for upload).
- **Response**: 201 Created with post ID.
- **Events**: Publish to Kafka for feed updates.

#### Retrieve Posts:
- `GET /api/posts/{postId}`: Get single post with comments.
- `GET /api/users/{userId}/posts`: Get user's posts (paginated, sorted by date).

#### Comments:
- `POST /api/posts/{postId}/comments`: Add comment `{ "content": string }`.
- `GET /api/posts/{postId}/comments`: List comments (paginated, threaded).
- **Real-time**: WebSocket subscription to `/topic/posts/{postId}/comments` for live updates.

#### Photo Handling:
- `POST /api/posts/upload-photo`: Multipart upload, returns S3 URL. Limit: 10 per post via validation.
- **Storage**: AWS S3 integration with Spring Cloud AWS.

### 2.3 Real-Time Chat (Chat Service)

#### WebSocket Configuration:
- Use Spring WebSocket with STOMP protocol.
- **Endpoint**: `/ws-chat` (secured with JWT via custom handshake handler).
- **Broker**: SimpleBroker for `/topic` and `/queue` prefixes; Redis for production scalability.

#### One-on-One Chat:
- **Initiate**: `POST /api/chat/conversations` (creates conversation ID if not exists).
- **Send Message**: WebSocket destination `/app/chat.sendMessage { "conversationId": string, "content": string }`.
- **Subscribe**: `/topic/conversations/{conversationId}` for real-time messages.
- **History**: `GET /api/chat/conversations/{conversationId}/messages` (paginated).

#### Group Chat:
- **Create Group**: `POST /api/chat/groups { "name": string, "members": array<userId> }`.
- **Add/Remove Members**: `PUT /api/chat/groups/{groupId}/members`.
- **Send Message**: WebSocket `/app/chat.groupMessage { "groupId": string, "content": string }`.
- **Subscribe**: `/topic/groups/{groupId}`.
- **History**: `GET /api/chat/groups/{groupId}/messages`.

**Events**: Use Kafka for offline message queuing and notifications.

### 2.4 Feed Management (Feed Service)

#### Home Feeds:
- `GET /api/feeds/for-you`: Algorithmic feed (e.g., based on user interests, ML model integration via Spring AI or external service). Paginated, infinite scroll support.
- `GET /api/feeds/following`: Chronological posts from followed users. Sorted by timestamp descending.
- **Parameters**: `?page=0&size=20&lastPostId` (for pagination).

#### Real-Time Updates:
- **WebSocket**: Subscribe to `/topic/feeds/{userId}` for live post notifications in "Following" feed.

**Algorithm for "For You"**: Basic implementation using user follows, likes, and views. Extendable to ML (e.g., collaborative filtering).

### 2.5 API Gateway and Cross-Cutting Concerns

- **Routing**: Use Spring Cloud Gateway to route `/api/users/*` to User Service, etc.
- **Authentication**: JWT filter in Gateway; validate tokens issued by User Service.
- **Error Handling**: Global exception handler returning standardized JSON `{ "error": string, "code": int }`.

## 3. Non-Functional Requirements

### 3.1 Security
- **JWT**: Signed with HS256, expiration 1 hour, refresh tokens.
- **OAuth2**: Google Client ID/Secret stored in environment vars.
- **Rate Limiting**: Using Spring Cloud Gateway or Resilience4j.
- **Input Sanitization**: Prevent XSS/SQL injection with Spring Validation.

### 3.2 Logging and Monitoring

#### Request/Response Logging:
Custom filter in API Gateway to log:
- **Incoming**: Method, URI, Headers (User-Agent for device info), IP address, Query Params.
- **Outgoing**: Status Code, Response Body (truncated if large).
- **Use SLF4J**: INFO level for normal, WARN for errors.

#### User Computer Info:
Capture User-Agent (browser/OS), IP (via HttpServletRequest), store in logs (e.g., "User [id] from IP [ip] with UA [agent] requested [uri]").

#### Auditing:
Log user actions (e.g., post creation) to separate audit log.

#### Monitoring:
Spring Boot Actuator endpoints (`/actuator/health`, `/actuator/metrics`). Integrate with Prometheus/Grafana.

### 3.3 Performance and Scalability
- **Caching**: Redis for user sessions, frequent queries (e.g., profiles).
- **Database**: Sharding for posts/chats if scale grows.
- **Load Testing**: Target 1000 concurrent users per service.
- **Response Time**: < 200ms for REST, < 50ms for WebSocket.

### 3.4 Reliability
- **Circuit Breakers**: Resilience4j for inter-service calls.
- **Retries**: Exponential backoff for failed Kafka publishes.
- **Backup**: Daily DB snapshots.

## 4. Technical Specifications

### 4.1 Spring Boot Configuration

#### Dependencies (in pom.xml for each service):
- `spring-boot-starter-web`
- `spring-boot-starter-websocket` (for Chat Service)
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `spring-cloud-starter-gateway` (for Gateway)
- `spring-cloud-starter-netflix-eureka-client` (for service discovery)
- `kafka-clients`
- `jjwt`
- `lombok` (for boilerplate reduction)

#### Profiles:
`dev`, `prod` (application.yml with different DB URLs).

#### CORS:
Enabled for frontend origins.

### 4.2 Database Schema Outline
- **Users**: id, email, password_hash, username, bio, avatar_url.
- **Posts**: id, user_id, type (short/long), content, created_at, photos (JSON array).
- **Comments**: id, post_id, user_id, content, parent_id (for threading).
- **Followers**: user_id, follower_id.
- **Conversations**: id, participant1_id, participant2_id.
- **Messages**: id, conversation_id/group_id, sender_id, content, timestamp.
- **Groups**: id, name, creator_id; GroupMembers: group_id, user_id.

### 4.3 Testing
- **Unit**: JUnit5 for services/controllers.
- **Integration**: Testcontainers for DB/Kafka.
- **End-to-End**: Postman collections for APIs; WebSocket testing with tools like wscat.

## 5. Implementation Guidelines

### Code Structure:
Each microservice as a separate Spring Boot app:
- **Controllers**: REST endpoints.
- **Services**: Business logic.
- **Repositories**: JPA for DB.
- **Config**: WebSocketConfig with StompEndpointRegistry.

### Best Practices:
Clean Architecture, SOLID principles, API versioning (`/api/v1/...`).

### Deployment:
Docker Compose for local; Helm for K8s.

### Next Steps:
Generate code skeletons using Spring Initializr, then implement per service.