package com.securevault.facade;

import com.securevault.dto.IssueCertificateRequest;
import com.securevault.model.entity.Certificate;

/**
 * DESIGN PATTERN: Facade
 *
 * This interface acts as a facade that simplifies complex certificate issuance operations.
 * It coordinates multiple services and repositories to provide a unified interface for the certificate issuance workflow.
 *
 * DESIGN PRINCIPLES:
 * - Single Responsibility Principle (SRP): Focused solely on orchestrating the issuance process
 * - Facade Pattern: Provides simplified interface to complex subsystem interactions
 * - Separation of Concerns: Separates business logic orchestration from individual service responsibilities
 *
 * The facade coordinates:
 * 1. Duplicate certificate validation
 * 2. Cryptographic signing of certificate payloads
 * 3. PDF document storage
 * 4. Wallet linkage
 * 5. Audit log recording
 *
 * Without this facade, clients would need to orchestrate all these steps directly,
 * leading to tight coupling and code duplication. This facade provides abstraction over
 * the complexity and maintains high cohesion within the issuance domain.
 */
public interface CertificateIssuanceFacade {

    /**
     * Issues a new academic certificate with cryptographic signing and audit logging.
     *
     * @param request The certificate issuance request containing student details and PDF data
     * @return The issued Certificate entity with signature and hash
     * @throws DuplicateCertificateException if an active certificate already exists for the given student/course/year
     * @throws ResourceNotFoundException if the institution or student cannot be found
     * @throws IllegalStateException if the institution is not approved or inactive
     */
    Certificate issue(IssueCertificateRequest request);
}
