package com.securevault.factory;

import com.securevault.dto.VerificationResultDto;
import com.securevault.model.entity.Certificate;
import com.securevault.model.enums.VerificationStatus;
import org.springframework.stereotype.Component;

/**
 * DESIGN PATTERN: Factory Method Pattern (Creational)
 * DESIGN PRINCIPLES: SRP (Single Responsibility), OCP (Open/Closed)
 *
 * This factory encapsulates the creation logic for verification result DTOs,
 * providing a consistent way to construct VerificationResultDto objects.
 *
 * DESIGN PATTERN EXPLANATION:
 * - Factory Pattern (Creational): Centralizes object creation logic. Instead of instantiating
 *   VerificationResultDto directly throughout the code (using 'new'), clients use this factory.
 *   This allows modification of creation logic without affecting clients.
 *
 * BENEFITS:
 * 1. Single Point of Change: If VerificationResultDto construction rules change,
 *    only this factory needs modification.
 * 2. Encapsulation: Complex creation logic is hidden from clients.
 * 3. Consistency: All verification results are constructed identically.
 * 4. Flexibility: New factory methods can be added for different result types
 *    without modifying existing code (OCP).
 *
 * DESIGN PRINCIPLES:
 * - Single Responsibility Principle (SRP): This class has one responsibility:
 *   creating VerificationResultDto instances with consistent structure.
 *
 * - Open/Closed Principle (OCP): Open for extension - new factory methods can be added
 *   (e.g., fromCertificateList() for batch verification). Closed for modification -
 *   existing factory methods remain stable.
 *
 * USAGE PATTERN:
 * Instead of: new VerificationResultDto(..., ..., ...)
 * Use: resultFactory.fromStatus(VerificationStatus.VALID, "message")
 *      or: resultFactory.fromCertificate(VerificationStatus.TAMPERED, "message", cert)
 *
 * This ensures all results follow the same construction pattern and contain
 * properly formatted title strings (e.g., "NOT_FOUND" → "NOT FOUND").
 */
@Component
public class VerificationResultFactory {

    /**
     * Creates a VerificationResultDto based on status and message alone.
     * Used for cases where certificate details are not available (e.g., NOT_FOUND).
     *
     * @param status the verification status
     * @param message human-readable message
     * @return VerificationResultDto with formatted title
     */
    public VerificationResultDto fromStatus(VerificationStatus status, String message) {
        return VerificationResultDto.builder()
            .status(status)
            .title(status.name().replace('_', ' '))
            .message(message)
            .build();
    }

    /**
     * Creates a VerificationResultDto with complete certificate information.
     * Used for successful verifications where certificate metadata is needed.
     *
     * @param status the verification status
     * @param message human-readable message
     * @param certificate the certificate entity with full details
     * @return VerificationResultDto with certificate details
     */
    public VerificationResultDto fromCertificate(VerificationStatus status, String message, Certificate certificate) {
        return VerificationResultDto.builder()
            .status(status)
            .title(status.name().replace('_', ' '))
            .message(message)
            .certificateId(certificate.getCertificateId())
            .courseName(certificate.getCourseName())
            .institutionName(certificate.getInstitutionName())
            .studentName(certificate.getStudentName())
            .issueDate(certificate.getIssueDate().toString())
            .build();
    }
}
