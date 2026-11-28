package com.healthmate.service;

import com.healthmate.model.User;
import com.healthmate.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class JwtServiceTest {

    private static final String SECRET =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", SECRET);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3_600_000L);
    }

    @Test
    void addsAValidJtiClaimToEveryToken() {
        String token = jwtService.generateToken(userDetails(User.Role.USER));

        String jti = jwtService.extractJti(token);

        assertThat(jti).isNotBlank();
        assertThatCode(() -> UUID.fromString(jti)).doesNotThrowAnyException();
    }

    @Test
    void generatesUniqueJtiForEachToken() {
        CustomUserDetails userDetails = userDetails(User.Role.USER);

        String firstJti = jwtService.extractJti(jwtService.generateToken(userDetails));
        String secondJti = jwtService.extractJti(jwtService.generateToken(userDetails));

        assertThat(firstJti).isNotEqualTo(secondJti);
    }

    @Test
    void addsRoleClaimFromUserAuthorities() {
        String token = jwtService.generateToken(userDetails(User.Role.ADMIN));

        assertThat(jwtService.extractRole(token)).isEqualTo("ROLE_ADMIN");
        String roleClaim = jwtService.extractClaim(token, claims -> claims.get("role", String.class));
        assertThat(roleClaim).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void extractsRoleForEachSupportedRole() {
        assertThat(jwtService.extractRole(jwtService.generateToken(userDetails(User.Role.USER))))
                .isEqualTo("ROLE_USER");
        assertThat(jwtService.extractRole(jwtService.generateToken(userDetails(User.Role.DOCTOR))))
                .isEqualTo("ROLE_DOCTOR");
    }

    private CustomUserDetails userDetails(User.Role role) {
        User user = User.builder()
                .id(1L)
                .firstName("Ada")
                .lastName("Lovelace")
                .email("ada@example.com")
                .password("hashed-password")
                .role(role)
                .enabled(true)
                .emailVerified(true)
                .build();
        return new CustomUserDetails(user);
    }
}
