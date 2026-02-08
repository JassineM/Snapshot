# Grade Calculation Service - Quick Reference 📖

## Service Details
```
Name:       grade-calculation
Port:       8084
BaseURL:    http://grade-calculation:8084
Health:     GET /api/v1/calculation/health
Docs:       http://localhost:8084/swagger-ui/index.html
OpenAPI:    http://localhost:8084/api-docs
```

## Endpoints Summary

| Endpoint | Method | Purpose | Status |
|----------|--------|---------|--------|
| `/api/v1/calculation/health` | GET | Service Health | ✅ Ready |
| `/api/v1/calculation/architecture` | POST | Bachelor Grade Calc | ✅ Ready |
| `/api/v1/calculation/suchttherapie` | POST | Master Grade Calc | ✅ Ready |
| `/api/v1/calculation/simulate` | POST | GPA Simulation | ✅ Ready |
| `/api/v1/calculation/student/{id}` | GET | Student Transcript | 🚧 TODO |

## Request Format

### POST /api/v1/calculation/architecture

```bash
curl -X POST http://grade-calculation:8084/api/v1/calculation/architecture \
  -H "Content-Type: application/json" \
  -d '[
    {
      "moduleName": "Module Name",
      "note": 2.5,
      "gewichtung": 1.5,
      "isMasterThesis": false,
      "description": "Optional"
    }
  ]'
```

### POST /api/v1/calculation/suchttherapie

```bash
curl -X POST http://grade-calculation:8084/api/v1/calculation/suchttherapie \
  -H "Content-Type: application/json" \
  -d '[
    {
      "moduleName": "Regular Module",
      "note": 1.5,
      "gewichtung": 1.0,
      "isMasterThesis": false
    },
    {
      "moduleName": "Master Thesis",
      "note": 1.0,
      "gewichtung": 1.0,
      "isMasterThesis": true
    }
  ]'
```

## Response Format

```json
{
  "gesamtNote": 1.83,
  "zeugnisNote": 1.8,
  "program": "Architecture (Bachelor)",
  "moduleCount": 2,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:23:31.162563",
  "traceId": "e75e80c4-ea9e-4db8-90a6-11babc96fb42"
}
```

## Input Validation Rules

| Field | Type | Required | Rules |
|-------|------|----------|-------|
| `moduleName` | String | Yes | 1-255 chars |
| `note` | Double | Yes | 1.0 - 5.0 |
| `gewichtung` | Double | Yes | > 0.0 |
| `isMasterThesis` | Boolean | Yes | true or false |
| `description` | String | No | max 500 chars |

## Error Response

```json
{
  "timestamp": "2026-01-23T14:23:31.162563",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/calculation/architecture",
  "traceId": "error-trace-id",
  "fieldErrors": [
    {
      "field": "note",
      "rejectedValue": 6.0,
      "message": "Note muss zwischen 1.0 und 5.0 liegen"
    }
  ]
}
```

## Grade Calculation Formulas

### Architecture (Bachelor)
```
Gesamtnote = Sum(Note × Gewichtung) / Sum(Gewichtungen)
Zeugnisnote = floor(Gesamtnote × 10) / 10
```

**Example:**
```
Modules: 2.0 (weight 2) + 1.5 (weight 1)
Calc: (2.0×2 + 1.5×1) / (2+1) = 5.5/3 = 1.833
Rounded: floor(1.833 × 10) / 10 = 1.8
```

### Suchttherapie (Master)
```
Gesamtnote = (Sum(Note × Gewichtung) + 3×Thesis) / (Sum(Gewichtungen) + 3)
Zeugnisnote = floor(Gesamtnote × 10) / 10
```

**Example:**
```
Modules: 1.5 (weight 1) + Thesis 1.0 (3x weighted)
Calc: (1.5×1 + 3×1.0) / (1+3) = 4.5/4 = 1.125
Rounded: floor(1.125 × 10) / 10 = 1.1
```

## HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | Success ✅ |
| 400 | Bad Request (validation error) |
| 404 | Not Found |
| 500 | Server Error |
| 503 | Service Unavailable |

## Gateway Configuration Example

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: grade-calculation
          uri: http://grade-calculation:8084
          predicates:
            - Path=/grade-calculation/**
          filters:
            - StripPrefix=1
            - AddRequestHeader=X-Trace-Id, {uuid}
```

## Testing via cURL

```bash
# Health Check
curl http://grade-calculation:8084/api/v1/calculation/health

# Architecture Grade
curl -X POST http://grade-calculation:8084/api/v1/calculation/architecture \
  -H "Content-Type: application/json" \
  -d '[{"moduleName":"Test","note":2.0,"gewichtung":1.0,"isMasterThesis":false}]'

# Suchttherapie Grade
curl -X POST http://grade-calculation:8084/api/v1/calculation/suchttherapie \
  -H "Content-Type: application/json" \
  -d '[
    {"moduleName":"M1","note":1.5,"gewichtung":1.0,"isMasterThesis":false},
    {"moduleName":"Thesis","note":1.0,"gewichtung":1.0,"isMasterThesis":true}
  ]'

# Simulation
curl -X POST http://grade-calculation:8084/api/v1/calculation/simulate \
  -H "Content-Type: application/json" \
  -d '[{"moduleName":"Sim","note":1.0,"gewichtung":1.0,"isMasterThesis":false}]'
```

## Key Points for Gateway Team

✅ **Ready to integrate**
- Service is stable and production-ready
- All POST endpoints validate input
- Returns consistent error format
- Includes TraceId for debugging
- Health check available for monitoring

⚠️ **Things to remember**
- Note validation: 1.0 - 5.0 (German grading scale)
- Gewichtung must be > 0
- For Suchttherapie: need at least one module with isMasterThesis=true
- Student endpoint not yet implemented

🔧 **Integration tips**
- Strip `/grade-calculation` prefix in Gateway
- Add X-Trace-Id header propagation
- Set 30s timeout
- Use health endpoint for liveness probe
- Enable circuit breaker

## Common Issues & Solutions

| Problem | Solution |
|---------|----------|
| 400 Bad Request | Check note is 1.0-5.0, gewichtung > 0 |
| Connection refused | Check if service is running on port 8084 |
| Timeout | Increase timeout to 30s, check network |
| Empty response | Add Content-Type: application/json header |
| Missing traceId | It's auto-generated if not provided |

## Files in Documentation

- `README.md` - Full service documentation
- `GATEWAY_INTEGRATION_GUIDE.md` - Detailed integration guide
- `grade-calculationSwagger-extended.json` - Extended OpenAPI spec
- `grade-calculationSwagger.json` - Standard OpenAPI spec

---

📍 **For Questions:** Check the full documentation or ask the dev team with a TraceId  
🔗 **Swagger UI:** http://localhost:8084/swagger-ui/index.html  
📊 **OpenAPI Spec:** http://localhost:8084/api-docs
