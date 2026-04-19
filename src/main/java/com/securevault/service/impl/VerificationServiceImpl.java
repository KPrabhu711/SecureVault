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
            CertificateLookupStrategy strategy = lookupStrategies.stream()
                .filter(candidate -> candidate.supports(form.getLookupType()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported verification mode"));
            return strategy.lookup(form.getLookupValue()).orElse(null);
        }
        if (uploadedHash == null) {
            return null;
        }
        return certificateRepository.findByPayloadHash(uploadedHash).orElse(null);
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
