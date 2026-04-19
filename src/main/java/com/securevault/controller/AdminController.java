package com.securevault.controller;

import com.securevault.dto.InstitutionForm;
import com.securevault.service.AuditLogService;
import com.securevault.service.AuthService;
import com.securevault.service.InstitutionService;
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
@RequestMapping("/admin")
public class AdminController {

    private final InstitutionService institutionService;
    private final AuditLogService auditLogService;
    private final AuthService authService;

    public AdminController(InstitutionService institutionService, AuditLogService auditLogService, AuthService authService) {
        this.institutionService = institutionService;
        this.auditLogService = auditLogService;
        this.authService = authService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("institutionForm", new InstitutionForm());
        model.addAttribute("institutions", institutionService.getAllInstitutions());
        model.addAttribute("pendingInstitutions", institutionService.getPendingInstitutions());
        model.addAttribute("auditLogs", auditLogService.getRecentLogs());
        return "admin/dashboard";
    }

    @PostMapping("/institutions")
    public String createInstitution(@Valid @ModelAttribute("institutionForm") InstitutionForm form,
                                    BindingResult bindingResult,
                                    Model model,
                                    HttpServletRequest request,
                                    RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("institutions", institutionService.getAllInstitutions());
            model.addAttribute("pendingInstitutions", institutionService.getPendingInstitutions());
            model.addAttribute("auditLogs", auditLogService.getRecentLogs());
            return "admin/dashboard";
        }
        institutionService.createInstitution(form, authService.getCurrentUser().getEmail(), request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("successMessage", "Institution account created successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/institutions/{institutionId}/status")
    public String updateStatus(@PathVariable Long institutionId, boolean active, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        institutionService.updateInstitutionStatus(institutionId, active, authService.getCurrentUser().getEmail(), request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("successMessage", "Institution status updated.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/institutions/{institutionId}/approve")
    public String approveInstitution(@PathVariable Long institutionId, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        institutionService.approveInstitution(institutionId, authService.getCurrentUser().getEmail(), request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("successMessage", "Institution request approved.");
        return "redirect:/admin/dashboard";
    }
}
