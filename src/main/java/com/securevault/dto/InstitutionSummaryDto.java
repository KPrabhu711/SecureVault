package com.securevault.dto;

import com.securevault.model.enums.InstitutionApprovalStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InstitutionSummaryDto {

    private Long id;
    private String institutionCode;
    private String institutionName;
    private String accountEmail;
    private String contactEmail;
    private boolean active;
    private InstitutionApprovalStatus approvalStatus;
}
