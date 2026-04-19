package com.securevault.dto;

import com.securevault.model.enums.CertificateStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CertificateViewDto {

    private Long id;
    private String certificateId;
    private String studentName;
    private String studentIdentifier;
    private String courseName;
    private String institutionName;
    private Integer yearOfIssue;
    private String issueDate;
    private CertificateStatus status;
    private String revokeReason;
    private String qrToken;
    private String qrImage;
    private String documentFileName;
}
