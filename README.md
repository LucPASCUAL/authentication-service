# Authentication service

[![Java](https://img.shields.io/badge/Java-25-blue)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.1-green)](https://spring.io/projects/spring-boot)
[![GitHub Repo](https://img.shields.io/badge/GitHub-Repository-blue?logo=github)](https://github.com/LucPASCUAL/authentication-service.git)


A **Spring Boot 4.0.1** and **Java 25** REST API to manage users, roles, and privileges, using JWT-based authentication.
The service uses **Spring Security** for securing endpoints, **PostgreSQL** for persistent storage, and **HashiCorp Consul** for service discovery.
This project includes unit tests for both the Controller and Service layers with **JUnit 6.0.1**.

Run all tests with:
```
mvn test
```
> ⚠️ **Warning:** As of the date this README is written, Maven **does not** support Java 25.
> This prevents packaging the application locally. Use Docker to build and run the project instead.

---

## Table of Contents

- [Features](#features)
- [Architecture & Code](#architecture--code)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Usage Examples](#usage-examples)
- [License](#license)

---

## Features

- Allow users to create an account
- Identifies the user and returns a JWT token for access other endpoints
- Search role by `id` or `name`
- Search privilege by `id` or `name`
- CRUD operations on the role table
- CRUD operations on the privilege table
- Associate privileges to role
- Handle API errors with detailed messages

---

## Architecture & Code

- **Controller**:
 1. `AuthenticationController`
    Handles use registration and authentication
    - `POST /api/auth/register`: register a new user and returns `UserDto`.
    - `POST /api/auth/login`: authenticate the user and returns a JWT token (`AuthenticationResponse`).
    
 2. `RoleController`
    Manages roles and privilege associations.
    - `GET /api/role/{id}`: retrieve a role by ID (`RoleDto`).
    - `GET /api/role/search?id=&name=`: retrieve a role by `ìd`or `name`.
    - `POST /api/role`: create a new role (`RoleToCreateDto`).
    - `PUT /api/role/{id}`: update a role
    - `PATCH /api/role/{id}`: update a role partially
    - `DELETE /api/role/{id}`: delete a role
    - `PATCH /api/role/{id}/privileges`: associate privileges with a role (`PrivilegesToAssociate`)
    
 3. `PrivilegeController`
    Manages privileges.
     - `GET /api/privilege/{id}`: retrieve a privilege by ID (`PrivilegeDto`).
     - `GET /api/privilege/search?id=&name=`: retrieve a privilege by `ìd`or `name`.
     - `POST /api/privilege`: create a new privilege (`PrivilegeToCreateDto`).
     - `PUT /api/privilege/{id}`: update a privilege
     - `PATCH /api/role/{id}`: update a privilege partially
     - `DELETE /api/privilege/{id}`: delete a privilege
    
 4. `GlobalExceptionHandler`
    Handles all exceptions from controllers and returns an `ErrorResponse` with:
     - HTTP code
     - HTTP method (GET, POST...)
     - HTTP text associated to the code
     - error message
     - the endpoint called
     - a timestamp
     - a cause if it exists

> ℹ️ **Information:** If you want to have a different code than Internal Error for your exception, If you want to have a different code than Internal Error for your exception, 
> add the mapping to the EXCEPTION_STATUS_MAP map in the GlobalExceptionHandler class.

---

## Prerequisites

- Java 25
- Maven 3.9.11+
- Docker (for containerized execution)

---
## Configuration

From the project directory, run the following command:
```bash
docker composer up --build
```
This will create 3 containers:
 - **auth-postgre**: for the PostgreSQL database
 - **auth-consul**: for the HashiCorp Consul service
 - **auth-service**: for the Spring Boot microservice

Here is an example of how to connect to a container using the command line:
```bash
docker exec -ti auth-postgre /bin/bash
```
Once inside, you can connect to the database with:
```bash
psql -U $(cat /run/secrets/db_user) -d authentication_service_db
```
---

## Usage Examples
Once the application is running, you can interact with the API using `curl` or any HTTP clients:

### Register a new user
```bash
curl -v -X POST http://locahost:8082/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username": "johndoe", "password": "Test123!"'
```
### response exemple:
```json
{
  "id": 1,
  "username": "johndoe"
}
```
---

## License
This project is licensed for **personal, educational, or non-commercial use only**.  
See the LICENSE file for details.
