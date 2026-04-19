# SecureVault: Design Patterns and Principles Documentation

## Overview

SecureVault implements industry-standard OOAD principles and design patterns to create a maintainable, extensible, and robust academic credential management system. This document maps all design patterns and SOLID principles used in the implementation.

## Total Pattern & Principle Count

- **Design Patterns: 5** (exceeding the minimum requirement of 4)
  - 1 Creational (Factory)
  - 2 Structural (Adapter, Facade)
  - 1 Behavioral (Strategy)
  - 1 Architectural (MVC - Framework Enforced)

- **Design Principles: 5 SOLID**
  - Single Responsibility Principle (SRP)
  - Open/Closed Principle (OCP)
  - Liskov Substitution Principle (LSP)
  - Interface Segregation Principle (ISP)
  - Dependency Inversion Principle (DIP)

---

## DESIGN PATTERNS USED

### 1. **MVC Architecture Pattern** (Architectural/Framework-Enforced)

**Location:** Throughout application, enforced by Spring Boot

**Description:**
The entire application is structured as an MVC (Model-View-Controller) pattern, enforced by the Spring Framework. This separates concerns into three distinct layers:

**Components:**

1. **Model Layer** (`model.entity`, `model.enums`)
   - JPA entities: `User`, `Student`, `Institution`, `Certificate`, `Wallet`, `AuditLog`, `VerificationLog`
   - Database-backed persistent objects

2. **View Layer** (`src/main/resources/templates/`)
   - Thymeleaf templates (HTML with server-side rendering)
   - Pages: landing.html, login.html, register.html, wallet.html, institution-dashboard.html, admin-dashboard.html, verification.html
   - Bootstrap CSS for responsive UI

3. **Controller Layer** (`controller/`)
   - `AuthController`: Handles registration and login
   - `WalletController`: Manages student certificate viewing
   - `InstitutionController`: Manages certificate issuance and revocation
   - `VerificationController`: Public verification endpoint
   - `AdminController`: Admin dashboard and approvals
   - `HomeController`: Landing page and navigation

**Benefits:**
- Clear separation of concerns
- Testability of business logic independent of UI
- Reusable model entities across different views
- Flexible view switching without model/controller changes

**Code Reference:** Spring MVC annotations (`@Controller`, `@PostMapping`, `@GetMapping`)

---

### 2. **Facade Pattern** (Structural)

**Location:** `facade/CertificateIssuanceFacade.java` and `facade/impl/CertificateIssuanceFacadeImpl.java`

**Description:**
Provides a simplified interface to complex subsystem of certificate issuance. Coordinates multiple services and repositories to handle the complete issuance workflow without exposing complexity to clients.

**Problem Solved:**
Without Facade, certificate issuance would require clients to:
1. Check institution approval status
2. Verify duplicate certificates
3. Generate certificate ID
4. Compute SHA-256 hash
5. Sign with RSA private key
6. Store in database
7. Link to wallet
8. Record audit log

This results in tight coupling and code duplication.

**Solution:**
```java
@Service
public class CertificateIssuanceFacadeImpl implements CertificateIssuanceFacade {
    public Certificate issue(IssueCertificateRequest request) {
        // Single method orchestrates all steps
    }
}
```

**Coordinated Services:**
- `CryptoService`: Cryptographic operations (hashing, signing)
- `AuditLogService`: Recording security events
- `CertificateRepository`: Persistence
- `StudentRepository`: Student lookup
- `InstitutionRepository`: Institution validation

**Benefits:**
- High-level abstraction over complex operations
- Single point of change for issuance logic
- Encapsulation of dependencies
- Testable as a unit

**Design Principles Applied:**
- **SRP**: Facade handles orchestration only, delegates actual work
- **DIP**: Depends on service interfaces, not implementations

---

### 3. **Strategy Pattern** (Behavioral)

**Location:** `strategy/lookup/CertificateLookupStrategy.java` and implementations

**Implementations:**
1. `CertificateIdLookupStrategy`: Looks up by unique certificate ID
2. `QrTokenLookupStrategy`: Looks up by QR token

**Description:**
Encapsulates multiple certificate lookup algorithms and makes them interchangeable. Allows runtime selection based on verification input type.

**Problem Solved:**
Conditional branching in verification logic:
```java
// WITHOUT Strategy Pattern
if (lookupType == "CERTIFICATE_ID") {
    certificate = findByCertificateId(lookupValue);
} else if (lookupType == "QR_TOKEN") {
    certificate = findByQrToken(lookupValue);
}
```

This violates OCP (Open/Closed Principle).

**Solution:**
```java
// WITH Strategy Pattern
CertificateLookupStrategy strategy = lookupStrategies.stream()
    .filter(candidate -> candidate.supports(form.getLookupType()))
    .findFirst()
    .orElseThrow(...);
Certificate certificate = strategy.lookup(form.getLookupValue()).orElse(null);
```

**Extensibility:**
New lookup methods can be added without modifying `VerificationService`:
- Biometric verification strategy
- Blockchain-based lookup strategy
- Multi-signature verification strategy

Simply implement `CertificateLookupStrategy` and Spring auto-discovers it.

**Benefits:**
- Flexible algorithm selection
- Easy to add new verification methods
- Violates no design principles
- Testable strategy implementations independently

**Design Principles Applied:**
- **OCP**: Open for new strategies, closed for modification
- **DIP**: Depends on interface, not implementations
- **SRP**: Each strategy has one responsibility

---

### 4. **Adapter Pattern** (Structural)

**Location:** `adapter/CryptoAdapter.java`, `adapter/impl/JcaCryptoAdapter.java`, `adapter/impl/ZxingQrCodeAdapter.java`, `adapter/impl/OpenPdfAdapter.java`

**Description:**
Wraps external library APIs into domain-specific interfaces, decoupling application from specific library implementations.

**Three Adapters Implemented:**

**A) CryptoAdapter**
- **Purpose**: Abstracts Java Cryptography Architecture (JCA)
- **Operations**: Hashing (SHA-256), Key generation (RSA-2048), Signing, Verification
- **Benefit**: Can switch to Bouncy Castle, Hardware Security Module (HSM), or blockchain-based signing
- **Implementation**: `JcaCryptoAdapter`

**B) QrCodeAdapter**
- **Purpose**: Abstracts QR code generation library (ZXing)
- **Operations**: Generate QR codes from certificate tokens
- **Benefit**: Can switch to different QR library or alternative 2D barcode formats
- **Implementation**: `ZxingQrCodeAdapter`

**C) PdfAdapter**
- **Purpose**: Abstracts PDF operations
- **Operations**: PDF manipulation, signing, validation
- **Benefit**: Can switch to different PDF library
- **Implementation**: `OpenPdfAdapter`

**Problem Solved:**
Without adapters, crypto operations scattered throughout code:
```java
// Tightly coupled to JCA
KeyPair keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
Signature sig = Signature.getInstance("SHA256withRSA");
```

**Solution:**
```java
// Decoupled through adapter
CryptoAdapter cryptoAdapter = new JcaCryptoAdapter();
KeyPair keyPair = cryptoAdapter.generateKeyPair();
String signature = cryptoAdapter.sign(payload, privateKey);
```

**Benefits:**
- Library switching without code changes
- Testability through mock adapters
- Single point of change for library updates
- Clear separation between domain logic and infrastructure

**Design Principles Applied:**
- **DIP**: Depends on adapter interface, not JCA classes directly
- **SRP**: Each adapter handles one integration concern
- **OCP**: Open for new adapter implementations

---

### 5. **Factory Pattern** (Creational)

**Location:** `factory/VerificationResultFactory.java`

**Description:**
Centralizes creation logic for verification result objects, ensuring consistent structure and formatting.

**Problem Solved:**
Scattered object creation:
```java
// Inconsistent construction
VerificationResultDto result1 = new VerificationResultDto(status, message, ...);
VerificationResultDto result2 = new VerificationResultDto(...); // Different order, missing fields
```

**Solution:**
```java
// Consistent through factory
VerificationResultDto result = resultFactory.fromStatus(status, message);
// or
VerificationResultDto result = resultFactory.fromCertificate(status, message, certificate);
```

**Factory Methods:**
1. `fromStatus(VerificationStatus, String)`: For cases without certificate details
2. `fromCertificate(VerificationStatus, String, Certificate)`: For complete certificate info

**Benefits:**
- Single point of change for construction logic
- Consistent title formatting (`NOT_FOUND` → `NOT FOUND`)
- Easy to add new construction patterns
- Encapsulation of DTO complexity

**Design Principles Applied:**
- **SRP**: Factory has one responsibility: creating result DTOs
- **OCP**: Can add new factory methods without modifying existing ones

---

## SOLID DESIGN PRINCIPLES

### 1. **Single Responsibility Principle (SRP)**

Each class has one reason to change and one responsibility.

**Examples:**

| Class | Responsibility |
|-------|-----------------|
| `CertificateIssuanceFacadeImpl` | Orchestrate certificate issuance workflow |
| `CryptoServiceImpl` | Perform cryptographic operations |
| `AuditLogServiceImpl` | Record audit trail events |
| `VerificationServiceImpl` | Orchestrate certificate verification workflow |
| `VerificationResultFactory` | Create verification result DTOs |
| `RegistrationServiceImpl` | Handle user registration flows |
| `InstitutionServiceImpl` | Manage institution lifecycle |
| `WalletServiceImpl` | Manage student certificate wallets |

**Why This Matters:**
- Changes to hashing algorithm only affect `CryptoServiceImpl`
- Changes to audit format only affect `AuditLogServiceImpl`
- Easy to test each class independently
- Easy to understand each class's purpose

**Code Evidence:**
```java
// Good SRP: Each class focused on one concern
@Service
public class AuditLogServiceImpl implements AuditLogService {
    // Only responsible for audit logging, nothing else
    public void log(String email, AuditActionType action, String resourceType, 
                    String resourceId, String details, String ipAddress, boolean success) {
        // Single responsibility: create and persist audit logs
    }
}
```

---

### 2. **Open/Closed Principle (OCP)**

Software entities should be open for extension but closed for modification.

**Examples:**

**Strategy Pattern - Extensibility Without Modification:**
```java
// Existing code remains unchanged
@Service
public class VerificationServiceImpl {
    private final List<CertificateLookupStrategy> lookupStrategies; // Spring injects all
    
    public VerificationResultDto verify(VerificationForm form) {
        // Works with ANY number of strategies
        CertificateLookupStrategy strategy = lookupStrategies.stream()
            .filter(candidate -> candidate.supports(form.getLookupType()))
            .findFirst()
            .orElseThrow(...);
    }
}

// Adding new lookup method DOES NOT require changing VerificationServiceImpl
@Component
public class BlockchainLookupStrategy implements CertificateLookupStrategy {
    @Override
    public boolean supports(String lookupType) {
        return "BLOCKCHAIN".equals(lookupType);
    }
    
    @Override
    public Optional<Certificate> lookup(String lookupValue) {
        // Query blockchain network
    }
}
```

**Adapter Pattern - Library Switching Without Code Changes:**
```java
// Original implementation using JCA
public class JcaCryptoAdapter implements CryptoAdapter {
    // Uses Java Cryptography Architecture
}

// New implementation using Hardware Security Module (HSM)
// DOES NOT require changing application code
public class HsmCryptoAdapter implements CryptoAdapter {
    // Uses HSM for key operations
}

// Application code remains identical:
@Autowired
private CryptoService cryptoService; // Adapter injected by Spring
```

**Benefits:**
- New features added through extension, not modification
- Reduced risk of breaking existing functionality
- Facilitates TDD (write tests, then implement)

---

### 3. **Liskov Substitution Principle (LSP)**

Objects of superclass should be substitutable with objects of subclasses without breaking functionality.

**Example:**
```java
// All CertificateLookupStrategy implementations are substitutable
List<CertificateLookupStrategy> strategies = List.of(
    new CertificateIdLookupStrategy(repo),
    new QrTokenLookupStrategy(repo),
    new BlockchainLookupStrategy(blockchainClient) // Can be substituted seamlessly
);

// Works identically regardless of which strategy is used
for (CertificateLookupStrategy strategy : strategies) {
    Optional<Certificate> cert = strategy.lookup(searchValue);
    if (cert.isPresent()) return cert.get();
}
```

**Benefits:**
- Polymorphic behavior guaranteed
- Interchangeable implementations
- Type safety maintained

---

### 4. **Interface Segregation Principle (ISP)**

Clients should not depend on interfaces they don't use.

**Good ISP - Segregated Interfaces:**
```java
// Small, focused interfaces
public interface CryptoAdapter {
    String hash(byte[] content);
    String sign(String payload, String base64PrivateKey);
    boolean verify(String payload, String signature, String base64PublicKey);
}

public interface QrCodeAdapter {
    String generateQrCode(String content);
}

public interface PdfAdapter {
    byte[] extractContent(byte[] pdfBytes);
}

// NOT a bloated interface like:
// public interface CryptoQrPdfAdapter { ... }
// which would force implementers to implement unrelated methods
```

**Benefits:**
- Classes depend only on methods they actually use
- Easy to mock for testing
- Reduces coupling between components
- Clear contracts

---

### 5. **Dependency Inversion Principle (DIP)**

Depend on abstractions, not concrete implementations.

**Example - DIP Applied:**
```java
// GOOD: Depends on abstractions
@Service
public class VerificationServiceImpl {
    private final CryptoService cryptoService;        // Interface, not concrete
    private final List<CertificateLookupStrategy> strategies; // Interface, not concrete
    private final VerificationResultFactory factory;  // Abstract factory
    
    // Spring injects implementations at runtime
    public VerificationServiceImpl(
        CryptoService cryptoService,
        List<CertificateLookupStrategy> strategies,
        VerificationResultFactory factory
    ) {
        this.cryptoService = cryptoService;
        this.strategies = strategies;
        this.factory = factory;
    }
}

// BAD (violates DIP):
// public class VerificationServiceImpl {
//     private final JcaCryptoAdapter crypto = new JcaCryptoAdapter();  // Concrete class!
//     // Tightly coupled to JCA implementation
// }
```

**Benefits:**
- Easy to swap implementations
- Facilitates unit testing through mocks/stubs
- Reduces coupling between modules
- Enables configuration-based runtime switching

**How Spring Achieves This:**
- Spring's dependency injection provides DIP automatically
- `@Autowired`, constructor injection resolve to interfaces
- Configuration determines concrete implementation
- Runtime switching without code changes

---

## DESIGN PATTERNS & PRINCIPLES MAPPING

| Pattern/Principle | Component | Benefit |
|------------------|-----------|---------|
| **MVC** | Entire app | Clear separation, testability |
| **Facade** | CertificateIssuanceFacade | Simplifies complex workflow |
| **Strategy** | CertificateLookupStrategy | Extensible verification methods |
| **Adapter** | CryptoAdapter, QrCodeAdapter, PdfAdapter | Library independence |
| **Factory** | VerificationResultFactory | Consistent object creation |
| **SRP** | All services | Single responsibility per class |
| **OCP** | Strategy, Adapter patterns | Extensible without modification |
| **LSP** | All strategy implementations | Polymorphic substitutability |
| **ISP** | All interfaces | Focused client dependencies |
| **DIP** | Dependency injection throughout | Decoupled from implementations |

---

## ARCHITECTURAL LAYERS

### Presentation Layer (Handles HTTP)
- Controllers: Bind requests to DTOs
- Templates: Render Thymeleaf pages
- **Principles:** SRP, DIP

### Service Layer (Business Logic)
- Orchestrates workflows using facades
- Applies business rules
- Delegates to lower layers
- **Patterns:** Facade, Strategy, Factory
- **Principles:** SRP, DIP, OCP

### Persistence Layer (Data Access)
- JPA entities
- Spring Data repositories
- **Principles:** SRP, DIP

### Integration Layer (External Services)
- Adapter pattern for crypto, QR, PDF
- **Patterns:** Adapter
- **Principles:** DIP

---

## TESTING IMPLICATIONS

The design patterns and principles enable:

1. **Unit Testing:**
   - Mock services through interfaces (DIP)
   - Test strategies independently (SRP)
   - Test factory construction logic

2. **Integration Testing:**
   - Facade coordinates complex flows (SRP)
   - Adapter swappable for test implementations
   - Verification strategy polymorphism testable

3. **End-to-End Testing:**
   - MVC separation allows independent component testing
   - Comprehensive audit logs for verification

---

## CONCLUSION

SecureVault demonstrates mature OOAD practices through:
- **5 established design patterns** addressing common architectural problems
- **5 SOLID principles** ensuring maintainable, extensible code
- **Clear separation of concerns** through layered architecture
- **Dependency injection** throughout for decoupling
- **Interface-based design** enabling testability and flexibility

These patterns and principles enable the system to grow and evolve without breaking existing functionality, making it suitable for academic evaluation and real-world deployment.
