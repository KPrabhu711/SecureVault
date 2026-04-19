package com.securevault.service;

public interface PdfExportService {

    byte[] exportCertificate(String certificateId, String studentEmail, String ipAddress);

    String getExportFileName(String certificateId, String studentEmail);
}
