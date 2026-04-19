package com.securevault.strategy.lookup;

import com.securevault.model.entity.Certificate;
import java.util.Optional;

/**
 * DESIGN PATTERN: Strategy Pattern (Behavioral)
 * DESIGN PRINCIPLES: OCP (Open/Closed), DIP (Dependency Inversion), SRP (Single Responsibility)
 *
 * This interface defines a strategy for looking up certificates using different criteria.
 * It encapsulates the algorithm selection and encapsulation of lookup logic.
 *
 * DESIGN PATTERN EXPLANATION:
 * - Strategy Pattern (Behavioral): Defines a family of algorithms (different lookup methods),
 *   encapsulates each one, and makes them interchangeable. The context (VerificationService)
 *   can select the appropriate strategy at runtime based on verification input type.
 *
 * WHY THIS PATTERN?
 * Without strategies, VerificationService would contain conditional logic:
 *   if (lookupType == "CERTIFICATE_ID") { ... }
 *   else if (lookupType == "QR_TOKEN") { ... }
 *   else if (lookupType == "PDF") { ... }
 *
 * This violates OCP (closed for modification) - adding new lookup types requires modifying
 * the verification logic. With Strategy pattern, new lookup types can be added as new
 * strategy implementations without touching existing code.
 *
 * DESIGN PRINCIPLES:
 * - Open/Closed Principle (OCP): Open for extension through new strategy implementations
 *   (e.g., BiometricLookupStrategy, BlockchainLookupStrategy). Closed for modification -
 *   core verification logic remains unchanged.
 *
 * - Dependency Inversion Principle (DIP): VerificationService depends on CertificateLookupStrategy
 *   interface, not concrete implementations. Spring injects all implementations as a List.
 *
 * - Single Responsibility Principle (SRP): Each strategy implementation has one responsibility:
 *   implementing one specific lookup algorithm.
 *
 * CONCRETE IMPLEMENTATIONS:
 * 1. CertificateIdLookupStrategy: Lookup by unique certificate ID
 * 2. QrTokenLookupStrategy: Lookup by QR token (QR code encoded in certificate)
 * 3. PDF-based: Implicit in VerificationService when neither ID nor QR is provided
 *
 * EXTENSIBILITY EXAMPLE:
 * To add blockchain-based certificate verification:
 * 1. Create class BlockchainLookupStrategy implements CertificateLookupStrategy
 * 2. Implement supports("BLOCKCHAIN")
 * 3. Implement lookup() to query blockchain network
 * 4. Spring will automatically discover and inject it
 * 5. VerificationService uses it without modification
 *
 * This demonstrates the power of the Strategy Pattern for extensible architectures.
 */
public interface CertificateLookupStrategy {

    /**
     * Determines if this strategy supports the given lookup type.
     * Spring uses this to select the appropriate strategy at runtime.
     *
     * @param lookupType the type of lookup (e.g., "CERTIFICATE_ID", "QR_TOKEN")
     * @return true if this strategy handles this lookup type
     */
    boolean supports(String lookupType);

    /**
     * Performs the certificate lookup using this strategy's algorithm.
     *
     * @param lookupValue the value to search for (e.g., certificate ID, QR token)
     * @return Optional containing the found certificate, or empty if not found
     */
    Optional<Certificate> lookup(String lookupValue);
}
