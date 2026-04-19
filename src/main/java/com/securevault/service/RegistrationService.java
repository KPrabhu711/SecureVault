package com.securevault.service;

import com.securevault.dto.InstitutionRegistrationForm;
import com.securevault.dto.StudentRegistrationForm;

public interface RegistrationService {

    void registerStudent(StudentRegistrationForm form, String ipAddress);

    void requestInstitutionRegistration(InstitutionRegistrationForm form, String ipAddress);
}
