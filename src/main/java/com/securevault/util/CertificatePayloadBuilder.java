package com.securevault.util;

import com.securevault.dto.IssueCertificateRequest;
import com.securevault.model.entity.Certificate;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class CertificatePayloadBuilder {

    public String build(IssueCertificateRequest request, String institutionName) {
        return normalize(request.getStudentName()) + "|"
            + normalize(request.getStudentIdentifier()) + "|"
            + normalize(request.getCourseName()) + "|"
            + normalize(institutionName) + "|"
            + request.getYearOfIssue() + "|"
            + request.getIssueDate();
    }

    public String build(Certificate certificate) {
        return normalize(certificate.getStudentName()) + "|"
            + normalize(certificate.getStudentIdentifier()) + "|"
            + normalize(certificate.getCourseName()) + "|"
            + normalize(certificate.getInstitutionName()) + "|"
            + certificate.getYearOfIssue() + "|"
            + certificate.getIssueDate();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
