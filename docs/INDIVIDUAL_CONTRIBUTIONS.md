# Individual Contribution Mapping for SecureVault

## Overview
Each team member owns and implements one complete use case end-to-end (UI + Backend). This document maps individual contributions to specific files, classes, and features.

---

## Team Member 1: Authentication, Registration & Security

### **Assigned Use Case**
- User Registration (Student and Institution)
- User Login and Logout
- Role-Based Access Control

### **Backend Components**

**Controllers:**
- `src/main/java/com/securevault/controller/AuthController.java`
  - `@PostMapping("/register")` - Registration endpoint
  - `@PostMapping("/login")` - Login endpoint
  - `@GetMapping("/logout")` - Logout endpoint

**Services:**
- `src/main/java/com/securevault/service/RegistrationService.java` - Interface
- `src/main/java/com/securevault/service/impl/RegistrationServiceImpl.java` - Implementation
  - `registerStudent()` - Student registration logic
  - `registerInstitution()` - Institution registration logic
  - Wallet auto-creation for students
  - Duplicate email prevention

- `src/main/java/com/securevault/service/AuthService.java` - Interface
- `src/main/java/com/securevault/service/impl/AuthServiceImpl.java` - Implementation
  - Authentication logic
  - Role validation

**Security Configuration:**
- `src/main/java/com/securevault/config/SecurityConfig.java`
  - Spring Security configuration
  - Form login setup
  - Password encoder (BCrypt)
  - CSRF protection
  - Role-based access control

**Repositories:**
- `src/main/java/com/securevault/repository/UserRepository.java`
  - User CRUD operations
  - Email uniqueness queries

**Entities & Models:**
- `src/main/java/com/securevault/model/entity/User.java`
  - User persistence model
  - Password hashing
  - Role enumeration

- `src/main/java/com/securevault/model/enums/Role.java`
  - Role definitions: STUDENT, INSTITUTION, SYSTEM_ADMIN

### **Frontend Components**

**Templates:**
- `src/main/resources/templates/register.html`
  - Student registration form
  - Institution registration form
  - Form validation
  - Error messages

- `src/main/resources/templates/login.html`
  - Login form
  - Email and password fields
  - Remember-me option

- `src/main/resources/templates/error.html`
  - Error page for failed authentication

### **Design Principles Applied**

| Principle | Application |
|-----------|-------------|
| **SRP** | RegistrationService handles only registration, AuthService handles only authentication |
| **DIP** | AuthController depends on RegistrationService interface, not implementation |
| **OCP** | New role types can be added without modifying security logic |
| **ISP** | AuthService interface only defines needed authentication methods |
| **LSP** | Different role implementations (Student, Institution) work identically |

### **Tests**

- `src/test/java/com/securevault/controller/SecurityAccessTest.java`
  - Role-based access control tests
  - Unauthorized access prevention
  - Authentication flow tests

### **Deliverables Checklist**
- ✅ User registration for students and institutions
- ✅ Login and authentication
- ✅ BCrypt password hashing
- ✅ Role-based access control
- ✅ Automatic wallet creation for students
- ✅ Error handling and validation
- ✅ Security configuration
- ✅ Unit tests for security

---

## Team Member 2: Certificate Issuance & Revocation

### **Assigned Use Case**
- Issue Academic Certificates
- Revoke Certificates with Reason
- Certificate Lifecycle Management

### **Backend Components**

**Controllers:**
- `src/main/java/com/securevault/controller/InstitutionController.java`
  - `@PostMapping("/issue-certificate")` - Issue certificate endpoint
  - `@PostMapping("/revoke-certificate")` - Revoke certificate endpoint
  - `@GetMapping("/institution-dashboard")` - Dashboard view

**Facades:**
- `src/main/java/com/securevault/facade/CertificateIssuanceFacade.java` - Interface
- `src/main/java/com/securevault/facade/impl/CertificateIssuanceFacadeImpl.java` - **FACADE PATTERN**
  - Orchestrates: institution validation, duplicate checking, crypto signing, wallet linking, audit logging
  - Single method `issue(IssueCertificateRequest)` coordinates multiple services
  - Demonstrates design principle: Single Responsibility at facade level

**Services:**
- `src/main/java/com/securevault/service/CertificateService.java` - Interface
- `src/main/java/com/securevault/service/impl/CertificateServiceImpl.java` - Implementation
  - `revokeCertificate()` - Revocation logic
  - `getCertificatesByInstitution()` - List institution certificates
  - Certificate status management

**Crypto Service (Integration):**
- `src/main/java/com/securevault/service/CryptoService.java` - Interface
- `src/main/java/com/securevault/service/impl/CryptoServiceImpl.java` - Implementation
  - Uses `CryptoAdapter` (Adapter pattern)
  - SHA-256 hashing of certificate payloads
  - RSA digital signature generation
  - Key management

**Repositories:**
- `src/main/java/com/securevault/repository/CertificateRepository.java`
  - Custom queries:
    - `findByInstitutionId()` - Get institution certificates
    - `existsByStudentIdentifierAndCourseNameAndYearOfIssueAndInstitutionIdAndStatus()` - Duplicate check

**Entities & Models:**
- `src/main/java/com/securevault/model/entity/Certificate.java`
  - Certificate persistence model
  - Signature storage
  - Hash storage
  - Revocation details

- `src/main/java/com/securevault/model/enums/CertificateStatus.java`
  - VALID, REVOKED status enumeration

**DTOs:**
- `src/main/java/com/securevault/dto/IssueCertificateRequest.java`
  - Request data transfer object
  - Student identifier, course, PDF file, etc.

- `src/main/java/com/securevault/dto/RevokeCertificateForm.java`
  - Revocation request form

### **Frontend Components**

**Templates:**
- `src/main/resources/templates/institution-dashboard.html`
  - Certificate issuance form
  - Certificate list view
  - Revocation form
  - Issued certificates display

**Utilities:**
- `src/main/java/com/securevault/util/CertificateIdGenerator.java`
  - Generates unique certificate IDs
  - QR token generation

- `src/main/java/com/securevault/util/CertificatePayloadBuilder.java`
  - Constructs certificate payload for hashing

### **Design Patterns & Principles**

| Pattern/Principle | Implementation |
|----------|-----------------|
| **Facade Pattern** | CertificateIssuanceFacade orchestrates complete issuance workflow |
| **SRP** | Each service (Crypto, Certificate, Audit) has single responsibility |
| **DIP** | Depends on CryptoService interface (through adapter abstraction) |
| **OCP** | New crypto algorithms can be added through adapter without changing issuance logic |

### **Tests**

- `src/test/java/com/securevault/service/CertificateIssuanceFacadeTest.java`
  - Facade orchestration tests
  - Duplicate certificate prevention
  - Signature generation verification

- `src/test/java/com/securevault/service/CertificateServiceTest.java`
  - Revocation logic tests
  - Status management tests

### **Database Migrations**

- `src/main/resources/db/migration/V1__init.sql` - Initial schema with certificates table
- `src/main/resources/db/migration/V2__pdf_signature_registration_upgrade.sql` - PDF storage fields

### **Deliverables Checklist**
- ✅ Certificate issuance workflow with PDF upload
- ✅ SHA-256 hash generation
- ✅ RSA digital signatures
- ✅ Duplicate certificate prevention
- ✅ Certificate revocation with reason and timestamp
- ✅ Cryptographic operations abstraction
- ✅ Audit logging of issuance and revocation
- ✅ Integration tests for complete workflow
- ✅ **FACADE PATTERN** clearly demonstrated

---

## Team Member 3: Student Wallet & PDF Export

### **Assigned Use Case**
- View Student Certificate Wallet
- Download Signed PDF Certificates
- Certificate Detail View

### **Backend Components**

**Controllers:**
- `src/main/java/com/securevault/controller/WalletController.java`
  - `@GetMapping("/wallet")` - View wallet
  - `@GetMapping("/certificate/{id}")` - Certificate detail
  - `@GetMapping("/certificate/{id}/download")` - PDF download

**Services:**
- `src/main/java/com/securevault/service/WalletService.java` - Interface
- `src/main/java/com/securevault/service/impl/WalletServiceImpl.java` - Implementation
  - `getStudentCertificates()` - List student's certificates
  - `getCertificateDetail()` - Get certificate metadata
  - Wallet initialization

**PDF Export Service (Adapter Pattern):**
- `src/main/java/com/securevault/adapter/PdfAdapter.java` - Interface
- `src/main/java/com/securevault/adapter/impl/OpenPdfAdapter.java` - Implementation
  - PDF content retrieval
  - Signed PDF download
  - **ADAPTER PATTERN** - Abstracts OpenPDF library

**QR Code Service (Adapter Pattern):**
- `src/main/java/com/securevault/adapter/QrCodeAdapter.java` - Interface
- `src/main/java/com/securevault/adapter/impl/ZxingQrCodeAdapter.java` - Implementation
  - QR code generation from token
  - Image encoding
  - **ADAPTER PATTERN** - Abstracts ZXing library

- `src/main/java/com/securevault/service/QrCodeService.java` - Interface
- `src/main/java/com/securevault/service/impl/QrCodeServiceImpl.java` - Implementation
  - Uses QrCodeAdapter for library abstraction

**Repositories:**
- `src/main/java/com/securevault/repository/WalletRepository.java`
  - Wallet CRUD operations

- `src/main/java/com/securevault/repository/CertificateRepository.java`
  - Certificate queries:
    - `findByWalletId()` - Get wallet certificates
    - `findByIdAndWalletStudentId()` - Verify student owns certificate

**Entities & Models:**
- `src/main/java/com/securevault/model/entity/Wallet.java`
  - Student wallet persistence model
  - One-to-one with Student

- `src/main/java/com/securevault/model/entity/Certificate.java` (continued)
  - QR token for sharing
  - Signed PDF storage

**DTOs:**
- `src/main/java/com/securevault/dto/CertificateViewDto.java`
  - DTO for certificate display

### **Frontend Components**

**Templates:**
- `src/main/resources/templates/wallet.html`
  - List of student's certificates
  - Course, institution, issue date display
  - Certificate status (VALID/REVOKED)
  - Search and filter capability

- `src/main/resources/templates/certificate-detail.html`
  - Full certificate details
  - QR code display
  - Download PDF button
  - Verification link sharing

### **Design Patterns & Principles**

| Pattern/Principle | Implementation |
|----------|-----------------|
| **Adapter Pattern** | PdfAdapter and QrCodeAdapter abstract library implementations |
| **SRP** | WalletService only manages wallet operations |
| **DIP** | Depends on adapter interfaces, not library classes directly |
| **OCP** | Different PDF/QR libraries can be swapped without code changes |

### **Tests**

- Integration tests in `SecureVaultE2ETest.java`
  - Wallet access tests
  - Certificate download tests

### **Deliverables Checklist**
- ✅ Student wallet view with all certificates
- ✅ Certificate detail page with full metadata
- ✅ Signed PDF download functionality
- ✅ QR code generation and display
- ✅ Search functionality within wallet
- ✅ **ADAPTER PATTERN** for PDF operations
- ✅ **ADAPTER PATTERN** for QR code generation
- ✅ PDF storage and retrieval
- ✅ Student isolation (only see own certificates)
- ✅ User-friendly UI

---

## Team Member 4: Public Verification & Admin Dashboard

### **Assigned Use Case**
- Public Certificate Verification (no login required)
- System Administration Dashboard
- Audit Log Monitoring

### **Backend Components**

**Controllers:**
- `src/main/java/com/securevault/controller/VerificationController.java`
  - `@GetMapping("/verify")` - Verification page
  - `@PostMapping("/verify")` - Perform verification
  - Public access (no authentication required)

- `src/main/java/com/securevault/controller/AdminController.java`
  - `@GetMapping("/admin-dashboard")` - Admin dashboard
  - `@PostMapping("/approve-institution")` - Approve institution
  - `@GetMapping("/audit-logs")` - View audit logs

**Services:**
- `src/main/java/com/securevault/service/VerificationService.java` - Interface
- `src/main/java/com/securevault/service/impl/VerificationServiceImpl.java` - Implementation
  - **STRATEGY PATTERN** - Multiple lookup strategies
  - `verify(VerificationForm)` - Main verification orchestration
  - Verification result generation

**Strategies (Strategy Pattern):**
- `src/main/java/com/securevault/strategy/lookup/CertificateLookupStrategy.java` - Interface
  - `supports(String lookupType)` - Strategy selection
  - `lookup(String lookupValue)` - Strategy implementation

- `src/main/java/com/securevault/strategy/lookup/CertificateIdLookupStrategy.java`
  - Lookup by unique certificate ID

- `src/main/java/com/securevault/strategy/lookup/QrTokenLookupStrategy.java`
  - Lookup by QR token

**Factory Pattern:**
- `src/main/java/com/securevault/factory/VerificationResultFactory.java` - **FACTORY PATTERN**
  - Creates consistent verification result DTOs
  - `fromStatus()` - Create result without certificate details
  - `fromCertificate()` - Create result with certificate details

**Admin Services:**
- `src/main/java/com/securevault/service/InstitutionService.java` - Interface
- `src/main/java/com/securevault/service/impl/InstitutionServiceImpl.java` - Implementation
  - Institution approval/rejection logic
  - Institution status management
  - Get pending institutions

- `src/main/java/com/securevault/service/AuditLogService.java` - Interface
- `src/main/java/com/securevault/service/impl/AuditLogServiceImpl.java` - Implementation
  - Log security events
  - Log business operations
  - Query audit trail

**Repositories:**
- `src/main/java/com/securevault/repository/CertificateRepository.java` (continued)
  - `findByPayloadHash()` - Find by PDF hash
  - `findByCertificateId()` - Find by ID

- `src/main/java/com/securevault/repository/VerificationLogRepository.java`
  - Verification attempt logging

- `src/main/java/com/securevault/repository/AuditLogRepository.java`
  - Query audit logs by various criteria

- `src/main/java/com/securevault/repository/InstitutionRepository.java`
  - Institution approval queries

**Entities & Models:**
- `src/main/java/com/securevault/model/entity/VerificationLog.java`
  - Verification attempt tracking
  - Lookup mode, value, result
  - IP address tracking

- `src/main/java/com/securevault/model/entity/AuditLog.java`
  - Security and business event logging
  - Actor, action, resource tracking

- `src/main/java/com/securevault/model/enums/AuditActionType.java`
  - REGISTRATION, LOGIN, CERTIFICATE_ISSUED, CERTIFICATE_VERIFIED, CERTIFICATE_REVOKED, etc.

- `src/main/java/com/securevault/model/enums/VerificationStatus.java`
  - VALID, REVOKED, TAMPERED, NOT_FOUND

- `src/main/java/com/securevault/model/enums/InstitutionApprovalStatus.java`
  - PENDING, APPROVED, REJECTED

**DTOs:**
- `src/main/java/com/securevault/dto/VerificationForm.java`
  - Request form for verification

- `src/main/java/com/securevault/dto/VerificationResultDto.java`
  - Response with verification status and details

- `src/main/java/com/securevault/dto/AuditLogDto.java`
  - Audit log display DTO

### **Frontend Components**

**Templates:**
- `src/main/resources/templates/verification.html`
  - Public verification form (no login)
  - Certificate ID input
  - QR token input
  - PDF upload option
  - Verification result display

- `src/main/resources/templates/admin-dashboard.html`
  - Pending institution approvals
  - Approve/reject buttons
  - Active institutions list
  - Admin controls

- `src/main/resources/templates/audit-logs.html`
  - Audit log table
  - Filters by date, action type, actor
  - Export capabilities

- `src/main/resources/templates/landing.html`
  - Home page with verification links
  - Public information

### **Design Patterns & Principles**

| Pattern/Principle | Implementation |
|----------|-----------------|
| **Strategy Pattern** | CertificateLookupStrategy with ID and QR implementations |
| **Factory Pattern** | VerificationResultFactory creates consistent result DTOs |
| **SRP** | VerificationService orchestrates, strategies implement lookup algorithms |
| **OCP** | New verification strategies (e.g., blockchain) can be added without modification |
| **DIP** | Depends on strategy interface, not concrete implementations |
| **ISP** | CertificateLookupStrategy interface contains only needed methods |

### **Tests**

- `src/test/java/com/securevault/service/VerificationServiceTest.java`
  - Strategy pattern tests
  - Verification result tests
  - Hash matching tests
  - Signature verification tests

- Integration tests in `SecureVaultE2ETest.java`
  - End-to-end verification workflow
  - Strategy substitution tests
  - Admin approval workflow

### **Database Queries**

- Verification lookups optimized with indices
- Audit log filtering for compliance
- Institution approval workflow queries

### **Deliverables Checklist**
- ✅ Public verification (no authentication)
- ✅ Multiple verification methods (ID, QR, PDF)
- ✅ Verification results (VALID, REVOKED, TAMPERED, NOT_FOUND)
- ✅ Signature verification
- ✅ Hash-based integrity checking
- ✅ **STRATEGY PATTERN** for lookup methods
- ✅ **FACTORY PATTERN** for result creation
- ✅ Admin dashboard
- ✅ Institution approval workflow
- ✅ Audit logging integration
- ✅ Comprehensive verification logs
- ✅ User-friendly public interface

---

## Cross-Cutting Concerns (Shared)

### Configuration
- `src/main/java/com/securevault/config/` - All team members use
  - `SecurityConfig.java` - Shared security configuration
  - `WebConfig.java` - Shared web configuration
  - `DataInitializer.java` - Shared test data seeding

### Exception Handling
- `src/main/java/com/securevault/exception/` - All team members use
  - Custom exceptions for domain errors
  - Global exception handler in `GlobalExceptionHandler.java`

### Utilities
- `src/main/java/com/securevault/util/` - All team members use
  - Certificate ID generation
  - Payload building
  - Common utilities

### Security
- `src/main/java/com/securevault/security/` - Shared
  - Custom user details service
  - Authentication handlers

---

## Summary of Individual Contributions

| Team Member | Use Case | Key Components | Patterns | Principles |
|-------------|----------|-----------------|----------|-----------|
| **1** | Auth & Registration | AuthController, RegistrationService, SecurityConfig | Security | SRP, DIP |
| **2** | Issue & Revoke | InstitutionController, CertificateIssuanceFacade | **Facade** | SRP, DIP, OCP |
| **3** | Wallet & Export | WalletController, PdfAdapter, QrCodeAdapter | **Adapter** | SRP, DIP, OCP |
| **4** | Verify & Admin | VerificationController, AdminController, Strategy | **Strategy, Factory** | OCP, DIP, SRP |

---

## Code Metrics by Team Member

| Metric | Member 1 | Member 2 | Member 3 | Member 4 |
|--------|----------|----------|----------|----------|
| Controllers | 1 | 1 | 1 | 2 |
| Services | 2 | 2 | 2 | 3 |
| Entities | 1 | 1 | 2 | 3 |
| Repositories | 1 | 1 | 1 | 3 |
| Tests | 1 | 2 | 1 | 1 |
| Templates | 2 | 1 | 2 | 3 |
| Design Patterns | - | 1 | 1 | 2 |
| Adapters/Strategies | - | 1 | 2 | 2 |

---

## How to Verify Individual Contributions

1. **Check Git History**: Each team member should have commits with their name
2. **Code Comments**: Each file shows author and design pattern documentation
3. **Test Ownership**: Each test class focuses on team member's components
4. **Controller Routing**: Each controller handles team member's use cases
5. **Service Implementation**: Each service implements team member's business logic

---

**Prepared for Academic Evaluation**  
**Last Updated**: April 19, 2026
