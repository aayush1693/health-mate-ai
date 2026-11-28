package com.healthmate.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class TokenRevocationService {

    private final Map<String, Instant> revokedTokens = new ConcurrentHashMap<>();

    public void revoke(String jti, Date expiration) {
        if (expiration == null) {
            return;
        }
        revoke(jti, expiration.toInstant());
    }

    public void revoke(String jti, long expirationEpochMillis) {
        revoke(jti, Instant.ofEpochMilli(expirationEpochMillis));
    }

    public void revoke(String jti, Instant expiration) {
        if (jti == null || jti.isBlank() || expiration == null) {
            return;
        }
        revokedTokens.put(jti, expiration);
    }

    public void revokeToken(String jti, Date expiration) {
        revoke(jti, expiration);
    }

    public void revokeToken(String jti, long expirationEpochMillis) {
        revoke(jti, expirationEpochMillis);
    }

    public boolean isRevoked(String jti) {
        if (jti == null || jti.isBlank()) {
            return false;
        }

        Instant expiration = revokedTokens.get(jti);
        if (expiration == null) {
            return false;
        }

        if (!expiration.isAfter(Instant.now())) {
            revokedTokens.remove(jti, expiration);
            return false;
        }

        return true;
    }

    public boolean isTokenRevoked(String jti) {
        return isRevoked(jti);
    }

    @Scheduled(fixedDelayString = "${jwt.revocation.cleanup-interval-ms:60000}")
    public void cleanupExpired() {
        Instant now = Instant.now();
        int sizeBefore = revokedTokens.size();
        revokedTokens.entrySet().removeIf(entry -> !entry.getValue().isAfter(now));
        int removed = sizeBefore - revokedTokens.size();
        if (removed > 0) {
            log.debug("Removed {} expired token revocation entries", removed);
        }
    }

    public void cleanupExpiredTokens() {
        cleanupExpired();
    }

    public int getRevokedTokenCount() {
        return revokedTokens.size();
    }
}
