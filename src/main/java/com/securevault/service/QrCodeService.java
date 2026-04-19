package com.securevault.service;

public interface QrCodeService {

    String buildVerificationUrl(String token);

    String generateQrDataUri(String token);
}
