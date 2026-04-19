package com.securevault.service.impl;

import com.securevault.dto.InstitutionRegistrationForm;
import com.securevault.dto.StudentRegistrationForm;
import com.securevault.model.entity.Student;
import com.securevault.model.entity.User;
import com.securevault.model.entity.Wallet;
import com.securevault.model.enums.AuditActionType;
import com.securevault.model.enums.Role;
import com.securevault.repository.StudentRepository;
import com.securevault.repository.UserRepository;
import com.securevault.repository.WalletRepository;
import com.securevault.service.AuditLogService;
import com.securevault.service.InstitutionService;
import com.securevault.service.RegistrationService;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final InstitutionService institutionService;

    public RegistrationServiceImpl(UserRepository userRepository, StudentRepository studentRepository, WalletRepository walletRepository, PasswordEncoder passwordEncoder, AuditLogService auditLogService, InstitutionService institutionService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.walletRepository = walletRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
        this.institutionService = institutionService;
    }

    @Override
    @Transactional
    public void registerStudent(StudentRegistrationForm form, String ipAddress) {
        if (userRepository.findByEmail(form.getEmail()).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        User user = new User();
        user.setFullName(form.getFullName());
        user.setEmail(form.getEmail());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setStudentIdentifier(form.getStudentIdentifier());
        student.setUniversityRegNo(form.getUniversityRegNo());
        studentRepository.save(student);

        Wallet wallet = new Wallet();
        wallet.setStudent(student);
        walletRepository.save(wallet);
        student.setWallet(wallet);

        auditLogService.log(form.getEmail(), AuditActionType.STUDENT_REGISTERED, "Student", form.getStudentIdentifier(), "Student self-registration completed", ipAddress, true);
    }

    @Override
    public void requestInstitutionRegistration(InstitutionRegistrationForm form, String ipAddress) {
        institutionService.requestInstitutionApproval(form, ipAddress);
    }
}
