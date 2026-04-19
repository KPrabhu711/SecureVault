package com.securevault.controller;

import com.securevault.dto.IssueCertificateForm;
import com.securevault.dto.RevokeCertificateForm;
import com.securevault.exception.DuplicateCertificateException;
import com.securevault.exception.ResourceNotFoundException;
import com.securevault.service.AuthService;
import com.securevault.service.CertificateService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/institution")
public class InstitutionController {

    private final CertificateService certificateService;
    private final AuthService authService;

    public InstitutionController(CertificateService certificateService, AuthService authService) {
        this.certificateService = certificateService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("institution", authService.getCurrentInstitution());
        model.addAttribute("issueCertificateForm", new IssueCertificateForm());
        model.addAttribute("certificates", certificateService.getIssuedCertificatesForInstitution(authService.getCurrentUser().getEmail()));
        return "institution/dashboard";
    }

    @PostMapping("/issue")
    public String issue(@Valid @ModelAttribute("issueCertificateForm") IssueCertificateForm form,
                        BindingResult bindingResult,
                        Model model,
                        RedirectAttributes redirectAttributes,
                        HttpServletRequest request) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("institution", authService.getCurrentInstitution());
            model.addAttribute("certificates", certificateService.getIssuedCertificatesForInstitution(authService.getCurrentUser().getEmail()));
            return "institution/dashboard";
        }
        try {
            certificateService.issueCertificate(form, authService.getCurrentUser().getEmail(), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("successMessage", "Certificate issued successfully.");
        } catch (DuplicateCertificateException | ResourceNotFoundException | IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/institution/dashboard";
    }

    @PostMapping("/certificates/{certificateId}/revoke")
    public String revoke(@PathVariable String certificateId, RevokeCertificateForm form, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        certificateService.revokeCertificate(certificateId, form, authService.getCurrentUser().getEmail(), request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("successMessage", "Certificate revocation processed.");
        return "redirect:/institution/dashboard";
    }
}
