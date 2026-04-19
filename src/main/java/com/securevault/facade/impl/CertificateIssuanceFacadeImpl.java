package com.securevault.facade.impl;

import com.securevault.dto.IssueCertificateRequest;
import com.securevault.exception.DuplicateCertificateException;
import com.securevault.exception.ResourceNotFoundException;
import com.securevault.facade.CertificateIssuanceFacade;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.Student;
import com.securevault.model.entity.Wallet;
import com.securevault.model.enums.AuditActionType;
import com.securevault.model.enums.CertificateStatus;
import com.securevault.model.enums.InstitutionApprovalStatus;
import com.securevault.repository.CertificateRepository;
import com.securevault.repository.InstitutionRepository;
import com.securevault.repository.StudentRepository;
import com.securevault.service.AuditLogService;
import com.securevault.service.CryptoService;
import com.securevault.util.CertificateIdGenerator;
import com.securevault.util.CertificatePayloadBuilder;
import java.util.Base64;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

/**
 * DESIGN PATTERN: Facade Implementation
 * DESIGN PRINCIPLES: DIP (Dependency Inversion), SRP (Single Responsibility), OCP (Open/Closed)
 *
 * This class implements the CertificateIssuanceFacade to orchestrate the complex certificate issuance workflow.
 *
 * DESIGN PRINCIPLES APPLIED:
 * - Dependency Inversion Principle (DIP): Depends on service interfaces, not concrete implementations.
 *   All dependencies are injected as interfaces (CryptoService, not JcaCryptoAdapter directly).
 *
 * - Single Responsibility Principle (SRP): Responsible ONLY for orchestrating issuance workflow.
 *   Individual concerns (crypto, audit, persistence) are delegated to specialized services.
 *
 * - Open/Closed Principle (OCP): Open for extension (new signing algorithms) through service abstractions,
 *   closed for modification (core issuance logic remains stable).
 *
 * - Separation of Concerns: Clear separation between:
 *   * Validation logic (duplicate check, approval status)
 *   * Cryptographic operations (delegated to CryptoService)
 *   * Persistence operations (delegated to repositories)
 *   * Audit operations (delegated to AuditLogService)
 *
 * WORKFLOW ORCHESTRATION:
 * 1. Validate institution exists and is approved
 * 2. Validate student exists
 * 3. Check for duplicate active certificates
 * 4. Generate certificate ID and QR token
 * 5. Compute SHA-256 hash of PDF payload
 * 6. Sign hash using institution private key (RSA digital signature)
 * 7. Store certificate with signature and hash
 * 8. Link certificate to student wallet
 * 9. Record audit log entry
 *
 * This orchestration ensures ACID compliance and maintains data integrity throughout the issuance process.
 */
@Service
public class CertificateIssuanceFacadeImpl implements CertificateIssuanceFacade {

    private final InstitutionRepository institutionRepository;
    private final StudentRepository studentRepository;
    private final CertificateRepository certificateRepository;
    private final CryptoService cryptoService;
    private final CertificatePayloadBuilder payloadBuilder;
    private final CertificateIdGenerator certificateIdGenerator;
    private final AuditLogService auditLogService;

    public CertificateIssuanceFacadeImpl(
        InstitutionRepository institutionRepository,
        StudentRepository studentRepository,
        CertificateRepository certificateRepository,
        CryptoService cryptoService,
        CertificatePayloadBuilder payloadBuilder,
        CertificateIdGenerator certificateIdGenerator,
        AuditLogService auditLogService
    ) {
        this.institutionRepository = institutionRepository;
        this.studentRepository = studentRepository;
        this.certificateRepository = certificateRepository;
        this.cryptoService = cryptoService;
        this.payloadBuilder = payloadBuilder;
        this.certificateIdGenerator = certificateIdGenerator;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public Certificate issue(IssueCertificateRequest request) {
        Institution institution = institutionRepository.findByUserEmail(request.getActorEmail())
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
        if (institution.getApprovalStatus() != InstitutionApprovalStatus.APPROVED || !institution.isActive()) {
            throw new IllegalStateException("Institution account is pending approval or inactive.");
        }
        Student student = studentRepository.findByStudentIdentifier(request.getStudentIdentifier())
            .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        boolean duplicate = certificateRepository.existsByStudentIdentifierAndCourseNameAndYearOfIssueAndInstitutionIdAndStatus(
            request.getStudentIdentifier(),
            request.getCourseName(),
            request.getYearOfIssue(),
            institution.getId(),
            CertificateStatus.VALID
        );

        if (duplicate) {
            throw new DuplicateCertificateException("An active certificate already exists for this student, course, and year.");
        }

        String payload = payloadBuilder.build(request, institution.getInstitutionName());
        String hash = cryptoService.generateHash(request.getPdfBytes());
        String signature = cryptoService.sign(hash, institution.getPrivateKey());
        Wallet wallet = student.getWallet();

        Certificate certificate = new Certificate();
        certificate.setCertificateId(certificateIdGenerator.generate(institution.getInstitutionCode(), request.getIssueDate()));
        certificate.setStudentName(request.getStudentName());
        certificate.setStudentIdentifier(request.getStudentIdentifier());
        certificate.setCourseName(request.getCourseName());
        certificate.setInstitutionName(institution.getInstitutionName());
        certificate.setYearOfIssue(request.getYearOfIssue());
        certificate.setIssueDate(request.getIssueDate());
        certificate.setStatus(CertificateStatus.VALID);
        certificate.setPayloadHash(hash);
        certificate.setDigitalSignature(signature);
        certificate.setDocumentFileName(request.getPdfFileName());
        certificate.setDocumentData(Base64.getEncoder().encodeToString(request.getPdfBytes()));
        certificate.setQrToken(certificateIdGenerator.generateQrToken());
        certificate.setStudent(student);
        certificate.setInstitution(institution);
        certificate.setWallet(wallet);

        Certificate saved = certificateRepository.save(certificate);
        auditLogService.log(request.getActorEmail(), AuditActionType.CERTIFICATE_ISSUED, "Certificate", saved.getCertificateId(), "Signed PDF certificate stored and added to student wallet", request.getIpAddress(), true);
        return saved;
    }
}
