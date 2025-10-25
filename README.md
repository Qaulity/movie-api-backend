# Movies API - Spring Boot Backend

A secure, full-stack RESTful API for managing movies and user reviews, built with Spring Boot 3.5.6, MongoDB Atlas, and JWT authentication. This backend supports user registration, authentication, movie browsing, and authenticated review creation with role-based access control.

## 📚 Documentation Structure

This document focuses on the **Java backend**. For frontend documentation, see:

- **[Frontend README](../movie-api-v1/README.md)**

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture Overview](#architecture-overview)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Environment Configuration](#environment-configuration)
- [Security Architecture](#security-architecture)
- [API Endpoints](#api-endpoints)
- [Usage Examples](#usage-examples)
- [Technical Decisions](#technical-decisions)
- [Project Structure](#project-structure)
- [Deployment](#deployment)
- [Testing with PowerShell](#testing-with-powershell)
- [Troubleshooting](#troubleshooting)
- [Future Enhancements](#future-enhancements)

---

## Features

- **User Authentication & Authorization**: JWT-based stateless authentication with role-based access control (USER/ADMIN)
- **Secure Password Management**: BCrypt password hashing with configurable strength (12 rounds)
- **Movie Management**: CRUD operations for movie data stored in MongoDB
- **Review System**: Authenticated users can create reviews tied to their user profile
- **CORS Support**: Configured for cross-origin requests from frontend applications
- **MongoDB Integration**: NoSQL database with document references for relational data
- **Ngrok Ready**: Pre-configured headers for tunneling and remote testing
- **Health Monitoring**: Actuator endpoints for application health checks

---

## Technology Stack

### Core Framework

- **Spring Boot 3.5.6**: Enterprise-grade Java framework for rapid application development
- **Java 17**: Long-term support (LTS) version with modern language features

### Database

- **MongoDB Atlas**: Cloud-hosted NoSQL database for flexible schema design
- **Spring Data MongoDB**: Abstraction layer for MongoDB operations with repository pattern

### Security

- **Spring Security**: Comprehensive security framework for authentication and authorization
- **JWT (JSON Web Tokens)**: Stateless authentication using JJWT library v0.11.5
- **BCrypt**: Adaptive hashing algorithm for password security

### Development Tools

- **Lombok**: Reduces boilerplate code with annotations for getters/setters/constructors
- **Spring DevTools**: Automatic application restart and live reload during development
- **Maven**: Dependency management and build automation

### Additional Libraries

- **Spring Dotenv**: Environment variable management from `.env` files
- **Ngrok**: Secure tunneling for exposing local development to the internet

---

## Architecture Overview

### Layered Architecture

The application follows a standard **three-tier architecture** pattern:

```
┌─────────────────────────────────────────┐
│         Controller Layer                │
│  (REST endpoints, request handling)     │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│         Service Layer                   │
│  (Business logic, data processing)      │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│         Repository Layer                │
│  (Data access, MongoDB operations)      │
└─────────────────────────────────────────┘
```

### Security Flow

```
Client Request
      ↓
[JwtAuthFilter] ← Validates JWT token
      ↓
[SecurityConfig] ← Checks endpoint permissions
      ↓
[Controller] ← Processes authenticated request
      ↓
[Service Layer] ← Business logic
      ↓
[MongoDB] ← Data persistence
```

---

## Prerequisites

Before setting up the project, ensure you have the following installed:

- **Java Development Kit (JDK) 17 or higher**

  - Download from [Oracle](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html) or [OpenJDK](https://jdk.java.net/17/)
  - Verify installation: `java -version`

- **Maven 3.6+** (included in project via Maven Wrapper)

  - Verify installation: `mvn -version`

- **MongoDB Atlas Account**

  - Sign up at [MongoDB Atlas](https://www.mongodb.com/cloud/atlas)
  - Create a free cluster

- **IDE** (recommended)

  - IntelliJ IDEA, Eclipse, or VS Code with Java extensions

- **Ngrok** (optional, for remote testing)

  - Download from [ngrok.com](https://ngrok.com/)

- **PowerShell** (for Windows testing) or curl/Postman for API testing

---

## Installation & Setup

### 1. Clone the Repository

```bash
git clone <your-repository-url>
cd movies
```

### 2. Configure MongoDB Atlas

1. **Create a MongoDB Atlas Cluster**:

   - Log into [MongoDB Atlas](https://cloud.mongodb.com/)
   - Create a new cluster (free tier is sufficient)
   - Note your cluster connection string

2. **Set up Database Access**:

   - Navigate to Database Access → Add New Database User
   - Create a user with read/write privileges
   - Save the username and password

3. **Configure Network Access**:

   - Navigate to Network Access → Add IP Address
   - For development, you can allow access from anywhere (0.0.0.0/0)
   - For production, restrict to specific IP addresses

4. **Get Connection String**:
   - Click "Connect" on your cluster
   - Choose "Connect your application"
   - Copy the connection string (format: `cluster0.xxxxx.mongodb.net`)

### 3. Environment Configuration

Create a `.env` file in the project root directory:

```bash
# MongoDB Configuration
MONGO_DATABASE=movie-api-db
MONGO_USER=your_mongodb_username
MONGO_PASSWORD=your_mongodb_password
MONGO_CLUSTER=your_cluster_url.mongodb.net

# JWT Configuration
jwt.access.secret=your_base64_encoded_secret_key_at_least_32_bytes
jwt.access.ttl-minutes=60
```

**Important**:

- Replace `your_mongodb_username`, `your_mongodb_password`, and `your_cluster_url` with your actual MongoDB Atlas credentials
- Generate a secure JWT secret key (must be at least 32 bytes when Base64 decoded)

#### Generating a JWT Secret

Use one of these methods to generate a secure secret:

**Option 1: Online Generator**

```bash
# Visit: https://generate-random.org/base64-string-generator
# Generate a 256-bit (32-byte) string
```

**Option 2: Command Line (Linux/Mac)**

```bash
openssl rand -base64 32
```

**Option 3: PowerShell (Windows)**

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

### 4. Update Application Properties

The application uses Spring Dotenv to load environment variables. Ensure your `application.properties` or `application.yml` references the `.env` file:

```properties
# MongoDB Connection
spring.data.mongodb.uri=mongodb+srv://${MONGO_USER}:${MONGO_PASSWORD}@${MONGO_CLUSTER}/${MONGO_DATABASE}?retryWrites=true&w=majority

# JWT Settings
jwt.access.secret=${jwt.access.secret}
jwt.access.ttl-minutes=${jwt.access.ttl-minutes}

# Server Configuration
server.port=8080

# Actuator (for health checks)
management.endpoints.web.exposure.include=health
management.endpoint.health.show-details=always
```

### 5. Build the Project

Using Maven Wrapper (recommended):

```bash
# Windows
./mvnw.cmd clean install

# Linux/Mac
./mvnw clean install
```

Or with installed Maven:

```bash
mvn clean install
```

### 6. Run the Application

```bash
# Windows
./mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### 7. Verify Installation

Test the health endpoint:

```bash
curl http://localhost:8080/actuator/health
```

Expected response:

```json
{
  "status": "UP"
}
```

---

## Environment Configuration

### Required Environment Variables

| Variable                 | Description                           | Example                      |
| ------------------------ | ------------------------------------- | ---------------------------- |
| `MONGO_DATABASE`         | MongoDB database name                 | `movie-api-db`               |
| `MONGO_USER`             | MongoDB Atlas username                | `your_username`              |
| `MONGO_PASSWORD`         | MongoDB Atlas password                | `SecurePass123!`             |
| `MONGO_CLUSTER`          | MongoDB cluster URL                   | `cluster0.xxxxx.mongodb.net` |
| `jwt.access.secret`      | Base64-encoded JWT secret (≥32 bytes) | `...`                        |
| `jwt.access.ttl-minutes` | JWT token expiration time in minutes  | `60`                         |

---

## Security Architecture

### JWT Authentication Flow

The application implements **stateless authentication** using JSON Web Tokens (JWT):

1. **User Registration** (`POST /auth/register`):

   - User submits email and password
   - Password is hashed using BCrypt (12 rounds)
   - User document created in MongoDB with default "USER" role
   - Returns user ID

2. **User Login** (`POST /auth/login`):

   - User submits credentials
   - Server verifies email and password hash
   - JWT token generated with claims: `sub` (user ID), `email`, `role`, `iat`, `exp`
   - Token signed with HS256 algorithm using secret key
   - Returns access token

3. **Authenticated Request**:
   - Client includes token in `Authorization: Bearer <token>` header
   - `JwtAuthFilter` intercepts request before reaching controller
   - Token validated and parsed for claims
   - `Authentication` object created with user ID and authorities
   - Spring Security context populated
   - Request proceeds if token valid and user has required role

### Password Hashing Strategy

**BCrypt Algorithm** with 12 rounds (2^12 iterations):

- **Adaptive**: Can increase rounds as hardware improves
- **Salt included**: Each password gets unique random salt
- **One-way**: Computationally infeasible to reverse
- **Timing-attack resistant**: Constant-time comparison

```java
// Hashing
String hash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));

// Verification
boolean valid = BCrypt.checkpw(rawPassword, storedHash);
```

### Role-Based Access Control (RBAC)

Two roles implemented:

- **USER**: Default role, can create reviews and access public endpoints
- **ADMIN**: Full access, can access `/admin/**` endpoints

Role enforcement in `SecurityConfig`:

```java
.requestMatchers("/admin/**").hasRole("ADMIN")
.requestMatchers("/api/v1/reviews").authenticated()
.anyRequest().authenticated()
```

### CORS Configuration

Cross-Origin Resource Sharing configured to allow frontend applications:

```java
- Allowed Origins: http://localhost:3000, http://localhost:3001, *.ngrok-free.dev
- Allowed Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
- Allowed Headers: Content-Type, Authorization, ngrok-skip-browser-warning
- Credentials: Enabled (for cookies/auth headers)
```

### Security Best Practices Implemented

1. **Stateless Sessions**: No server-side session storage
2. **CSRF Disabled**: Not needed for JWT-based APIs
3. **OPTIONS Preflight**: Properly handled for CORS
4. **Public Endpoints**: Health checks and auth routes accessible without token
5. **Token Expiration**: Configurable TTL prevents indefinite access
6. **Secure Headers**: X-Frame-Options, X-Content-Type-Options, X-XSS-Protection

---

## API Endpoints

### Authentication Endpoints

#### Register User

```http
POST /auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123"
}
```

**Response** (200 OK):

```json
{
  "ok": true,
  "id": "68f6d2f7a385ddad0708af89"
}
```

**Error Response** (200 with error):

```json
{
  "error": "email exists"
}
```

---

#### Login User

```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123"
}
```

**Response** (200 OK):

```json
{
  "access": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI2OGY2ZDJmN2EzODVkZGFkMDcwOGFmODkiLCJyb2xlIjoiVVNFUiIsImVtYWlsIjoidGVzdEB0ZXN0LmNvbSIsImlhdCI6MTc2MTAwNjM5NywiZXhwIjoxNzYxMDA5OTk3fQ.ZmCRDouy_9rx4xvFowkkGlFYB..."
}
```

**Error Response**:

```json
{
  "error": "bad credentials"
}
```

---

#### Test Endpoint

```http
GET /auth/test
```

**Response** (200 OK):

```json
{
  "status": "ok"
}
```

---

### Movie Endpoints

#### Get All Movies

```http
GET /api/v1/movies
Authorization: Bearer <token>
```

**Response** (200 OK):

```json
[
  {
    "id": {"timestamp": 1760855479, "date": "2025-10-19T06:31:19.000+00:00"},
    "imdbId": "tt3915174",
    "title": "Puss in Boots: The Last Wish",
    "releaseDate": "2022-12-21",
    "trailerLink": "https://www.youtube.com/watch?v=...",
    "poster": "https://image.tmdb.org/t/p/w500/...",
    "genres": ["Animation", "Action", "Adventure"],
    "backdrops": ["https://image.tmdb.org/t/p/original/..."],
    "reviewIds": [...]
  }
]
```

---

#### Get Single Movie

```http
GET /api/v1/movies/{imdbId}
Authorization: Bearer <token>
```

**Response** (200 OK):

```json
{
  "id": {"timestamp": 1760855479, "date": "2025-10-19T06:31:19.000+00:00"},
  "imdbId": "tt3915174",
  "title": "Puss in Boots: The Last Wish",
  "releaseDate": "2022-12-21",
  "trailerLink": "https://www.youtube.com/watch?v=...",
  "poster": "https://image.tmdb.org/t/p/w500/...",
  "genres": ["Animation", "Action", "Adventure"],
  "backdrops": ["https://image.tmdb.org/t/p/original/..."],
  "reviewIds": [...]
}
```

---

### Review Endpoints

#### Create Review

```http
POST /api/v1/reviews
Authorization: Bearer <token>
Content-Type: application/json

{
  "reviewBody": "Amazing movie! The animation was stunning.",
  "imdbId": "tt3915174"
}
```

**Response** (201 CREATED):

```json
{
  "id": "68f6d3e2a385ddad0708af8a",
  "body": "Amazing movie! The animation was stunning.",
  "userId": "68f6d2f7a385ddad0708af89",
  "userEmail": "user@example.com",
  "created": "2025-10-25T14:30:00"
}
```

---

#### Get User's Reviews

```http
GET /api/v1/reviews/my-reviews
Authorization: Bearer <token>
```

**Response** (200 OK):

```json
[
  {
    "id": "68f6d3e2a385ddad0708af8a",
    "body": "Amazing movie! The animation was stunning.",
    "userId": "68f6d2f7a385ddad0708af89",
    "userEmail": "user@example.com",
    "created": "2025-10-25T14:30:00"
  }
]
```

---

#### Get Reviews by User ID

```http
GET /api/v1/reviews/user/{userId}
Authorization: Bearer <token>
```

**Response** (200 OK):

```json
[
  {
    "id": "68f6d3e2a385ddad0708af8a",
    "body": "Amazing movie! The animation was stunning.",
    "userId": "68f6d2f7a385ddad0708af89",
    "userEmail": "user@example.com",
    "created": "2025-10-25T14:30:00"
  }
]
```

---

### User Info Endpoint

#### Get Current User Info

```http
GET /me
Authorization: Bearer <token>
```

**Response** (200 OK):

```json
{
  "userId": "68f6d2f7a385ddad0708af89",
  "authorities": [
    {
      "authority": "ROLE_USER"
    }
  ]
}
```

---

## Usage Examples

### Complete Workflow Example

#### 1. Register a New User

**PowerShell:**

```powershell
$body = @{email="test@test.com"; password="test"} | ConvertTo-Json
Invoke-WebRequest -Uri http://localhost:8080/auth/register `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**curl:**

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test"}'
```

---

#### 2. Login and Get Token

**PowerShell:**

```powershell
$body = @{email="test@test.com"; password="test"} | ConvertTo-Json
$response = Invoke-WebRequest -Uri http://localhost:8080/auth/login `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
$token = ($response.Content | ConvertFrom-Json).access
Write-Host "Token: $token"
```

**curl:**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test"}' \
  | jq -r '.access'
```

---

#### 3. Access Protected Endpoint

**PowerShell:**

```powershell
Invoke-WebRequest -Uri http://localhost:8080/api/v1/movies `
  -Headers @{"Authorization"="Bearer $token"}
```

**curl:**

```bash
curl -X GET http://localhost:8080/api/v1/movies \
  -H "Authorization: Bearer $token"
```

---

#### 4. Create a Review

**PowerShell:**

```powershell
$reviewBody = @{
  reviewBody="This movie was fantastic!"
  imdbId="tt3915174"
} | ConvertTo-Json

Invoke-WebRequest -Uri http://localhost:8080/api/v1/reviews `
  -Method POST `
  -Headers @{
    "Authorization"="Bearer $token"
    "Content-Type"="application/json"
  } `
  -Body $reviewBody
```

**curl:**

```bash
curl -X POST http://localhost:8080/api/v1/reviews \
  -H "Authorization: Bearer $token" \
  -H "Content-Type: application/json" \
  -d '{
    "reviewBody": "This movie was fantastic!",
    "imdbId": "tt3915174"
  }'
```

---

## Technical Decisions

### Why Spring Boot 3.5.6?

- **Latest LTS Release**: Spring Boot 3.x requires Java 17+, providing modern language features
- **Native AOT Support**: Ahead-of-time compilation for faster startup times
- **Improved Observability**: Built-in metrics and tracing capabilities
- **Jakarta EE 9+**: Migration from javax to jakarta namespace for future compatibility
- **Security Updates**: Latest patches for Spring Security vulnerabilities

### Why MongoDB over SQL?

**Document-Oriented Design**:

- Movies have varying attributes (genres, cast, crew) that fit naturally in JSON/BSON
- No fixed schema allows rapid iteration during development
- Embedded documents (reviews in movies) reduce join complexity

**Scalability**:

- Horizontal scaling through sharding
- Read replicas for high-traffic scenarios
- Cloud-native with MongoDB Atlas

**Developer Experience**:

- Spring Data MongoDB provides JPA-like repository abstractions
- Native support for ObjectId and document references
- Easy integration with JSON APIs

**Trade-offs Considered**:

- No ACID transactions across collections (acceptable for this use case)
- Eventual consistency in distributed deployments
- Less mature tooling compared to PostgreSQL/MySQL

### Why JWT over Session-Based Auth?

**Stateless Architecture**:

- No server-side session storage required
- Easier horizontal scaling (no sticky sessions)
- Microservices-friendly (token can be validated independently)

**Mobile/SPA Friendly**:

- Works seamlessly with React, Angular, Vue
- No CORS issues with cookies
- Token can be stored in localStorage or memory

**Performance**:

- No database lookup on every request
- Faster than Redis session stores at scale
- Reduced server memory footprint

**Decoding Process**:

```
Token: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI2OGY2ZDJmN...
       ↓ Header          ↓ Payload           ↓ Signature

Header:  {"alg":"HS256"}
Payload: {"sub":"68f6d2f7...","role":"USER","email":"test@test.com",...}
Signature: HMAC-SHA256(header + payload, secret)
```

**Trade-offs**:

- Tokens cannot be revoked until expiration (mitigated with short TTL)
- Slightly larger than session IDs (transmitted with every request)
- Requires secure secret management

### Why BCrypt with 12 Rounds?

**Computational Cost**:

- 2^12 = 4,096 iterations
- ~250-300ms hashing time (acceptable for login operations)
- Resistant to brute-force attacks with current hardware

**Adaptive Security**:

- Can increase rounds as hardware improves
- Each password gets unique salt (no rainbow tables)
- Standard recommendation for web applications

**Alternative Considerations**:

- Argon2: Newer, more secure, but less widely supported
- PBKDF2: Faster but less resistant to GPU attacks
- Scrypt: Memory-hard, but BCrypt sufficient for this threat model

### Document Reference Pattern for Reviews

**Hybrid Approach**:

- Reviews stored in separate collection (normalization)
- Movie documents reference review ObjectIds (`@DocumentReference`)
- Reduces duplication when users have many reviews
- Allows querying reviews independently

**Why Not Embed Reviews in Movies?**:

- Unbounded arrays: Popular movies could have millions of reviews
- MongoDB document size limit (16MB)
- Difficult to query/update individual reviews

**Why Not Foreign Keys Only?**:

- Combining both approaches: denormalized for reads, normalized for writes
- Fast movie queries without joins
- Review metadata (userId, email) stored for display

### CORS Configuration Strategy

**Permissive Development, Restrictive Production**:

```java
// Development
.setAllowedOrigins(List.of(
  "http://localhost:3000",  // React dev server
  "http://localhost:3001",  // Alternative frontend
  "https://*.ngrok-free.dev" // Remote testing
))

// Production
.setAllowedOrigins(List.of("https://yourdomain.com"))
```

**Credentials Enabled**:

- Allows cookies and Authorization headers
- Required for JWT bearer tokens
- Must specify exact origins (no wildcards)

**Preflight Handling**:

- OPTIONS requests bypass authentication
- Reduces latency for cross-origin requests
- Standard for RESTful APIs

### Lombok for Boilerplate Reduction

**Generated Code**:

- `@Data`: Generates getters, setters, toString, equals, hashCode
- `@AllArgsConstructor`: Constructor with all fields
- `@NoArgsConstructor`: No-arg constructor (required by Spring Data)

**Trade-offs**:

- IDE plugin required for development
- Can obscure actual class structure
- Minimal performance impact (compile-time code generation)

**Example Without Lombok**:

```java
// 50+ lines of boilerplate
public class Movie {
    private ObjectId id;
    private String title;

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    // ... 10+ more fields
}
```

**Example With Lombok**:

```java
// 5 lines
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Movie {
    private ObjectId id;
    private String title;
    // ... 10+ more fields
}
```

---

## Project Structure

```
movies/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── dev/damien/movies/
│   │   │       ├── MoviesApplication.java        # Spring Boot entry point
│   │   │       ├── AuthController.java           # Registration & login endpoints
│   │   │       ├── MeController.java             # User info endpoint
│   │   │       ├── MovieController.java          # Movie CRUD endpoints
│   │   │       ├── MovieService.java             # Movie business logic
│   │   │       ├── MovieRepository.java          # Movie data access
│   │   │       ├── Movie.java                    # Movie entity
│   │   │       ├── ReviewController.java         # Review CRUD endpoints
│   │   │       ├── ReviewService.java            # Review business logic
│   │   │       ├── ReviewRepository.java         # Review data access
│   │   │       ├── Review.java                   # Review entity
│   │   │       ├── Security/
│   │   │       │   ├── SecurityConfig.java       # Spring Security configuration
│   │   │       │   ├── JwtAuthFilter.java        # JWT validation filter
│   │   │       │   ├── JwtService.java           # JWT generation/parsing
│   │   │       │   └── PasswordService.java      # BCrypt password hashing
│   │   │       └── User/
│   │   │           ├── User.java                 # User entity
│   │   │           └── UserRepository.java       # User data access
│   │   └── resources/
│   │       ├── application.properties            # Configuration properties
│   │       └── static/                           # Static resources (if any)
│   └── test/
│       └── java/
│           └── dev/damien/movies/
│               └── MoviesApplicationTests.java   # Unit tests
├── .env                                          # Environment variables (not committed)
├── .gitignore                                    # Git ignore rules
├── pom.xml                                       # Maven dependencies
├── mvnw                                          # Maven wrapper (Linux/Mac)
├── mvnw.cmd                                      # Maven wrapper (Windows)
└── README.md                                     # This file
```

### Package Organization

- **Root Package** (`dev.damien.movies`): Controllers and main application class
- **Security Package** (`dev.damien.movies.Security`): All authentication/authorization components
- **User Package** (`dev.damien.movies.User`): User-related entities and repositories

---

## Deployment

### Local Deployment

Already covered in [Installation & Setup](#installation--setup)

---

### Ngrok Tunneling (Remote Testing)

Ngrok creates a secure tunnel to your localhost, useful for:

- Testing mobile apps against local backend
- Sharing work-in-progress with team members
- Webhook development
- Cross-device testing

#### Setup Ngrok

1. **Install Ngrok**:

   - Download from [ngrok.com/download](https://ngrok.com/download)
   - Extract and add to PATH

2. **Authenticate** (free account):

   ```bash
   ngrok authtoken <your-auth-token>
   ```

3. **Start Tunnel**:

   ```bash
   ngrok http 8080
   ```

4. **Note the URL**:
   ```
   Forwarding: https://your-url.ngrok-free.dev -> http://localhost:8080
   ```

#### Using Ngrok URL

**Important**: Ngrok URLs require the `ngrok-skip-browser-warning` header to bypass the warning page:

**PowerShell:**

```powershell
Invoke-WebRequest -Uri https://your-ngrok-url.ngrok-free.dev/api/v1/movies `
  -Headers @{
    "Authorization"="Bearer $token"
    "ngrok-skip-browser-warning"="true"
  }
```

**curl:**

```bash
curl -X GET https://your-ngrok-url.ngrok-free.dev/api/v1/movies \
  -H "Authorization: Bearer $token" \
  -H "ngrok-skip-browser-warning: true"
```

**Why This Header?**:

- Ngrok free tier shows a warning page for browser requests
- This header tells Ngrok to skip the warning for API clients
- Already configured in `SecurityConfig.java` for preflight requests

---

### Production Deployment Options

#### Option 1: Cloud Platform (Heroku, Railway, Render)

**Example: Railway**

1. **Prepare application.properties**:

   ```properties
   server.port=${PORT:8080}
   spring.data.mongodb.uri=${MONGO_URI}
   ```

2. **Create Procfile**:

   ```
   web: java -jar target/movies-0.0.1-SNAPSHOT.jar
   ```

3. **Deploy**:
   - Connect GitHub repository
   - Set environment variables in dashboard
   - Deploy automatically on push

**Example: Heroku**

```bash
heroku create your-app-name
heroku config:set MONGO_USER=your_username
heroku config:set MONGO_PASSWORD=your_password
heroku config:set MONGO_CLUSTER=cluster.mongodb.net
heroku config:set MONGO_DATABASE=movie-api-db
heroku config:set jwt.access.secret=your_secret
git push heroku main
```

---

#### Option 2: Docker Container

**Dockerfile**:

```dockerfile
FROM openjdk:17-slim
WORKDIR /app
COPY target/movies-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Build and Run**:

```bash
mvn clean package
docker build -t movies-api .
docker run -p 8080:8080 \
  -e MONGO_USER=your_username \
  -e MONGO_PASSWORD=your_password \
  -e MONGO_CLUSTER=cluster.mongodb.net \
  -e MONGO_DATABASE=movie-api-db \
  -e jwt.access.secret=your_secret \
  movies-api
```

---

#### Option 3: AWS Elastic Beanstalk

1. **Install AWS CLI and EB CLI**
2. **Initialize**:
   ```bash
   eb init -p "Corretto 17" your-app-name
   ```
3. **Create environment**:
   ```bash
   eb create production-env
   ```
4. **Set environment variables**:
   ```bash
   eb setenv MONGO_USER=xxx MONGO_PASSWORD=xxx ...
   ```
5. **Deploy**:
   ```bash
   mvn clean package
   eb deploy
   ```

---

### Production Checklist

- [ ] Change default passwords and secrets
- [ ] Use strong JWT secret (256-bit minimum)
- [ ] Reduce JWT TTL to 15-30 minutes
- [ ] Implement refresh tokens for extended sessions
- [ ] Enable HTTPS/TLS (use Let's Encrypt)
- [ ] Restrict CORS to production domain only
- [ ] Set up MongoDB IP whitelist (no 0.0.0.0/0)
- [ ] Enable MongoDB authentication and TLS
- [ ] Configure proper logging (avoid logging sensitive data)
- [ ] Set up monitoring (Datadog, New Relic, CloudWatch)
- [ ] Implement rate limiting (Spring Rate Limiter, Redis)
- [ ] Add input validation with `@Valid` annotations
- [ ] Implement proper error handling with `@ControllerAdvice`
- [ ] Set up CI/CD pipeline (GitHub Actions, Jenkins)
- [ ] Perform security audit (OWASP dependency check)

---

## Testing with PowerShell

### Complete Test Script

Save as `test-api.ps1`:

```powershell
# Configuration
$baseUrl = "http://localhost:8080"
# $baseUrl = "https://your-ngrok-url.ngrok-free.dev"  # Uncomment for ngrok

# Test data
$testEmail = "test@test.com"
$testPassword = "test"

Write-Host "=== Movie API Test Suite ===" -ForegroundColor Cyan

# 1. Test health endpoint
Write-Host "`n1. Testing health endpoint..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "$baseUrl/actuator/health"
    Write-Host "✓ Health check passed: $($health.status)" -ForegroundColor Green
} catch {
    Write-Host "✗ Health check failed" -ForegroundColor Red
    exit
}

# 2. Register user
Write-Host "`n2. Registering user..." -ForegroundColor Yellow
$registerBody = @{
    email = $testEmail
    password = $testPassword
} | ConvertTo-Json

try {
    $registerResponse = Invoke-RestMethod -Uri "$baseUrl/auth/register" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body $registerBody

    if ($registerResponse.ok) {
        Write-Host "✓ User registered: ID = $($registerResponse.id)" -ForegroundColor Green
    } else {
        Write-Host "⚠ User already exists (expected if re-running)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "⚠ Registration issue (may already exist)" -ForegroundColor Yellow
}

# 3. Login
Write-Host "`n3. Logging in..." -ForegroundColor Yellow
$loginBody = @{
    email = $testEmail
    password = $testPassword
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" `
        -Method POST `
        -Headers @{"Content-Type"="application/json"} `
        -Body $loginBody

    $token = $loginResponse.access
    Write-Host "✓ Login successful" -ForegroundColor Green
    Write-Host "  Token: $($token.Substring(0, 50))..." -ForegroundColor Gray
} catch {
    Write-Host "✗ Login failed" -ForegroundColor Red
    exit
}

# 4. Get user info
Write-Host "`n4. Getting user info..." -ForegroundColor Yellow
try {
    $headers = @{
        "Authorization" = "Bearer $token"
    }
    if ($baseUrl -like "*ngrok*") {
        $headers["ngrok-skip-browser-warning"] = "true"
    }

    $meResponse = Invoke-RestMethod -Uri "$baseUrl/me" -Headers $headers
    Write-Host "✓ User info retrieved" -ForegroundColor Green
    Write-Host "  User ID: $($meResponse.userId)" -ForegroundColor Gray
    Write-Host "  Authorities: $($meResponse.authorities.authority)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Failed to get user info" -ForegroundColor Red
}

# 5. Get all movies
Write-Host "`n5. Fetching all movies..." -ForegroundColor Yellow
try {
    $movies = Invoke-RestMethod -Uri "$baseUrl/api/v1/movies" -Headers $headers
    Write-Host "✓ Retrieved $($movies.Count) movies" -ForegroundColor Green
    if ($movies.Count -gt 0) {
        Write-Host "  First movie: $($movies[0].title)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ Failed to fetch movies" -ForegroundColor Red
}

# 6. Get specific movie (if available)
if ($movies.Count -gt 0) {
    Write-Host "`n6. Fetching specific movie..." -ForegroundColor Yellow
    $imdbId = $movies[0].imdbId
    try {
        $movie = Invoke-RestMethod -Uri "$baseUrl/api/v1/movies/$imdbId" -Headers $headers
        Write-Host "✓ Retrieved movie: $($movie.title)" -ForegroundColor Green
    } catch {
        Write-Host "✗ Failed to fetch movie" -ForegroundColor Red
    }

    # 7. Create review
    Write-Host "`n7. Creating review..." -ForegroundColor Yellow
    $reviewBody = @{
        reviewBody = "Test review created at $(Get-Date)"
        imdbId = $imdbId
    } | ConvertTo-Json

    try {
        $headers["Content-Type"] = "application/json"
        $review = Invoke-RestMethod -Uri "$baseUrl/api/v1/reviews" `
            -Method POST `
            -Headers $headers `
            -Body $reviewBody
        Write-Host "✓ Review created successfully" -ForegroundColor Green
        Write-Host "  Review ID: $($review.id)" -ForegroundColor Gray
    } catch {
        Write-Host "✗ Failed to create review" -ForegroundColor Red
    }
}

# 8. Get user's reviews
Write-Host "`n8. Fetching user's reviews..." -ForegroundColor Yellow
try {
    $myReviews = Invoke-RestMethod -Uri "$baseUrl/api/v1/reviews/my-reviews" -Headers $headers
    Write-Host "✓ Retrieved $($myReviews.Count) reviews" -ForegroundColor Green
} catch {
    Write-Host "✗ Failed to fetch reviews" -ForegroundColor Red
}

Write-Host "`n=== Test Suite Complete ===" -ForegroundColor Cyan
```

### Run the Script

```powershell
# Run against local server
./test-api.ps1

# Or against ngrok (edit $baseUrl in script first)
./test-api.ps1
```

---

## Troubleshooting

### Common Issues

#### 1. MongoDB Connection Failed

**Error**: `MongoSocketOpenException: Exception opening socket`

**Solutions**:

- Check MongoDB Atlas cluster is running
- Verify IP whitelist includes your IP (or 0.0.0.0/0 for testing)
- Confirm credentials in `.env` are correct
- Test connection string directly:
  ```bash
  mongo "mongodb+srv://username:password@cluster.mongodb.net/test"
  ```

---

#### 2. JWT Token Invalid

**Error**: `Invalid JWT signature` or `ExpiredJwtException`

**Solutions**:

- Verify `jwt.access.secret` in `.env` matches the one used to issue tokens
- Check token hasn't expired (default 60 minutes)
- Ensure secret is Base64-encoded and ≥32 bytes
- Clear any cached tokens and login again

---

#### 3. CORS Errors in Browser

**Error**: `Access-Control-Allow-Origin header is missing`

**Solutions**:

- Verify frontend URL is in `SecurityConfig.corsConfigurationSource()`
- Check `@CrossOrigin` annotation on controllers matches frontend port
- Ensure OPTIONS requests are permitted
- For ngrok, add the ngrok URL to allowed origins:
  ```java
  .setAllowedOrigins(List.of(
    "http://localhost:3000",
    "https://your-ngrok-url.ngrok-free.dev"
  ))
  ```

---

#### 4. Ngrok Warning Page

**Error**: Browser shows "You are about to visit..." warning

**Solutions**:

- Add `ngrok-skip-browser-warning: true` header to all API requests
- Already configured in `SecurityConfig` for preflight requests
- Use Postman/curl with the header instead of browser for testing

---

#### 5. Port Already in Use

**Error**: `Port 8080 is already in use`

**Solutions**:

- Stop other applications using port 8080
- Change port in `application.properties`:
  ```properties
  server.port=8081
  ```
- Find and kill process (Windows):
  ```powershell
  netstat -ano | findstr :8080
  taskkill /F /PID <PID>
  ```

---

#### 6. Maven Build Fails

**Error**: `Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin`

**Solutions**:

- Verify Java 17 is installed: `java -version`
- Check `JAVA_HOME` environment variable points to JDK 17
- Clean Maven cache:
  ```bash
  mvn clean
  rm -rf ~/.m2/repository
  mvn install
  ```

---

#### 7. Lombok Not Working

**Error**: `Cannot resolve symbol 'getId'`

**Solutions**:

- Install Lombok plugin for your IDE
  - IntelliJ: Settings → Plugins → Search "Lombok" → Install
  - Eclipse: Download from [projectlombok.org](https://projectlombok.org/)
- Enable annotation processing:
  - IntelliJ: Settings → Build → Compiler → Annotation Processors → Enable
- Rebuild project

---

### Debug Logging

Enable detailed logging in `application.properties`:

```properties
# General Spring logging
logging.level.root=INFO
logging.level.dev.damien.movies=DEBUG

# MongoDB queries
logging.level.org.springframework.data.mongodb.core.MongoTemplate=DEBUG

# Security & JWT
logging.level.org.springframework.security=DEBUG

# HTTP requests
logging.level.org.springframework.web=DEBUG
```

---

## Future Enhancements

### Planned Features

1. **Refresh Token System**:

   - Long-lived refresh tokens for mobile apps
   - Separate `/auth/refresh` endpoint
   - Secure storage in HttpOnly cookies

2. **Admin Dashboard**:

   - User management (ban/unban users)
   - Review moderation (approve/reject/delete)
   - Movie CRUD operations

3. **Advanced Review Features**:

   - Star ratings (1-5 stars)
   - Like/dislike system
   - Review replies/comments
   - Image uploads with reviews

4. **Search & Filtering**:

   - Full-text search on movie titles/descriptions
   - Filter by genre, release year, rating
   - MongoDB text indexes for performance

5. **Recommendation Engine**:

   - Collaborative filtering based on user reviews
   - Content-based recommendations using genres
   - Integration with ML models

6. **Rate Limiting**:

   - Prevent abuse of registration endpoint
   - Bucket4j or Spring Rate Limiter
   - Redis-backed distributed rate limiting

7. **Email Verification**:

   - SendGrid/AWS SES integration
   - Verification token in database
   - Resend verification email endpoint

8. **OAuth2 Social Login**:

   - Google Sign-In
   - GitHub authentication
   - Spring Security OAuth2 Client

9. **WebSocket Support**:

   - Real-time notifications for new reviews
   - Live user presence indicators
   - Spring WebSocket + STOMP protocol

10. **API Versioning**:

    - `/api/v2/movies` for breaking changes
    - Content negotiation headers
    - Deprecation warnings

11. **GraphQL API**:

    - Alternative to REST for flexible queries
    - Spring for GraphQL
    - Reduce over-fetching/under-fetching

12. **Comprehensive Testing**:
    - Unit tests for service layer
    - Integration tests with TestContainers (MongoDB)
    - Security tests for endpoints
    - Load testing with JMeter

---

## Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/amazing-feature`
3. **Commit changes**: `git commit -m 'Add amazing feature'`
4. **Push to branch**: `git push origin feature/amazing-feature`
5. **Open a Pull Request**

### Code Standards

- Follow Java naming conventions (camelCase, PascalCase)
- Write descriptive commit messages
- Add comments for complex business logic
- Include unit tests for new features
- Update README for significant changes

---

## License

This project is open-source and available under the [MIT License](LICENSE).

---

## Contact & Support

- **Developer**: Damien Stone
- **GitHub**: (https://github.com/Qaulity/)

For questions or support, please open an issue on GitHub.

---

## Acknowledgments

- **Spring Boot Team**: Excellent framework and documentation
- **MongoDB**: Flexible NoSQL database
- **JJWT**: Robust JWT library for Java
- **Lombok Project**: Reducing boilerplate since 2009
- **Ngrok**: Seamless local-to-internet tunneling

---

### HTTP Status Codes Used

| Code | Meaning               | When Used                                  |
| ---- | --------------------- | ------------------------------------------ |
| 200  | OK                    | Successful GET request or login/register   |
| 201  | Created               | Review successfully created                |
| 400  | Bad Request           | Missing required fields                    |
| 401  | Unauthorized          | Invalid or missing JWT token               |
| 403  | Forbidden             | User lacks required role (e.g., not ADMIN) |
| 404  | Not Found             | Movie or review not found                  |
| 500  | Internal Server Error | Unexpected server issue                    |

---

### Security Headers Explained

Spring Security automatically adds these headers:

- **X-Content-Type-Options: nosniff**: Prevents MIME type sniffing
- **X-Frame-Options: DENY**: Prevents clickjacking attacks
- **X-XSS-Protection: 0**: Disabled (modern browsers use CSP instead)
- **Strict-Transport-Security**: Forces HTTPS (if enabled)
- **Cache-Control: no-cache**: Prevents caching of sensitive data

---

### Useful Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [MongoDB Manual](https://www.mongodb.com/docs/manual/)
- [JWT.io](https://jwt.io/) - JWT debugger
- [BCrypt Calculator](https://bcrypt-generator.com/)
- [Ngrok Documentation](https://ngrok.com/docs)
- [REST API Best Practices](https://restfulapi.net/)

---

**Last Updated**: October 2025  
**Version**: 1.9.0
