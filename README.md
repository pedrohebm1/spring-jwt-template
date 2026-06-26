# JWT Authentication Template for Spring Boot

## Overview

This project provides a reusable authentication and authorization template built with **Spring Boot**, **Spring Security**, and **JWT (JSON Web Token)**. Its goal is to serve as a solid foundation for new applications that require secure user authentication without having to rebuild the same infrastructure from scratch within the new versions of Spring Boot 4.

## Features

* JWT-based authentication
* Stateless security configuration
* User registration and login
* Password hashing with BCrypt
* Role-based authorization (e.g. `ROLE_USER`, `ROLE_ADMIN`)
* Custom JWT authentication filter
* Spring Security integration
* Easily extensible architecture for future projects

## Technologies

* Java
* Spring Boot
* Spring Security
* JWT
* Spring Data JPA
* Hibernate
* BCrypt Password Encoder

## Project Structure

The template is organized into layers to keep responsibilities separated:

* **Authentication** – login, token generation, and validation.
* **Security Configuration** – Spring Security setup and filter chain.
* **Domain** – entities and business models.
* **Repository** – database access.
* **Service** – business logic.
* **DTOs** – request and response models.

## Authentication Flow

1. The user submits their credentials.
2. Spring Security validates the credentials.
3. A JWT is generated after successful authentication.
4. The client sends the token in subsequent requests.
5. The authentication filter validates the token and loads the authenticated user into the security context.

## Roles and Authorization

The template supports role-based access control.

Example roles:

* `ROLE_USER`
* `ROLE_ADMIN`

Protected endpoints can require:

* Any authenticated user.
* A specific role, depending on the application's requirements.

## Security Considerations

* Passwords are stored only as BCrypt hashes.
* The application is designed to operate in a stateless manner.
* Authorization is performed through validated JWTs.
* Sensitive endpoints should require authentication and appropriate roles.
* The roles must be created before the use of the AuthService. The Schema is located at java/

```properties
spring.application.name=yourprojectname
spring.datasource.url=jdbc:postgresql://localhost:yourdatabaseport/project
spring.datasource.username=postgres
spring.datasource.password=1234
spring.jpa.hibernate.ddl-auto=update
spring.jpa.defer-datasource-initialization=true

# Security
security.jwt.secret-key=your-key
security.jwt.expiration-time=your-key-expiration-time

# There is a schema located at resources folder which its a must to have. If you use a third-party database, ignore this.
spring.sql.init.mode=always
```

## Future Improvements

Potential enhancements include:

* Refresh token support
* Email verification
* Password reset flow
* OAuth2 integration
* Multi-factor authentication (MFA)
* Audit logging
* Fine-grained permission system

## 
