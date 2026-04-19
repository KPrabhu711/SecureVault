package com.securevault.repository;

import com.securevault.model.entity.Institution;
import com.securevault.model.enums.InstitutionApprovalStatus;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstitutionRepository extends JpaRepository<Institution, Long> {

    Optional<Institution> findByUserEmail(String email);

    Optional<Institution> findByInstitutionCode(String institutionCode);

    List<Institution> findByApprovalStatusOrderByInstitutionNameAsc(InstitutionApprovalStatus approvalStatus);
}
