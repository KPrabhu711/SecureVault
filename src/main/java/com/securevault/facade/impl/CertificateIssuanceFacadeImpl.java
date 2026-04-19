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
