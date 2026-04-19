package com.securevault.factory;

import com.securevault.dto.VerificationResultDto;
import com.securevault.model.entity.Certificate;
import com.securevault.model.enums.VerificationStatus;
import org.springframework.stereotype.Component;

@Component
public class VerificationResultFactory {

    public VerificationResultDto fromStatus(VerificationStatus status, String message) {
        return VerificationResultDto.builder()
            .status(status)
            .title(status.name().replace('_', ' '))
            .message(message)
            .build();
    }

    public VerificationResultDto fromCertificate(VerificationStatus status, String message, Certificate certificate) {
        return VerificationResultDto.builder()
            .status(status)
            .title(status.name().replace('_', ' '))
            .message(message)
            .certificateId(certificate.getCertificateId())
            .courseName(certificate.getCourseName())
            .institutionName(certificate.getInstitutionName())
            .studentName(certificate.getStudentName())
            .issueDate(certificate.getIssueDate().toString())
            .build();
    }
}
