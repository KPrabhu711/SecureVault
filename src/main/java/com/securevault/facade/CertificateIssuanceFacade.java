package com.securevault.facade;

import com.securevault.dto.IssueCertificateRequest;
import com.securevault.model.entity.Certificate;

public interface CertificateIssuanceFacade {

    Certificate issue(IssueCertificateRequest request);
}
