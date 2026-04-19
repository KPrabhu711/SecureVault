package com.securevault.controller;

import com.securevault.dto.VerificationForm;
import com.securevault.exception.MalformedQrException;
import com.securevault.service.VerificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/verify")
public class VerificationController {

    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @GetMapping
    public String verifyPage(@RequestParam(required = false, name = "type") String type,
                             @RequestParam(required = false, name = "q") String q,
                             Model model,
                             HttpServletRequest request) {
        VerificationForm form = new VerificationForm();
        form.setLookupType(type == null ? "ID" : type);
        form.setLookupValue(q == null ? "" : q);
        model.addAttribute("verificationForm", form);
        if (q != null && !q.isBlank()) {
            model.addAttribute("result", verificationService.verify(form, request.getRemoteAddr()));
        }
        return "verify/index";
    }

    @PostMapping
    public String verify(VerificationForm verificationForm, Model model, HttpServletRequest request) {
        model.addAttribute("verificationForm", verificationForm);
        boolean hasLookup = verificationForm.getLookupValue() != null && !verificationForm.getLookupValue().isBlank();
        boolean hasFile = verificationForm.getCertificateFile() != null && !verificationForm.getCertificateFile().isEmpty();
        if (!hasLookup && !hasFile) {
            model.addAttribute("resultError", "Enter a certificate ID/QR token or upload a signed PDF to verify.");
            return "verify/index";
        }
        model.addAttribute("result", verificationService.verify(verificationForm, request.getRemoteAddr()));
        return "verify/index";
    }
}
