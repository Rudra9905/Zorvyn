# 🚀 Finance Records API

A production-oriented backend system for managing financial records with secure authentication, role-based access control, filtering, pagination, and analytics.

Live API: https://zorvyn-29az.onrender.com  
Swagger Docs: https://zorvyn-29az.onrender.com/swagger-ui/index.html  

---

## 🧠 Project Overview

This project demonstrates real-world backend engineering practices in an interview setting, focusing on:

- Secure authentication and authorization  
- Clean and scalable architecture  
- Role-based data access control  
- Business-driven analytics APIs  
- Developer-friendly API documentation  

---

## ✨ Key Highlights

- JWT-based authentication with BCrypt password security  
- Role-based access control (Viewer, Analyst, Admin)  
- Clean layered architecture (Controller → Service → Repository)  
- Advanced filtering and pagination support  
- Dashboard-ready analytics endpoints  
- Swagger (OpenAPI) integration for API testing  
- Cloud deployment using Render and PostgreSQL (Neon)  

---

## 🎭 Role-Based Access Model

Viewer  
- Read-only access to own records  
- Can view dashboard summary  

Analyst  
- Access to all users' records  
- Can use analytics endpoints (trends, category insights)  

Admin  
- Full system control  
- CRUD operations on records  
- User management (create, update, deactivate, delete)  

---

## 📊 Role Access Matrix

Capability | Viewer | Analyst | Admin  
--- | --- | --- | ---  
Register/Login | Yes | Yes | Yes  
View Records | Own only | All users | All users  
View Specific User Records | No | Yes | Yes  
Create/Update/Delete Records | No | No | Yes  
Dashboard Summary | Yes | Yes | Yes  
Analytics (Trends, Category) | No | Yes | Yes  
User Management | No | No | Yes  

---

## 🔐 Authentication & Security

- JWT-based stateless authentication  
- BCrypt password hashing (no plaintext storage)  
- Role-based endpoint protection using Spring Security  
- Secure environment-based configuration  

---

## 📦 Core Features

### Financial Records Management
- Create, update, delete records (Admin only)  
- Role-based data visibility  
- Filtering by type, category, and date range  
- Pagination support for large datasets  

### Dashboard Analytics
- Summary (income, expense, balance)  
- Monthly trends  
- Category-wise breakdown  
- Aggregated analytics  

---

## 🔌 API Endpoints

Authentication  
POST /auth/register  
POST /auth/login  

Records  
GET /records  
GET /records/{id}  
POST /records  
PUT /records/{id}  
DELETE /records/{id}  

Dashboard  
GET /dashboard/summary  
GET /dashboard/analytics  
GET /dashboard/trends  
GET /dashboard/category-wise  

Users (Admin only)  
GET /users  
GET /users/{id}  
POST /users  
PUT /users/{id}  
PATCH /users/{id}/deactivate  
DELETE /users/{id}  

---

## 🛠️ Tech Stack

- Java 21  
- Spring Boot  
- Spring Security  
- Spring Data JPA (Hibernate)  
- PostgreSQL (Neon)  
- JWT (jjwt)  
- Lombok  
- SpringDoc OpenAPI (Swagger UI)  

---

## 🧪 API Documentation

Swagger UI:  
https://zorvyn-29az.onrender.com/swagger-ui/index.html  

Authorization: Bearer <your_token>  

---

## ⚙️ Local Setup

1. Clone repository  
git clone <your-repo-url>  
cd demo  

2. Configure environment variables  

SPRING_DATASOURCE_URL=  
SPRING_DATASOURCE_USERNAME=  
SPRING_DATASOURCE_PASSWORD=  
JWT_SECRET=your_secret_key_min_32_chars  

3. Run application  

Windows: mvnw.cmd spring-boot:run  
Mac/Linux: ./mvnw spring-boot:run  

4. Access  

App: http://localhost:8080  
Swagger: http://localhost:8080/swagger-ui/index.html  

---

## 🏗️ Project Structure

src/main/java/com/zorvyn/assignment  
- config  
- controller  
- dto  
- entity  
- enums  
- exception  
- filtering  
- repository  
- security  
- service  

---

## 🎯 Final Note

This project focuses on building a realistic, production-oriented backend system that balances:

- Security  
- Scalability  
- Clean architecture  
- Business logic clarity  
