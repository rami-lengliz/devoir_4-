# Section 9 - Correct Test URLs

## ✅ Working Endpoints

### **Via API Gateway (Port 7073) - RECOMMENDED**

#### 1. Get Client by ID (Main Test - With Circuit Breaker)
```
GET http://localhost:7073/api/clients/1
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
- ✅ Load balancing
- ✅ Data aggregation from multiple services

---

#### 2. Get Type Metadata by Description (Load Balancing Test)
```
GET http://localhost:7073/api/types/les%20normal
```
**Note:** Use URL encoding for spaces: `les%20normal` or `les normal` in browser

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
- ✅ Round-robin load distribution

---

#### 3. Get Author Information
```
GET http://localhost:7073/api/clients/author
```

**Expected Response:**
```
[Author Name] [Author Email]
```

**Status Code:** `200 OK`

**What This Tests:**
- ✅ Config Server integration
- ✅ Configuration property injection
- ✅ Configuration endpoint exposure

---

#### 4. Circuit Breaker Fallback (When Service is Down)
```
GET http://localhost:7073/api/clients/1
```

**To Test Circuit Breaker:**
1. Stop `chanteurs-ms` and `chanteurs-ms2` containers
2. Make 5+ requests to trigger circuit breaker
3. Circuit opens after 50% failure rate
4. Subsequent requests go to fallback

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

### **Direct Service Access (Bypass Gateway)**

#### Chanteur Service (Port 7071)
```
GET http://localhost:7071/api/clients/1
GET http://localhost:7071/api/clients/author
```

#### Chanteur Microservice - Instance 1 (Port 7070)
```
GET http://localhost:7070/api/types/les%20normal
```

#### Chanteur Microservice - Instance 2 (Port 7074)
```
GET http://localhost:7074/api/types/les%20normal
```

---

## ❌ Endpoints That DON'T Exist

These endpoints will return **404 Not Found**:
- ❌ `http://localhost:7073/api/chanteurs/id/1`
- ❌ `http://localhost:7073/api/chanteurs/description/les%20normal`
- ❌ `http://localhost:7071/api/chanteurs/id/1`
- ❌ `http://localhost:7070/api/chanteurs/description/les%20normal`

**Reason:** Section 9 uses `/api/clients` and `/api/types` endpoints, not `/api/chanteurs`.

---

## 📋 Quick Test Checklist

### Test 1: Main Endpoint via Gateway
- [ ] `GET http://localhost:7073/api/clients/1` → **200 OK**

### Test 2: Metadata Endpoint via Gateway (Load Balancing)
- [ ] `GET http://localhost:7073/api/types/les%20normal` → **200 OK**

### Test 3: Author Endpoint
- [ ] `GET http://localhost:7073/api/clients/author` → **200 OK**

### Test 4: Circuit Breaker Test
- [ ] Stop metadata service containers
- [ ] Make 5+ requests to `/api/clients/1`
- [ ] Verify fallback response → **200 OK** (fallback message)

### Test 5: Direct Service Access
- [ ] `GET http://localhost:7071/api/clients/1` → **200 OK**

### Test 6: Direct Metadata Service - Instance 1
- [ ] `GET http://localhost:7070/api/types/les%20normal` → **200 OK**

### Test 7: Direct Metadata Service - Instance 2
- [ ] `GET http://localhost:7074/api/types/les%20normal` → **200 OK**

---

## 🔍 URL Encoding Notes

When using the type endpoint, spaces need to be URL-encoded:
- **Browser:** `http://localhost:7073/api/types/les normal` (browser handles encoding)
- **Postman/curl:** `http://localhost:7073/api/types/les%20normal` (manual encoding)
- **Alternative:** `http://localhost:7073/api/types/les+normal` (using + instead of %20)

---

## 🎯 Summary

**Correct Base Paths:**
- `/api/clients` - Client/Chanteur service endpoints
- `/api/types` - Type/Metadata service endpoints

**Available Endpoints:**
1. `/api/clients/{id}` - Get client by ID (with Circuit Breaker)
2. `/api/clients/author` - Get author information
3. `/api/types/{description}` - Get type metadata by description

**Gateway Port:** `7073`
**Direct Service Ports:** `7070`, `7071`, `7074`

**Circuit Breaker:**
- Protects `/api/clients/**` routes
- Fallback: `/contactAdmin`
- Configuration: 50% failure rate, 10 second wait time

---

## ⚠️ Important Notes

1. **Section 9 uses different endpoints than Section 8:**
   - Section 8: `/api/chanteurs/id/{id}` and `/api/chanteurs/description/{description}`
   - Section 9: `/api/clients/{id}` and `/api/types/{description}`

2. **Circuit Breaker is active** on `/api/clients/**` routes

3. **Load Balancing** works on `/api/types/**` routes (2 instances)

4. **Fallback mechanism** activates when circuit breaker opens

