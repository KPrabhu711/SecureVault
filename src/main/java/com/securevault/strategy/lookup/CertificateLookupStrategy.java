package com.securevault.strategy.lookup;

import com.securevault.model.entity.Certificate;
import java.util.Optional;

public interface CertificateLookupStrategy {

    boolean supports(String lookupType);

    Optional<Certificate> lookup(String lookupValue);
}
