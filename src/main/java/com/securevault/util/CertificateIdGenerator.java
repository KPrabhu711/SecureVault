package com.securevault.util;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CertificateIdGenerator {

    public String generate(String institutionCode, LocalDate issueDate) {
        return "SV-" + institutionCode + "-" + issueDate.getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public String generateQrToken() {
        return UUID.randomUUID().toString();
    }
}
