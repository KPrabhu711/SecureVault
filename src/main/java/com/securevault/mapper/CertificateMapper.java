package com.securevault.mapper;

import com.securevault.dto.CertificateViewDto;
import com.securevault.model.entity.Certificate;
import org.springframework.stereotype.Component;

@Component
public class CertificateMapper {

    public CertificateViewDto toViewDto(Certificate certificate, String qrImage) {
        return CertificateViewDto.builder()
            .id(certificate.getId())
            .certificateId(certificate.getCertificateId())
            .studentName(certificate.getStudentName())
            .studentIdentifier(certificate.getStudentIdentifier())
            .courseName(certificate.getCourseName())
            .institutionName(certificate.getInstitutionName())
            .yearOfIssue(certificate.getYearOfIssue())
            .issueDate(certificate.getIssueDate().toString())
            .status(certificate.getStatus())
            .revokeReason(certificate.getRevokeReason())
            .qrToken(certificate.getQrToken())
            .qrImage(qrImage)
            .documentFileName(certificate.getDocumentFileName())
            .build();
    }
}
