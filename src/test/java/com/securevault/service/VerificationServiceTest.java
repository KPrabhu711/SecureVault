package com.securevault.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.securevault.dto.VerificationForm;
import com.securevault.dto.VerificationResultDto;
import com.securevault.factory.VerificationResultFactory;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.User;
import com.securevault.model.enums.CertificateStatus;
import com.securevault.model.enums.InstitutionApprovalStatus;
import com.securevault.model.enums.Role;
import com.securevault.model.enums.VerificationStatus;
import com.securevault.repository.VerificationLogRepository;
import com.securevault.service.impl.VerificationServiceImpl;
import com.securevault.strategy.lookup.CertificateIdLookupStrategy;
import com.securevault.strategy.lookup.PdfHashLookupStrategy;
import com.securevault.util.CertificatePayloadBuilder;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    @Mock private com.securevault.repository.CertificateRepository certificateRepository;
    @Mock private VerificationLogRepository verificationLogRepository;
    @Mock private CryptoService cryptoService;
    @Mock private AuditLogService auditLogService;

    @Test
    void shouldReturnRevokedWhenCertificateRevoked() {
        VerificationServiceImpl service = serviceWithCertificate(certificate(CertificateStatus.REVOKED));
        VerificationResultDto result = service.verify(form(), "127.0.0.1");
        assertEquals(VerificationStatus.REVOKED, result.getStatus());
    }

    @Test
    void shouldReturnTamperedWhenHashMismatchDetected() {
        Certificate certificate = certificate(CertificateStatus.VALID);
        VerificationServiceImpl service = serviceWithCertificate(certificate);
        when(cryptoService.generateHash(any(byte[].class))).thenReturn("different-hash");

        VerificationResultDto result = service.verify(form(), "127.0.0.1");
        assertEquals(VerificationStatus.TAMPERED, result.getStatus());
    }

    @Test
    void shouldVerifyUsingUploadedPdfOnly() {
        Certificate certificate = certificate(CertificateStatus.VALID);
        when(certificateRepository.findByPayloadHash("stored-hash")).thenReturn(Optional.of(certificate));
        VerificationServiceImpl service = serviceWithCertificate(certificate);

        VerificationForm form = new VerificationForm();
        form.setLookupType("ID");
        form.setLookupValue("");
        form.setCertificateFile(new MockMultipartFile("certificateFile", "certificate.pdf", "application/pdf", "pdf".getBytes()));

        VerificationResultDto result = service.verify(form, "127.0.0.1");
        assertEquals(VerificationStatus.VALID, result.getStatus());
    }

    private VerificationServiceImpl serviceWithCertificate(Certificate certificate) {
        lenient().when(certificateRepository.findByCertificateId("CERT1")).thenReturn(Optional.of(certificate));
        when(verificationLogRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(cryptoService.generateHash(any(byte[].class))).thenReturn("stored-hash");
        lenient().when(cryptoService.verifySignature("stored-hash", "signature", "public-key")).thenReturn(true);
        return new VerificationServiceImpl(
            List.of(
                new CertificateIdLookupStrategy(certificateRepository),
                new PdfHashLookupStrategy(certificateRepository)
            ),
            certificateRepository,
            new VerificationResultFactory(),
            verificationLogRepository,
            new CertificatePayloadBuilder(),
            cryptoService,
            auditLogService
        );
    }

    private VerificationForm form() {
        VerificationForm form = new VerificationForm();
        form.setLookupType("ID");
        form.setLookupValue("CERT1");
        return form;
    }

    private Certificate certificate(CertificateStatus status) {
        User institutionUser = new User();
        institutionUser.setRole(Role.INSTITUTION);
        Institution institution = new Institution();
        institution.setUser(institutionUser);
        institution.setPublicKey("public-key");
        institution.setApprovalStatus(InstitutionApprovalStatus.APPROVED);
        institution.setActive(true);
        Certificate certificate = new Certificate();
        certificate.setCertificateId("CERT1");
        certificate.setStatus(status);
        certificate.setStudentName("Alice");
        certificate.setStudentIdentifier("STU001");
        certificate.setCourseName("BSc");
        certificate.setInstitutionName("Demo University");
        certificate.setYearOfIssue(2024);
        certificate.setIssueDate(LocalDate.of(2024, 6, 1));
        certificate.setPayloadHash("stored-hash");
        certificate.setDigitalSignature("signature");
        certificate.setDocumentData(Base64.getEncoder().encodeToString("pdf".getBytes()));
        certificate.setDocumentFileName("certificate.pdf");
        certificate.setInstitution(institution);
        return certificate;
    }
}
