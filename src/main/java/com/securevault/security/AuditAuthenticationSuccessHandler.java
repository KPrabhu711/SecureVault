package com.securevault.security;

import com.securevault.model.enums.AuditActionType;
import com.securevault.service.AuditLogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class AuditAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final AuditLogService auditLogService;

    public AuditAuthenticationSuccessHandler(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        auditLogService.log(authentication.getName(), AuditActionType.LOGIN_SUCCESS, "User", authentication.getName(), "Successful login", request.getRemoteAddr(), true);
        response.sendRedirect("/dashboard");
    }
}
