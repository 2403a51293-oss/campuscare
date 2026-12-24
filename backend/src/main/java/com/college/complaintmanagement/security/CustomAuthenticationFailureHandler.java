package com.college.complaintmanagement.security;

import com.college.complaintmanagement.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
public class CustomAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final UserService userService;

    public CustomAuthenticationFailureHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        String username = request.getParameter("username");
        if (username != null && !username.isBlank()
                && !(exception instanceof LockedException)
                && !(exception instanceof DisabledException)) {
            userService.recordFailedLogin(username.trim());
        }

        String errorCode = "invalid";
        if (exception instanceof LockedException) {
            errorCode = "locked";
        } else if (exception instanceof DisabledException) {
            errorCode = "disabled";
        }
        String loginPath = "admin".equalsIgnoreCase(request.getParameter("portal")) ? "/admin-login" : "/login";
        response.sendRedirect(request.getContextPath() + loginPath + "?error=" + errorCode);
    }
}
