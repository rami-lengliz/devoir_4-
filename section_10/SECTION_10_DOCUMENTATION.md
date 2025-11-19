# Section 10 - Spring Cloud Microservices with Circuit Breaker Pattern (Chanteur & Hiphop)

## 📋 Overview

Section 10 demonstrates a **fully containerized Spring Cloud microservices architecture** with **Circuit Breaker Pattern** using Resilience4j. This section uses **Chanteur** and **Hiphop** naming conventions. All services run in Docker containers with load balancing and circuit breaker protection.

---

## 🏗️ Architecture Components

### 1. **Eureka Server** (Service Discovery) - **Docker Container**
- **Port:** 8761
- **Container Name:** `eurekaserver`
- **Purpose:** Service registry and discovery server
- **Function:** All microservices register themselves with Eureka and discover other services
- **Configuration:** Standalone mode (doesn't register with itself)
- **Health Check:** Enabled with wget-based health check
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
- **Health Check:** Enabled with wget-based health check
- **Docker:** Runs in its own container
- **Note:** RabbitMQ health check and Spring Cloud Bus are disabled

### 3. **API Gateway** (Spring Cloud Gateway) - **Docker Container**
- **Port:** 7073
- **Container Name:** `gatewayserver`
- **Purpose:** Single entry point for all client requests
- **Routes:**
  - `/api/hiphops/**` → Routes to `HIPHOP-MICROSERVICE` (load balanced)
  - `/api/chanteurs/**` → Routes to `CHANTEUR` service with **Circuit Breaker** protection
- **Circuit Breaker:**
  - **Name:** `chanteurCircuitBreaker`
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
- **Container Name:** `chanteurs-ms`
- **Service Name:** `chanteur` (registered in Eureka as `CHANTEUR`)
- **Database:** H2 in-memory database (`chanteursdb`)
- **Purpose:** Manages chanteur entities
- **Features:**
  - REST API for chanteur operations
  - Uses Feign Client with **Circuit Breaker** to call other microservices
  - **Config Server:** Enabled (fetches configuration from Config Server)
  - **Eureka:** Enabled (registers with service discovery)
  - **Circuit Breaker:** Enabled via Resilience4j
- **Docker:** Runs in its own container
- **Dependencies:** Waits for Eureka, Config Server, and hiphops-ms to be healthy

### 5. **Hiphop Microservice** (Metadata Service) - **Docker Container (2 Instances)**
- **Instance 1:**
  - **Port:** 7070 (mapped from container port 7070)
  - **Container Name:** `hiphops-ms`
- **Instance 2:**
  - **Port:** 7074 (mapped from container port 7070)
  - **Container Name:** `hiphops-ms2`
- **Service Name:** `hiphop-microservice` (registered as `HIPHOP-MICROSERVICE`)
- **Database:** H2 in-memory database (`hiphopdb`)
- **Purpose:** Manages hiphop/metadata information
- **Features:**
  - REST API for hiphop metadata
  - **Config Server:** Enabled - Fetches configuration from Config Server
  - **Eureka:** Enabled (registers with service discovery)
  - **Load Balancing:** Two instances for high availability and load distribution
  - **Docker:** Both instances run in separate containers
  - **Dependencies:** Both wait for Eureka and Config Server to be healthy

---

## 🐳 Docker Compose Architecture

### Complete Container Orchestration

Section 10 uses Docker Compose to orchestrate **6 containers**:

```yaml
services:
  1. eurekaserver      → Eureka Server (Port 8761)
  2. configserver      → Config Server (Port 9999)
  3. hiphops-ms        → Hiphop Microservice Instance 1 (Port 7070)
  4. hiphops-ms2       → Hiphop Microservice Instance 2 (Port 7074)
  5. gatewayserver     → API Gateway (Port 7073)
  6. chanteurs-ms      → Chanteur Service (Port 7071)
```

### Service Dependencies

```
eurekaserver (no dependencies)
    ↓
configserver (depends on: eurekaserver)
    ↓
hiphops-ms (depends on: eurekaserver, configserver)
hiphops-ms2 (depends on: eurekaserver, configserver)
    ↓
gatewayserver (depends on: eurekaserver)
    ↓
chanteurs-ms (depends on: eurekaserver, configserver, hiphops-ms)
```

### Health Checks

All services use **wget-based health checks** with the following configuration:
- **Interval:** 10 seconds
- **Timeout:** 5 seconds
- **Retries:** 5
- **Start Period:** 30-40 seconds (allows services to fully start)

---

## ⚙️ Configuration Management

### Config Server Setup

The Config Server fetches configuration from a Git repository:
- **Repository:** https://github.com/moetezhamemi/config-repo.git
- **Branch:** main
- **Clone on Start:** Enabled

### Configuration Files

Each microservice can have multiple profile-specific configurations:
- `chanteur.yml` / `chanteur-prod.yml` / `chanteur-qa.yml`
- `hiphop-microservice.yml` / `hiphop-microservice-prod.yml` / `hiphop-microservice-qa.yml`

### Environment Variables

Services use environment variables for flexible configuration:
- `DISCOVERY_SERVICE_URL` - Eureka Server URL (default: `http://localhost:8761/eureka`)
- `CONFIG_SERVICE_URL` - Config Server URL (default: `http://localhost:9999`)

---

## 🔄 Request Flow

### Example: Get Chanteur by ID (With Circuit Breaker)

```
1. Client Request
   ↓
   GET http://localhost:7073/api/chanteurs/1
   
2. API Gateway Container (Port 7073)
   ↓
   Routes to: lb://CHANTEUR (with Circuit Breaker protection)
   
3. Circuit Breaker Check
   ↓
   - If circuit is CLOSED: Forward to service
   - If circuit is OPEN: Forward to /contactAdmin fallback
   
4. Chanteur Service Container (Port 7071)
   ↓
   - Retrieves chanteur from H2 database
   - Calls HIPHOP-MICROSERVICE via Feign Client (with Circuit Breaker)
   - Endpoint: /api/hiphops/{description}
   
5. Load Balancer (Eureka)
   ↓
   Routes to one of the two instances:
   - hiphops-ms (Port 7070) OR
   - hiphops-ms2 (Port 7074)
   
6. Hiphop Microservice Container (Selected Instance)
   ↓
   - Retrieves hiphop metadata from H2 database
   - Returns HiphopDto
   
7. Chanteur Service Container (Port 7071)
   ↓
   - Combines data from both sources
   - Returns APIResponseDto
   
8. Response to Client
   ↓
   Complete chanteur information with hiphop metadata
```

### Circuit Breaker States

1. **CLOSED:** Normal operation, requests flow through
2. **OPEN:** Service is failing, requests go to fallback
3. **HALF_OPEN:** Testing if service recovered, limited requests allowed

---

## 🔌 API Endpoints

### Chanteur Service (Port 7071)
- `GET /api/chanteurs/{id}` - Get chanteur by ID with hiphop metadata
- `GET /api/chanteurs/author` - Get author information from Config Server

### Hiphop Microservice (Ports 7070 & 7074)
- `GET /api/hiphops/{description}` - Get hiphop metadata by description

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

### Test 1: Get Chanteur by ID (Main Test)

**Request:**
```
Method: GET
URL: http://localhost:7073/api/chanteurs/1
Headers: None required
Body: None (GET request)
```

**Expected Response:**
```json
{
  "chanteurDto": {
    "id": 1,
    "name": "moetez hamemi",
    "adresse": "tunis",
    "hiphopDesc": "les normal",
    "hiphopName": "normal"
  },
  "hiphopDto": {
    "id": 1,
    "hiphopName": "normal",
    "hiphopDescription": "les normal"
  }
}
```

**Status Code:** `200 OK`

**What This Tests:**
- ✅ API Gateway routing
- ✅ Service discovery (Eureka)
- ✅ Inter-service communication (Feign Client)
- ✅ **Circuit Breaker protection**
- ✅ Load balancing (requests distributed across hiphops-ms and hiphops-ms2)
- ✅ Data aggregation from multiple services
- ✅ Docker container-to-container communication

---

### Test 2: Get Hiphop Metadata by Description (Load Balancing Test)

**Request:**
```
Method: GET
URL: http://localhost:7073/api/hiphops/les%20normal
Headers: None required
Body: None
```

**Expected Response:**
```json
{
  "id": 1,
  "hiphopName": "normal",
  "hiphopDescription": "les normal"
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
URL: http://localhost:7073/api/chanteurs/author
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
1. Stop the `hiphops-ms` and `hiphops-ms2` containers
2. Make multiple requests to: `GET http://localhost:7073/api/chanteurs/1`
3. After failure threshold (50% of 10 calls = 5 failures), circuit opens
4. Subsequent requests should go to fallback

**Request:**
```
Method: GET
URL: http://localhost:7073/api/chanteurs/1
```

**Expected Response (When Circuit is Open):**
```
An error occurred. Please contact the administrator. !
```

**Status Code:** `503 Service Unavailable`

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
URL: http://localhost:7071/api/chanteurs/1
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

### Test 6: Direct Hiphop Service Access - Instance 1

**Request:**
```
Method: GET
URL: http://localhost:7070/api/hiphops/les%20normal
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

### Test 7: Direct Hiphop Service Access - Instance 2

**Request:**
```
Method: GET
URL: http://localhost:7074/api/hiphops/les%20normal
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

**Build Hiphop Microservice (type-microservice):**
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
docker-compose logs -f hiphops-ms
docker-compose logs -f hiphops-ms2
docker-compose logs -f chanteurs-ms
docker-compose logs -f gatewayserver
```

#### Step 4: Verify Services are Running

**Check container status:**
```bash
docker-compose ps
```

All containers should show `healthy` status.

**Verify Eureka Dashboard:**
Open browser: `http://localhost:8761`

You should see:
- **CHANTEUR** (1 instance)
- **HIPHOP-MICROSERVICE** (2 instances)
- **GATEWAYSERVER** (1 instance)

---

## 🔧 Circuit Breaker Configuration

### Gateway Level (Resilience4j)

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

### Service Level (Feign Client)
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

## 🗄️ Database Setup

### H2 In-Memory Databases

Each service uses its own H2 in-memory database:

1. **Chanteur Service:**
   - **Database:** `chanteursdb`
   - **Initial Data:** Created via `CommandLineRunner` in `ChanteurController`
   - **Data:** One chanteur with ID=1, name="moetez hamemi", adresse="tunis", hiphopDesc="les normal"

2. **Hiphop Microservice:**
   - **Database:** `hiphopdb`
   - **Initial Data:** Created via `CommandLineRunner` in `HiphopController`
   - **Data:** One hiphop with ID=1, hiphopName="normal", hiphopDescription="les normal"

**Note:** Data is recreated on each container restart since databases are in-memory.

---

## 🔍 Key Differences from Section 9

1. **Naming Convention:**
   - Section 9: `clients` and `types`
   - Section 10: `chanteurs` and `hiphops`

2. **Service Names:**
   - Section 9: `client` and `type-microservice`
   - Section 10: `chanteur` and `hiphop-microservice`

3. **Endpoints:**
   - Section 9: `/api/clients/**` and `/api/types/**`
   - Section 10: `/api/chanteurs/**` and `/api/hiphops/**`

4. **DTOs:**
   - Section 9: `ClientDto` and `TypeDto`
   - Section 10: `ChanteurDto` and `HiphopDto`

---

## ⚠️ Troubleshooting

### Issue: Circuit Breaker Always Open

**Symptoms:** All requests return fallback message

**Solutions:**
1. Check if `hiphops-ms` and `hiphops-ms2` containers are running: `docker-compose ps`
2. Verify services are registered in Eureka: `http://localhost:8761`
3. Check service logs: `docker-compose logs hiphops-ms`
4. Wait for circuit breaker to reset (10 seconds after failures stop)

### Issue: 503 Service Unavailable

**Symptoms:** Gateway returns 503 errors

**Solutions:**
1. Verify Eureka Server is running: `docker-compose ps eurekaserver`
2. Check if services are registered: `http://localhost:8761`
3. Verify service names match in gateway routes (uppercase)
4. Check container health: `docker-compose ps`

### Issue: Config Server Connection Failed

**Symptoms:** Services can't fetch configuration

**Solutions:**
1. Verify Config Server is healthy: `docker-compose ps configserver`
2. Check Config Server logs: `docker-compose logs configserver`
3. Verify Git repository is accessible
4. Check environment variable `CONFIG_SERVICE_URL`

### Issue: Health Checks Failing

**Symptoms:** Containers show as unhealthy

**Solutions:**
1. Wait longer for services to start (start_period is 30-40 seconds)
2. Check if services are actually running: `docker-compose logs [service-name]`
3. Verify actuator endpoints are enabled
4. Check if wget is available in containers (should be in eclipse-temurin image)

---

## 📝 Summary

Section 10 demonstrates:
- ✅ **Full Docker containerization** of all microservices
- ✅ **Service Discovery** with Eureka
- ✅ **Centralized Configuration** with Config Server
- ✅ **API Gateway** with routing and load balancing
- ✅ **Circuit Breaker Pattern** for fault tolerance
- ✅ **Load Balancing** across multiple service instances
- ✅ **Health Checks** for container orchestration
- ✅ **Inter-service Communication** via Feign Client
- ✅ **Chanteur and Hiphop** naming conventions

All services are production-ready with proper error handling, resilience patterns, and container orchestration.

