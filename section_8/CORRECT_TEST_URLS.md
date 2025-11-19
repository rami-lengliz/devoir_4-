# Section 8 - Correct Test URLs

## ✅ Working Endpoints

### **Via API Gateway (Port 7073) - RECOMMENDED**

#### 1. Get Chanteur by ID (Main Test)
```
GET http://localhost:7073/api/chanteurs/id/1
```
**Expected Response:**
```json
{
  "chanteurDto": {
    "id": 1,
    "name": "rami lengliz",
    "adresse": "tunis",
    "chanteurDesc": "les normal",
    "chanteurName": "normal"
  },
  "hiphopDto": {
    "id": 1,
    "hiphopName": "normal",
    "hiphopDescription": "les normal"
  }
}
```

#### 2. Get Chanteur Metadata by Description (Load Balancing Test)
```
GET http://localhost:7073/api/chanteurs/description/les%20normal
```
**Note:** Use URL encoding for spaces: `les%20normal` or `les normal` in browser
**Expected Response:**
```json
{
  "id": 1,
  "chanteurName": "normal",
  "chanteurDescription": "les normal"
}
```

#### 3. Get Build Version
```
GET http://localhost:7073/api/chanteurs/version
```
**Expected Response:** `2.0`

#### 4. Get Author Information
```
GET http://localhost:7073/api/chanteurs/author
```
**Expected Response:** `HIPHOP PROD hiphop_PROD@gmail.com`

---

### **Direct Service Access (Bypass Gateway)**

#### Chanteur Service (Port 7071)
```
GET http://localhost:7071/api/chanteurs/id/1
```

#### Chanteur Microservice - Instance 1 (Port 7070)
```
GET http://localhost:7070/api/chanteurs/description/les%20normal
GET http://localhost:7070/api/chanteurs/version
GET http://localhost:7070/api/chanteurs/author
```

#### Chanteur Microservice - Instance 2 (Port 7074)
```
GET http://localhost:7074/api/chanteurs/description/les%20normal
GET http://localhost:7074/api/chanteurs/version
GET http://localhost:7074/api/chanteurs/author
```

---

## ❌ Endpoints That DON'T Exist

These endpoints will return **404 Not Found**:
- ❌ `http://localhost:7073/chanteur/all`
- ❌ `http://localhost:7071/chanteur/all`
- ❌ `http://localhost:7070/chanteur/all`
- ❌ `http://localhost:7074/chanteur/all`
- ❌ `http://localhost:7073/CHANTEUR-MICROSERVICE/chanteur/all`

**Reason:** There is no `/chanteur/all` endpoint. The correct path is `/api/chanteurs/id/{id}` or `/api/chanteurs/description/{description}`.

---

## 📋 Quick Test Checklist

### Test 1: Main Endpoint via Gateway
- [ ] `GET http://localhost:7073/api/chanteurs/id/1` → **200 OK**

### Test 2: Metadata Endpoint via Gateway (Load Balancing)
- [ ] `GET http://localhost:7073/api/chanteurs/description/les%20normal` → **200 OK**

### Test 3: Version Endpoint
- [ ] `GET http://localhost:7073/api/chanteurs/version` → **200 OK** (returns "2.0")

### Test 4: Author Endpoint
- [ ] `GET http://localhost:7073/api/chanteurs/author` → **200 OK**

### Test 5: Direct Service Access
- [ ] `GET http://localhost:7071/api/chanteurs/id/1` → **200 OK**

### Test 6: Direct Metadata Service - Instance 1
- [ ] `GET http://localhost:7070/api/chanteurs/description/les%20normal` → **200 OK**

### Test 7: Direct Metadata Service - Instance 2
- [ ] `GET http://localhost:7074/api/chanteurs/description/les%20normal` → **200 OK**

---

## 🔍 URL Encoding Notes

When using the description endpoint, spaces need to be URL-encoded:
- **Browser:** `http://localhost:7073/api/chanteurs/description/les normal` (browser handles encoding)
- **Postman/curl:** `http://localhost:7073/api/chanteurs/description/les%20normal` (manual encoding)
- **Alternative:** `http://localhost:7073/api/chanteurs/description/les+normal` (using + instead of %20)

---

## 🎯 Summary

**Correct Base Path:** `/api/chanteurs`

**Available Endpoints:**
1. `/api/chanteurs/id/{id}` - Get chanteur by ID
2. `/api/chanteurs/description/{description}` - Get chanteur metadata
3. `/api/chanteurs/version` - Get build version
4. `/api/chanteurs/author` - Get author information

**Gateway Port:** `7073`
**Direct Service Ports:** `7070`, `7071`, `7074`

