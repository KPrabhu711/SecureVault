package com.securevault.controller;

import com.securevault.model.enums.Role;
import com.securevault.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AuthService authService;

    public HomeController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        Role role = authService.getCurrentUser().getRole();
        if (role == Role.STUDENT) {
            return "redirect:/wallet";
        }
        if (role == Role.INSTITUTION) {
            return "redirect:/institution/dashboard";
        }
        return "redirect:/admin/dashboard";
    }
}
