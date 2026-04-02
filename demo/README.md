# Finance Records API

A role-based backend service for managing financial records and analytics.

This project was built as an internship assignment to demonstrate practical backend engineering skills: authentication, authorization, secure password storage, filtering, and analytics endpoints that return UI-ready data.

## What This Project Does

The API supports three user roles with different capabilities:

- Viewer: read-only access to their own records and summary
- Analyst: read access to all users' records plus advanced analytics
- Admin: full control (records CRUD + user management)

It includes:

- JWT authentication
- BCrypt password hashing
- Role-based access control using Spring Security
- Filterable records API
- Dashboard analytics (summary, trends, category-wise)
- Swagger/OpenAPI docs for interactive testing

## Tech Stack

- Java 21
- Spring Boot 4
- Spring Security
- Spring Data JPA (Hibernate)
- PostgreSQL (Neon)
- JWT (jjwt)
- Lombok
- SpringDoc OpenAPI (Swagger UI)

## Role Access Matrix

| Feature | Viewer | Analyst | Admin |
| --- | --- | --- | --- |
| Register/Login | Yes | Yes | Yes |
| View records (combined) | Yes (own only) | Yes (all users) | Yes |
| View records for specific user (`/records/{id}`) | No | Yes | Yes |
| Create / Update / Delete records | No | No | Yes |
| Dashboard summary | Yes | Yes | Yes |
| Dashboard analytics | No | Yes | Yes |
| Dashboard monthly trends | No | Yes | Yes |
| Dashboard category-wise | No | Yes | Yes |
| User management | No | No | Yes |

## API Endpoints

### Auth

- POST /auth/register
- POST /auth/login

### Records

- GET /records
- GET /records/{id}
- POST /records
- PUT /records/{id}
- DELETE /records/{id}

### Dashboard

- GET /dashboard/summary
- GET /dashboard/analytics
- GET /dashboard/trends
- GET /dashboard/category-wise

### Users (Admin only)

- GET /users
- GET /users/{id}
- POST /users
- PUT /users/{id}
- PATCH /users/{id}/deactivate
- DELETE /users/{id}

## Getting Started

### 1) Clone and enter project

```bash
git clone <your-repo-url>
cd demo
```

### 2) Configure environment variables

Copy [.env.example](.env.example) to `.env` and fill Neon + JWT values:

```bash
copy .env.example .env
```

Required values:

- `SPRING_DATASOURCE_URL` (Neon JDBC URL with `sslmode=require`)
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET` (32+ characters)

### 3) Run the application

Windows:

```bash
mvnw.cmd spring-boot:run
```

Mac/Linux:

```bash
./mvnw spring-boot:run
```

The API will start on:

- http://localhost:8080

## Deploying to Render with Neon

### 1) Neon setup

1. Create a Neon PostgreSQL project/database.
2. Copy the connection details and form JDBC URL as:

```text
jdbc:postgresql://<host>/<database>?sslmode=require
```

### 2) Render web service setup

If Render shows Java runtime, use the normal Java setup.

If Render does not show Java and only supports Docker in your screen, use Docker mode:

1. Language/Runtime: `Docker`
2. Branch: `main`
3. Root Directory: `demo`
4. Dockerfile Path: `demo/Dockerfile`

No separate build/start command is required in Docker mode because the `Dockerfile` handles both.

For Java mode (if available), use:

- Build command: `./mvnw clean package -DskipTests`
- Start command: `java -jar target/demo-0.0.1-SNAPSHOT.jar`

### 3) Add Render environment variables

In Render dashboard -> Environment, add:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `SPRING_JPA_HIBERNATE_DDL_AUTO=update`
- `SPRING_JPA_SHOW_SQL=false`

Render provides `PORT` automatically and the app already reads it.

### 4) Verify deployment

After deploy, open:

- `<your-render-url>/swagger-ui/index.html`
- `<your-render-url>/v3/api-docs`

## Swagger API Docs

Once the app is running:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

Use the JWT token from login/register and authorize in Swagger using:

```text
Bearer <token>
```

## Security Notes

- Passwords are stored as BCrypt hashes, not plain text.
- JWT secret is read from environment variable (`JWT_SECRET`).
- JWT is required for protected endpoints.
- Access is enforced by role at endpoint level and service level.

## Testing Guide

Detailed endpoint-by-endpoint test cases are documented in:

- [API_EXPLANATION.md](API_EXPLANATION.md)

## Project Structure

```text
src/main/java/com/zorvyn/assignment
├── config
├── controller
├── dto
├── entity
├── exception
├── Filtering
├── Repositories
├── security
└── service
```


## Author Note

This codebase intentionally focuses on clear, understandable backend logic and role behavior. The goal was to keep the implementation practical and realistic while still being easy to review in an interview setting.
