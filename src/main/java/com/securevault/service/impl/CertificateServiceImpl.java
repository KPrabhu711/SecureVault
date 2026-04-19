package com.securevault.service.impl;

import com.securevault.dto.CertificateViewDto;
import com.securevault.dto.IssueCertificateForm;
import com.securevault.dto.IssueCertificateRequest;
import com.securevault.dto.RevokeCertificateForm;
import com.securevault.exception.ResourceNotFoundException;
import com.securevault.exception.UnauthorizedActionException;
import com.securevault.facade.CertificateIssuanceFacade;
import com.securevault.mapper.CertificateMapper;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.User;
import com.securevault.model.enums.AuditActionType;
import com.securevault.model.enums.CertificateStatus;
import com.securevault.model.enums.Role;
import com.securevault.repository.CertificateRepository;
import com.securevault.repository.UserRepository;
import com.securevault.service.AuditLogService;
import com.securevault.service.CertificateService;
import com.securevault.service.QrCodeService;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final CertificateIssuanceFacade issuanceFacade;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final CertificateMapper certificateMapper;
    private final QrCodeService qrCodeService;

    public CertificateServiceImpl(CertificateRepository certificateRepository, CertificateIssuanceFacade issuanceFacade, UserRepository userRepository, AuditLogService auditLogService, CertificateMapper certificateMapper, QrCodeService qrCodeService) {
        this.certificateRepository = certificateRepository;
        this.issuanceFacade = issuanceFacade;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
        this.certificateMapper = certificateMapper;
        this.qrCodeService = qrCodeService;
    }

    @Override
    public Certificate issueCertificate(IssueCertificateForm form, String actorEmail, String ipAddress) {
        if (form.getCertificateFile() == null || form.getCertificateFile().isEmpty()) {
            throw new IllegalArgumentException("Please upload the certificate PDF.");
        }
        if (!"application/pdf".equalsIgnoreCase(form.getCertificateFile().getContentType())
            && !form.getCertificateFile().getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF certificate files are supported.");
        }
        IssueCertificateRequest request = IssueCertificateRequest.builder()
            .studentIdentifier(form.getStudentIdentifier())
            .studentName(form.getStudentName())
            .courseName(form.getCourseName())
            .yearOfIssue(form.getYearOfIssue())
            .issueDate(form.getIssueDate())
            .pdfBytes(readFile(form))
            .pdfFileName(form.getCertificateFile().getOriginalFilename())
            .actorEmail(actorEmail)
            .ipAddress(ipAddress)
            .build();
        return issuanceFacade.issue(request);
    }

    @Override
    @Transactional
    public Certificate revokeCertificate(String certificateId, RevokeCertificateForm form, String actorEmail, String ipAddress) {
        Certificate certificate = getCertificateByCertificateId(certificateId);
        User user = userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Actor account not found"));
        boolean admin = user.getRole() == Role.SYSTEM_ADMIN;
        boolean sameInstitution = user.getRole() == Role.INSTITUTION && certificate.getInstitution().getUser().getEmail().equals(actorEmail);

        if (!admin && !sameInstitution) {
            throw new UnauthorizedActionException("You are not authorized to revoke this certificate.");
        }
        if (certificate.getStatus() == CertificateStatus.REVOKED) {
            return certificate;
        }

        certificate.setStatus(CertificateStatus.REVOKED);
        certificate.setRevokeReason(form.getReason());
        certificate.setRevokedAt(java.time.LocalDateTime.now());
        auditLogService.log(actorEmail, AuditActionType.CERTIFICATE_REVOKED, "Certificate", certificateId, form.getReason(), ipAddress, true);
        return certificate;
    }

    @Override
    public List<Certificate> getIssuedCertificatesForInstitution(String email) {
        return certificateRepository.findByInstitutionUserEmailOrderByCreatedAtDesc(email);
    }

    @Override
    public Certificate getCertificateByCertificateId(String certificateId) {
        return certificateRepository.findByCertificateId(certificateId)
            .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));
    }

    @Override
    public CertificateViewDto getCertificateViewForStudent(String certificateId, String studentEmail) {
        Certificate certificate = getCertificateByCertificateId(certificateId);
        if (!certificate.getStudent().getUser().getEmail().equals(studentEmail)) {
            throw new UnauthorizedActionException("You can only view certificates in your own wallet.");
        }
        return toView(certificate);
    }

    @Override
    public CertificateViewDto getCertificateView(String certificateId) {
        return toView(getCertificateByCertificateId(certificateId));
    }

    @Override
    public byte[] getCertificateDocumentForStudent(String certificateId, String studentEmail) {
        Certificate certificate = getCertificateByCertificateId(certificateId);
        if (!certificate.getStudent().getUser().getEmail().equals(studentEmail)) {
            throw new UnauthorizedActionException("You can only access certificates in your own wallet.");
        }
        return Base64.getDecoder().decode(certificate.getDocumentData());
    }

    private CertificateViewDto toView(Certificate certificate) {
        return certificateMapper.toViewDto(certificate, qrCodeService.generateQrDataUri(certificate.getQrToken()));
    }

    private byte[] readFile(IssueCertificateForm form) {
        try {
            return form.getCertificateFile().getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read uploaded certificate PDF.", ex);
        }
    }
}
