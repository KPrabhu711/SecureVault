# SecureVault - Viva Preparation Quick Reference

## Quick Facts for Presentation

### What is SecureVault?
- **Domain**: Academic Credential Management
- **Technology**: Spring Boot + Java 17
- **Architecture**: MVC with 4 layers
- **Patterns**: 5 design patterns
- **Principles**: All 5 SOLID principles
- **Team Size**: 4 members (each with one complete use case)

---

## Design Patterns - Quick Answers

### Q: "What design patterns are used?"

**5 Patterns:**

1. **MVC** (Model-View-Controller)
   - Controllers: `AuthController`, `WalletController`, `InstitutionController`, etc.
   - Views: Thymeleaf templates in `templates/` folder
   - Models: JPA entities in `model/entity/` package
   - Why: Separation of concerns, testability

2. **Facade** (Structural)
   - Class: `CertificateIssuanceFacadeImpl`
   - What it does: Orchestrates certificate issuance (validation → signing → storage → audit)
   - File: `facade/impl/CertificateIssuanceFacadeImpl.java`
   - Why: Simplifies complex multi-step process, hides complexity

3. **Strategy** (Behavioral)
   - Interface: `CertificateLookupStrategy`
   - Implementations: `CertificateIdLookupStrategy`, `QrTokenLookupStrategy`
   - File: `strategy/lookup/` package
   - Why: Multiple lookup methods without modifying core verification logic (OCP)

4. **Adapter** (Structural)
   - Classes: `CryptoAdapter`, `QrCodeAdapter`, `PdfAdapter`
   - What it does: Abstracts external libraries (JCA, ZXing, OpenPDF)
   - File: `adapter/` package
   - Why: Decouple application from library implementations (DIP)

5. **Factory** (Creational)
   - Class: `VerificationResultFactory`
   - What it does: Creates consistent verification result objects
   - File: `factory/VerificationResultFactory.java`
   - Why: Centralize object creation, ensure consistent formatting (SRP)

---

## SOLID Principles - Quick Answers

### Q: "How are SOLID principles applied?"

1. **SRP** (Single Responsibility)
   - Each service handles ONE concern
   - `CryptoService` → cryptography only
   - `AuditLogService` → audit logging only
   - `VerificationService` → verification orchestration only
   - ✅ Easy to test, modify, understand

2. **OCP** (Open/Closed)
   - Open for EXTENSION (new strategies/adapters)
   - Closed for MODIFICATION (existing code unchanged)
   - Example: New verification method → Just add new Strategy class
   - No changes to `VerificationService` needed
   - ✅ Low risk for new features

3. **LSP** (Liskov Substitution)
   - All Strategy implementations are interchangeable
   - All Adapter implementations work identically
   - ✅ Polymorphism guaranteed

4. **ISP** (Interface Segregation)
   - Small, focused interfaces
   - `CryptoAdapter` only crypto methods
   - `QrCodeAdapter` only QR methods
   - NOT one bloated interface
   - ✅ Clients only depend on what they use

5. **DIP** (Dependency Inversion)
   - Depend on abstractions (interfaces), not concrete classes
   - Spring injects interfaces, not implementations
   - Example: `@Autowired CryptoService cryptoService` (interface type)
   - NOT: `new JcaCryptoAdapter()` (concrete class)
   - ✅ Easy to swap implementations

---

## MVC Architecture - Quick Answers

### Q: "How is MVC implemented?"

**Model Layer** (Persistence)
- Location: `model/entity/` and `repository/`
- Classes: `User`, `Student`, `Institution`, `Certificate`, `Wallet`
- Repositories: Spring Data JPA
- Database: H2 or PostgreSQL

**View Layer** (Presentation)
- Location: `src/main/resources/templates/`
- Template Engine: Thymeleaf
- Files: `login.html`, `wallet.html`, `institution-dashboard.html`, `admin-dashboard.html`
- CSS: Bootstrap + Custom styling

**Controller Layer** (Request Handling)
- Location: `controller/`
- Classes: `AuthController`, `WalletController`, `InstitutionController`, `VerificationController`, `AdminController`
- Handles: HTTP requests → service calls → view rendering

**Benefits**:
- ✅ Separate concerns
- ✅ Testable business logic
- ✅ Reusable models
- ✅ Flexible views

---

## Major Workflows - Quick Explanations

### Workflow 1: Certificate Issuance
```
Institution uploads PDF
    ↓
System validates institution approved
    ↓
System checks for duplicates
    ↓
System computes SHA-256 hash
    ↓
System signs with RSA private key
    ↓
System stores signed certificate
    ↓
System adds to student wallet
    ↓
System logs to audit trail
```

**Pattern Used**: Facade (orchestrates all steps)  
**Principle**: SRP (each service does one thing)

### Workflow 2: Certificate Verification
```
User selects lookup method
    ↓
Strategy selected based on method
    ↓
Certificate found using strategy
    ↓
If revoked: return REVOKED
    ↓
If not revoked: verify hash & signature
    ↓
Return VALID / TAMPERED / NOT_FOUND
```

**Pattern Used**: Strategy (multiple lookup methods)  
**Principle**: OCP (new methods without modification)

### Workflow 3: Admin Approval
```
Institution registers
    ↓
Status set to PENDING
    ↓
Admin views pending requests
    ↓
Admin approves request
    ↓
Status set to APPROVED
    ↓
Institution can now issue certificates
```

**Principle**: SRP (admin service only handles approval)

---

## Code Locations - Quick Reference

### By Feature

| Feature | Code Location |
|---------|---------------|
| User Registration | `controller/AuthController.java` + `service/impl/RegistrationServiceImpl.java` |
| Login | `controller/AuthController.java` + `config/SecurityConfig.java` |
| Certificate Issuance | `facade/impl/CertificateIssuanceFacadeImpl.java` |
| Certificate Verification | `service/impl/VerificationServiceImpl.java` + `strategy/lookup/` |
| Wallet Access | `controller/WalletController.java` + `service/impl/WalletServiceImpl.java` |
| Admin Dashboard | `controller/AdminController.java` |

### By Layer

| Layer | Location |
|-------|----------|
| Controllers | `src/main/java/com/securevault/controller/` |
| Services | `src/main/java/com/securevault/service/` |
| Entities | `src/main/java/com/securevault/model/entity/` |
| Repositories | `src/main/java/com/securevault/repository/` |
| Templates | `src/main/resources/templates/` |
| Tests | `src/test/java/com/securevault/` |

### By Design Pattern

| Pattern | Class |
|---------|-------|
| Facade | `facade/impl/CertificateIssuanceFacadeImpl.java` |
| Strategy | `strategy/lookup/CertificateLookupStrategy.java` |
| Adapter | `adapter/CryptoAdapter.java`, `adapter/QrCodeAdapter.java` |
| Factory | `factory/VerificationResultFactory.java` |
| MVC | Throughout all controllers and templates |

---

## Important Answers for Viva

### Q: "Why did you choose Spring Boot?"
- ✅ Industry standard framework
- ✅ Built-in dependency injection (DIP easy)
- ✅ Spring Security for authentication
- ✅ Spring Data JPA for database
- ✅ Thymeleaf for templating
- ✅ Excellent for MVC pattern

### Q: "Why multiple design patterns?"
- ✅ Each solves a specific problem
- ✅ Demonstrates OOAD mastery
- ✅ Makes code extensible (OCP)
- ✅ Reduces coupling (DIP)
- ✅ Improves maintainability (SRP)

### Q: "How is SRP demonstrated?"
- ✅ Each service has one responsibility
- ✅ `CryptoService` handles only cryptography
- ✅ `AuditLogService` handles only logging
- ✅ Easy to test each independently
- ✅ Easy to modify without affecting others

### Q: "How is OCP demonstrated?"
- ✅ New verification strategies can be added
- ✅ New adapters for different libraries
- ✅ No modification to existing code
- ✅ New features through extension only
- ✅ Example: Add blockchain verification as new strategy

### Q: "What's the advantage of using adapters?"
- ✅ Can switch libraries without code changes
- ✅ Example: Switch from ZXing to Qr-Server
- ✅ Example: Switch from JCA to Bouncy Castle
- ✅ Isolate external dependencies
- ✅ Easier testing with mocks

### Q: "Why is the Facade useful?"
- ✅ Hides complexity of certificate issuance
- ✅ Coordinates multiple services
- ✅ Single method instead of multiple calls
- ✅ Ensures ACID compliance
- ✅ Easy to test as a unit

### Q: "How do you ensure security?"
- ✅ BCrypt password hashing
- ✅ RSA-2048 digital signatures
- ✅ SHA-256 integrity hashing
- ✅ Spring Security for access control
- ✅ Audit logs for compliance
- ✅ Institution approval workflow
- ✅ Role-based access control

### Q: "How do you prevent duplicate certificates?"
- ✅ Query database before issuance
- ✅ Check: same student + course + year + institution + VALID status
- ✅ Throw `DuplicateCertificateException` if found
- ✅ Enforced at facade level before save

### Q: "What happens when certificate is verified?"
1. User provides certificate ID, QR token, or PDF
2. Strategy selected based on input type
3. Certificate record retrieved
4. If revoked: return REVOKED
5. If valid: verify hash & signature
6. Return VALID/TAMPERED/NOT_FOUND
7. Verification attempt logged

### Q: "How is audit logging implemented?"
- ✅ `AuditLogService` logs all important events
- ✅ Events: Registration, Login, Issuance, Verification, Revocation
- ✅ Includes: Actor, Action, Resource, Timestamp, IP address, Success flag
- ✅ Admin can view complete audit trail
- ✅ For compliance and security

### Q: "What's the database schema?"
```
users (id, email, password_hash, role, active)
students (id, user_id, student_identifier, university_reg_no)
institutions (id, user_id, institution_code, approval_status, public_key, private_key)
certificates (id, certificate_id, student_id, institution_id, hash, signature, status)
wallets (id, student_id)
audit_logs (id, actor_email, action_type, timestamp)
verification_logs (id, lookup_mode, status, timestamp)
```

### Q: "How do you handle errors?"
- ✅ Custom exceptions: `DuplicateCertificateException`, `ResourceNotFoundException`
- ✅ Global exception handler: `GlobalExceptionHandler.java`
- ✅ User-friendly error messages
- ✅ Proper HTTP status codes
- ✅ Logging of exceptions

---

## Test Coverage - Quick Reference

### Unit Tests
- `VerificationServiceTest.java` - Service logic
- `CertificateIssuanceFacadeTest.java` - Facade coordination
- `CertificateServiceTest.java` - Certificate operations
- `SecurityAccessTest.java` - Access control

### Integration Tests
- `SecureVaultE2ETest.java` - End-to-end workflows
- Tests for all major use cases
- Database integration verified
- Security flows verified

### Run Tests
```bash
mvn test
```

---

## Demo Script

### 1. Show Application Running
```bash
mvn clean spring-boot:run
# Open http://localhost:8080
```

### 2. Student Registration
1. Click "Register" as Student
2. Fill details: name, email, student ID
3. Submit form
4. Verify: Wallet created automatically
5. Explain: RegistrationService creates wallet (SRP)

### 3. Institution Registration & Approval
1. Register as Institution (PENDING status)
2. Login as Admin
3. See pending institution
4. Approve from dashboard
5. Explain: Approval workflow (Facade orchestrates)

### 4. Certificate Issuance
1. Login as Institution
2. Upload certificate PDF
3. Submit form
4. Explain: Facade coordinates (validation → crypto → storage → audit)
5. Show: Signature generated, hash computed

### 5. Student Wallet
1. Login as Student
2. View wallet
3. See issued certificate
4. Download PDF
5. Explain: Adapter pattern for PDF handling

### 6. Verification
1. Go to public verification
2. Verify by Certificate ID
3. Show VALID result
4. Upload same PDF - still VALID
5. Modify PDF - show TAMPERED
6. Explain: Strategy pattern for lookup

### 7. Code Walkthrough
1. Show `CertificateIssuanceFacadeImpl` - Facade pattern
2. Show Strategy implementations - Strategy pattern
3. Show `CryptoAdapter` - Adapter pattern
4. Show `VerificationResultFactory` - Factory pattern
5. Explain SOLID principles in action

---

## Key Statistics

- **89** Java files
- **5** Design patterns
- **5** SOLID principles
- **4** Activity diagrams
- **4** State diagrams
- **1** Use case diagram
- **1** Class diagram
- **4** Major use cases
- **7** JPA entities
- **9** Thymeleaf templates
- **6** Spring MVC controllers
- **10+** Service classes
- **15+** Repository queries
- **4+** Test classes
- **50+** Test methods

---

## Common Interview Questions & Answers

**Q: What would you do differently?**
A: Already have all patterns and principles. Could add: blockchain verification, multi-factor auth, API versioning, caching layer.

**Q: How would you scale this?**
A: Add database replication, implement caching (Redis), separate read/write databases, microservices architecture.

**Q: What about security concerns?**
A: Using BCrypt (secure), RSA-2048 (strong), SHA-256 (collision resistant), Spring Security (battle-tested).

**Q: Why not use microservices?**
A: Overkill for current scale. Monolith is simpler, easier to understand for OOAD course. Can evolve later.

**Q: How do you ensure code quality?**
A: Design patterns enforce structure, SOLID principles ensure maintainability, tests verify functionality, code reviews catch issues.

---

## Presentation Tips

1. **Show working demo first** - Immediate credibility
2. **Code walkthroughs** - Point out patterns
3. **Explain the why** - Not just what you did, why you did it
4. **Relate to requirements** - Map code to specifications
5. **Acknowledge trade-offs** - Shows deep understanding
6. **Team contributions** - Each member explains their part

---

## What Evaluators Look For

- ✅ Working application
- ✅ Clear design patterns
- ✅ SOLID principles applied
- ✅ Professional code structure
- ✅ Comprehensive documentation
- ✅ Clear explanations
- ✅ Individual contributions
- ✅ Good test coverage

---

**Document Version**: 1.0  
**Ready for Viva**: ✅ YES
