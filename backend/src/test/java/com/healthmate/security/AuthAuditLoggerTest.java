package com.healthmate.security;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class AuthAuditLoggerTest {

    private final AuthAuditLogger auditLogger = new AuthAuditLogger();
    private final Logger logger = (Logger) LoggerFactory.getLogger(AuthAuditLogger.class);
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

    @BeforeEach
    void setUp() {
        appender.start();
        logger.addAppender(appender);
        RequestContextHolder.resetRequestAttributes();
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void masksEmailLocalPartButKeepsDomain() {
        assertThat(AuthAuditLogger.maskEmail("ada.lovelace@example.com")).isEqualTo("a***@example.com");
        assertThat(AuthAuditLogger.maskEmail(null)).isEqualTo("unknown");
    }

    @Test
    void emitsOneStructuredLinePerEventUsingRequestContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.5");
        request.addHeader("User-Agent", "JUnit/5");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        auditLogger.loginSuccess(7L, "ada@example.com", "SUCCESS");
        auditLogger.passwordResetSuccess(7L, "ada@example.com", "SUCCESS");

        assertThat(appender.list).hasSize(2);
        assertThat(appender.list.get(0).getFormattedMessage()).contains(
                "event=LOGIN_SUCCESS", "userId=7", "maskedEmail=a***@example.com",
                "ipAddress=10.0.0.5", "userAgent=JUnit/5", "outcome=SUCCESS");
        assertThat(appender.list.get(1).getFormattedMessage()).contains("event=PASSWORD_RESET_SUCCESS");
    }

    @Test
    void degradesOutsideRequestAndNeverLogsRawEmail() {
        auditLogger.loginFailure(null, "ada@example.com", "FAILURE");

        String line = appender.list.get(0).getFormattedMessage();
        assertThat(line).contains("event=LOGIN_FAILURE", "userId=unknown",
                "maskedEmail=a***@example.com", "ipAddress=unknown", "userAgent=unknown", "outcome=FAILURE");
        assertThat(line).doesNotContain("ada@example.com");
    }
}
