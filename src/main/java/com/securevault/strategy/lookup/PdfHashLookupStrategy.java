package com.securevault.strategy.lookup;

import com.securevault.model.entity.Certificate;
import com.securevault.repository.CertificateRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PdfHashLookupStrategy implements CertificateLookupStrategy {

    private final CertificateRepository certificateRepository;

    public PdfHashLookupStrategy(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    @Override
    public boolean supports(String lookupType) {
        return "PDF".equalsIgnoreCase(lookupType);
    }

    @Override
    public Optional<Certificate> lookup(String lookupValue) {
        return certificateRepository.findByPayloadHash(lookupValue);
    }
}
