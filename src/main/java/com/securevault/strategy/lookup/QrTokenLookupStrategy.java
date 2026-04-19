package com.securevault.strategy.lookup;

import com.securevault.exception.MalformedQrException;
import com.securevault.model.entity.Certificate;
import com.securevault.repository.CertificateRepository;
import java.net.URI;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class QrTokenLookupStrategy implements CertificateLookupStrategy {

    private final CertificateRepository certificateRepository;

    public QrTokenLookupStrategy(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    @Override
    public boolean supports(String lookupType) {
        return "QR".equalsIgnoreCase(lookupType);
    }

    @Override
    public Optional<Certificate> lookup(String lookupValue) {
        String token = extractToken(lookupValue);
        return certificateRepository.findByQrToken(token);
    }

    private String extractToken(String rawValue) {
        String value = rawValue.trim();
        if (!value.startsWith("http")) {
            return value;
        }
        try {
            String query = URI.create(value).getQuery();
            if (query == null) {
                throw new MalformedQrException("Malformed QR input.");
            }
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=");
                if (parts.length == 2 && "q".equals(parts[0])) {
                    return parts[1];
                }
            }
        } catch (IllegalArgumentException ex) {
            throw new MalformedQrException("Malformed QR input.");
        }
        throw new MalformedQrException("Invalid verification token.");
    }
}
