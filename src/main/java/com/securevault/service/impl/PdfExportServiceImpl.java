package com.securevault.service.impl;

import com.securevault.adapter.PdfAdapter;
import com.securevault.dto.CertificateViewDto;
import com.securevault.model.enums.AuditActionType;
import com.securevault.service.AuditLogService;
import com.securevault.service.CertificateService;
import com.securevault.service.PdfExportService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class PdfExportServiceImpl implements PdfExportService {

    private final CertificateService certificateService;
    private final PdfAdapter pdfAdapter;
    private final AuditLogService auditLogService;

    public PdfExportServiceImpl(CertificateService certificateService, PdfAdapter pdfAdapter, AuditLogService auditLogService) {
        this.certificateService = certificateService;
        this.pdfAdapter = pdfAdapter;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public byte[] exportCertificate(String certificateId, String studentEmail, String ipAddress) {
        CertificateViewDto certificate = certificateService.getCertificateViewForStudent(certificateId, studentEmail);
        auditLogService.log(studentEmail, AuditActionType.CERTIFICATE_EXPORT, "Certificate", certificateId, "Signed certificate PDF downloaded", ipAddress, true);
        return certificateService.getCertificateDocumentForStudent(certificateId, studentEmail);
    }

    @Override
    public String getExportFileName(String certificateId, String studentEmail) {
        return certificateService.getCertificateViewForStudent(certificateId, studentEmail).getDocumentFileName();
    }
}
