package com.securevault.strategy.lookup;

import com.securevault.model.entity.Certificate;
import com.securevault.repository.CertificateRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CertificateIdLookupStrategy implements CertificateLookupStrategy {

    private final CertificateRepository certificateRepository;

    public CertificateIdLookupStrategy(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    @Override
    public boolean supports(String lookupType) {
        return "ID".equalsIgnoreCase(lookupType);
    }

    @Override
    public Optional<Certificate> lookup(String lookupValue) {
        return certificateRepository.findByCertificateId(lookupValue.trim());
    }
}
