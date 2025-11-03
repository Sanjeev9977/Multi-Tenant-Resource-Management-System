# 🏗️ Multi-Tenant Resource Management System

A **Spring Boot 3** based backend project implementing **schema-based multi-tenancy**, secure **JWT authentication**, and **tenant-isolated resource management**.  
This system enables a single application instance to serve multiple tenants (clients), each with its own isolated schema.

 **Note:** This project uses an in-memory H2 database (no external credentials required).  
> Sensitive configurations are environment-ready but not needed for this demo.
---

## 📖 Table of Contents

1. [Introduction](#-introduction)
2. [Architecture Overview](#-architecture-overview)
3. [Project Modules](#-project-modules)
4. [Technology Stack](#-technology-stack)
5. [Setup & Installation](#-setup--installation)
6. [How Multi-Tenancy Works](#-how-multi-tenancy-works)
7. [Database Schema Design](#-database-schema-design)
8. [Authentication Flow](#-authentication-flow)
9. [Default Users](#-default-users)
10. [API Documentation](#-api-documentation)
11. [Postman API Collection](#-postman-api-collection)
12. [Design Decisions](#-design-decisions)
13. [Logging & Monitoring](#-logging--monitoring)
14. [Future Improvements](#-future-improvements)
15. [Author](#-author)

---

## 🚀 Introduction

This project is built to demonstrate **Multi-Tenant SaaS architecture** using Spring Boot, where:
- Each tenant has its **own schema** (data isolation).
- The application dynamically creates and registers new tenant schemas at runtime.
- Tenants can have their own **users**, **resources**, and **audit logs**.
- JWT-based authentication ensures secure access with **role-based authorization**.

---

## 🧩 Architecture Overview

### 🔹 Design Pattern: **Schema-Based Multi-Tenancy**

- The master database (`masterdb`) holds tenant metadata.
- Each tenant gets a separate schema in the same physical database.
- Hibernate dynamically routes connections to tenant-specific schemas.

### 🧱 High-Level Components

| Component                                    | Description                                                  |
|------------------- --------------------------|--------------------------------------------------------------|
| **TenantService**                            | Handles tenant registration, schema creation, and management |
| **SchemaBasedMultiTenantConnectionProvider** | Dynamically switches the schema at runtime                   |
| **TenantContext**                            | Holds tenant ID in a ThreadLocal for the current request     |
| **CurrentTenantIdentifierResolverImpl**      | Provides tenant identifier to Hibernate                      |
| **JwtAuthenticationFilter**                  | Intercepts requests and validates JWT tokens                 |
| **Controllers**                              | Expose REST APIs for tenants, users, and resources           |

---

## 🧱 Project Modules

 
├───src
│   ├───main
│   │   ├───java
│   │   │   └───com
│   │   │       └───example
│   │   │           └───multitenant
│   │   │               │   MultiTenantResourceManagementSystem2Application.java
│   │   │               │
│   │   │               ├───config
│   │   │               │       CurrentTenantIdentifierResolverImpl.java
│   │   │               │       DataInitializer.java
│   │   │               │       HibernateConfig.java
│   │   │               │       JwtUtil.java
│   │   │               │       MasterDataSourceConfig.java
│   │   │               │       MultiTenantConfig.java
│   │   │               │       SchemaBasedMultiTenantConnectionProvider.java
│   │   │               │       SecurityConfig.java
│   │   │               │       TenantContext.java
│   │   │               │       TenantFilterConfig.java
│   │   │               │       TenantIdentifierResolver.java
│   │   │               │       TenantResolverFilter.java
│   │   │               │
│   │   │               ├───controller
│   │   │               │       AuditLogController.java
│   │   │               │       AuthController.java
│   │   │               │       ResourceController.java
│   │   │               │       TenantController.java
│   │   │               │       TestController.java
│   │   │               │       UserController.java
│   │   │               │
│   │   │               ├───entity
│   │   │               │       AuditLog.java
│   │   │               │       Resource.java
│   │   │               │       Role.java
│   │   │               │       SoftDeletable.java
│   │   │               │       SuperAdmin.java
│   │   │               │       Tenant.java
│   │   │               │       User.java
│   │   │               │
│   │   │               ├───filter
│   │   │               │       TenantFilter.java
│   │   │               │
│   │   │               ├───repository
│   │   │               │       AuditLogRepository.java
│   │   │               │       ResourceRepository.java
│   │   │               │       SuperAdminRepository.java
│   │   │               │       TenantRepository.java
│   │   │               │       UserRepository.java
│   │   │               │
│   │   │               ├───security
│   │   │               │       JwtAuthFilter.java
│   │   │               │       TenantAccessValidator.java
│   │   │               │
│   │   │               ├───service
│   │   │               │       AuditLogService.java
│   │   │               │       ResourceService.java
│   │   │               │       TenantService.java
│   │   │               │       UserService.java
│   │   │               │
│   │   │               └───specification
│   │   │                       ResourceSpecification.java
│   │   │

 
---

## 💻 Technology Stack

| Layer                 | Technology                   |
|-----------------------|------------------------------|
| **Backend Framework** | Spring Boot 3                |
| **Database**          | H2 (In-memory, multi-schema) |
| **ORM**               | Hibernate 6 (JPA)            |
| **Authentication**    | JWT (Spring Security)        |
| **Build Tool**        | Maven                        |
| **Logging**           | SLF4J + Logback              |
| **Testing**           | Postman / JUnit              |

---

## ⚙️ Setup & Installation

### ✅ Prerequisites
- **Java 17+**
- **Maven 3.9+**
- **Postman** for API testing

### ▶️ Run Locally

```bash
# Clone the project
git clone https://github.com/Sanjeev9977/Multi-Tenant-Resource-Management-System.git

cd multitenant-resource-system

# Build & Run
mvn spring-boot:run

App will start on:

http://localhost:8081


🏗️ How Multi-Tenancy Works
Step-by-step Flow

Each incoming request carries a header:

X-Tenant-ID: <tenant_schema_name>


The TenantContext stores the tenant name for that request.

CurrentTenantIdentifierResolverImpl reads this tenant ID.

SchemaBasedMultiTenantConnectionProvider switches the datasource/schema dynamically.

Hibernate queries execute in the context of that tenant’s schema.

Master Database

Contains only one table: tenants

Each row defines: id, name, schema_name, and connection metadata.


🗃️ Database Schema Design
masterdb.tenants
| Column Name     | Type    | Description          |
| --------------- | ------- | -------------------- |
| **id**          | bigint  | Primary key          |
| **name**        | varchar | Tenant display name  |
| **schema_name** | varchar | Database schema name |


Tenant Schemas

Each tenant schema contains:

| Table Name    | Description                     |
| ------------- | ------------------------------- |
| **users**     | Tenant-specific users           |
| **resources** | Managed resources               |
| **audit_log** | Action history and soft deletes |


🔐 Authentication Flow


| Step | Description                                        |
| ---- | ---------------------------------------------------|
| 1️⃣  | Login via `/auth/login` with credentials            |
| 2️⃣  | Receive a JWT token                                 |
| 3️⃣  | Use token in `Authorization: Bearer <token>` header |
| 4️⃣  | Include `X-Tenant-ID` for tenant-scoped actions     |

👤 Default Users

| Column Name     | Type    | Description          |
| --------------- | ------- | -------------------- |
| **id**          | bigint  | Primary key          |
| **name**        | varchar | Tenant display name  |
| **schema_name** | varchar | Database schema name |


📘 API Documentation

| Method | Endpoint      | Description                        |
| ------ | ------------- | ---------------------------------- |
| POST   | `/auth/login` | Authenticate and receive JWT token |


🧱 Tenant Management (SUPER_ADMIN Only)



| Method | Endpoint   | Description                    |
| ------ | ---------- | ------------------------------ |
| POST   | `/tenants` | Create a new tenant and schema |
| GET    | `/tenants` | List all tenants               |

Headers required:

X-User-Role: SUPER_ADMIN
Authorization: Bearer <token>

👥 User Management (ADMIN Only)

| Method | Endpoint      | Description                   |
| ------ | ------------- | ----------------------------- |
| POST   | `/users`      | Add user under current tenant |
| DELETE | `/users/{id}` | Soft delete user              |
| GET    | `/users`      | List all users                |


Headers:

X-Tenant-ID: <tenant_schema>
Authorization: Bearer <token>


📚 Resource Management

| Method | Endpoint            | Description                |
| ------ | ------------------- | -------------------------- |
| POST   | `/resources`        | Create resource            |
| GET    | `/resources/search` | Search or filter resources |
| DELETE | `/resources/{id}`   | Soft delete resource       |


Headers:

X-Tenant-ID: <tenant_schema>
Authorization: Bearer <token>


## ⚖️ Business Rules & Tenant Constraints

| Constraint                   | Description                                    |
|------------------------------|------------------------------------------------|
| Max 10 resources per user    | Each user can create up to 10 resources only   |
| Max 50 users per tenant      | Each tenant can register a maximum of 50 users |
| Max 500 resources per tenant | Each tenant can create up to 500 resources     |

---

## 📝 Audit Logging

| Action Type | Logged When                                 |
|-------------|---------------------------------------------|
| CREATE      | When a new Resource is added                |
| UPDATE      | When existing Resource details are modified |
| DELETE      | When a Resource is deleted (soft delete)    | 

Each log entry includes:
- actorId (user performing the action)
- actionType (CREATE / UPDATE / DELETE)
- resourceId (affected resource)
- timestamp



📮 Postman API Collection

<span style="font-size:13px">

| Category            | Method | URL                                          | Sample Body                                                           | Headers                    |
| ------------------- | ------ | -------------------------------------------- | --------------------------------------------------------------------- | -------------------------- |
| **Login**           | POST   | `/auth/login`                                | `{ "username": "admin1", "password": "super@123" }`                   | —                          |
| **Add Tenant**      | POST   | `/tenants`                                   | `{ "name": "KVSR", "schemaName": "KVSR" }`                            | `X-User-Role: SUPER_ADMIN` |
| **Add User**        | POST   | `/users`                                     | `{ "username": "sanjeev", "password": "pass123", "role": "MANAGER" }` | `X-Tenant-ID: KVSR`        |
| **Add Resource**    | POST   | `/resources`                                 | `{ "name": "NCRT Book", "description": "Science Resource" }`          | `X-Tenant-ID: KVSR`        |
| **Search Resource** | GET    | `/resources/search?name=Book&page=0&size=10` | —                                                                     | `X-Tenant-ID: KVSR`        |

</span>

## 🔒 Security & Required Headers

Every API request (except `/h2-console/**`) must include:
```
X-Tenant-ID: <tenant_id>
```

---



🧠 Design Decisions

✅ Schema-per-tenant for maximum data isolation
✅ Dynamic DataSource registration for runtime tenant creation
✅ ThreadLocal TenantContext to handle parallel requests safely
✅ Soft Delete pattern for recoverable deletions
✅ Role-based Access Control (RBAC) with @PreAuthorize
✅ Optimized Hibernate settings for multi-schema caching


🧾 Logging & Monitoring

Uses Slf4j for structured logs

Logs tenant switching:

🎯 Hibernate resolving tenant = tenant1
✅ Tenant created and registered: tenant1

Supports debug mode for Hibernate SQL tracing

🚧 Future Improvements

 Replace H2 with PostgreSQL/MySQL

 Add tenant connection pooling (HikariCP)

 Introduce a UI dashboard (React / Next.js)

 Add audit trail microservice

 Implement tenant subscription expiry & billing



 ## 👤 Author

**Author:** Sanjeev Shishunal  
**Email:** sshishunal@gmail.com
**Tech Stack:** Spring Boot 3, Hibernate, JWT, H2 (In-Memory DB)

 





