# Section 9 - Spring Cloud Microservices with Circuit Breaker Pattern

## 📋 Overview

Section 9 demonstrates a **fully containerized Spring Cloud microservices architecture** with **Circuit Breaker Pattern** using Resilience4j. This section extends Section 8 by adding **fault tolerance** and **resilience patterns** to handle service failures gracefully. All services run in Docker containers with load balancing and circuit breaker protection.

---

## 🏗️ Architecture Components

### 1. **Eureka Server** (Service Discovery) - **Docker Container**
- **Port:** 8761
- **Container Name:** `eurekaserver`
- **Purpose:** Service registry and discovery server
- **Function:** All microservices register themselves with Eureka and discover other services
- **Configuration:** Standalone mode (doesn't register with itself)
- **Health Check:** Enabled with curl-based health check
- **Docker:** Runs in its own container

### 2. **Config Server** (Centralized Configuration) - **Docker Container**
- **Port:** 9999
- **Container Name:** `configserver`
- **Purpose:** Centralized configuration management
- **Configuration Source:** Git repository (https://github.com/moetezhamemi/config-repo.git)
- **Function:** 
  - Stores configuration files for all microservices
  - Supports multiple profiles (default, prod, qa)
  - Microservices fetch their configuration at startup
- **Health Check:** Enabled with curl-based health check
- **Docker:** Runs in its own container

### 3. **API Gateway** (Spring Cloud Gateway) - **Docker Container**
- **Port:** 7073
- **Container Name:** `gatewayserver`
- **Purpose:** Single entry point for all client requests
- **Routes:**
  - `/api/types/**` → Routes to `TYPE-MICROSERVICE` (load balanced)
  - `/api/clients/**` → Routes to `Client` service with **Circuit Breaker** protection
- **Circuit Breaker:**
  - **Name:** `clientCircuitBreaker`
  - **Fallback URI:** `forward:/contactAdmin`
  - **Configuration:** Resilience4j circuit breaker
- **Function:**
  - Load balancing between service instances
  - Request routing with circuit breaker protection
  - Fallback handling for service failures
- **Docker:** Runs in its own container
- **Dependencies:** Waits for Eureka Server to be healthy

### 4. **Chanteur Service** (Main Service) - **Docker Container**
- **Port:** 7071
- **Container Name:** `chanteur-ms`
- **Service Name:** `client` (registered in Eureka as `Client`)
- **Database:** H2 in-memory database (`clientsdb`)
- **Purpose:** Manages client/chanteur entities
- **Features:**
  - REST API for client operations
  - Uses Feign Client with **Circuit Breaker** to call other microservices
  - **Config Server:** Enabled (fetches configuration from Config Server)
  - **Eureka:** Enabled (registers with service discovery)
  - **Circuit Breaker:** Enabled via Resilience4j
- **Docker:** Runs in its own container
- **Dependencies:** Waits for Eureka, Config Server, and chanteurs-ms to be healthy

### 5. **Chanteur Microservice** (Metadata Service) - **Docker Container (2 Instances)**
- **Instance 1:**
  - **Port:** 7070 (mapped from container port 7070)
  - **Container Name:** `chanteurs-ms`
- **Instance 2:**
  - **Port:** 7074 (mapped from container port 7070)
  - **Container Name:** `chanteurs-ms2`
- **Service Name:** `type-microservice` (registered as `TYPE-MICROSERVICE`)
- **Database:** H2 in-memory database (`typedb`)
- **Purpose:** Manages type/metadata information
- **Features:**
  - REST API for type metadata
  - **Config Server:** Enabled - Fetches configuration from Config Server
  - **Eureka:** Enabled (registers with service discovery)
  - **Load Balancing:** Two instances for high availability and load distribution
  - **Docker:** Both instances run in separate containers
  - **Dependencies:** Both wait for Eureka and Config Server to be healthy

---

## 🐳 Docker Compose Architecture

### Complete Container Orchestration

Section 9 uses Docker Compose to orchestrate **6 containers**:

```yaml
services:
  1. eurekaserver      → Eureka Server (Port 8761)
  2. configserver      → Config Server (Port 9999)
  3. chanteurs-ms      → Chanteur Microservice Instance 1 (Port 7070)
  4. chanteurs-ms2     → Chanteur Microservice Instance 2 (Port 7074)
  5. gatewayserver     → API Gateway (Port 7073)
  6. chanteur-ms       → Chanteur Service (Port 7071)
```

### Service Dependencies & Startup Order

```
1. eurekaserver (starts first - no dependencies)
   ↓
2. configserver (starts after Eureka - no dependencies)
   ↓
3. chanteurs-ms (waits for Eureka + Config Server)
   ↓
4. gatewayserver (waits for Eureka)
   ↓
5. chanteurs-ms2 (waits for Eureka + Config Server)
   ↓
6. chanteur-ms (waits for Eureka + Config Server + chanteurs-ms)
```

---

## 🔄 Circuit Breaker Pattern

### What is Circuit Breaker?

The Circuit Breaker pattern prevents cascading failures in distributed systems. When a service is failing, the circuit breaker:
1. **Opens** the circuit after failure threshold is reached
2. **Redirects** requests to a fallback mechanism
3. **Prevents** further calls to the failing service
4. **Closes** the circuit after a recovery period

### Circuit Breaker Configuration

#### Gateway Level (Spring Cloud Gateway)
```yaml
resilience4j.circuitbreaker:
  configs:
    default:
      slidingWindowSize: 10
      permittedNumberOfCallsInHalfOpenState: 2
      failureRateThreshold: 50
      waitDurationInOpenState: 10000
```

**Configuration Details:**
- **slidingWindowSize:** 10 - Number of calls to track
- **permittedNumberOfCallsInHalfOpenState:** 2 - Calls allowed in half-open state
- **failureRateThreshold:** 50% - Failure rate to open circuit
- **waitDurationInOpenState:** 10000ms (10 seconds) - Time before attempting recovery

#### Service Level (Feign Client)
```yaml
spring:
  cloud:
    openfeign:
      circuitbreaker:
        enabled: true
```

### Fallback Mechanism

When the circuit breaker opens, requests are forwarded to:
- **Fallback URI:** `/contactAdmin`
- **Fallback Controller:** `FallBackController` in Gateway Server
- **Response:** Custom error message instead of service failure

---

## 🔄 Request Flow

### Example: Get Client by ID (With Circuit Breaker)

```
1. Client Request
   ↓
   GET http://localhost:7073/api/clients/1
   
2. API Gateway Container (Port 7073)
   ↓
   Routes to: lb://Client (with Circuit Breaker protection)
   
3. Circuit Breaker Check
   ↓
   - If circuit is CLOSED: Forward to service
   - If circuit is OPEN: Forward to /contactAdmin fallback
   
4. Chanteur Service Container (Port 7071)
   ↓
   - Retrieves client from H2 database
   - Calls TYPE-MICROSERVICE via Feign Client (with Circuit Breaker)
   - Endpoint: /api/types/{type-description}
   
5. Load Balancer (Eureka)
   ↓
   Routes to one of the two instances:
   - chanteurs-ms (Port 7070) OR
   - chanteurs-ms2 (Port 7074)
   
6. Chanteur Microservice Container (Selected Instance)
   ↓
   - Retrieves type metadata from H2 database
   - Returns TypeDto
   
7. Chanteur Service Container (Port 7071)
   ↓
   - Combines data from both sources
   - Returns APIResponseDto
   
8. Response to Client
   ↓
   Complete client information
```

### Circuit Breaker States

1. **CLOSED:** Normal operation, requests flow through
2. **OPEN:** Service is failing, requests go to fallback
3. **HALF_OPEN:** Testing if service recovered, limited requests allowed

---

## 🔌 API Endpoints

### Chanteur Service (Port 7071)
- `GET /api/clients/{id}` - Get client by ID with metadata
- `GET /api/clients/author` - Get author information from Config Server

### Chanteur Microservice (Ports 7070 & 7074)
- `GET /api/types/{description}` - Get type metadata by description

### Gateway Fallback
- `GET /contactAdmin` - Fallback endpoint when circuit breaker is open

---

## 🧪 Postman Tests

### Prerequisites
1. **Build all JAR files** before starting Docker Compose
2. **Start Docker Compose** - All services will start automatically
3. Wait for all containers to be healthy
4. Verify all services are registered in Eureka Dashboard: `http://localhost:8761`
5. Ensure data is seeded (CommandLineRunner creates initial data in each container)

---

### Test 1: Get Client by ID (Main Test)

**Request:**
```
Method: GET
URL: http://localhost:7073/api/clients/1
Headers: None required
Body: None (GET request)
```

**Expected Response:**
```json
{
  "clientDto": {
    "id": 1,
    "name": "moetez hamemi",
    "adresse": "tunis",
    "typeDesc": "les normal"
  },
  "typeDto": {
    "id": 1,
    "typeName": "normal",
    "typeDescription": "les normal"
  }
}
```

**Status Code:** `200 OK`

**What This Tests:**
- ✅ API Gateway routing
- ✅ Service discovery (Eureka)
- ✅ Inter-service communication (Feign Client)
- ✅ **Circuit Breaker protection**
- ✅ Load balancing (requests distributed across chanteurs-ms and chanteurs-ms2)
- ✅ Data aggregation from multiple services
- ✅ Docker container-to-container communication

---

### Test 2: Get Type Metadata by Description (Load Balancing Test)

**Request:**
```
Method: GET
URL: http://localhost:7073/api/types/les%20normal
Headers: None required
Body: None
```

**Expected Response:**
```json
{
  "id": 1,
  "typeName": "normal",
  "typeDescription": "les normal"
}
```

**Status Code:** `200 OK`

**What This Tests:**
- ✅ API Gateway routing to secondary service
- ✅ **Load balancing across multiple instances**
- ✅ Path variable handling
- ✅ H2 database query
- ✅ Docker container endpoint access
- ✅ Round-robin load distribution

---

### Test 3: Get Author Information

**Request:**
```
Method: GET
URL: http://localhost:7073/api/clients/author
Headers: None required
Body: None
```

**Expected Response:**
```
[Author Name] [Author Email]
```

**Status Code:** `200 OK`

**What This Tests:**
- ✅ Config Server integration (Docker-to-Docker)
- ✅ Configuration property injection
- ✅ Configuration endpoint exposure
- ✅ Docker container configuration loading

---

### Test 4: Circuit Breaker Fallback (Advanced Test)

**To Test Circuit Breaker:**
1. Stop the `chanteurs-ms` and `chanteurs-ms2` containers
2. Make multiple requests to: `GET http://localhost:7073/api/clients/1`
3. After failure threshold (50% of 10 calls = 5 failures), circuit opens
4. Subsequent requests should go to fallback

**Request:**
```
Method: GET
URL: http://localhost:7073/api/clients/1
```

**Expected Response (When Circuit is Open):**
```
Contact Admin - Service Temporarily Unavailable
```

**What This Tests:**
- ✅ Circuit Breaker functionality
- ✅ Fallback mechanism
- ✅ Fault tolerance
- ✅ Service resilience

---

### Test 5: Direct Service Access (Bypass Gateway)

**Request:**
```
Method: GET
URL: http://localhost:7071/api/clients/1
Headers: None required
Body: None
```

**Expected Response:** Same as Test 1

**What This Tests:**
- ✅ Direct microservice container access
- ✅ Service is running correctly in Docker
- ✅ Endpoint is accessible
- ✅ H2 database connectivity in container

---

### Test 6: Direct Metadata Service Access - Instance 1

**Request:**
```
Method: GET
URL: http://localhost:7070/api/types/les%20normal
Headers: None required
Body: None
```

**Expected Response:** Same as Test 2

**What This Tests:**
- ✅ Direct microservice container access (Instance 1)
- ✅ Config Server configuration loading
- ✅ Service is running correctly in Docker
- ✅ H2 database connectivity from container

---

### Test 7: Direct Metadata Service Access - Instance 2

**Request:**
```
Method: GET
URL: http://localhost:7074/api/types/les%20normal
Headers: None required
Body: None
```

**Expected Response:** Same as Test 2

**What This Tests:**
- ✅ Direct microservice container access (Instance 2)
- ✅ Second instance is running correctly
- ✅ Both instances are independent
- ✅ Load balancing works across both instances

---

## 🚀 How to Run

### Complete Docker Deployment

#### Step 1: Build All JAR Files

**Build Eureka Server:**
```bash
cd eurekaserver
mvn clean package -DskipTests
cd ..
```

**Build Config Server:**
```bash
cd configserver
mvn clean package -DskipTests
cd ..
```

**Build Chanteur Microservice (type-microservice):**
```bash
cd type-microservice
mvn clean package -DskipTests
cd ..
```

**Build Chanteur Service (client-microservice):**
```bash
cd client-microservice
mvn clean package -DskipTests
cd ..
```

**Build API Gateway:**
```bash
cd gatewayserver
mvn clean package -DskipTests
cd ..
```

#### Step 2: Start All Services with Docker Compose

```bash
cd moetez-spring-cloud
docker-compose up -d
```

This single command starts **all 6 containers** in the correct order based on dependencies.

#### Step 3: Monitor Container Startup

**View all logs:**
```bash
docker-compose logs -f
```

**View specific service logs:**
```bash
docker-compose logs -f eurekaserver
docker-compose logs -f configserver
docker-compose logs -f chanteurs-ms
docker-compose logs -f chanteurs-ms2
docker-compose logs -f chanteur-ms
docker-compose logs -f gatewayserver
```

#### Step 4: Verify Services are Running

**Check container status:**
```bash
docker-compose ps
```

**Check Eureka Dashboard:**
- Open `http://localhost:8761`
- You should see all services registered

---

## 🛠️ Technologies Used

1. **Spring Boot 3.5.6**
2. **Spring Cloud 2025.0.0**
3. **Spring Cloud Config Server** - Centralized configuration (Docker)
4. **Spring Cloud Gateway** - API Gateway with Circuit Breaker (Docker)
5. **Netflix Eureka** - Service discovery (Docker)
6. **Spring Cloud OpenFeign** - Declarative REST client with Circuit Breaker
7. **Resilience4j** - Circuit Breaker implementation
8. **Spring Data JPA** - Database access
9. **H2 Database** - In-memory database
10. **Docker** - Containerization
11. **Docker Compose** - Multi-container orchestration
12. **Lombok** - Boilerplate code reduction
13. **Maven** - Build tool
14. **Java 17**

---

## 🎯 Key Features

### 1. **Complete Docker Containerization**
- **ALL services run in Docker containers**
- Eureka Server, Config Server, Gateway, and all microservices
- True cloud-native deployment
- Easy scaling and deployment

### 2. **Circuit Breaker Pattern**
- **Fault tolerance** via Resilience4j
- Automatic fallback when services fail
- Prevents cascading failures
- Configurable failure thresholds

### 3. **Load Balancing**
- **Multiple instances** of chanteur-microservice (2 instances)
- Automatic load distribution via Eureka
- High availability
- Round-robin algorithm

### 4. **Service Discovery**
- Automatic service registration
- Load balancing across service instances
- Health checks and monitoring
- Service-to-service communication via service names

### 5. **Centralized Configuration**
- All configuration stored in Git repository
- Environment-specific configurations (dev, qa, prod)
- Configuration changes without code redeployment
- Version control for configuration
- Config Server runs in Docker

### 6. **API Gateway**
- Single entry point for clients
- Request routing with priority ordering
- Load balancing automatically
- **Circuit Breaker protection**
- **Fallback handling**
- Gateway runs in Docker

### 7. **Inter-Service Communication**
- Feign Client for synchronous communication
- Service-to-service calls via service names
- Load balanced automatically
- **Circuit Breaker protection at service level**
- Docker network communication

### 8. **Health Checks**
- All services have health check endpoints
- Docker Compose waits for services to be healthy
- Proper startup order guaranteed
- Automatic failure detection

---

## 📊 Service Registration

After all services start, check Eureka Dashboard:
```
http://localhost:8761
```

You should see:
- **GATEWAYSERVER** (1 instance) - Port 7073
- **CLIENT** (1 instance) - Port 7071 (chanteur-ms)
- **TYPE-MICROSERVICE** (2 instances) - Ports 7070 (chanteurs-ms) and 7074 (chanteurs-ms2)

**Key Point:** Notice that `TYPE-MICROSERVICE` shows **2 instances**, demonstrating load balancing.

---

## 🔄 Differences from Section 8

| Feature | Section 8 | Section 9 |
|---------|-----------|-----------|
| **Circuit Breaker** | ❌ Not implemented | ✅ **Resilience4j Circuit Breaker** |
| **Fallback Mechanism** | ❌ No fallback | ✅ **Fallback Controller** |
| **Fault Tolerance** | ⚠️ Basic | ✅ **Advanced with Circuit Breaker** |
| **Service Resilience** | ⚠️ Limited | ✅ **High resilience** |
| **Failure Handling** | ⚠️ Direct failures | ✅ **Graceful degradation** |

---

## ⚠️ Important Notes

1. **Build all JAR files first** before running `docker-compose up`
2. **Docker must be installed** and running on your system
3. **Docker Compose must be available** (usually included with Docker Desktop)
4. **Ports must be available:**
   - 8761 (Eureka Server)
   - 9999 (Config Server)
   - 7070, 7071, 7073, 7074 (Microservices and Gateway)
5. **Health checks** ensure services start in correct order
6. **Service names** must match between gateway routes and Eureka registration
7. **Load balancing** works automatically via Eureka
8. **Circuit Breaker** activates after failure threshold is reached
9. **Each container** has its own H2 database (data is separate)
10. **Config Server** clones Git repository on startup
11. **All services** communicate via Docker network (container names)

---

## 🐛 Troubleshooting

### Circuit Breaker Issues

**Problem:** Circuit breaker not activating
- **Solution:** Verify Resilience4j dependencies are included
- **Solution:** Check circuit breaker configuration in application.yml
- **Solution:** Ensure failure threshold is reached (default: 50% of 10 calls)
- **Solution:** Check gateway logs for circuit breaker events

**Problem:** Fallback not working
- **Solution:** Verify fallback URI is correct in gateway routes
- **Solution:** Check FallBackController exists and is accessible
- **Solution:** Verify circuit breaker name matches configuration

### Docker Issues

**Problem:** `docker-compose up` fails
- **Solution:** Ensure Docker Desktop is running
- **Solution:** Check if required ports are available
- **Solution:** Verify `docker-compose.yml` syntax
- **Solution:** Check Docker logs: `docker-compose logs`

**Problem:** Services can't connect to each other
- **Solution:** Verify all services are on the same Docker network
- **Solution:** Check service names match in configuration
- **Solution:** Verify environment variables are set correctly
- **Solution:** Check container logs for connection errors

---

## 📚 Summary

Section 9 is a **fully containerized, production-ready microservices architecture** with:
- ✅ **Complete Docker Deployment** (All services in containers)
- ✅ **Service Discovery** (Eureka in Docker)
- ✅ **API Gateway** (Spring Cloud Gateway in Docker)
- ✅ **Centralized Configuration** (Config Server in Docker)
- ✅ **Multi-Environment Support**
- ✅ **Inter-Service Communication** (Feign)
- ✅ **Load Balancing** (Multiple service instances)
- ✅ **Circuit Breaker Pattern** (Resilience4j)
- ✅ **Fault Tolerance** (Fallback mechanisms)
- ✅ **Health Checks** (Automatic startup ordering)
- ✅ **Docker Compose Orchestration**
- ✅ **High Availability** (Multiple instances + Circuit Breaker)

This architecture demonstrates **true cloud-native deployment practices** with complete containerization, load balancing, circuit breaker protection, and orchestration, making it ideal for production environments requiring high resilience.

---

## 🎓 Learning Points

1. **Circuit Breaker Pattern:** Learn how to implement fault tolerance
2. **Resilience4j:** Understand circuit breaker configuration and usage
3. **Fallback Mechanisms:** Implement graceful degradation
4. **Fault Tolerance:** Build resilient microservices
5. **Complete Docker Deployment:** Containerize entire architecture
6. **Docker Compose Orchestration:** Manage multi-container applications
7. **Load Balancing:** Distribute load across instances
8. **Service Dependencies:** Manage complex service startup order
9. **Production Deployment:** Prepare applications for production
10. **Cloud-Native Architecture:** Build resilient cloud-native microservices

---

## 🔗 Related Sections

- **Section 8:** Similar architecture but without Circuit Breaker
- **Section 10+:** May include additional features like messaging, monitoring, etc.

