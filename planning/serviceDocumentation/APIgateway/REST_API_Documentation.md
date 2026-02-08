# API Gateway REST API Documentation (Swagger-Like)

**Version:** 1.0.0  
**Gateway Host:** `http://localhost:8081`  
**Base Path:** `/`  
**Description:** Central REST API Gateway routing requests to microservices. This document defines all accessible REST endpoints through the gateway with complete parameter, method, request/response, and DTO specifications.

---

## Table of Contents

1. [Gateway Overview](#gateway-overview)
2. [User Management Service Endpoints](#user-management-service-endpoints-port-8083)
3. [Tenant & Program Service Endpoints](#tenant--program-service-endpoints-port-8085)
4. [Grade Calculation Service Endpoints](#grade-calculation-service-endpoints-port-8084)
5. [Grade Capture Service Endpoints](#grade-capture-service-endpoints-port-8086)
6. [Google Authentication Service Endpoints](#google-authentication-service-endpoints-port-8087)
7. [Common Data Models (DTOs)](#common-data-models-dtos)
8. [Error Responses](#error-responses)
9. [Request/Response Examples](#requestresponse-examples)

---

## Gateway Overview

### Gateway Configuration

| Property | Value |
|----------|-------|
| **Port** | 8081 |
| **Technology** | Spring Cloud Gateway (WebFlux-based) |
| **CORS Support** | Yes (configured for localhost:3000, 5173, 8080) |
| **Default Filters** | AddRequestHeader: X-Gateway |
| **Health Endpoint** | `GET /actuator/health` |

### Available Routes

The gateway routes requests to downstream services based on path predicates:

| Route ID | Predicate Pattern | Backend Service | Backend Port | Filter |
|----------|-------------------|-----------------|--------------|--------|
| user-management-service | `/api/users/**` | User Management | 8083 | PreserveHostHeader |
| tenant-service-tenants | `/api/tenants/**` | Tenant Service | 8085 | StripPrefix=1 |
| tenant-service-po-versions | `/api/po-versions/**` | Tenant Service | 8085 | StripPrefix=1 |
| google-auth-service | `/api/auth/**` | Google Auth Service | 8082 | StripPrefix=1 |
| google-auth-callback | `/callback` | Google Auth Service | 8082 | PreserveHostHeader |

---

## User Management Service Endpoints (Port 8083)

**Gateway Base Path:** `/api/users`  
**Service Base Path:** `/api/users`  
**Description:** Manage users, retrieve user information, and handle user-related operations.

### 1. Get All Users

```
GET /api/users
```

**Description:** Retrieve a list of all users in the system.

**Parameters:** None

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| X-Gateway | String | Optional | Gateway identifier |

**Response:** `200 OK`

**Response Body:**
```json
[
  {
    "id": 1,
    "firstname": "John",
    "lastname": "Doe",
    "email": "john.doe@example.com",
    "role": "STUDENT"
  },
  {
    "id": 2,
    "firstname": "Jane",
    "lastname": "Smith",
    "email": "jane.smith@example.com",
    "role": "LECTURER"
  }
]
```

---

### 2. Get User by ID

```
GET /api/users/{id}
```

**Description:** Retrieve a specific user by their unique ID.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | Unique user identifier |

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| X-Gateway | String | Optional | Gateway identifier |

**Response:** `200 OK`

**Response Body:**
```json
{
  "id": 1,
  "firstname": "John",
  "lastname": "Doe",
  "email": "john.doe@example.com",
  "role": "STUDENT"
}
```

**Error Response:** `404 Not Found` - User does not exist
```json
{
  "error": "User with ID 1 not found",
  "timestamp": "2026-01-23T14:30:00"
}
```

---

### 3. Get User by Email

```
GET /api/users/email/{email}
```

**Description:** Retrieve a user by their email address. (Currently returns null - placeholder for implementation)

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| email | String | Yes | User email address |

**Response:** `200 OK` (when implemented)

---

### 4. Get Users by Role

```
GET /api/users/role/{role}
```

**Description:** Retrieve all users with a specific role. Enables role-based queries for gateway operations.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| role | Enum | Yes | User role (STUDENT, LECTURER, EXAMINER, ADMIN) |

**Response:** `200 OK` (when implemented)

**Response Body:**
```json
[
  {
    "id": 1,
    "firstname": "John",
    "lastname": "Doe",
    "email": "john.doe@example.com",
    "role": "STUDENT"
  }
]
```

---

### 5. Get User Grades

```
GET /api/users/{id}/grades
```

**Description:** Retrieve all grades for a specific user. **IPC to Grade Service** - Placeholder for cross-service aggregation.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | User ID |

**Response:** `200 OK` (when implemented)

---

### 6. Get User Program/Examination Regulation

```
GET /api/users/{id}/program
```

**Description:** Retrieve the user's assigned study program and examination regulation (PO). **IPC to Tenant Service** - Placeholder for cross-service data.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | User ID |

**Response:** `200 OK` (when implemented)

---

### 7. Create User

```
POST /api/users
```

**Description:** Create a new user in the system.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** User DTO
```json
{
  "firstname": "Alice",
  "lastname": "Johnson",
  "email": "alice.johnson@example.com",
  "role": "STUDENT"
}
```

**Response:** `201 Created`

**Response Body:**
```json
{
  "id": 3,
  "firstname": "Alice",
  "lastname": "Johnson",
  "email": "alice.johnson@example.com",
  "role": "STUDENT"
}
```

---

### 8. Update User

```
PUT /api/users/{id}
```

**Description:** Update an existing user's information. Placeholder for IPC updates.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | User ID to update |

**Request Body:** User DTO
```json
{
  "firstname": "John",
  "lastname": "Smith",
  "email": "john.smith@example.com",
  "role": "LECTURER"
}
```

**Response:** `200 OK` (when implemented)

---

### 9. Delete User

```
DELETE /api/users/{id}
```

**Description:** Delete a user from the system.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| id | Long | Yes | User ID to delete |

**Response:** `204 No Content` (no response body)

---

## Tenant & Program Service Endpoints (Port 8085)

**Gateway Base Paths:** 
- `/api/tenants` (mapped to `/tenants`)
- `/api/po-versions` (mapped to `/po-versions`)

**Service Base Paths:** 
- `/tenants`
- `/po-versions`
- `/po-versions/{poVersionId}/modules`

**Description:** Manage tenants (study programs), examination regulations (PO versions), and program modules.

### 1. Create Tenant

```
POST /api/tenants
```

**Description:** Create a new tenant (organization/study program).

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** TenantCreateRequest DTO
```json
{
  "name": "Architektur Bachelor",
  "key": "arch-ba",
  "description": "Bachelor program in Architecture"
}
```

**Response:** `200 OK`

**Response Body:** TenantResponse DTO
```json
{
  "id": 1,
  "name": "Architektur Bachelor",
  "key": "arch-ba",
  "description": "Bachelor program in Architecture",
  "createdAt": "2026-01-23T14:30:00"
}
```

---

### 2. List All Tenants

```
GET /api/tenants
```

**Description:** Retrieve all tenants in the system.

**Parameters:** None

**Response:** `200 OK`

**Response Body:**
```json
[
  {
    "id": 1,
    "name": "Architektur Bachelor",
    "key": "arch-ba",
    "description": "Bachelor program in Architecture",
    "createdAt": "2026-01-23T14:30:00"
  },
  {
    "id": 2,
    "name": "Suchttherapie Master",
    "key": "sucht-ma",
    "description": "Master program in Addiction Therapy",
    "createdAt": "2026-01-23T14:35:00"
  }
]
```

---

### 3. Create PO Version

```
POST /api/po-versions
```

**Description:** Create a new examination regulation (Prüfungsordnung) version for a tenant.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** PoVersionCreateRequest DTO
```json
{
  "tenantKey": "arch-ba",
  "version": "2.0",
  "effectiveDate": "2026-01-01",
  "description": "Updated examination regulations for Architecture BA"
}
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "id": 1,
  "tenantKey": "arch-ba",
  "version": "2.0",
  "effectiveDate": "2026-01-01",
  "description": "Updated examination regulations for Architecture BA",
  "createdAt": "2026-01-23T14:30:00"
}
```

---

### 4. List PO Versions for Tenant

```
GET /api/po-versions
```

**Description:** Retrieve all examination regulation versions.

**Response:** `200 OK`

**Response Body:**
```json
[
  {
    "id": 1,
    "tenantKey": "arch-ba",
    "version": "2.0",
    "effectiveDate": "2026-01-01"
  }
]
```

---

### 5. Create Module for PO Version

```
POST /api/po-versions/{poVersionId}/modules
```

**Description:** Create a module within a specific examination regulation version.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| poVersionId | Long | Yes | PO version ID |

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** ModuleCreateRequest DTO
```json
{
  "moduleName": "Entwurf 1",
  "ects": 6,
  "weight": 2.0,
  "isMandatory": true,
  "description": "Design fundamentals 1"
}
```

**Response:** `200 OK` (when implemented)

---

### 6. List Modules for PO Version

```
GET /api/po-versions/{poVersionId}/modules
```

**Description:** Retrieve all modules for a specific examination regulation version.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| poVersionId | Long | Yes | PO version ID |

**Response:** `200 OK`

**Response Body:**
```json
[
  {
    "id": 1,
    "moduleName": "Entwurf 1",
    "ects": 6,
    "weight": 2.0,
    "isMandatory": true,
    "description": "Design fundamentals 1"
  }
]
```

---

## Grade Calculation Service Endpoints (Port 8084)

**Gateway Base Path:** Not directly routed through gateway  
**Service Base Path:** `/api/v1/calculation`  
**Direct URL:** `http://localhost:8084/api/v1/calculation`  
**Description:** Calculate student grades according to examination regulations.

### 1. Calculate Architecture Grade

```
POST /api/v1/calculation/architecture
```

**Description:** Calculate the weighted average grade for Architecture Bachelor program.  
**Formula:** `Sum(Grade × Weight) / Sum(Weights)`

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** Array of ModuleDTO
```json
[
  {
    "moduleName": "Entwurf 1",
    "note": 2.0,
    "gewichtung": 2.0,
    "isMasterThesis": false,
    "description": "Design fundamentals"
  },
  {
    "moduleName": "Konstruktion 1",
    "note": 1.5,
    "gewichtung": 1.5,
    "isMasterThesis": false,
    "description": "Construction basics"
  }
]
```

**Parameter Details:**
| Field | Type | Required | Range | Description |
|-------|------|----------|-------|-------------|
| moduleName | String | Yes | - | Name of the module |
| note | Double | Yes | 1.0-5.0 | Grade (1=best, 5=worst) |
| gewichtung | Double | Yes | > 0 | Weight/ECTS points |
| isMasterThesis | Boolean | Yes | - | Whether this is thesis (false for BA) |
| description | String | No | - | Optional module description |

**Response:** `200 OK`

**Response Body:** GradeResponse DTO
```json
{
  "gesamtNote": 1.75,
  "zeugnisNote": 1.75,
  "program": "Architecture (Bachelor)",
  "moduleCount": 2,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:30:00",
  "traceId": "abc-123-def"
}
```

---

### 2. Calculate Addiction Therapy Grade

```
POST /api/v1/calculation/suchttherapie
```

**Description:** Calculate the weighted average grade for Addiction Therapy Master program.  
**Special Rule:** Master Thesis counts **3x** in both numerator and denominator.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** Array of ModuleDTO
```json
[
  {
    "moduleName": "Module 1",
    "note": 1.5,
    "gewichtung": 3.0,
    "isMasterThesis": false,
    "description": "Regular module"
  },
  {
    "moduleName": "Master Thesis",
    "note": 1.0,
    "gewichtung": 12.0,
    "isMasterThesis": true,
    "description": "Master thesis (counted 3x)"
  }
]
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "gesamtNote": 1.14,
  "zeugnisNote": 1.14,
  "program": "Suchttherapie (Master)",
  "moduleCount": 2,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:30:00",
  "traceId": "abc-123-def"
}
```

---

### 3. Calculate Full Transcript by Student ID

```
GET /api/v1/calculation/student/{studentId}
```

**Description:** Retrieve the complete transcript/GPA for a student. **IPC to Grade Capture Service** - Fetches grades and calculates overall GPA.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| studentId | Long | Yes | Unique student identifier |

**Response:** `200 OK` (when fully implemented)

**Response Body:**
```json
{
  "gesamtNote": 2.3,
  "zeugnisNote": 2.3,
  "program": "Architecture (Bachelor)",
  "moduleCount": 8,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:30:00",
  "traceId": "abc-123-def"
}
```

---

### 4. Simulate GPA with Fictional Grades

```
POST /api/v1/calculation/simulate
```

**Description:** Calculate a provisional GPA allowing students to simulate what their final grade would be with fictional grades for upcoming exams.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** Array of ModuleDTO (mix of current and simulated grades)
```json
[
  {
    "moduleName": "Entwurf 1",
    "note": 2.0,
    "gewichtung": 2.0,
    "isMasterThesis": false,
    "description": "Current grade"
  },
  {
    "moduleName": "Entwurf 2 (Simulated)",
    "note": 2.5,
    "gewichtung": 2.5,
    "isMasterThesis": false,
    "description": "Simulated future grade"
  }
]
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "gesamtNote": 2.26,
  "zeugnisNote": 2.26,
  "program": "Architecture (Bachelor)",
  "moduleCount": 2,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:30:00",
  "traceId": "abc-123-def"
}
```

---

### 5. Health Check

```
GET /api/v1/calculation/health
```

**Description:** Check the health status of the Grade Calculation Service.

**Response:** `200 OK`

**Response Body:**
```
"Grade Calculation Service is up and running"
```

---

## Grade Capture Service Endpoints (Port 8086)

**Gateway Base Path:** Not directly routed through gateway  
**Service Base Path:** `/grades`  
**Direct URL:** `http://localhost:8086/grades`  
**Description:** Capture, store, and manage student grades with validation.

### 1. Capture Grade

```
POST /grades
```

**Description:** Submit a new grade entry for a student in a module.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** GradeEntryDTO
```json
{
  "studentId": 1,
  "moduleId": 5,
  "grade": 2.0,
  "semester": "WS-2025",
  "attempt": 1,
  "lecturerId": 10
}
```

**Response:** `201 Created`

**Response Body:**
```json
{
  "id": 1,
  "studentId": 1,
  "moduleId": 5,
  "grade": 2.0,
  "semester": "WS-2025",
  "attempt": 1,
  "lecturerId": 10,
  "capturedAt": "2026-01-23T14:30:00",
  "status": "RECORDED"
}
```

---

### 2. Get Grades for Student

```
GET /grades/student/{studentId}
```

**Description:** Retrieve all grade records for a specific student.

**Path Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| studentId | Long | Yes | Student ID |

**Response:** `200 OK`

**Response Body:**
```json
[
  {
    "id": 1,
    "studentId": 1,
    "moduleId": 5,
    "grade": 2.0,
    "semester": "WS-2025",
    "attempt": 1,
    "lecturerId": 10,
    "capturedAt": "2026-01-23T14:30:00",
    "status": "RECORDED"
  },
  {
    "id": 2,
    "studentId": 1,
    "moduleId": 6,
    "grade": 1.5,
    "semester": "WS-2025",
    "attempt": 1,
    "lecturerId": 10,
    "capturedAt": "2026-01-23T14:31:00",
    "status": "RECORDED"
  }
]
```

---

## Google Authentication Service Endpoints (Port 8082, via Gateway)

**Gateway Base Path:** `/api/auth`  
**Service Base Path:** `/auth` (The `/api` prefix is stripped by the gateway)  
**Gateway URL:** `http://localhost:8081/api/auth`  
**Description:** OAuth2 authentication with Google, JWT token management, and user validation.

### 1. Initiate OAuth2 Login

```
GET /auth/login
```

**Description:** Generate OAuth2 login URL for Google authentication with PKCE flow.

**Query Parameters:**
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| redirect_uri | String | No | Custom redirect URI (default: configured) |
| state | String | No | Optional state parameter for security |

**Response:** `302 Found` or `200 OK` with redirect URL

**Response Body (if 200):**
```json
{
  "loginUrl": "https://accounts.google.com/o/oauth2/v2/auth?client_id=xxx&redirect_uri=xxx&scope=xxx&state=xxx"
}
```

---

### 2. Exchange Authorization Code for Token

```
POST /auth/token
```

**Description:** Exchange OAuth2 authorization code for access token and JWT.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** TokenRequest DTO
```json
{
  "code": "4/0AY0e-...",
  "codeVerifier": "aBcD1234...",
  "redirectUri": "http://localhost:3000/callback"
}
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 3600,
  "tokenType": "Bearer",
  "idToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

### 3. Get Current Authenticated User

```
GET /auth/user
```

**Description:** Retrieve the currently authenticated user's information from Google.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Authorization | String | Yes | Bearer {accessToken} |
| X-Gateway | String | Optional | Gateway identifier |

**Response:** `200 OK`

**Response Body:**
```json
{
  "sub": "123456789",
  "name": "John Doe",
  "given_name": "John",
  "family_name": "Doe",
  "picture": "https://...",
  "email": "john.doe@gmail.com",
  "email_verified": true,
  "locale": "en"
}
```

---

### 4. Logout

```
POST /auth/logout
```

**Description:** Invalidate the user's session and refresh token.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Authorization | String | Yes | Bearer {accessToken} |
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Response:** `200 OK`

**Response Body:**
```json
{
  "status": "success",
  "message": "User logged out successfully"
}
```

---

### 5. Refresh Access Token

```
POST /auth/refresh
```

**Description:** Generate a new access token using the refresh token.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** RefreshRequest DTO
```json
{
  "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 3600,
  "tokenType": "Bearer"
}
```

---

### 6. Validate JWT Token

```
POST /auth/validate
```

**Description:** Validate the authenticity and expiration of a JWT token.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:** ValidateRequest DTO
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "valid": true,
  "sub": "123456789",
  "email": "john.doe@gmail.com",
  "expiresAt": "2026-01-23T15:30:00",
  "issuedAt": "2026-01-23T14:30:00"
}
```

**Error Response:** `401 Unauthorized`
```json
{
  "valid": false,
  "error": "Token is expired or invalid"
}
```

---

### 7. Revoke Token

```
POST /auth/revoke
```

**Description:** Revoke a token by adding it to the token blacklist.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Content-Type | String | Yes | application/json |
| X-Gateway | String | Optional | Gateway identifier |

**Request Body:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:** `200 OK`

**Response Body:**
```json
{
  "status": "success",
  "message": "Token revoked successfully"
}
```

---

### 8. Get Auth Configuration

```
GET /auth/config
```

**Description:** Retrieve OAuth2 and JWT configuration information.

**Response:** `200 OK`

**Response Body:**
```json
{
  "clientId": "xxx.apps.googleusercontent.com",
  "redirectUri": "http://localhost:3000/callback",
  "scopes": ["openid", "email", "profile"],
  "jwtExpiration": 3600,
  "refreshTokenExpiration": 604800
}
```

---

### 9. Get JWKS (JSON Web Key Set)

```
GET /auth/jwks
```

**Description:** Retrieve the public key set for JWT validation. Used by other services to verify JWT signatures.

**Response:** `200 OK`

**Response Body:**
```json
{
  "keys": [
    {
      "kty": "RSA",
      "use": "sig",
      "alg": "RS256",
      "kid": "abc123",
      "n": "xnK82...",
      "e": "AQAB"
    }
  ]
}
```

---

### 10. Health Check

```
GET /auth/health
```

**Description:** Check the health status of the Authentication Service.

**Response:** `200 OK`

**Response Body:**
```json
{
  "status": "UP",
  "message": "Authentication service is running"
}
```

---

### 11. Get Current User Profile (Alternative)

```
GET /auth/me
```

**Description:** Alternative endpoint to retrieve the current authenticated user's profile.

**Request Headers:**
| Header | Type | Required | Description |
|--------|------|----------|-------------|
| Authorization | String | Yes | Bearer {accessToken} |
| X-Gateway | String | Optional | Gateway identifier |

**Response:** `200 OK`

**Response Body:**
```json
{
  "id": 1,
  "email": "john.doe@gmail.com",
  "name": "John Doe",
  "role": "STUDENT",
  "provider": "google",
  "createdAt": "2025-01-15T10:00:00",
  "lastLogin": "2026-01-23T14:30:00"
}
```

---

## Common Data Models (DTOs)

### User DTO
```json
{
  "id": "Long",
  "firstname": "String (required)",
  "lastname": "String (required)",
  "email": "String (required, unique)",
  "role": "Enum: STUDENT | LECTURER | EXAMINER | ADMIN"
}
```

### ModuleDTO
```json
{
  "moduleName": "String (required, not blank)",
  "note": "Double (required, range: 1.0-5.0)",
  "gewichtung": "Double (required, > 0)",
  "isMasterThesis": "Boolean (required)",
  "description": "String (optional)"
}
```

### GradeResponse DTO
```json
{
  "gesamtNote": "Double",
  "zeugnisNote": "Double",
  "program": "String",
  "moduleCount": "Integer",
  "status": "String",
  "calculatedAt": "LocalDateTime (ISO 8601)",
  "traceId": "String (for request tracking)"
}
```

### TenantCreateRequest DTO
```json
{
  "name": "String (required)",
  "key": "String (required, unique)",
  "description": "String (optional)"
}
```

### TenantResponse DTO
```json
{
  "id": "Long",
  "name": "String",
  "key": "String",
  "description": "String",
  "createdAt": "LocalDateTime (ISO 8601)"
}
```

### TokenRequest DTO
```json
{
  "code": "String (OAuth2 authorization code)",
  "codeVerifier": "String (PKCE code verifier)",
  "redirectUri": "String (optional)"
}
```

### RefreshRequest DTO
```json
{
  "refreshToken": "String (JWT refresh token)"
}
```

### ValidateRequest DTO
```json
{
  "token": "String (JWT token to validate)"
}
```

### GradeEntryDTO
```json
{
  "studentId": "Long (required)",
  "moduleId": "Long (required)",
  "grade": "Double (range: 1.0-5.0)",
  "semester": "String (e.g., 'WS-2025')",
  "attempt": "Integer (attempt number)",
  "lecturerId": "Long (ID of lecturer recording grade)"
}
```

---

## Error Responses

### Standard Error Format

All error responses follow this format:

```json
{
  "error": "Error title or type",
  "message": "Detailed error description",
  "status": "HTTP status code",
  "timestamp": "ISO 8601 timestamp",
  "traceId": "Request trace identifier (optional)"
}
```

### Common Error Codes

| Status | Code | Description |
|--------|------|-------------|
| 400 | BAD_REQUEST | Invalid request parameters or body validation failure |
| 401 | UNAUTHORIZED | Missing or invalid authentication token |
| 403 | FORBIDDEN | User lacks required permissions |
| 404 | NOT_FOUND | Requested resource does not exist |
| 409 | CONFLICT | Resource conflict (e.g., duplicate email) |
| 500 | INTERNAL_SERVER_ERROR | Backend service error |
| 503 | SERVICE_UNAVAILABLE | Downstream service unavailable |

### Example Error Response

```json
{
  "error": "User not found",
  "message": "User with ID 999 does not exist",
  "status": 404,
  "timestamp": "2026-01-23T14:30:00Z",
  "traceId": "abc-123-def-456"
}
```

---

## Request/Response Examples

### Example 1: Complete User Creation Workflow

**Step 1: Create a User**
```bash
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "firstname": "Anna",
    "lastname": "Mueller",
    "email": "anna.mueller@example.com",
    "role": "STUDENT"
  }'
```

**Response:**
```json
{
  "id": 5,
  "firstname": "Anna",
  "lastname": "Mueller",
  "email": "anna.mueller@example.com",
  "role": "STUDENT"
}
```

**Step 2: Retrieve the Created User**
```bash
curl -X GET http://localhost:8081/api/users/5
```

**Response:**
```json
{
  "id": 5,
  "firstname": "Anna",
  "lastname": "Mueller",
  "email": "anna.mueller@example.com",
  "role": "STUDENT"
}
```

---

### Example 2: Grade Calculation Workflow

**Step 1: Calculate Architecture Grades**
```bash
curl -X POST http://localhost:8084/api/v1/calculation/architecture \
  -H "Content-Type: application/json" \
  -d '[
    {
      "moduleName": "Entwurf 1",
      "note": 2.0,
      "gewichtung": 2.0,
      "isMasterThesis": false,
      "description": "Design course 1"
    },
    {
      "moduleName": "Konstruktion 1",
      "note": 1.5,
      "gewichtung": 1.5,
      "isMasterThesis": false,
      "description": "Construction course 1"
    }
  ]'
```

**Response:**
```json
{
  "gesamtNote": 1.75,
  "zeugnisNote": 1.75,
  "program": "Architecture (Bachelor)",
  "moduleCount": 2,
  "status": "SUCCESS",
  "calculatedAt": "2026-01-23T14:30:00",
  "traceId": "xyz-789"
}
```

---

### Example 3: OAuth2 Authentication Workflow

**Step 1: Get Login URL**
```bash
curl -X GET "http://localhost:8082/auth/login"
```

**Response:**
```json
{
  "loginUrl": "https://accounts.google.com/o/oauth2/v2/auth?client_id=xxx&scope=openid%20email%20profile&redirect_uri=http%3A%2F%2Flocalhost%3A3000%2Fcallback&state=random_state"
}
```

**Step 2: After user authenticates at Google and returns with authorization code:**
```bash
curl -X POST http://localhost:8087/auth/token \
  -H "Content-Type: application/json" \
  -d '{
    "code": "4/0AY0e-g...",
    "codeVerifier": "aBcD1234...",
    "redirectUri": "http://localhost:3000/callback"
  }'
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 3600,
  "tokenType": "Bearer",
  "idToken": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Step 3: Use access token to get user info**
```bash
curl -X GET http://localhost:8087/auth/user \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Response:**
```json
{
  "sub": "123456789",
  "name": "John Doe",
  "email": "john.doe@gmail.com",
  "email_verified": true
}
```

---

## Request Tracing

All services support **distributed tracing** via the `X-Gateway` header and MDC (Mapped Diagnostic Context).

**Example Request with Tracing:**
```bash
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -H "X-Gateway: api-gateway" \
  -d '{"firstname":"Test","lastname":"User","email":"test@example.com","role":"STUDENT"}'
```

The `traceId` is included in responses and logs, enabling cross-service request tracking in a distributed system.

---

## CORS Configuration

The API Gateway is configured to accept requests from:
- `http://localhost:3000` (React frontend)
- `http://localhost:5173` (Vite frontend)
- `http://localhost:8080` (Alternative local frontend)

**Allowed Methods:** GET, POST, PUT, PATCH, DELETE, OPTIONS  
**Allowed Headers:** All (`*`)  
**Allowed Credentials:** Yes

---

## Summary

This Swagger-like documentation provides a comprehensive reference for all REST API endpoints accessible through the API Gateway and its routed downstream services. Each endpoint specifies:

- **HTTP Method and Path**
- **Complete Parameter Documentation**
- **Request/Response DTOs with Field Types**
- **Validation Constraints**
- **Error Conditions**
- **Real-World Examples**

The documentation is organized by service for easy navigation and includes cross-service IPC (Inter-Process Communication) integration points marked with **IPC** notes.

**Last Updated:** January 23, 2026  
**Version:** 1.0.0
