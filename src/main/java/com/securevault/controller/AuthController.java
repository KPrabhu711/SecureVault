package com.securevault.controller;

import com.securevault.dto.InstitutionRegistrationForm;
import com.securevault.dto.StudentRegistrationForm;
import com.securevault.service.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class AuthController {

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String registerPage(Model model) {
        if (!model.containsAttribute("studentRegistrationForm")) {
            model.addAttribute("studentRegistrationForm", new StudentRegistrationForm());
        }
        if (!model.containsAttribute("institutionRegistrationForm")) {
            model.addAttribute("institutionRegistrationForm", new InstitutionRegistrationForm());
        }
        return "register";
    }

    @PostMapping("/student")
    public String registerStudent(@Valid @ModelAttribute("studentRegistrationForm") StudentRegistrationForm form,
                                  BindingResult bindingResult,
                                  Model model,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("institutionRegistrationForm", new InstitutionRegistrationForm());
            model.addAttribute("activeTab", "student");
            return "register";
        }
        registrationService.registerStudent(form, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("successMessage", "Student registration completed. You can now log in.");
        return "redirect:/login";
    }

    @PostMapping("/institution")
    public String registerInstitution(@Valid @ModelAttribute("institutionRegistrationForm") InstitutionRegistrationForm form,
                                      BindingResult bindingResult,
                                      Model model,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("studentRegistrationForm", new StudentRegistrationForm());
            model.addAttribute("activeTab", "institution");
            return "register";
        }
        registrationService.requestInstitutionRegistration(form, request.getRemoteAddr());
        redirectAttributes.addFlashAttribute("successMessage", "Institution registration submitted. An administrator must approve the account before login.");
        return "redirect:/login";
    }
}
