package com.college.complaintmanagement.security;

import com.college.complaintmanagement.service.AuditService;
import com.college.complaintmanagement.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final AuditService auditService;
    private final RequestCache requestCache = new HttpSessionRequestCache();

    public CustomAuthenticationSuccessHandler(UserService userService, AuditService auditService) {
        this.userService = userService;
        this.auditService = auditService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String email = authentication.getName();
        boolean adminPortalRequested = "admin".equalsIgnoreCase(request.getParameter("portal"));
        boolean authenticatedAsAdmin = authentication.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        if (adminPortalRequested && !authenticatedAsAdmin) {
            SecurityContextHolder.clearContext();
            if (request.getSession(false) != null) request.getSession(false).invalidate();
            response.sendRedirect(request.getContextPath() + "/admin-login?error=admin-only");
            return;
        }
        userService.resetFailedLogins(email);
        try {
            var user = userService.getByEmail(email);
            auditService.log(user, "LOGIN_SUCCESS", "User", String.valueOf(user.getId()),
                "Successful login", request.getRemoteAddr());
        } catch (Exception ignored) {}

        boolean isAdmin = false;
        boolean isEmployee = false;
        boolean isUser = false;
        for (GrantedAuthority auth : authentication.getAuthorities()) {
            String role = auth.getAuthority();
            if ("ROLE_ADMIN".equals(role)) isAdmin = true;
            else if ("ROLE_EMPLOYEE".equals(role)) isEmployee = true;
            else if ("ROLE_USER".equals(role)) isUser = true;
        }

        String defaultUrl = isAdmin ? "/admin/dashboard" : (isEmployee ? "/employee/dashboard" : "/user/dashboard");
        String targetUrl = defaultUrl;

        SavedRequest savedRequest = requestCache.getRequest(request, response);
        if (savedRequest != null && "GET".equalsIgnoreCase(savedRequest.getMethod())) {
            String savedPath = extractAuthorizedLocalPath(savedRequest.getRedirectUrl(), request.getContextPath(), isAdmin, isEmployee, isUser);
            if (savedPath != null) {
                targetUrl = savedPath;
            }
            requestCache.removeRequest(request, response);
        }

        response.sendRedirect(request.getContextPath() + targetUrl);
    }

    private String extractAuthorizedLocalPath(String redirectUrl, String contextPath,
                                            boolean isAdmin, boolean isEmployee, boolean isUser) {
        if (redirectUrl == null || redirectUrl.isBlank()) return null;
        try {
            URI uri = URI.create(redirectUrl);
            String path = uri.getRawPath();
            if (path == null) return null;
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
            if (!path.startsWith("/") || path.startsWith("//") || "/login".equals(path) || "/error".equals(path)) {
                return null;
            }
            boolean allowed =
                (path.startsWith("/admin/") || "/admin".equals(path)) ? isAdmin :
                (path.startsWith("/employee/") || "/employee".equals(path)) ? isEmployee :
                (path.startsWith("/user/") || "/user".equals(path)) ? isUser :
                (path.startsWith("/profile") || path.startsWith("/notifications") || path.startsWith("/complaints"));
            if (!allowed) return null;
            String query = uri.getRawQuery();
            if (query != null && "continue".equals(query)) {
                query = null;
            }
            return (query != null && !query.isBlank()) ? path + "?" + query : path;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
