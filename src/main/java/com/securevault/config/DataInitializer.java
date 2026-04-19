package com.securevault.config;

import com.securevault.dto.IssueCertificateRequest;
import com.securevault.dto.RevokeCertificateForm;
import com.securevault.facade.CertificateIssuanceFacade;
import com.securevault.model.entity.Certificate;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.Student;
import com.securevault.model.entity.User;
import com.securevault.model.entity.Wallet;
import com.securevault.model.enums.Role;
import com.securevault.repository.CertificateRepository;
import com.securevault.repository.InstitutionRepository;
import com.securevault.repository.StudentRepository;
import com.securevault.repository.UserRepository;
import com.securevault.repository.WalletRepository;
import com.securevault.service.CertificateService;
import com.securevault.service.CryptoService;
import com.securevault.service.InstitutionService;
import com.securevault.dto.InstitutionForm;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDemoData(UserRepository userRepository,
                                   StudentRepository studentRepository,
                                   WalletRepository walletRepository,
                                   CertificateRepository certificateRepository,
                                   InstitutionRepository institutionRepository,
                                   InstitutionService institutionService,
                                   PasswordEncoder passwordEncoder,
                                   CertificateService certificateService,
                                   CertificateIssuanceFacade issuanceFacade,
                                   CryptoService cryptoService) {
        return args -> {
            if (userRepository.count() > 0) {
                backfillExistingCertificates(certificateRepository, institutionRepository, cryptoService);
                return;
            }

            User admin = new User();
            admin.setFullName("System Administrator");
            admin.setEmail("admin@securevault.edu");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.SYSTEM_ADMIN);
            admin.setActive(true);
            userRepository.save(admin);

            createStudent(userRepository, studentRepository, walletRepository, passwordEncoder, "Alice Johnson", "alice@student.edu", "STU001", "REG2024A01");
            createStudent(userRepository, studentRepository, walletRepository, passwordEncoder, "Brian Thomas", "brian@student.edu", "STU002", "REG2024A02");

            institutionService.createInstitution(institutionForm("Registrar One", "institution1@securevault.edu", "Inst@123", "UNI01", "Greenfield University", "contact@greenfield.edu"), admin.getEmail(), "127.0.0.1");
            institutionService.createInstitution(institutionForm("Registrar Two", "institution2@securevault.edu", "Inst@123", "UNI02", "Riverside Institute", "contact@riverside.edu"), admin.getEmail(), "127.0.0.1");

            String institution1 = "institution1@securevault.edu";
            String institution2 = "institution2@securevault.edu";
            issuanceFacade.issue(issueRequest("STU001", "Alice Johnson", "Bachelor of Computer Science", 2024, LocalDate.of(2024, 6, 15), institution1));
            String revokedId = issuanceFacade.issue(issueRequest("STU002", "Brian Thomas", "Diploma in Data Analytics", 2023, LocalDate.of(2023, 5, 20), institution2)).getCertificateId();
            RevokeCertificateForm revokeForm = new RevokeCertificateForm();
            revokeForm.setReason("Issued with incorrect accreditation metadata.");
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
            certificateService.revokeCertificate(revokedId, revokeForm, admin.getEmail(), "127.0.0.1");
        };
    }

    private void createStudent(UserRepository userRepository, StudentRepository studentRepository, WalletRepository walletRepository, PasswordEncoder passwordEncoder,
                               String fullName, String email, String identifier, String regNo) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("Student@123"));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setStudentIdentifier(identifier);
        student.setUniversityRegNo(regNo);
        studentRepository.save(student);

        Wallet wallet = new Wallet();
        wallet.setStudent(student);
        walletRepository.save(wallet);
        student.setWallet(wallet);
        studentRepository.save(student);
    }

    private InstitutionForm institutionForm(String fullName, String email, String password, String code, String institutionName, String contactEmail) {
        InstitutionForm form = new InstitutionForm();
        form.setFullName(fullName);
        form.setEmail(email);
        form.setPassword(password);
        form.setInstitutionCode(code);
        form.setInstitutionName(institutionName);
        form.setContactEmail(contactEmail);
        form.setActive(true);
        return form;
    }

    private IssueCertificateRequest issueRequest(String studentIdentifier, String studentName, String courseName, Integer year, LocalDate issueDate, String institutionEmail) {
        return IssueCertificateRequest.builder()
            .studentIdentifier(studentIdentifier)
            .studentName(studentName)
            .courseName(courseName)
            .yearOfIssue(year)
            .issueDate(issueDate)
            .pdfFileName(courseName.replace(' ', '_') + ".pdf")
            .pdfBytes(samplePdf(studentName, courseName, issueDate))
            .actorEmail(institutionEmail)
            .ipAddress("127.0.0.1")
            .build();
    }

    private byte[] samplePdf(String studentName, String courseName, LocalDate issueDate) {
        String pdf = "%PDF-1.4\n1 0 obj<</Type/Catalog/Pages 2 0 R>>endobj\n2 0 obj<</Type/Pages/Count 1/Kids[3 0 R]>>endobj\n3 0 obj<</Type/Page/Parent 2 0 R/MediaBox[0 0 300 200]/Contents 4 0 R>>endobj\n4 0 obj<</Length 88>>stream\nBT /F1 12 Tf 20 150 Td (SecureVault Certificate) Tj 0 -20 Td ("
            + studentName + " - " + courseName + " - " + issueDate + ") Tj ET\nendstream\nendobj\ntrailer<</Root 1 0 R>>\n%%EOF";
        return pdf.getBytes(StandardCharsets.UTF_8);
    }

    private void backfillExistingCertificates(CertificateRepository certificateRepository, InstitutionRepository institutionRepository, CryptoService cryptoService) {
        for (Certificate certificate : certificateRepository.findAll()) {
            if (certificate.getDocumentData() != null && !certificate.getDocumentData().isBlank()) {
                continue;
            }
            byte[] pdfBytes = samplePdf(certificate.getStudentName(), certificate.getCourseName(), certificate.getIssueDate());
            Institution institution = institutionRepository.findById(certificate.getInstitution().getId()).orElse(certificate.getInstitution());
            String hash = cryptoService.generateHash(pdfBytes);
            certificate.setDocumentFileName(certificate.getCertificateId() + ".pdf");
            certificate.setDocumentData(Base64.getEncoder().encodeToString(pdfBytes));
            certificate.setPayloadHash(hash);
            certificate.setDigitalSignature(cryptoService.sign(hash, institution.getPrivateKey()));
            certificateRepository.save(certificate);
        }
    }
}
