# Complete API Endpoint Testing Guide

This document provides test coverage for all currently exposed API endpoints.

## 1. Base Setup

- Base URL: `http://localhost:8080`
- Start app from project root:

```bash
mvnw.cmd spring-boot:run
```

- Use header for protected APIs:

```text
Authorization: Bearer <jwt-token>
```

## 2. Roles and Expected Access

| Endpoint Group | Viewer | Analyst | Admin |
| --- | --- | --- | --- |
| Auth (`/auth/**`) | Yes | Yes | Yes |
| Records Read (`GET /records`) | Yes (own data only) | Yes (all users data) | Yes |
| User-Specific Records (`GET /records/{id}`) | No | Yes | Yes |
| Records Write (`POST/PUT/DELETE /records`) | No | No | Yes |
| Dashboard Summary (`/dashboard/summary`) | Yes | Yes | Yes |
| Dashboard Analytics (`/dashboard/analytics`) | No | Yes | Yes |
| Dashboard Trends (`/dashboard/trends`) | No | Yes | Yes |
| Dashboard Category-wise (`/dashboard/category-wise`) | No | Yes | Yes |
| User Management (`/users/**`) | No | No | Yes |

## 3. Test Data Preparation

Create three users first:

1. Admin user
2. Analyst user
3. Viewer user

Store tokens as:

- `ADMIN_TOKEN`
- `ANALYST_TOKEN`
- `VIEWER_TOKEN`

## 4. Endpoint-by-Endpoint Tests

### 4.1 POST /auth/register

Success request:

```json
{
  "name": "Admin User",
  "email": "admin@example.com",
  "password": "admin123",
  "role": "ADMIN",
  "status": "ACTIVE"
}
```

Test cases:

- TC-REG-01: valid payload -> `200`, response contains `user` and `token`
- TC-REG-02: missing email -> `400`, error contains `Email is required`
- TC-REG-03: missing password -> `400`, error contains `Password is required`
- TC-REG-04: duplicate email -> `400`, error contains `Email already exists`

### 4.2 POST /auth/login

Success request:

```json
{
  "email": "admin@example.com",
  "password": "admin123"
}
```

Test cases:

- TC-LOG-01: valid credentials -> `200`, response is JWT string
- TC-LOG-02: wrong password -> `400`, error contains `Invalid credentials`
- TC-LOG-03: unknown email -> `400`

### 4.3 GET /records

Test cases:

- TC-REC-GET-01: admin token -> `200`, returns records from multiple users
- TC-REC-GET-02: analyst token -> `200`, returns records from multiple users
- TC-REC-GET-03: viewer token -> `200`, every item `userId` equals viewer id
- TC-REC-GET-04: no token -> `401`
- TC-REC-GET-05: invalid token -> `401`
- TC-REC-GET-06: with filters (`type`, `category`, `start`, `end`) -> `200`, filtered data only

Note:

- `GET /records` returns combined records based on role visibility.
- For analyst/admin user-specific retrieval, use `GET /records/{id}`.

Example URL:

```text
GET /records?type=INCOME&category=salary&start=2026-04-01&end=2026-04-30&page=0&size=10
```

### 4.4 POST /records

Success body:

```json
{
  "amount": 1500,
  "type": "INCOME",
  "category": "salary",
  "date": "2026-04-02",
  "description": "April salary"
}
```

Test cases:

- TC-REC-POST-01: admin token -> `200`, record created
- TC-REC-POST-02: admin with `userId` -> `200`, record belongs to target user
- TC-REC-POST-03: viewer token -> `403`
- TC-REC-POST-04: analyst token -> `403`
- TC-REC-POST-05: no token -> `401`
- TC-REC-POST-06: invalid target userId -> `400`, error contains `User with ID`

### 4.4b GET /records/{id}

Purpose:

- Fetch records for a specific user id.
- Intended for analyst/admin use.

Example URL:

```text
GET /records/1?page=0&size=10
```

Test cases:

- TC-REC-GETID-01: analyst token with user id `1` -> `200`
- TC-REC-GETID-02: admin token with user id `1` -> `200`
- TC-REC-GETID-03: viewer token with user id `1` -> `403`
- TC-REC-GETID-04: no token -> `401`
- TC-REC-GETID-05: include filters with id endpoint -> `200`

### 4.5 PUT /records/{id}

Success body:

```json
{
  "amount": 2100,
  "type": "EXPENSE",
  "category": "Travel",
  "date": "2026-04-05",
  "description": "Flight booking",
  "userId": 2
}
```

Test cases:

- TC-REC-PUT-01: admin token -> `200`, record updated
- TC-REC-PUT-02: viewer token -> `403`
- TC-REC-PUT-03: analyst token -> `403`
- TC-REC-PUT-04: no token -> `401`
- TC-REC-PUT-05: invalid record id -> `400`, error contains `Record with ID`

### 4.6 DELETE /records/{id}

Test cases:

- TC-REC-DEL-01: admin token -> `200`
- TC-REC-DEL-02: viewer token -> `403`
- TC-REC-DEL-03: analyst token -> `403`
- TC-REC-DEL-04: no token -> `401`
- TC-REC-DEL-05: invalid record id -> `400`, error contains `Record with ID`

### 4.7 GET /dashboard/summary

Test cases:

- TC-DB-SUM-01: admin token -> `200`, summary for all users
- TC-DB-SUM-02: analyst token -> `200`, summary for all users
- TC-DB-SUM-03: viewer token -> `200`, summary for viewer-only data
- TC-DB-SUM-04: no token -> `401`

### 4.8 GET /dashboard/analytics

Test cases:

- TC-DB-ANL-01: admin token -> `200`
- TC-DB-ANL-02: analyst token -> `200`
- TC-DB-ANL-03: viewer token -> `403`
- TC-DB-ANL-04: no token -> `401`

### 4.9 GET /dashboard/trends

Expected format example:

```json
{
  "Jan": 5000.0,
  "Feb": 7000.0
}
```

Test cases:

- TC-DB-TRD-01: admin token -> `200`
- TC-DB-TRD-02: analyst token -> `200`
- TC-DB-TRD-03: viewer token -> `403`
- TC-DB-TRD-04: no token -> `401`

### 4.10 GET /dashboard/category-wise

Expected format example:

```json
{
  "Food": 2000.0,
  "Travel": 3000.0
}
```

Test cases:

- TC-DB-CAT-01: admin token -> `200`
- TC-DB-CAT-02: analyst token -> `200`
- TC-DB-CAT-03: viewer token -> `403`
- TC-DB-CAT-04: no token -> `401`

### 4.11 GET /users

Test cases:

- TC-USR-GETALL-01: admin token -> `200`, list returned
- TC-USR-GETALL-02: analyst token -> `403`
- TC-USR-GETALL-03: viewer token -> `403`
- TC-USR-GETALL-04: no token -> `401`

### 4.12 GET /users/{id}

Test cases:

- TC-USR-GET-01: admin token valid id -> `200`
- TC-USR-GET-02: admin token invalid id -> `400`
- TC-USR-GET-03: analyst token -> `403`
- TC-USR-GET-04: viewer token -> `403`

### 4.13 POST /users

Success request:

```json
{
  "name": "Finance Viewer",
  "email": "viewer@example.com",
  "password": "viewer123",
  "role": "VIEWER",
  "status": "ACTIVE"
}
```

Test cases:

- TC-USR-POST-01: admin token -> `200`, user created
- TC-USR-POST-02: analyst token -> `403`
- TC-USR-POST-03: viewer token -> `403`
- TC-USR-POST-04: duplicate email -> `400`

### 4.14 PUT /users/{id}

Success request:

```json
{
  "name": "Updated Name",
  "role": "ANALYST",
  "status": "ACTIVE"
}
```

Test cases:

- TC-USR-PUT-01: admin token -> `200`, user updated
- TC-USR-PUT-02: analyst token -> `403`
- TC-USR-PUT-03: viewer token -> `403`
- TC-USR-PUT-04: invalid user id -> `400`

### 4.15 PATCH /users/{id}/deactivate

Test cases:

- TC-USR-PATCH-01: admin token -> `200`, status becomes `INACTIVE`
- TC-USR-PATCH-02: analyst token -> `403`
- TC-USR-PATCH-03: viewer token -> `403`
- TC-USR-PATCH-04: invalid user id -> `400`

### 4.16 DELETE /users/{id}

Test cases:

- TC-USR-DEL-01: admin token -> `200`
- TC-USR-DEL-02: analyst token -> `403`
- TC-USR-DEL-03: viewer token -> `403`
- TC-USR-DEL-04: no token -> `401`
- TC-USR-DEL-05: invalid user id -> `400`

## 5. Full Regression Flow (Run in Order)

1. Register admin, analyst, viewer users.
2. Login all 3 users and save tokens.
3. Create records using admin token for different users.
4. Verify read visibility for viewer, analyst, admin on `/records`.
5. Verify all dashboard endpoints with role checks.
6. Verify record mutation endpoints are admin-only.
7. Verify all user management endpoints are admin-only.
8. Verify unauthorized (`401`) and forbidden (`403`) responses for each protected endpoint.

## 6. Current Endpoint List

- `POST /auth/register`
- `POST /auth/login`
- `GET /records`
- `GET /records/{id}`
- `POST /records`
- `PUT /records/{id}`
- `DELETE /records/{id}`
- `GET /dashboard/summary`
- `GET /dashboard/analytics`
- `GET /dashboard/trends`
- `GET /dashboard/category-wise`
- `GET /users`
- `GET /users/{id}`
- `POST /users`
- `PUT /users/{id}`
- `PATCH /users/{id}/deactivate`
- `DELETE /users/{id}`
