package com.securevault.service.impl;

import com.securevault.dto.CertificateViewDto;
import com.securevault.dto.WalletSearchForm;
import com.securevault.mapper.CertificateMapper;
import com.securevault.model.entity.Certificate;
import com.securevault.repository.CertificateRepository;
import com.securevault.service.QrCodeService;
import com.securevault.service.WalletService;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class WalletServiceImpl implements WalletService {

    private final CertificateRepository certificateRepository;
    private final CertificateMapper certificateMapper;
    private final QrCodeService qrCodeService;

    public WalletServiceImpl(CertificateRepository certificateRepository, CertificateMapper certificateMapper, QrCodeService qrCodeService) {
        this.certificateRepository = certificateRepository;
        this.certificateMapper = certificateMapper;
        this.qrCodeService = qrCodeService;
    }

    @Override
    public List<CertificateViewDto> getWalletCertificates(String studentEmail, WalletSearchForm searchForm) {
        return certificateRepository.findByWalletStudentUserEmailOrderByIssueDateDesc(studentEmail).stream()
            .filter(certificate -> matches(certificate, searchForm))
            .map(certificate -> certificateMapper.toViewDto(certificate, qrCodeService.generateQrDataUri(certificate.getQrToken())))
            .toList();
    }

    private boolean matches(Certificate certificate, WalletSearchForm form) {
        if (form == null) {
            return true;
        }
        String keyword = form.getKeyword() == null ? "" : form.getKeyword().trim().toLowerCase(Locale.ROOT);
        if (!keyword.isBlank() && !certificate.getCourseName().toLowerCase(Locale.ROOT).contains(keyword) && !certificate.getInstitutionName().toLowerCase(Locale.ROOT).contains(keyword)) {
            return false;
        }
        if (form.getInstitution() != null && !form.getInstitution().isBlank() && !certificate.getInstitutionName().equalsIgnoreCase(form.getInstitution().trim())) {
            return false;
        }
        if (form.getYear() != null && !form.getYear().equals(certificate.getYearOfIssue())) {
            return false;
        }
        return form.getStatus() == null || form.getStatus().isBlank() || certificate.getStatus().name().equalsIgnoreCase(form.getStatus());
    }
}
