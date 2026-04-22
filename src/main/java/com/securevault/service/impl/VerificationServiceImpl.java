package com.securevault.service.impl;

import com.securevault.dto.VerificationForm;
import com.securevault.dto.VerificationResultDto;
import com.securevault.factory.VerificationResultFactory;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.VerificationLog;
import com.securevault.model.enums.AuditActionType;
import com.securevault.model.enums.CertificateStatus;
import com.securevault.model.enums.VerificationStatus;
import com.securevault.repository.CertificateRepository;
import com.securevault.repository.VerificationLogRepository;
import com.securevault.service.AuditLogService;
import com.securevault.service.CryptoService;
import com.securevault.service.VerificationService;
import com.securevault.strategy.lookup.CertificateLookupStrategy;
import com.securevault.util.CertificatePayloadBuilder;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * DESIGN PATTERN: Strategy Pattern with Multiple Implementations
 * DESIGN PRINCIPLES: OCP (Open/Closed), SRP (Single Responsibility), DIP (Dependency Inversion)
 *
 * This service demonstrates the Strategy Pattern for flexible certificate lookup and verification.
 *
 * DESIGN PATTERNS APPLIED:
 * - Strategy Pattern (Behavioral): Uses CertificateLookupStrategy implementations to support
 *   multiple lookup modes (by Certificate ID, by QR Token, by PDF upload) without modifying
 *   the verification logic. New lookup strategies can be added without changing this class.
 *
 * - Factory Pattern: VerificationResultFactory is used to create consistent verification result DTOs
 *   based on verification status, ensuring consistent response structure.
 *
 * DESIGN PRINCIPLES APPLIED:
 * - Open/Closed Principle (OCP): Open for extension of new lookup strategies (CertificateIdLookupStrategy,
 *   QrTokenLookupStrategy can be extended or new ones added) without modifying verification logic.
 *
 * - Single Responsibility Principle (SRP): Focused on orchestrating verification workflow.
 *   Specific lookup logic is delegated to strategy implementations.
 *
 * - Dependency Inversion Principle (DIP): Depends on CertificateLookupStrategy interface,
 *   not concrete implementations. Strategies are injected by Spring.
 *
 * VERIFICATION WORKFLOW:
 * 1. Determine if PDF was uploaded and compute its hash
 * 2. Select appropriate lookup strategy based on input type
 * 3. Locate certificate record
 * 4. Check if certificate is revoked
 * 5. Verify hash matches stored payload hash
 * 6. Verify digital signature using institution public key
 * 7. Return status: VALID, TAMPERED, REVOKED, or NOT_FOUND
 * 8. Log verification attempt with mode and outcome
 *
 * The strategy pattern allows new verification methods to be added (e.g., biometric verification,
 * blockchain-based verification) without modifying this core verification logic.
 */
@Service
public class VerificationServiceImpl implements VerificationService {

    private final List<CertificateLookupStrategy> lookupStrategies;
    private final CertificateRepository certificateRepository;
    private final VerificationResultFactory resultFactory;
    private final VerificationLogRepository verificationLogRepository;
    private final CertificatePayloadBuilder payloadBuilder;
    private final CryptoService cryptoService;
    private final AuditLogService auditLogService;

    public VerificationServiceImpl(List<CertificateLookupStrategy> lookupStrategies, CertificateRepository certificateRepository, VerificationResultFactory resultFactory, VerificationLogRepository verificationLogRepository, CertificatePayloadBuilder payloadBuilder, CryptoService cryptoService, AuditLogService auditLogService) {
        this.lookupStrategies = lookupStrategies;
        this.certificateRepository = certificateRepository;
        this.resultFactory = resultFactory;
        this.verificationLogRepository = verificationLogRepository;
        this.payloadBuilder = payloadBuilder;
        this.cryptoService = cryptoService;
        this.auditLogService = auditLogService;
    }

    @Override
    public VerificationResultDto verify(VerificationForm form, String ipAddress) {
        String uploadedHash = uploadedFileHash(form);
        Certificate certificate = resolveCertificate(form, uploadedHash);
        VerificationResultDto result;
        if (certificate == null) {
            result = resultFactory.fromStatus(VerificationStatus.NOT_FOUND, "Certificate record was not found.");
        } else if (certificate.getStatus() == CertificateStatus.REVOKED) {
            result = resultFactory.fromCertificate(VerificationStatus.REVOKED, "Certificate has been revoked by the issuing authority.", certificate);
        } else {
            String recomputedHash = uploadedHash != null ? uploadedHash : resolveStoredHash(certificate);
            boolean hashMatches = recomputedHash.equals(certificate.getPayloadHash());
            boolean signatureValid = hashMatches && cryptoService.verifySignature(recomputedHash, certificate.getDigitalSignature(), certificate.getInstitution().getPublicKey());
            if (!hashMatches || !signatureValid) {
                result = resultFactory.fromCertificate(VerificationStatus.TAMPERED, "Integrity verification failed for this certificate.", certificate);
            } else {
                result = resultFactory.fromCertificate(VerificationStatus.VALID, "Certificate is valid and integrity checks passed.", certificate);
            }
        }

        VerificationLog verificationLog = new VerificationLog();
        verificationLog.setLookupMode(resolveLookupMode(form));
        verificationLog.setLookupValue(resolveLookupValue(form, uploadedHash));
        verificationLog.setStatus(result.getStatus());
        verificationLog.setMessage(result.getMessage());
        verificationLog.setIpAddress(ipAddress);
        verificationLogRepository.save(verificationLog);
        auditLogService.log("anonymous", AuditActionType.CERTIFICATE_VERIFIED, "Certificate", result.getCertificateId(), result.getMessage(), ipAddress, result.getStatus() == VerificationStatus.VALID);
        return result;
    }

    private Certificate resolveCertificate(VerificationForm form, String uploadedHash) {
        if (form.getLookupValue() != null && !form.getLookupValue().isBlank()) {
            CertificateLookupStrategy strategy = resolveStrategy(form.getLookupType());
            return strategy.lookup(form.getLookupValue()).orElse(null);
        }
        if (uploadedHash == null) {
            return null;
        }
        CertificateLookupStrategy strategy = resolveStrategy("PDF");
        return strategy.lookup(uploadedHash).orElse(null);
    }

    private CertificateLookupStrategy resolveStrategy(String lookupType) {
        return lookupStrategies.stream()
            .filter(candidate -> candidate.supports(lookupType))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unsupported verification mode"));
    }

    private String uploadedFileHash(VerificationForm form) {
        try {
            if (form.getCertificateFile() != null && !form.getCertificateFile().isEmpty()) {
                return cryptoService.generateHash(form.getCertificateFile().getBytes());
            }
            return null;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read the certificate file for verification.", ex);
        }
    }

    private String resolveStoredHash(Certificate certificate) {
        return cryptoService.generateHash(Base64.getDecoder().decode(certificate.getDocumentData()));
    }

    private String resolveLookupMode(VerificationForm form) {
        if (form.getLookupValue() != null && !form.getLookupValue().isBlank()) {
            return form.getLookupType();
        }
        return "PDF";
    }

    private String resolveLookupValue(VerificationForm form, String uploadedHash) {
        if (form.getLookupValue() != null && !form.getLookupValue().isBlank()) {
            return form.getLookupValue();
        }
        return uploadedHash == null ? "uploaded-file" : uploadedHash;
    }
}
