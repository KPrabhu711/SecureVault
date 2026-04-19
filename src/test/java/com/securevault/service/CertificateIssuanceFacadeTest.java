package com.securevault.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.securevault.dto.IssueCertificateRequest;
import com.securevault.exception.DuplicateCertificateException;
import com.securevault.facade.impl.CertificateIssuanceFacadeImpl;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.Student;
import com.securevault.model.entity.User;
import com.securevault.model.entity.Wallet;
import com.securevault.model.enums.CertificateStatus;
import com.securevault.model.enums.InstitutionApprovalStatus;
import com.securevault.repository.CertificateRepository;
import com.securevault.repository.InstitutionRepository;
import com.securevault.repository.StudentRepository;
import com.securevault.service.impl.AuditLogServiceImpl;
import com.securevault.util.CertificateIdGenerator;
import com.securevault.util.CertificatePayloadBuilder;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CertificateIssuanceFacadeTest {

    @Mock private InstitutionRepository institutionRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private CertificateRepository certificateRepository;
    @Mock private CryptoService cryptoService;
    @Mock private AuditLogService auditLogService;

    private CertificateIssuanceFacadeImpl facade;

    @BeforeEach
    void setUp() {
        facade = new CertificateIssuanceFacadeImpl(
            institutionRepository,
            studentRepository,
            certificateRepository,
            cryptoService,
            new CertificatePayloadBuilder(),
            new CertificateIdGenerator(),
            auditLogService
        );
    }

    @Test
    void shouldRejectDuplicateActiveCertificate() {
        Institution institution = institution();
        Student student = student();
        when(institutionRepository.findByUserEmail("institution@demo.edu")).thenReturn(Optional.of(institution));
        when(studentRepository.findByStudentIdentifier("STU001")).thenReturn(Optional.of(student));
        when(certificateRepository.existsByStudentIdentifierAndCourseNameAndYearOfIssueAndInstitutionIdAndStatus("STU001", "BSc", 2024, 10L, CertificateStatus.VALID)).thenReturn(true);

        IssueCertificateRequest request = IssueCertificateRequest.builder()
            .studentIdentifier("STU001")
            .studentName("Alice")
            .courseName("BSc")
            .yearOfIssue(2024)
            .issueDate(LocalDate.now())
            .actorEmail("institution@demo.edu")
            .ipAddress("127.0.0.1")
            .build();

        assertThrows(DuplicateCertificateException.class, () -> facade.issue(request));
    }

    @Test
    void shouldIssueCertificateWhenNoDuplicateExists() {
        Institution institution = institution();
        Student student = student();
        when(institutionRepository.findByUserEmail("institution@demo.edu")).thenReturn(Optional.of(institution));
        when(studentRepository.findByStudentIdentifier("STU001")).thenReturn(Optional.of(student));
        when(certificateRepository.existsByStudentIdentifierAndCourseNameAndYearOfIssueAndInstitutionIdAndStatus("STU001", "BSc", 2024, 10L, CertificateStatus.VALID)).thenReturn(false);
        when(cryptoService.generateHash(any(byte[].class))).thenReturn("hash");
        when(cryptoService.sign("hash", "private-key")).thenReturn("signature");
        when(certificateRepository.save(any(Certificate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Certificate certificate = facade.issue(IssueCertificateRequest.builder()
            .studentIdentifier("STU001")
            .studentName("Alice")
            .courseName("BSc")
            .yearOfIssue(2024)
            .issueDate(LocalDate.of(2024, 6, 1))
            .pdfBytes("pdf".getBytes())
            .pdfFileName("certificate.pdf")
            .actorEmail("institution@demo.edu")
            .ipAddress("127.0.0.1")
            .build());

        assertEquals(CertificateStatus.VALID, certificate.getStatus());
        assertEquals("Alice", certificate.getStudentName());
    }

    private Institution institution() {
        User user = new User();
        user.setEmail("institution@demo.edu");
        Institution institution = new Institution();
        institution.setId(10L);
        institution.setUser(user);
        institution.setInstitutionCode("UNI01");
        institution.setInstitutionName("Demo University");
        institution.setPrivateKey("private-key");
        institution.setApprovalStatus(InstitutionApprovalStatus.APPROVED);
        institution.setActive(true);
        return institution;
    }

    private Student student() {
        Student student = new Student();
        student.setStudentIdentifier("STU001");
        Wallet wallet = new Wallet();
        wallet.setId(5L);
        student.setWallet(wallet);
        return student;
    }
}
