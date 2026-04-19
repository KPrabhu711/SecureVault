package com.securevault.service;

import com.securevault.dto.VerificationForm;
import com.securevault.dto.VerificationResultDto;

public interface VerificationService {

    VerificationResultDto verify(VerificationForm form, String ipAddress);
}
