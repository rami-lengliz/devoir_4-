# Section 10 - Correct Test URLs

## ✅ Working Endpoints

All endpoints are now working correctly. Use these URLs for testing:

### Via API Gateway (Port 7073)

#### 1. Get Chanteur by ID
```
GET http://localhost:7073/api/chanteurs/1
```
**Expected Response:** `200 OK`
```json
{
  "chanteurDto": {
    "id": 1,
    "name": "moetez hamemi",
    "hiphopDesc": "les normal",
    "hiphopName": "normal",
    "adresse": "tunis"
  },
  "hiphopDto": {
    "id": 1,
    "hiphopName": "normal",
    "hiphopDescription": "les normal"
  }
}
```

#### 2. Get Author Information
```
GET http://localhost:7073/api/chanteurs/author
```
**Expected Response:** `200 OK`
```
null null
```
*Note: Returns "null null" because Config Server configuration values are not set. The endpoint works correctly.*

#### 3. Get Hiphop Metadata by Description
```
GET http://localhost:7073/api/hiphops/les%20normal
```
**Expected Response:** `200 OK`
```json
{
  "id": 1,
  "hiphopName": "normal",
  "hiphopDescription": "les normal"
}
```

**Alternative (with + instead of %20):**
```
GET http://localhost:7073/api/hiphops/les+normal
```

---

### Direct Service Access (Bypass Gateway)

#### Chanteur Service (Port 7071)
```
GET http://localhost:7071/api/chanteurs/1
GET http://localhost:7071/api/chanteurs/author
```

#### Hiphop Microservice - Instance 1 (Port 7070)
```
GET http://localhost:7070/api/hiphops/les%20normal
```

#### Hiphop Microservice - Instance 2 (Port 7074)
```
GET http://localhost:7074/api/hiphops/les%20normal
```

---

## 🔍 Troubleshooting

### If you get 404 errors:

1. **Wait for services to fully start:**
   - Check container status: `docker-compose ps`
   - All containers should show `Up` or `healthy`
   - Wait at least 30-40 seconds after starting

2. **Verify services are registered in Eureka:**
   - Open: `http://localhost:8761`
   - You should see:
     - **CHANTEUR** (1 instance)
     - **HIPHOP-MICROSERVICE** (2 instances)
     - **GATEWAYSERVER** (1 instance)

3. **Check gateway routes:**
   - Open: `http://localhost:7073/actuator/gateway/routes`
   - You should see 2 routes configured

4. **Restart gateway if needed:**
   ```bash
   docker-compose restart gatewayserver
   ```

5. **Verify URL format:**
   - Use exact paths: `/api/chanteurs/1` (not `/chanteurs/1`)
   - Use URL encoding for spaces: `les%20normal` or `les+normal`
   - Gateway port is `7073`

---

## 📝 Postman Collection

### Collection Variables
- `base_url`: `http://localhost:7073`
- `chanteur_service`: `http://localhost:7071`
- `hiphop_service_1`: `http://localhost:7070`
- `hiphop_service_2`: `http://localhost:7074`

### Test Requests

1. **Get Chanteur by ID**
   - Method: `GET`
   - URL: `{{base_url}}/api/chanteurs/1`

2. **Get Author Info**
   - Method: `GET`
   - URL: `{{base_url}}/api/chanteurs/author`

3. **Get Hiphop Metadata**
   - Method: `GET`
   - URL: `{{base_url}}/api/hiphops/les%20normal`

---

## ⚠️ Common Issues

### Issue: 404 Not Found
**Cause:** Services not fully started or not registered in Eureka
**Solution:** Wait 30-40 seconds after `docker-compose up`, then verify in Eureka dashboard

### Issue: 503 Service Unavailable
**Cause:** Circuit Breaker is open or service is down
**Solution:** Check service logs: `docker-compose logs chanteurs-ms`

### Issue: "null null" for author endpoint
**Cause:** Config Server configuration values not set
**Solution:** This is expected if config values aren't configured. The endpoint still works.

---

## ✅ Current Status

All endpoints are **WORKING** as of the last test:
- ✅ `/api/chanteurs/1` → 200 OK
- ✅ `/api/chanteurs/author` → 200 OK  
- ✅ `/api/hiphops/les%20normal` → 200 OK

If you're still getting 404 errors, please:
1. Wait 30-40 seconds after starting services
2. Verify services in Eureka: `http://localhost:8761`
3. Try the direct service URLs first to isolate the issue

