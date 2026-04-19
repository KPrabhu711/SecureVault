package com.securevault.adapter;

import com.securevault.dto.CertificateViewDto;

public interface PdfAdapter {

    byte[] generateCertificatePdf(CertificateViewDto certificate, String qrImageDataUri);
}
