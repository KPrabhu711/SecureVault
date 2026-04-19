package com.securevault.service;

import com.securevault.dto.CertificateViewDto;
import com.securevault.dto.IssueCertificateForm;
import com.securevault.dto.RevokeCertificateForm;
import com.securevault.model.entity.Certificate;
import java.util.List;

public interface CertificateService {

    Certificate issueCertificate(IssueCertificateForm form, String actorEmail, String ipAddress);

    Certificate revokeCertificate(String certificateId, RevokeCertificateForm form, String actorEmail, String ipAddress);

    List<Certificate> getIssuedCertificatesForInstitution(String email);

    Certificate getCertificateByCertificateId(String certificateId);

    CertificateViewDto getCertificateViewForStudent(String certificateId, String studentEmail);

    CertificateViewDto getCertificateView(String certificateId);

    byte[] getCertificateDocumentForStudent(String certificateId, String studentEmail);
}
