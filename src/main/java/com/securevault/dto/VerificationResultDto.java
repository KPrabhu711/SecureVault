package com.securevault.dto;

import com.securevault.model.enums.VerificationStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class VerificationResultDto {

    private VerificationStatus status;
    private String title;
    private String message;
    private String certificateId;
    private String courseName;
    private String institutionName;
    private String studentName;
    private String issueDate;
}
