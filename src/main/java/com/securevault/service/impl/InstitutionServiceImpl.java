package com.securevault.service.impl;

import com.securevault.dto.InstitutionForm;
import com.securevault.dto.InstitutionRegistrationForm;
import com.securevault.dto.InstitutionSummaryDto;
import com.securevault.exception.ResourceNotFoundException;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.User;
import com.securevault.model.enums.AuditActionType;
import com.securevault.model.enums.InstitutionApprovalStatus;
import com.securevault.model.enums.Role;
import com.securevault.repository.InstitutionRepository;
import com.securevault.repository.UserRepository;
import com.securevault.service.AuditLogService;
import com.securevault.service.CryptoService;
import com.securevault.service.InstitutionService;
import jakarta.transaction.Transactional;
import java.security.KeyPair;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class InstitutionServiceImpl implements InstitutionService {

    private final InstitutionRepository institutionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CryptoService cryptoService;
    private final AuditLogService auditLogService;

    public InstitutionServiceImpl(InstitutionRepository institutionRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, CryptoService cryptoService, AuditLogService auditLogService) {
        this.institutionRepository = institutionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.cryptoService = cryptoService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public Institution createInstitution(InstitutionForm form, String actorEmail, String ipAddress) {
        validateUniqueEmail(form.getEmail());
        User user = new User();
        user.setFullName(form.getFullName());
        user.setEmail(form.getEmail());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.INSTITUTION);
        user.setActive(form.isActive());
        userRepository.save(user);

        KeyPair keyPair = cryptoService.generateKeyPair();
        Institution institution = new Institution();
        institution.setUser(user);
        institution.setInstitutionCode(form.getInstitutionCode());
        institution.setInstitutionName(form.getInstitutionName());
        institution.setContactEmail(form.getContactEmail());
        institution.setActive(form.isActive());
        institution.setApprovalStatus(InstitutionApprovalStatus.APPROVED);
        institution.setPrivateKey(cryptoService.encodePrivateKey(keyPair));
        institution.setPublicKey(cryptoService.encodePublicKey(keyPair));
        Institution saved = institutionRepository.save(institution);
        auditLogService.log(actorEmail, AuditActionType.INSTITUTION_CREATED, "Institution", saved.getInstitutionCode(), "Institution onboarded by system administrator", ipAddress, true);
        return saved;
    }

    @Override
    @Transactional
    public Institution requestInstitutionApproval(InstitutionRegistrationForm form, String ipAddress) {
        validateUniqueEmail(form.getEmail());

        User user = new User();
        user.setFullName(form.getFullName());
        user.setEmail(form.getEmail());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.INSTITUTION);
        user.setActive(false);
        userRepository.save(user);

        KeyPair keyPair = cryptoService.generateKeyPair();
        Institution institution = new Institution();
        institution.setUser(user);
        institution.setInstitutionCode(form.getInstitutionCode());
        institution.setInstitutionName(form.getInstitutionName());
        institution.setContactEmail(form.getContactEmail());
        institution.setActive(false);
        institution.setApprovalStatus(InstitutionApprovalStatus.PENDING);
        institution.setPrivateKey(cryptoService.encodePrivateKey(keyPair));
        institution.setPublicKey(cryptoService.encodePublicKey(keyPair));
        Institution saved = institutionRepository.save(institution);
        auditLogService.log(form.getEmail(), AuditActionType.INSTITUTION_REQUESTED, "Institution", saved.getInstitutionCode(), "Institution registration requested and awaiting approval", ipAddress, true);
        return saved;
    }

    @Override
    public List<InstitutionSummaryDto> getAllInstitutions() {
        return institutionRepository.findAll().stream()
            .map(institution -> InstitutionSummaryDto.builder()
                .id(institution.getId())
                .institutionCode(institution.getInstitutionCode())
                .institutionName(institution.getInstitutionName())
                .accountEmail(institution.getUser().getEmail())
                .contactEmail(institution.getContactEmail())
                .active(institution.isActive())
                .approvalStatus(institution.getApprovalStatus())
                .build())
            .toList();
    }

    @Override
    public List<InstitutionSummaryDto> getPendingInstitutions() {
        return institutionRepository.findByApprovalStatusOrderByInstitutionNameAsc(InstitutionApprovalStatus.PENDING).stream()
            .map(institution -> InstitutionSummaryDto.builder()
                .id(institution.getId())
                .institutionCode(institution.getInstitutionCode())
                .institutionName(institution.getInstitutionName())
                .accountEmail(institution.getUser().getEmail())
                .contactEmail(institution.getContactEmail())
                .active(institution.isActive())
                .approvalStatus(institution.getApprovalStatus())
                .build())
            .toList();
    }

    @Override
    public Institution getByUserEmail(String email) {
        return institutionRepository.findByUserEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
    }

    @Override
    @Transactional
    public void updateInstitutionStatus(Long institutionId, boolean active, String actorEmail, String ipAddress) {
        Institution institution = institutionRepository.findById(institutionId)
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
        institution.setActive(active);
        institution.getUser().setActive(active);
        auditLogService.log(actorEmail, AuditActionType.INSTITUTION_UPDATED, "Institution", institution.getInstitutionCode(), "Institution account status changed to " + active, ipAddress, true);
    }

    @Override
    @Transactional
    public void approveInstitution(Long institutionId, String actorEmail, String ipAddress) {
        Institution institution = institutionRepository.findById(institutionId)
            .orElseThrow(() -> new ResourceNotFoundException("Institution not found"));
        institution.setApprovalStatus(InstitutionApprovalStatus.APPROVED);
        institution.setActive(true);
        institution.getUser().setActive(true);
        auditLogService.log(actorEmail, AuditActionType.INSTITUTION_APPROVED, "Institution", institution.getInstitutionCode(), "Institution registration approved by administrator", ipAddress, true);
    }

    private void validateUniqueEmail(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
    }
}
