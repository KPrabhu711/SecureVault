# SecureVault Report Notes

## Problem Statement

Academic credential verification is often slow, manual, and vulnerable to tampering. Students typically store certificates as plain files, institutions have no unified verification channel, and verifiers may not have a trusted way to confirm authenticity.

SecureVault addresses this by providing a single web application where:

1. institutions issue digitally signed certificate PDFs
2. students access credentials through a wallet
3. verifiers confirm authenticity publicly without logging in
4. admins monitor system actions and approve institution onboarding

The project is intentionally designed as an OOAD-friendly academic mini-project with clear use cases, layered architecture, and explainable design choices.

## Objectives

1. provide secure issuance of academic certificate PDFs
2. prevent duplicate active certificate issuance
3. allow revocation with persistent reason and timestamp
4. support public verification of authenticity and revocation status
5. allow students to manage certificates from a single wallet
6. provide administrative control and audit visibility

## Modules

1. Authentication and authorization
2. Student self-registration
3. Institution registration request and admin approval
4. Certificate issuance from uploaded PDF
5. Certificate revocation
6. Student wallet and signed PDF download
7. Public credential verification
8. Audit logging and system monitoring

## Current Functional Scope

### Student

1. register an account directly
2. log in using Spring Security
3. view wallet records
4. open certificate detail page
5. download the stored signed PDF

### Institution

1. request registration publicly
2. wait for admin approval
3. log in after approval
4. issue certificates by uploading PDF files
5. revoke previously issued certificates
6. view issued records on dashboard

### Verifier

1. verify by certificate ID
2. verify by QR token or verification URL
3. verify by uploading the signed PDF directly
4. receive `VALID`, `REVOKED`, `TAMPERED`, or `NOT_FOUND`

### System Admin

1. create institution accounts directly
2. approve pending institution requests
3. activate or deactivate institution accounts
4. view audit logs

## How MVC Is Applied

1. Model
- JPA entities such as `User`, `Student`, `Institution`, `Wallet`, `Certificate`, and `AuditLog`
- enums for roles, certificate status, audit types, and approval state
- repositories for persistence access

2. View
- Thymeleaf templates for landing, login, register, wallet, institution dashboard, admin dashboard, verification, and error pages
- Bootstrap plus custom styling for the current dark UI

3. Controller
- Spring MVC controllers receive requests and delegate work to services
- controllers do not hold core business logic

This keeps the system aligned with the MVC architectural pattern and demonstrates proper separation of concerns.

## Layered Architecture Explanation

### Presentation Layer

1. handles HTTP requests
2. binds form data using DTOs
3. renders Thymeleaf pages

Packages:

1. `controller`
2. `dto`
3. `templates`

### Service Layer

1. implements business rules
2. coordinates issuance, revocation, verification, registration, and audit logging
3. contains facade, strategy, and factory based orchestration

Packages:

1. `service`
2. `service.impl`
3. `facade`
4. `factory`
5. `strategy.lookup`

### Persistence Layer

1. maps entities to relational tables
2. provides repository interfaces for queries and persistence

Packages:

1. `model.entity`
2. `model.enums`
3. `repository`

### Integration Layer

1. wraps crypto, QR, and PDF libraries
2. configures security and application startup behavior

Packages:

1. `adapter`
2. `config`
3. `security`
4. `util`
5. `exception`

## Updated Core Business Flows

### 1. Student Registration

1. user opens register page
2. submits student details
3. system validates uniqueness and input
4. user record is created with role `STUDENT`
5. student profile is created
6. wallet is created automatically
7. audit log is recorded

### 2. Institution Registration And Approval

1. institution user submits registration request
2. system creates an inactive institution-linked account
3. approval status is set to `PENDING`
4. admin opens dashboard
5. admin approves the request
6. account becomes active and institution status becomes `APPROVED`
7. audit logs are recorded

### 3. Issue Certificate

1. approved institution logs in
2. fills student and certificate metadata
3. uploads certificate PDF
4. system checks duplicate active certificate rule
5. system hashes the PDF bytes using SHA-256
6. system signs the hash using the institution private key
7. system stores the signed PDF and metadata
8. QR token is generated for future verification
9. certificate is added to student wallet
10. certificate status becomes `VALID`
11. audit log is recorded

### 4. Revoke Certificate

1. issuing institution or admin selects certificate
2. system checks authority
3. system updates status to `REVOKED`
4. revoke reason and timestamp are stored
5. audit log is recorded

### 5. Verify Credential

The system supports three verification paths:

1. certificate ID
2. QR token / QR verification URL
3. signed PDF upload only

Verification logic:

1. locate the certificate record
2. if not found, return `NOT_FOUND`
3. if revoked, return `REVOKED`
4. recompute file hash
5. compare with stored hash
6. verify digital signature using institution public key
7. if mismatch occurs, return `TAMPERED`
8. otherwise return `VALID`
9. log the verification attempt

### 6. Student Wallet

1. authenticated student opens wallet
2. system retrieves certificates belonging only to that student
3. student views certificate detail and QR image
4. student downloads the stored signed PDF
5. export/download action is logged

## GRASP and SOLID Mapping

### GRASP

1. Controller
- MVC controllers act as system event handlers and delegate to services

2. Information Expert
- `VerificationService` owns credential verification logic
- `CertificateIssuanceFacade` owns issuance orchestration
- `InstitutionService` owns institution approval behavior

3. Creator
- `RegistrationService` creates student-linked wallet structures
- `CertificateIssuanceFacade` creates certificates

4. Low Coupling
- controllers depend on service interfaces
- services depend on abstractions and repositories

5. High Cohesion
- crypto, audit, wallet, verification, and registration are kept in separate services

### SOLID

1. Single Responsibility Principle
- separate classes for QR generation, crypto, audit logging, registration, verification, and issuance coordination

2. Open/Closed Principle
- lookup strategy can be extended for more verification modes without rewriting verification core flow

3. Dependency Inversion Principle
- service interfaces and adapters are used instead of hard-wiring logic into controllers

4. Separation of Concerns
- MVC and layering clearly separate UI, business rules, and persistence

## Design Pattern Mapping

1. MVC
- used across the full application structure

2. Facade
- `CertificateIssuanceFacade` coordinates duplicate check, signing, persistence, wallet linking, and audit logging

3. Strategy
- `CertificateLookupStrategy`
- `CertificateIdLookupStrategy`
- `QrTokenLookupStrategy`

4. Factory Method / Simple Factory
- `VerificationResultFactory` builds consistent verification responses

5. Adapter
- `JcaCryptoAdapter`
- `ZxingQrCodeAdapter`
- `OpenPdfAdapter`

## Database Notes

The application uses a relational schema with normalized core tables.

Important schema ideas:

1. `users` stores credentials and roles
2. `students` and `institutions` extend user accounts with profile data
3. `wallets` model student ownership of credentials
4. `certificates` store metadata plus signed PDF content, hash, and signature
5. `audit_logs` and `verification_logs` support monitoring and traceability

Current migrations:

1. initial schema migration
2. registration approval and signed PDF upgrade migration

## Security Notes

1. BCrypt password hashing is used
2. public routes allow verification and registration
3. wallet routes are student-only
4. institution routes are institution-only
5. admin routes are admin-only
6. audit logs capture login and certificate-related actions
7. institution accounts remain inactive until approved

## Demo Flow Suggestion For Presentation

1. show landing page and public verification page
2. register a new institution and explain that approval is pending
3. log in as admin and approve the institution
4. log in as institution and issue a certificate by uploading PDF
5. log in as student and show wallet detail page
6. verify the certificate by ID or PDF upload
7. revoke the certificate
8. verify again to show `REVOKED`
9. show audit logs for traceability

## Team Use-Case Ownership Suggestion

1. Student 1: authentication, registration, and security
2. Student 2: certificate issuance and revocation
3. Student 3: wallet, certificate detail, and signed PDF download
4. Student 4: public verification, admin dashboard, UML, and report

## Presentation Notes

The strongest explainable points in viva are:

1. institutions upload actual certificate PDFs instead of plain record data only
2. integrity is checked using stored hash plus digital signature verification
3. admin approval prevents untrusted institution accounts from issuing credentials
4. students only access their own wallet
5. verification is public and does not require login
