package com.healthmate.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TokenRevocationServiceTest {

    private TokenRevocationService tokenRevocationService;

    @BeforeEach
    void setUp() {
        tokenRevocationService = new TokenRevocationService();
    }

    @Test
    void revokesTokenUntilItsExpiry() {
        String jti = UUID.randomUUID().toString();

        tokenRevocationService.revoke(jti, Date.from(Instant.now().plusSeconds(300)));

        assertThat(tokenRevocationService.isRevoked(jti)).isTrue();
        assertThat(tokenRevocationService.isTokenRevoked(jti)).isTrue();
    }

    @Test
    void doesNotReportUnknownTokenAsRevoked() {
        assertThat(tokenRevocationService.isRevoked(UUID.randomUUID().toString())).isFalse();
        assertThat(tokenRevocationService.isRevoked(null)).isFalse();
    }

    @Test
    void treatsExpiredRevocationAsNotRevoked() {
        String jti = UUID.randomUUID().toString();

        tokenRevocationService.revoke(jti, Date.from(Instant.now().minusSeconds(60)));

        assertThat(tokenRevocationService.isRevoked(jti)).isFalse();
    }

    @Test
    void cleanupRemovesExpiredEntries() {
        String expiredJti = UUID.randomUUID().toString();
        tokenRevocationService.revoke(expiredJti, Date.from(Instant.now().minusSeconds(60)));

        tokenRevocationService.cleanupExpired();

        assertThat(tokenRevocationService.getRevokedTokenCount()).isZero();
        assertThat(tokenRevocationService.isRevoked(expiredJti)).isFalse();
    }

    @Test
    void cleanupKeepsEntriesThatHaveNotExpired() {
        String activeJti = UUID.randomUUID().toString();
        tokenRevocationService.revoke(activeJti, Date.from(Instant.now().plusSeconds(300)));

        tokenRevocationService.cleanupExpiredTokens();

        assertThat(tokenRevocationService.getRevokedTokenCount()).isEqualTo(1);
        assertThat(tokenRevocationService.isRevoked(activeJti)).isTrue();
    }
}
