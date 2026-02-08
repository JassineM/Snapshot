# Grade Calculation Service 📊

## Service-Übersicht

Der **Grade Calculation Service** ist ein Spring Boot Microservice, der Notenberechnungen für zwei Studiengänge durchführt:
- **Architektur (Bachelor)**: Gewichteter Durchschnitt
- **Suchttherapie (Master)**: Gewichteter Durchschnitt mit 3x-Gewichtung der Master-Thesis

## 🚀 Quick Start

### Verbindungsdetails
| Parameter | Wert |
|-----------|------|
| **Service Name** | `grade-calculation` |
| **Port** | `8084` |
| **Development URL** | `http://localhost:8084` |
| **Docker Network** | `http://grade-calculation:8084` |
| **Via API Gateway** | `http://api-gateway:8080/grade-calculation` |

### Health Check
```bash
curl -s http://localhost:8084/api/v1/calculation/health
# Output: "Grade Calculation Service is up and running"
```

### Swagger UI
- **UI**: http://localhost:8084/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8084/api-docs

## 📡 API Endpoints

### 1️⃣ Architektur-Berechnung

**Endpoint:** `POST /api/v1/calculation/architecture`

**Beschreibung:** Berechnet Noten für den Architektur-Studiengang (Bachelor)

**Request-Body:**
```json
[
  {
    "moduleName": "Entwurf 1",
    "note": 2.0,
    "gewichtung": 2.0,
    "isMasterThesis": false
  },
  {
    "moduleName": "Konstruktion 1",
    "note": 1.5,
    "gewichtung": 1.5,
    "isMasterThesis": false
  }
]
```

**Response (200 OK):**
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

**Berechnungsformel:**
```
Gesamtnote = Sum(Note × Gewichtung) / Sum(Gewichtungen)
Zeugnisnote = floor(Gesamtnote × 10) / 10
```

**cURL-Beispiel:**
```bash
curl -X POST http://localhost:8084/api/v1/calculation/architecture \
  -H "Content-Type: application/json" \
  -H "X-Trace-Id: my-trace-123" \
  -d '[
    {"moduleName": "Entwurf 1", "note": 2.0, "gewichtung": 2.0, "isMasterThesis": false},
    {"moduleName": "Konstruktion 1", "note": 1.5, "gewichtung": 1.5, "isMasterThesis": false}
  ]'
```

### 2️⃣ Suchttherapie-Berechnung

**Endpoint:** `POST /api/v1/calculation/suchttherapie`

**Beschreibung:** Berechnet Noten für den Suchttherapie-Studiengang (Master) mit **3x-Gewichtung der Thesis**

**Request-Body:**
```json
[
  {
    "moduleName": "Beratung und Therapie",
    "note": 1.5,
    "gewichtung": 1.0,
    "isMasterThesis": false
  },
  {
    "moduleName": "Master Thesis",
    "note": 1.0,
    "gewichtung": 1.0,
    "isMasterThesis": true,
    "description": "Abschlussarbeit zum Thema Suchtberatung"
  }
]
```

**Response (200 OK):**
```json
{
  "gesamtNote": 1.125,
  "zeugnisNote": 1.1,
  "program": "Suchttherapie (Master)",
  "moduleCount": 2,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:23:38.352367",
  "traceId": "c94226ca-b39d-48e0-bec4-fab79ee0d7f5"
}
```

**Berechnungsformel:**
```
Gesamtnote = (Sum(Note × Gewichtung) + 3×ThesisNote) / (Sum(Gewichtungen) + 3)
Zeugnisnote = floor(Gesamtnote × 10) / 10
```

⚠️ **Wichtig:** Mindestens ein Modul mit `isMasterThesis: true` ist erforderlich!

### 3️⃣ GPA Simulation

**Endpoint:** `POST /api/v1/calculation/simulate`

**Beschreibung:** Ermöglicht hypothetische Notenszenarien mit Auto-Detection des Studiengangs

**Auto-Detection Logik:**
- Wenn `isMasterThesis: true` → **Suchttherapie (Master)**
- Wenn `isMasterThesis: false` → **Architektur (Bachelor)**

**Beispiel: Architektur-Szenario**
```json
[
  {
    "moduleName": "Hypothetisch: Perfekte Entwurfsnote",
    "note": 1.0,
    "gewichtung": 2.0,
    "isMasterThesis": false
  }
]
```

**Response:**
```json
{
  "gesamtNote": 1.0,
  "zeugnisNote": 1.0,
  "program": "Architecture (Bachelor)",
  "moduleCount": 1,
  "status": "SIMULATION",
  "calculatedAt": "2026-01-23T14:23:45.123456",
  "traceId": "sim-12345-67890-abcdef"
}
```

### 4️⃣ Student Transcript (Placeholder)

**Endpoint:** `GET /api/v1/calculation/student/{studentId}`

**Status:** 🚧 **NOCH NICHT IMPLEMENTIERT** 🚧

**Geplante Funktionalität:**
- Ruft Noten eines Studierenden basierend auf StudentId ab
- Requires Integration mit Grade-Capture-Service
- Gibt kompletten Notenspiegel zurück

**Beispiel-Request:**
```bash
curl http://localhost:8084/api/v1/calculation/student/12345
```

**Response (derzeit):**
```json
{
  "gesamtNote": 0,
  "zeugnisNote": 0,
  "program": "",
  "moduleCount": 0,
  "status": "STUDENT_ID_12345_LOOKUP_REQUIRED",
  "calculatedAt": "2026-01-23T14:23:50.000000",
  "traceId": "lookup-12345-67890"
}
```

## 📋 Input-Validierung

### ModuleDTO Anforderungen

| Feld | Typ | Pflicht | Validierung | Beispiel |
|------|-----|---------|-------------|----------|
| `moduleName` | String | ✅ Ja | 1-255 Zeichen | "Entwurf 1" |
| `note` | Double | ✅ Ja | 1.0 - 5.0 | 2.0 |
| `gewichtung` | Double | ✅ Ja | > 0.0 | 2.0 |
| `isMasterThesis` | Boolean | ✅ Ja | true/false | false |
| `description` | String | ❌ Optional | max 500 Zeichen | "Grundlagen des Entwurfs" |

### Fehlerbeispiele

**400 Bad Request - Note außerhalb Bereich:**
```json
{
  "timestamp": "2026-01-23T14:23:31.162563",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid input",
  "path": "/api/v1/calculation/architecture",
  "traceId": "e75e80c4-ea9e-4db8-90a6-11babc96fb42",
  "fieldErrors": [
    {
      "field": "note",
      "rejectedValue": 6.0,
      "message": "Note muss zwischen 1.0 und 5.0 liegen"
    }
  ]
}
```

**400 Bad Request - Ungültige Gewichtung:**
```json
{
  "timestamp": "2026-01-23T14:23:31.162563",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid input",
  "path": "/api/v1/calculation/architecture",
  "traceId": "e75e80c4-ea9e-4db8-90a6-11babc96fb42",
  "fieldErrors": [
    {
      "field": "gewichtung",
      "rejectedValue": 0.0,
      "message": "Gewichtung muss größer als 0 sein"
    }
  ]
}
```

## 🔍 Request Tracking mit TraceId

Alle Requests werden automatisch mit einer eindeutigen **TraceId** gekennzeichnet:

### TraceId im Request
```bash
curl -X POST http://localhost:8084/api/v1/calculation/architecture \
  -H "X-Trace-Id: my-custom-trace-id" \
  -d '[...]'
```

### TraceId in der Response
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

### Logging
Die TraceId wird in allen Logs erscheinen:
```
2026-01-23 14:23:31.372 [e75e80c4-ea9e-4db8-90a6-11babc96fb42] INFO ... → Incoming request
2026-01-23 14:23:31.374 [e75e80c4-ea9e-4db8-90a6-11babc96fb42] INFO ... ← Completed request
```

**Bei Support-Anfragen:** Bitte immer die TraceId angeben!

## 🔗 API-Gateway Integration

### Konfiguration für Gateway-Kollegen

```yaml
# API-Gateway Routing
routes:
  - id: grade-calculation
    uri: http://grade-calculation:8084
    predicates:
      - Path=/grade-calculation/**
    filters:
      - StripPrefix=1
      - AddRequestHeader=X-Trace-Id, {uuid}
```

### Gateway URL-Mapping

| Endpoint | Über Gateway |
|----------|-------------|
| `POST /api/v1/calculation/architecture` | `POST /grade-calculation/api/v1/calculation/architecture` |
| `POST /api/v1/calculation/suchttherapie` | `POST /grade-calculation/api/v1/calculation/suchttherapie` |
| `POST /api/v1/calculation/simulate` | `POST /grade-calculation/api/v1/calculation/simulate` |
| `GET /api/v1/calculation/student/{id}` | `GET /grade-calculation/api/v1/calculation/student/{id}` |
| `GET /api/v1/calculation/health` | `GET /grade-calculation/api/v1/calculation/health` |

### Rate Limiting
- **Requests pro Sekunde:** 100
- **Burst Size:** 200
- **Timeout:** 30 Sekunden

### Circuit Breaker
- **Enabled:** true
- **Failure Threshold:** 5 Fehler
- **Success Threshold:** 2 erfolgreiche Requests
- **Timeout:** 60 Sekunden

## 🐳 Docker Deployment

### Image
```bash
docker pull grade-calculation:1.0.0
docker run -p 8084:8084 grade-calculation:1.0.0
```

### Environment Variables
```bash
SPRING_PROFILES_ACTIVE=production
LOGGING_LEVEL_ROOT=INFO
SERVER_PORT=8084
```

### Health Probe
```yaml
livenessProbe:
  httpGet:
    path: /api/v1/calculation/health
    port: 8084
  initialDelaySeconds: 10
  periodSeconds: 10
  timeoutSeconds: 5
  failureThreshold: 3
```

## 📊 Technische Details

### Stack
- **Framework:** Spring Boot 3.2.0
- **Java:** 17
- **Build Tool:** Maven
- **API Documentation:** Springdoc OpenAPI 2.4.0

### Dependencies
- spring-boot-starter-web
- spring-boot-starter-validation
- springdoc-openapi-starter-webmvc-ui
- logback (Logging mit TraceId)

### Logging
- **Pattern:** `%d{HH:mm:ss.SSS} [%thread] %-5level [%X{traceId}] %logger{36} - %msg%n`
- **Level:** INFO (default), DEBUG (für grade_calculation package)
- **Output:** Console & File

## 🛠️ Troubleshooting

### Problem: Service nicht erreichbar
```bash
# Check Health
curl http://localhost:8084/api/v1/calculation/health

# Check Logs
docker logs grade-calculation

# Verify Port
lsof -i :8084
```

### Problem: 400 Bad Request
- Überprüfe Note ist zwischen 1.0 und 5.0
- Überprüfe Gewichtung ist > 0
- Überprüfe moduleName ist nicht leer
- Überprüfe isMasterThesis ist boolean (true/false)

### Problem: Validation Error mit FieldErrors
- Lese die `fieldErrors` Array in der Response
- Jeder Error enthält Feldname, abgelehnten Wert und Fehlermeldung
- Beispiel: `"note" mit Wert 6.0 ist ungültig`

## 📞 Support

**Bei Fragen oder Problemen:**
1. Überprüfe die TraceId in der Response
2. Konsultiere die Swagger UI unter `/swagger-ui/index.html`
3. Lese die Logs mit der TraceId Filter
4. Kontaktiere das Development Team mit TraceId

## 📄 Dokumentation Links

- 📖 **Swagger UI:** http://localhost:8084/swagger-ui/index.html
- 📋 **OpenAPI Spec:** http://localhost:8084/api-docs
- 📝 **Extended Spec:** `grade-calculationSwagger-extended.json`

---

**Version:** 1.0.0  
**Last Updated:** 2026-01-23  
**Status:** ✅ Production Ready
