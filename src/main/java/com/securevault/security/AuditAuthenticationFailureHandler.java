package com.securevault.security;

import com.securevault.model.enums.AuditActionType;
import com.securevault.service.AuditLogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
public class AuditAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final AuditLogService auditLogService;

    public AuditAuthenticationFailureHandler(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        auditLogService.log(request.getParameter("username"), AuditActionType.LOGIN_FAILURE, "User", request.getParameter("username"), "Failed login attempt", request.getRemoteAddr(), false);
        response.sendRedirect("/login?error=true");
    }
}
