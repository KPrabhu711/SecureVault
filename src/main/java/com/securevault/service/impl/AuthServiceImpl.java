package com.securevault.service.impl;

import com.securevault.exception.ResourceNotFoundException;
import com.securevault.model.entity.Institution;
import com.securevault.model.entity.Student;
import com.securevault.model.entity.User;
import com.securevault.repository.InstitutionRepository;
import com.securevault.repository.StudentRepository;
import com.securevault.repository.UserRepository;
import com.securevault.service.AuthService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final InstitutionRepository institutionRepository;

    public AuthServiceImpl(UserRepository userRepository, StudentRepository studentRepository, InstitutionRepository institutionRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.institutionRepository = institutionRepository;
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResourceNotFoundException("No authenticated user found");
        }
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user record not found"));
    }

    @Override
    public Student getCurrentStudent() {
        return studentRepository.findByUserEmail(getCurrentUser().getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }

    @Override
    public Institution getCurrentInstitution() {
        return institutionRepository.findByUserEmail(getCurrentUser().getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("Institution profile not found"));
    }
}
