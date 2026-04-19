package com.securevault.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.securevault.dto.RevokeCertificateForm;
import com.securevault.exception.UnauthorizedActionException;
import com.securevault.facade.CertificateIssuanceFacade;
import com.securevault.mapper.CertificateMapper;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.User;
import com.securevault.model.enums.CertificateStatus;
import com.securevault.model.enums.Role;
import com.securevault.repository.CertificateRepository;
import com.securevault.repository.UserRepository;
import com.securevault.service.impl.CertificateServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock private CertificateRepository certificateRepository;
    @Mock private CertificateIssuanceFacade issuanceFacade;
    @Mock private UserRepository userRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private QrCodeService qrCodeService;

    private CertificateServiceImpl certificateService;

    @BeforeEach
    void setUp() {
        certificateService = new CertificateServiceImpl(certificateRepository, issuanceFacade, userRepository, auditLogService, new CertificateMapper(), qrCodeService);
    }

    @Test
    void shouldRevokeForAdmin() {
        Certificate certificate = certificate();
        when(certificateRepository.findByCertificateId("CERT1")).thenReturn(Optional.of(certificate));
        when(userRepository.findByEmail("admin@demo.edu")).thenReturn(Optional.of(user(Role.SYSTEM_ADMIN, "admin@demo.edu")));

        RevokeCertificateForm form = new RevokeCertificateForm();
        form.setReason("Fraud detected");
        Certificate revoked = certificateService.revokeCertificate("CERT1", form, "admin@demo.edu", "127.0.0.1");

        assertEquals(CertificateStatus.REVOKED, revoked.getStatus());
        assertEquals("Fraud detected", revoked.getRevokeReason());
    }

    @Test
    void shouldRejectUnauthorizedRevocation() {
        Certificate certificate = certificate();
        when(certificateRepository.findByCertificateId("CERT1")).thenReturn(Optional.of(certificate));
        when(userRepository.findByEmail("other@demo.edu")).thenReturn(Optional.of(user(Role.INSTITUTION, "other@demo.edu")));

        RevokeCertificateForm form = new RevokeCertificateForm();
        form.setReason("Reason");

        assertThrows(UnauthorizedActionException.class, () -> certificateService.revokeCertificate("CERT1", form, "other@demo.edu", "127.0.0.1"));
    }

    private Certificate certificate() {
        User institutionUser = user(Role.INSTITUTION, "issuer@demo.edu");
        Institution institution = new Institution();
        institution.setUser(institutionUser);
        Certificate certificate = new Certificate();
        certificate.setCertificateId("CERT1");
        certificate.setStatus(CertificateStatus.VALID);
        certificate.setInstitution(institution);
        return certificate;
    }

    private User user(Role role, String email) {
        User user = new User();
        user.setRole(role);
        user.setEmail(email);
        return user;
    }
}
