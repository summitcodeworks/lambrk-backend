# Lambrk Microservices API Integration Documentation

> **Version:** 1.0  
> **Last Updated:** September 2025  
> **Base URL (Gateway):** `http://localhost:8080`  
> **Architecture:** Spring Boot Microservices with Spring Cloud Gateway

---

## Table of Contents

1. [Overview](#overview)
2. [Authentication](#authentication)
3. [Service Endpoints](#service-endpoints)
4. [WebSocket Integration](#websocket-integration)
5. [Data Models](#data-models)
6. [Error Handling](#error-handling)
7. [Frontend Integration Examples](#frontend-integration-examples)

---

## Overview

Lambrk is a social media microservices platform with the following services:

| Service | Port | Base Path | Description |
|---------|------|-----------|-------------|
| API Gateway | 8080 | `/` | Main entry point, handles routing & auth |
| User Service | 8081 | `/api/users` | User management & authentication |
| Post Service | 8082 | `/api/posts` | Post & comment management |
| Chat Service | 8083 | `/api/chat` | Real-time messaging |
| Feed Service | 8084 | `/api/feeds` | Personalized content feeds |
| Monitoring Service | 9090 | `/api/services` | Service health monitoring |
| Eureka Server | 8761 | `/` | Service discovery |

---

## Authentication

### Authentication Flow

1. **Registration/Login** → Get JWT token
2. **Include token** in `Authorization` header
3. **API Gateway validates** token and forwards requests

### Token Usage

```javascript
// Include in all authenticated requests
headers: {
  'Authorization': `Bearer ${jwtToken}`,
  'Content-Type': 'application/json'
}
```

### Public Endpoints (No Authentication Required)

- `POST /api/users/register`
- `POST /api/users/login`
- `POST /api/users/google-login`
- `GET /api/services/status`
- `GET /` (Monitoring dashboard)

---

## Service Endpoints

### 1. User Service (`/api/users`)

#### 🔓 Authentication Endpoints

##### Register User
```http
POST /api/users/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "username": "johndoe",
  "fullName": "John Doe"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "username": "johndoe",
    "fullName": "John Doe",
    "bio": null,
    "avatarUrl": null,
    "followersCount": 0,
    "followingCount": 0,
    "postsCount": 0
  }
}
```

##### Login User
```http
POST /api/users/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:** Same as registration

##### Google OAuth Login
```http
POST /api/users/google-login
Content-Type: application/json

{
  "googleToken": "google_oauth_token_here"
}
```

#### 🔐 User Management (Authenticated)

##### Get User Profile
```http
GET /api/users/{userId}/profile
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": 1,
  "email": "user@example.com",
  "username": "johndoe",
  "fullName": "John Doe",
  "bio": "Software Developer",
  "avatarUrl": "https://example.com/avatar.jpg",
  "followersCount": 150,
  "followingCount": 200,
  "postsCount": 50
}
```

##### Update Profile
```http
PUT /api/users/profile
Authorization: Bearer {token}
Content-Type: application/json

{
  "fullName": "John Doe Jr.",
  "bio": "Senior Software Developer"
}
```

#### 🔐 Social Features (Authenticated)

##### Follow User
```http
POST /api/users/{userId}/follow
Authorization: Bearer {token}
```

##### Unfollow User
```http
DELETE /api/users/{userId}/unfollow
Authorization: Bearer {token}
```

##### Get Followers
```http
GET /api/users/{userId}/followers?page=0&size=20
Authorization: Bearer {token}
```

**Response:**
```json
{
  "content": [1, 2, 3],
  "pageable": { ... },
  "totalElements": 150,
  "totalPages": 8,
  "size": 20,
  "number": 0
}
```

##### Get Following
```http
GET /api/users/{userId}/following?page=0&size=20
Authorization: Bearer {token}
```

---

### 2. Post Service (`/api/posts`)

#### 🔐 Post Management (Authenticated)

##### Create Post
```http
POST /api/posts
Authorization: Bearer {token}
Content-Type: application/json

{
  "type": "TEXT",
  "content": "Hello, world! This is my first post.",
  "photoUrls": []
}
```

**Response:**
```json
{
  "id": 1,
  "userId": 1,
  "type": "TEXT",
  "content": "Hello, world! This is my first post.",
  "photoUrls": [],
  "createdAt": "2025-09-07T10:30:00",
  "updatedAt": "2025-09-07T10:30:00"
}
```

##### Get Specific Post
```http
GET /api/posts/{postId}
Authorization: Bearer {token}
```

##### Get User Posts
```http
GET /api/posts/user/{userId}?page=0&size=10
Authorization: Bearer {token}
```

##### Get User Post Count
```http
GET /api/posts/user/{userId}/count
Authorization: Bearer {token}
```

**Response:** `50`

#### 🔐 Comment Management (Authenticated)

##### Create Comment
```http
POST /api/posts/{postId}/comments
Authorization: Bearer {token}
Content-Type: application/json

{
  "content": "Great post!",
  "parentId": null
}
```

**Response:**
```json
{
  "id": 1,
  "postId": 1,
  "userId": 1,
  "content": "Great post!",
  "parentId": null,
  "createdAt": "2025-09-07T10:35:00"
}
```

##### Get Post Comments
```http
GET /api/posts/{postId}/comments?page=0&size=20
Authorization: Bearer {token}
```

##### Get Comment Replies
```http
GET /api/posts/comments/{commentId}/replies?page=0&size=10
Authorization: Bearer {token}
```

---

### 3. Chat Service (`/api/chat`)

#### 🔐 Conversation Management (Authenticated)

##### Create/Get Direct Conversation
```http
POST /api/chat/conversations
Authorization: Bearer {token}
Content-Type: application/json

{
  "participant2Id": 2
}
```

**Response:**
```json
{
  "id": "64f1b2c3d4e5f6789abcdef0",
  "participant1Id": 1,
  "participant2Id": 2,
  "createdAt": "2025-09-07T10:40:00",
  "lastMessageAt": "2025-09-07T11:20:00",
  "lastMessage": {
    "id": "64f1b2c3d4e5f6789abcdef1",
    "senderId": 1,
    "content": "Hey there!",
    "timestamp": "2025-09-07T11:20:00"
  }
}
```

##### Get User Conversations
```http
GET /api/chat/conversations
Authorization: Bearer {token}
```

##### Get Conversation Messages
```http
GET /api/chat/conversations/{conversationId}/messages?page=0&size=50
Authorization: Bearer {token}
```

#### 🔐 Group Chat Management (Authenticated)

##### Create Group
```http
POST /api/chat/groups
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Team Discussion",
  "members": [2, 3, 4]
}
```

**Response:**
```json
{
  "id": "64f1b2c3d4e5f6789abcdef2",
  "name": "Team Discussion",
  "creatorId": 1,
  "createdAt": "2025-09-07T10:45:00",
  "lastMessageAt": null,
  "memberIds": [1, 2, 3, 4],
  "lastMessage": null
}
```

##### Get User Groups
```http
GET /api/chat/groups
Authorization: Bearer {token}
```

##### Add Group Member
```http
PUT /api/chat/groups/{groupId}/members
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": 5
}
```

##### Remove Group Member
```http
DELETE /api/chat/groups/{groupId}/members/{userId}
Authorization: Bearer {token}
```

##### Get Group Messages
```http
GET /api/chat/groups/{groupId}/messages?page=0&size=50
Authorization: Bearer {token}
```

---

### 4. Feed Service (`/api/feeds`)

#### 🔐 Feed Endpoints (Authenticated)

##### Get Following Feed
```http
GET /api/feeds/following?page=0&size=20
Authorization: Bearer {token}
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "userId": 2,
      "type": "TEXT",
      "content": "What a beautiful day!",
      "photoUrls": [],
      "createdAt": "2025-09-07T09:30:00",
      "updatedAt": "2025-09-07T09:30:00"
    }
  ],
  "pageable": { ... },
  "totalElements": 100
}
```

##### Get Personalized Feed
```http
GET /api/feeds/for-you?page=0&size=20
Authorization: Bearer {token}
```

##### Record User Interaction
```http
POST /api/feeds/interactions
Authorization: Bearer {token}
Content-Type: application/json

{
  "postId": 1,
  "authorId": 2,
  "type": "LIKE"
}
```

---

### 5. Monitoring Service

#### 🔓 Monitoring Endpoints (Public)

##### Get Service Status
```http
GET /api/services/status
```

**Response:**
```json
[
  {
    "serviceName": "user-service",
    "status": "UP",
    "responseTime": 12,
    "url": "http://localhost:8081/actuator/health",
    "timestamp": 1757220161586,
    "version": null,
    "requestCount": 0,
    "cpuUsage": 0.0,
    "memoryUsage": 0.0
  }
]
```

##### Monitoring Dashboard
```http
GET /
```
**Response:** HTML dashboard for real-time monitoring

---

## WebSocket Integration

### Chat Service WebSocket

#### Connection Setup
```javascript
// Using SockJS and STOMP
import SockJS from 'sockjs-client';
import Stomp from 'stompjs';

const socket = new SockJS('http://localhost:8080/api/chat/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({
  'Authorization': `Bearer ${jwtToken}`
}, function(frame) {
  console.log('Connected to chat:', frame);
  
  // Subscribe to direct messages
  stompClient.subscribe('/user/queue/messages', function(message) {
    const chatMessage = JSON.parse(message.body);
    handleDirectMessage(chatMessage);
  });
  
  // Subscribe to group messages
  stompClient.subscribe('/topic/group/GROUP_ID', function(message) {
    const groupMessage = JSON.parse(message.body);
    handleGroupMessage(groupMessage);
  });
});
```

#### Sending Messages

##### Send Direct Message
```javascript
stompClient.send('/app/chat.sendMessage', {}, JSON.stringify({
  conversationId: 'conversation_id_here',
  content: 'Hello there!'
}));
```

##### Send Group Message
```javascript
stompClient.send('/app/chat.groupMessage', {}, JSON.stringify({
  groupId: 'group_id_here',
  content: 'Hello everyone!'
}));
```

### Monitoring Service WebSocket

#### Connection Setup
```javascript
const socket = new SockJS('http://localhost:9090/ws-monitoring');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
  console.log('Connected to monitoring:', frame);
  
  // Subscribe to service status updates
  stompClient.subscribe('/topic/service-status', function(message) {
    const serviceStatus = JSON.parse(message.body);
    updateServiceStatus(serviceStatus);
  });
  
  // Subscribe to log updates
  stompClient.subscribe('/topic/logs', function(message) {
    const logEntry = JSON.parse(message.body);
    displayLogEntry(logEntry);
  });
});
```

---

## Data Models

### User Models

#### UserRegistrationDto
```typescript
interface UserRegistrationDto {
  email: string;        // @Email @NotBlank
  password: string;     // @NotBlank @Size(min=8)
  username: string;     // @NotBlank @Size(min=3, max=30)
  fullName: string;     // @NotBlank
}
```

#### UserLoginDto
```typescript
interface UserLoginDto {
  email: string;        // @Email @NotBlank
  password: string;     // @NotBlank
}
```

#### UserProfileDto
```typescript
interface UserProfileDto {
  id: number;
  email: string;
  username: string;
  fullName: string;
  bio?: string;
  avatarUrl?: string;
  followersCount: number;
  followingCount: number;
  postsCount: number;
}
```

#### JwtAuthenticationResponse
```typescript
interface JwtAuthenticationResponse {
  token: string;
  tokenType: 'Bearer';
  user: UserProfileDto;
}
```

### Post Models

#### PostCreateDto
```typescript
interface PostCreateDto {
  type: 'TEXT' | 'PHOTO' | 'VIDEO';  // @NotNull
  content: string;                   // @NotBlank
  photoUrls?: string[];              // @Size(max=10)
}
```

#### PostDto
```typescript
interface PostDto {
  id: number;
  userId: number;
  type: string;
  content: string;
  photoUrls: string[];
  createdAt: string;   // ISO datetime
  updatedAt: string;   // ISO datetime
}
```

#### CommentCreateDto
```typescript
interface CommentCreateDto {
  content: string;     // @NotBlank
  parentId?: number;   // for replies
}
```

#### CommentDto
```typescript
interface CommentDto {
  id: number;
  postId: number;
  userId: number;
  content: string;
  parentId?: number;
  createdAt: string;   // ISO datetime
}
```

### Chat Models

#### ChatMessageDto
```typescript
interface ChatMessageDto {
  conversationId?: string;  // MongoDB ObjectId
  groupId?: string;         // MongoDB ObjectId
  content: string;          // @NotBlank
}
```

#### ConversationDto
```typescript
interface ConversationDto {
  id: string;               // MongoDB ObjectId
  participant1Id: number;
  participant2Id: number;
  createdAt: string;        // ISO datetime
  lastMessageAt?: string;   // ISO datetime
  lastMessage?: MessageDto;
}
```

#### CreateGroupDto
```typescript
interface CreateGroupDto {
  name: string;     // @NotBlank
  members: number[]; // @NotEmpty
}
```

#### GroupDto
```typescript
interface GroupDto {
  id: string;               // MongoDB ObjectId
  name: string;
  creatorId: number;
  createdAt: string;        // ISO datetime
  lastMessageAt?: string;   // ISO datetime
  memberIds: number[];
  lastMessage?: MessageDto;
}
```

#### MessageDto
```typescript
interface MessageDto {
  id: string;               // MongoDB ObjectId
  conversationId?: string;  // MongoDB ObjectId
  groupId?: string;         // MongoDB ObjectId
  senderId: number;
  content: string;
  type: 'TEXT' | 'IMAGE' | 'FILE';
  timestamp: string;        // ISO datetime
  isRead: boolean;
}
```

### Feed Models

#### InteractionRequest
```typescript
interface InteractionRequest {
  postId: number;
  authorId: number;
  type: 'LIKE' | 'SHARE' | 'VIEW' | 'COMMENT';
}
```

### Monitoring Models

#### ServiceStatus
```typescript
interface ServiceStatus {
  serviceName: string;
  status: 'UP' | 'DOWN' | 'UNKNOWN';
  responseTime: number;     // milliseconds
  url: string;
  timestamp: number;        // epoch timestamp
  version?: string;
  requestCount: number;
  cpuUsage: number;         // percentage
  memoryUsage: number;      // percentage
}
```

---

## Error Handling

### Standard Error Response
```typescript
interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}
```

### Common HTTP Status Codes

| Code | Description | When |
|------|-------------|------|
| 200 | OK | Successful request |
| 201 | Created | Resource created successfully |
| 400 | Bad Request | Invalid request data/validation errors |
| 401 | Unauthorized | Missing or invalid JWT token |
| 403 | Forbidden | Access denied to resource |
| 404 | Not Found | Resource doesn't exist |
| 409 | Conflict | Resource already exists (e.g., duplicate username) |
| 500 | Internal Server Error | Server-side error |

### Validation Errors
```json
{
  "timestamp": "2025-09-07T10:30:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/users/register",
  "validationErrors": {
    "email": "must be a valid email address",
    "password": "must be at least 8 characters long"
  }
}
```

---

## Frontend Integration Examples

### React Integration Example

#### Authentication Service
```typescript
class AuthService {
  private baseURL = 'http://localhost:8080/api/users';
  private token: string | null = localStorage.getItem('jwtToken');

  async register(userData: UserRegistrationDto): Promise<JwtAuthenticationResponse> {
    const response = await fetch(`${this.baseURL}/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(userData),
    });

    if (!response.ok) {
      throw new Error(`Registration failed: ${response.statusText}`);
    }

    const authResponse = await response.json();
    this.token = authResponse.token;
    localStorage.setItem('jwtToken', this.token);
    return authResponse;
  }

  async login(credentials: UserLoginDto): Promise<JwtAuthenticationResponse> {
    const response = await fetch(`${this.baseURL}/login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(credentials),
    });

    if (!response.ok) {
      throw new Error(`Login failed: ${response.statusText}`);
    }

    const authResponse = await response.json();
    this.token = authResponse.token;
    localStorage.setItem('jwtToken', this.token);
    return authResponse;
  }

  getAuthHeaders() {
    return {
      'Authorization': `Bearer ${this.token}`,
      'Content-Type': 'application/json',
    };
  }

  logout() {
    this.token = null;
    localStorage.removeItem('jwtToken');
  }

  isAuthenticated(): boolean {
    return !!this.token;
  }
}
```

#### API Service with Authentication
```typescript
class ApiService {
  private baseURL = 'http://localhost:8080';
  private authService = new AuthService();

  async request<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
    const url = `${this.baseURL}${endpoint}`;
    
    const config: RequestInit = {
      ...options,
      headers: {
        ...this.authService.getAuthHeaders(),
        ...options.headers,
      },
    };

    const response = await fetch(url, config);

    if (response.status === 401) {
      this.authService.logout();
      window.location.href = '/login';
      throw new Error('Authentication expired');
    }

    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}));
      throw new Error(errorData.message || `Request failed: ${response.statusText}`);
    }

    return response.json();
  }

  // Post Service methods
  async createPost(postData: PostCreateDto): Promise<PostDto> {
    return this.request<PostDto>('/api/posts', {
      method: 'POST',
      body: JSON.stringify(postData),
    });
  }

  async getUserPosts(userId: number, page = 0, size = 10): Promise<PageResponse<PostDto>> {
    return this.request<PageResponse<PostDto>>(`/api/posts/user/${userId}?page=${page}&size=${size}`);
  }

  async getFollowingFeed(page = 0, size = 20): Promise<PageResponse<PostDto>> {
    return this.request<PageResponse<PostDto>>(`/api/feeds/following?page=${page}&size=${size}`);
  }

  // User Service methods
  async getUserProfile(userId: number): Promise<UserProfileDto> {
    return this.request<UserProfileDto>(`/api/users/${userId}/profile`);
  }

  async followUser(userId: number): Promise<void> {
    return this.request<void>(`/api/users/${userId}/follow`, {
      method: 'POST',
    });
  }
}
```

#### WebSocket Chat Integration
```typescript
class ChatService {
  private socket: any;
  private stompClient: any;
  private authService = new AuthService();

  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      this.socket = new SockJS('http://localhost:8080/api/chat/ws');
      this.stompClient = Stomp.over(this.socket);
      
      this.stompClient.connect({
        'Authorization': `Bearer ${this.authService.getToken()}`
      }, (frame: any) => {
        console.log('Connected to chat:', frame);
        this.setupSubscriptions();
        resolve();
      }, (error: any) => {
        console.error('Chat connection error:', error);
        reject(error);
      });
    });
  }

  private setupSubscriptions() {
    // Subscribe to direct messages
    this.stompClient.subscribe('/user/queue/messages', (message: any) => {
      const chatMessage = JSON.parse(message.body);
      this.handleDirectMessage(chatMessage);
    });

    // Subscribe to group messages  
    this.stompClient.subscribe('/topic/group/+', (message: any) => {
      const groupMessage = JSON.parse(message.body);
      this.handleGroupMessage(groupMessage);
    });
  }

  sendDirectMessage(conversationId: string, content: string) {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.send('/app/chat.sendMessage', {}, JSON.stringify({
        conversationId,
        content
      }));
    }
  }

  sendGroupMessage(groupId: string, content: string) {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.send('/app/chat.groupMessage', {}, JSON.stringify({
        groupId,
        content
      }));
    }
  }

  private handleDirectMessage(message: MessageDto) {
    // Handle incoming direct message
    // Update UI, show notification, etc.
  }

  private handleGroupMessage(message: MessageDto) {
    // Handle incoming group message
    // Update UI, show notification, etc.
  }

  disconnect() {
    if (this.stompClient) {
      this.stompClient.disconnect();
    }
  }
}
```

#### React Hook for API Integration
```typescript
// useApi.ts
import { useState, useEffect } from 'react';

function useApi<T>(endpoint: string, dependencies: any[] = []) {
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const apiService = new ApiService();

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError(null);
        const result = await apiService.request<T>(endpoint);
        setData(result);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'An error occurred');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, dependencies);

  return { data, loading, error, refetch: () => fetchData() };
}

// Usage in component
function UserProfile({ userId }: { userId: number }) {
  const { data: user, loading, error } = useApi<UserProfileDto>(`/api/users/${userId}/profile`, [userId]);

  if (loading) return <div>Loading...</div>;
  if (error) return <div>Error: {error}</div>;
  if (!user) return <div>User not found</div>;

  return (
    <div>
      <h2>{user.fullName} (@{user.username})</h2>
      <p>{user.bio}</p>
      <div>
        <span>Posts: {user.postsCount}</span>
        <span>Followers: {user.followersCount}</span>
        <span>Following: {user.followingCount}</span>
      </div>
    </div>
  );
}
```

### Environment Configuration

#### Development Environment
```javascript
// config/development.js
export const config = {
  API_BASE_URL: 'http://localhost:8080',
  WEBSOCKET_BASE_URL: 'http://localhost:8080',
  MONITORING_URL: 'http://localhost:9090',
  EUREKA_URL: 'http://localhost:8761'
};
```

#### Production Environment
```javascript
// config/production.js
export const config = {
  API_BASE_URL: 'https://api.lambrk.com',
  WEBSOCKET_BASE_URL: 'wss://api.lambrk.com',
  MONITORING_URL: 'https://monitoring.lambrk.com',
  EUREKA_URL: 'https://discovery.lambrk.com'
};
```

---

## Testing the APIs

### Using curl

#### Register and Get Token
```bash
# Register
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "username": "testuser",
    "fullName": "Test User"
  }'

# Extract token from response and use in subsequent requests
TOKEN="your_jwt_token_here"

# Get user profile
curl -X GET http://localhost:8080/api/users/1/profile \
  -H "Authorization: Bearer $TOKEN"

# Create a post
curl -X POST http://localhost:8080/api/posts \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type": "TEXT",
    "content": "Hello from API test!"
  }'
```

### Postman Collection

Create a Postman collection with the following structure:

1. **Authentication**
   - POST Register User
   - POST Login User
   - POST Google Login

2. **User Management**
   - GET User Profile
   - PUT Update Profile
   - POST Follow User
   - DELETE Unfollow User

3. **Posts & Comments**
   - POST Create Post
   - GET User Posts
   - POST Create Comment
   - GET Post Comments

4. **Chat**
   - POST Create Conversation
   - GET User Conversations
   - POST Create Group

5. **Feed**
   - GET Following Feed
   - GET For You Feed
   - POST Record Interaction

Include environment variables:
- `baseUrl`: `http://localhost:8080`
- `jwtToken`: `{{token}}` (extracted from auth responses)

---

This documentation provides complete integration details for the Lambrk microservices API. For additional support or questions, please refer to the service-specific controller files or contact the development team.