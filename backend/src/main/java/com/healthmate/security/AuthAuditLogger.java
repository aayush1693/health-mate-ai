package com.healthmate.security;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Emits one structured, privacy-safe log line per security-relevant auth event. */
@Component
public class AuthAuditLogger {

    private static final Logger AUDIT = LoggerFactory.getLogger(AuthAuditLogger.class);

    public void register(Long userId, String email, String outcome) {
        emit("REGISTER", userId, email, outcome);
    }

    public void loginSuccess(Long userId, String email, String outcome) {
        emit("LOGIN_SUCCESS", userId, email, outcome);
    }

    public void loginFailure(Long userId, String email, String outcome) {
        emit("LOGIN_FAILURE", userId, email, outcome);
    }

    public void logout(Long userId, String email, String outcome) {
        emit("LOGOUT", userId, email, outcome);
    }

    public void emailVerified(Long userId, String email, String outcome) {
        emit("EMAIL_VERIFIED", userId, email, outcome);
    }

    public void passwordResetRequest(Long userId, String email, String outcome) {
        emit("PASSWORD_RESET_REQUEST", userId, email, outcome);
    }

    public void passwordResetSuccess(Long userId, String email, String outcome) {
        emit("PASSWORD_RESET_SUCCESS", userId, email, outcome);
    }

    public void passwordChanged(Long userId, String email, String outcome) {
        emit("PASSWORD_CHANGED", userId, email, outcome);
    }

    static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "unknown";
        }
        int at = email.indexOf('@');
        return at < 1 ? "***" : email.charAt(0) + "***" + email.substring(at);
    }

    private void emit(String event, Long userId, String email, String outcome) {
        String ip = "unknown";
        String userAgent = "unknown";
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes servletAttrs) {
            HttpServletRequest req = servletAttrs.getRequest();
            String forwarded = req.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                ip = forwarded.split(",")[0].trim();
            } else if (req.getRemoteAddr() != null && !req.getRemoteAddr().isBlank()) {
                ip = req.getRemoteAddr();
            }
            String header = req.getHeader("User-Agent");
            if (header != null && !header.isBlank()) {
                userAgent = header;
            }
        }
        String requestId = MDC.get("requestId");
        AUDIT.info("AUDIT event={} userId={} maskedEmail={} ipAddress={} userAgent={} outcome={} requestId={}",
                event, userId == null ? "unknown" : userId, maskEmail(email), ip, userAgent, outcome,
                requestId == null ? "unknown" : requestId);
    }
}
