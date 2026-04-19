package com.securevault.dto;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class IssueCertificateRequest {

    private String studentIdentifier;
    private String studentName;
    private String courseName;
    private Integer yearOfIssue;
    private LocalDate issueDate;
    private byte[] pdfBytes;
    private String pdfFileName;
    private String actorEmail;
    private String ipAddress;
}
