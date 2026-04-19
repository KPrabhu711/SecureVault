package com.securevault.controller;

import com.securevault.dto.WalletSearchForm;
import com.securevault.service.AuthService;
import com.securevault.service.CertificateService;
import com.securevault.service.PdfExportService;
import com.securevault.service.WalletService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;
    private final CertificateService certificateService;
    private final AuthService authService;
    private final PdfExportService pdfExportService;

    public WalletController(WalletService walletService, CertificateService certificateService, AuthService authService, PdfExportService pdfExportService) {
        this.walletService = walletService;
        this.certificateService = certificateService;
        this.authService = authService;
        this.pdfExportService = pdfExportService;
    }

    @GetMapping
    public String wallet(WalletSearchForm searchForm, Model model) {
        String email = authService.getCurrentUser().getEmail();
        model.addAttribute("searchForm", searchForm);
        model.addAttribute("certificates", walletService.getWalletCertificates(email, searchForm));
        return "wallet/list";
    }

    @GetMapping("/{certificateId}")
    public String detail(@PathVariable String certificateId, Model model) {
        String email = authService.getCurrentUser().getEmail();
        model.addAttribute("certificate", certificateService.getCertificateViewForStudent(certificateId, email));
        return "wallet/detail";
    }

    @GetMapping("/{certificateId}/export")
    public ResponseEntity<ByteArrayResource> export(@PathVariable String certificateId, HttpServletRequest request) {
        String email = authService.getCurrentUser().getEmail();
        byte[] pdf = pdfExportService.exportCertificate(certificateId, email, request.getRemoteAddr());
        String fileName = pdfExportService.getExportFileName(certificateId, email);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
            .body(new ByteArrayResource(pdf));
    }
}
