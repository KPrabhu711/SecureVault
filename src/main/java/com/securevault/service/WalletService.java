package com.securevault.service;

import com.securevault.dto.CertificateViewDto;
import com.securevault.dto.WalletSearchForm;
import java.util.List;

public interface WalletService {

    List<CertificateViewDto> getWalletCertificates(String studentEmail, WalletSearchForm searchForm);
}
