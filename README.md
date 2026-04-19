# SecureVault - Decentralized Academic Credential System

SecureVault is an OOAD mini-project built as a single Java Spring Boot web application for managing academic credentials securely. It supports certificate issuance by institutions, student wallet access, public verification, administrative approval flows, audit logging, and signed PDF-based integrity checking.

The project is designed as a clean academic submission rather than a prototype. It follows MVC, separates responsibilities across layers, persists core data in a relational database, and includes UML assets for report and viva use.

## What The Project Is About

SecureVault solves a common academic problem: certificates are often easy to forge, difficult to verify, and hard for students to manage centrally.

This application provides four main actor flows:

1. Institution
- logs in after admin approval
- uploads a certificate PDF for a student
- the system hashes the uploaded PDF
- the system digitally signs that hash using the institution key
- the signed certificate is stored and linked to the student wallet
- the institution can later revoke the certificate

2. Student
- registers and logs in directly
- views their wallet of certificates
- opens certificate details
- downloads the signed PDF stored by the system

3. Verifier
- does not need an account
- verifies a credential using:
  - certificate ID
  - QR token / QR verification URL
  - uploaded signed PDF
- receives one of these outcomes:
  - `VALID`
  - `REVOKED`
  - `TAMPERED`
  - `NOT_FOUND`

4. System Admin
- logs in using the seeded admin account
- creates institution accounts directly if needed
- approves institution registration requests
- monitors audit logs and institution status

## Current Key Features

1. Spring Boot MVC web app with Thymeleaf UI
2. Student self-registration
3. Institution self-registration with admin approval
4. Role-based authentication using Spring Security
5. BCrypt password hashing
6. Certificate issuance from uploaded PDF files
7. SHA-256 hash generation for uploaded certificate PDFs
8. RSA-based digital signature verification abstraction
9. Certificate revocation with reason and timestamp
10. Student wallet with certificate listing and detail pages
11. Public verification by ID, QR token/URL, or uploaded PDF
12. QR token generation for each issued certificate
13. Audit logging for key security and business actions
14. Seeded demo data for testing and presentation
15. UML assets for OOAD submission support

## Architecture Summary

The application follows layered MVC design.

1. Presentation Layer
- Spring MVC controllers
- Thymeleaf templates
- DTOs/forms for binding and validation

2. Service Layer
- business logic and orchestration
- interfaces plus implementations
- facade, strategy, and factory usage where appropriate

3. Persistence Layer
- JPA entities
- Spring Data repositories
- Flyway migrations

4. Integration Layer
- crypto adapter
- QR code adapter
- PDF adapter
- Spring Security configuration

Main package structure:

```text
com.securevault
|- config
|- controller
|- service
|- service.impl
|- repository
|- model.entity
|- model.enums
|- dto
|- mapper
|- security
|- util
|- exception
|- facade
|- factory
|- strategy.lookup
|- adapter
```

## Tech Stack

1. Java 17+
2. Spring Boot
3. Spring MVC
4. Thymeleaf
5. Spring Data JPA / Hibernate
6. Spring Security
7. Flyway
8. H2 by default for local runtime
9. PostgreSQL support through environment variables
10. Maven
11. Bootstrap
12. ZXing for QR generation
13. OpenPDF
14. Java Cryptography Architecture

## Database Notes

The app now runs out of the box with a file-based H2 database by default.

Default runtime DB:

```text
jdbc:h2:file:./data/securevault
```

Main tables:

1. `users`
2. `students`
3. `institutions`
4. `wallets`
5. `certificates`
6. `audit_logs`
7. `verification_logs`

Important constraints:

1. unique user email
2. unique student identifier
3. unique institution code
4. unique certificate ID
5. unique QR token
6. one wallet per student

Flyway migrations:

1. `V1__init.sql`
2. `V2__pdf_signature_registration_upgrade.sql`

## How To Run The Project

### Prerequisites

1. Java 17 or newer
2. Maven installed

### Run Locally

From the project root:

```bash
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080
```

### Run Tests

```bash
mvn test
```

## Database Configuration Options

By default, no extra setup is needed because the app uses H2.

If you want PostgreSQL instead, provide environment variables:

```bash
DB_URL=jdbc:postgresql://localhost:5432/securevault
DB_USERNAME=postgres
DB_PASSWORD=postgres
APP_BASE_URL=http://localhost:8080
```

Example:

```bash
DB_URL=jdbc:postgresql://localhost:5432/securevault DB_USERNAME=postgres DB_PASSWORD=postgres mvn spring-boot:run
```

## H2 Console

For local inspection of the default database:

1. open `http://localhost:8080/h2-console`
2. use JDBC URL: `jdbc:h2:file:./data/securevault`
3. username: `sa`
4. password: leave blank

## Seeded Accounts For Testing

These accounts are created automatically on a fresh local database.

### Admin

- Email: `admin@securevault.edu`
- Password: `Admin@123`

### Institutions

- Email: `institution1@securevault.edu`
- Password: `Inst@123`

- Email: `institution2@securevault.edu`
- Password: `Inst@123`

### Students

- Email: `alice@student.edu`
- Password: `Student@123`
- Student Identifier: `STU001`
- University Registration No: `REG2024A01`

- Email: `brian@student.edu`
- Password: `Student@123`
- Student Identifier: `STU002`
- University Registration No: `REG2024A02`

## Seeded Data

On a fresh database, the app also seeds:

1. one admin account
2. two institution accounts
3. two student accounts
4. one valid certificate
5. one revoked certificate

This makes it easy to demonstrate:

1. wallet access
2. verification results
3. revocation behavior
4. admin monitoring

## How To Test The Main Flows

### 1. Student Registration

1. open `/register`
2. create a student account
3. log in immediately
4. open `/wallet`

### 2. Institution Registration Approval

1. open `/register`
2. submit institution registration
3. log in as admin
4. approve the institution request from the admin dashboard
5. log in with the institution account

### 3. Issue A Certificate

1. log in as an institution
2. open institution dashboard
3. enter student details
4. upload a certificate PDF
5. submit the issuance form

Suggested seeded student for testing:

- Student Identifier: `STU002`
- Student Name: `Brian Thomas`

### 4. Verify By Certificate ID

1. copy a certificate ID from the institution dashboard or student wallet
2. open `/verify`
3. choose `Certificate ID`
4. paste the certificate ID
5. click `Verify`

### 5. Verify By QR Token

QR token support exists.

Current implementation:

1. each certificate gets a QR token
2. a QR image is shown on the student certificate detail page
3. verification works by pasting either:
   - the raw QR token
   - the QR verification URL

Note: live camera scanning is not implemented.

### 6. Verify By Uploaded PDF

1. open `/verify`
2. leave ID/QR blank if you want
3. upload the signed PDF
4. click `Verify PDF`

Expected result:

1. original file: `VALID`
2. changed file: `TAMPERED`
3. revoked certificate: `REVOKED`
4. unknown file: `NOT_FOUND`

### 7. Revoke A Certificate

1. log in as the issuing institution or admin
2. open the institution dashboard
3. enter a revoke reason
4. revoke the certificate
5. verify again to confirm status becomes `REVOKED`

## Security Summary

1. Spring Security form login
2. role-based access for `STUDENT`, `INSTITUTION`, `SYSTEM_ADMIN`
3. public verification without authentication
4. BCrypt password storage
5. audit logging for important actions
6. admin approval required for self-registered institutions

## OOAD / Design Highlights

Design principles visible in the code:

1. Single Responsibility Principle
2. Open/Closed Principle
3. Dependency Inversion Principle
4. Separation of Concerns / High Cohesion / Low Coupling

Patterns used:

1. MVC
2. Facade: `CertificateIssuanceFacade`
3. Strategy: certificate lookup strategies
4. Factory: `VerificationResultFactory`
5. Adapter: crypto, QR, and PDF integration wrappers

## UML Assets

PlantUML files are included in `UML/`:

1. use case diagram
2. class diagram
3. four activity diagrams
4. four state diagrams

## Screenshots For Report

Place report screenshots in `docs/screenshots/`.

Suggested screenshots:

1. landing page
2. login page
3. register page
4. student wallet
5. certificate detail page
6. institution dashboard
7. verification page
8. admin dashboard
9. audit log section

## Notes

1. If you already have old local data, Flyway will migrate the schema on startup.
2. Existing older certificates are backfilled at startup so they work with the current signed-PDF model.
3. If you want a fresh demo state, delete the local H2 database files under `./data/securevault*` and run again.
