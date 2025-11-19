# Section 10 - Correct API Endpoints

## ⚠️ Important Notes

1. **NO `/all` endpoints exist** - The controllers don't have endpoints to list all items
2. **Circuit Breaker is active** - The gateway has a circuit breaker for `/api/chanteurs/**` routes
3. **Service names** - Services are registered in Eureka with uppercase names

---

## ✅ Working Endpoints

### Direct Access (Bypassing Gateway)

#### Chanteur Microservice (Port 7071)
- ✅ `GET http://localhost:7071/api/chanteurs/{id}` - Get chanteur by ID
  - Example: `http://localhost:7071/api/chanteurs/1`
- ✅ `GET http://localhost:7071/api/chanteurs/author` - Get author info

#### Hiphop Microservice (Port 7070)
- ✅ `GET http://localhost:7070/api/hiphops/{description}` - Get hiphop by description
  - Example: `http://localhost:7070/api/hiphops/les%20normal`
  - **Note:** Use URL encoding for spaces: `les normal` → `les%20normal`

---

### Through Gateway (Port 7073)

#### Hiphop Routes (No Circuit Breaker)
- ✅ `GET http://localhost:7073/api/hiphops/{description}`
  - Example: `http://localhost:7073/api/hiphops/les%20normal`

#### Chanteur Routes (With Circuit Breaker)
- ⚠️ `GET http://localhost:7073/api/chanteurs/{id}` - **Currently triggering circuit breaker**
  - Example: `http://localhost:7073/api/chanteurs/1`
  - **Issue:** Returns "An error occurred. Please contact the administrator. !"
  - **Cause:** Gateway circuit breaker is being triggered

---

## ❌ Endpoints That DON'T Exist

These endpoints will return 404 or 500 errors:

- ❌ `GET /api/chanteurs/all` - **Does not exist**
- ❌ `GET /api/hiphops/all` - **Does not exist**
- ❌ `GET /api/hiphops/description/{description}` - **Wrong path** (should be `/api/hiphops/{description}`)

---

## 🔧 How to Fix the Circuit Breaker Issue

The circuit breaker is triggering when accessing `/api/chanteurs/{id}` through the gateway. This could be because:

1. **Service Discovery Issue**: The gateway can't find the `CHANTEUR` service in Eureka
2. **Service Error**: The chanteur service is having issues when processing requests

### Check Service Registration

1. Open Eureka Dashboard: http://localhost:8761
2. Verify that `CHANTEUR` service is registered
3. Verify that `HIPHOP-MICROSERVICE` service is registered

### Check Logs

Run these commands to check the logs:

```powershell
# Check gateway logs
docker-compose logs gatewayserver --tail 50

# Check chanteur service logs
docker-compose logs chanteurs-ms --tail 50

# Check hiphop service logs
docker-compose logs hiphops-ms --tail 50
```

---

## 📝 Test URLs Summary

### Working URLs (Direct Access)
- `http://localhost:7071/api/chanteurs/1` ✅
- `http://localhost:7070/api/hiphops/les%20normal` ✅

### Working URLs (Through Gateway)
- `http://localhost:7073/api/hiphops/les%20normal` ✅

### Not Working (Circuit Breaker)
- `http://localhost:7073/api/chanteurs/1` ⚠️ (Returns fallback message)

---

## 🎯 Next Steps

1. **Check Eureka Dashboard** to verify service registration
2. **Check logs** to see why the circuit breaker is triggering
3. **Test direct access** to chanteur service (port 7071) - this works
4. **Test gateway access** to hiphop service (port 7073) - this should work

The main issue is the circuit breaker triggering for chanteur routes through the gateway. The direct access works fine, which means the service itself is functioning correctly.

