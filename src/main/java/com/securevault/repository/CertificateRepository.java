package com.securevault.repository;

import com.securevault.model.entity.Certificate;
import com.securevault.model.enums.CertificateStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByCertificateId(String certificateId);

    Optional<Certificate> findByQrToken(String qrToken);

    Optional<Certificate> findByPayloadHash(String payloadHash);

    List<Certificate> findByWalletStudentUserEmailOrderByIssueDateDesc(String email);

    List<Certificate> findByInstitutionUserEmailOrderByCreatedAtDesc(String email);

    boolean existsByStudentIdentifierAndCourseNameAndYearOfIssueAndInstitutionIdAndStatus(
        String studentIdentifier,
        String courseName,
        Integer yearOfIssue,
        Long institutionId,
        CertificateStatus status
    );
}
