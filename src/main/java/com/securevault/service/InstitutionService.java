package com.securevault.service;

import com.securevault.dto.InstitutionForm;
import com.securevault.dto.InstitutionRegistrationForm;
import com.securevault.dto.InstitutionSummaryDto;
import com.securevault.model.entity.Institution;
import java.util.List;

public interface InstitutionService {

    Institution createInstitution(InstitutionForm form, String actorEmail, String ipAddress);

    Institution requestInstitutionApproval(InstitutionRegistrationForm form, String ipAddress);

    List<InstitutionSummaryDto> getAllInstitutions();

    List<InstitutionSummaryDto> getPendingInstitutions();

    Institution getByUserEmail(String email);

    void updateInstitutionStatus(Long institutionId, boolean active, String actorEmail, String ipAddress);

    void approveInstitution(Long institutionId, String actorEmail, String ipAddress);
}
