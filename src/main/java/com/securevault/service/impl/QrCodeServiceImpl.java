package com.securevault.service.impl;

import com.securevault.adapter.QrCodeAdapter;
import com.securevault.service.QrCodeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class QrCodeServiceImpl implements QrCodeService {

    private final QrCodeAdapter qrCodeAdapter;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public QrCodeServiceImpl(QrCodeAdapter qrCodeAdapter) {
        this.qrCodeAdapter = qrCodeAdapter;
    }

    @Override
    public String buildVerificationUrl(String token) {
        return baseUrl + "/verify?q=" + token + "&type=QR";
    }

    @Override
    public String generateQrDataUri(String token) {
        return qrCodeAdapter.toBase64DataUri(buildVerificationUrl(token), 220, 220);
    }
}
