package com.healthmate.controller;

import com.healthmate.exception.GlobalExceptionHandler;
import com.healthmate.model.User;
import com.healthmate.security.CustomUserDetails;
import com.healthmate.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.context.TestSecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private MockMvc mockMvc;
    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().id(7L).email("ada@example.com").firstName("Ada").lastName("Lovelace")
                .role(User.Role.USER).emailVerified(true).enabled(true).build();
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void clearContext() {
        TestSecurityContextHolder.clearContext();
    }

    private RequestPostProcessor asUser() {
        return authentication(new UsernamePasswordAuthenticationToken(new CustomUserDetails(user), null, List.of()));
    }

    @Test
    void updatesProfileAndReturnsSameUserShape() throws Exception {
        User updated = User.builder().id(user.getId()).email(user.getEmail()).firstName("Grace")
                .lastName("Hopper").phone("9801234567").role(User.Role.USER).emailVerified(true)
                .profileImageUrl("https://example.com/avatar.png").build();
        when(userService.updateProfile(any(), any())).thenReturn(updated);

        mockMvc.perform(put("/api/user/me").with(asUser()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Grace\",\"lastName\":\"Hopper\",\"phone\":\"9801234567\","
                                + "\"profileImageUrl\":\"https://example.com/avatar.png\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("ada@example.com"))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.firstName").value("Grace"))
                .andExpect(jsonPath("$.data.profileImageUrl").value("https://example.com/avatar.png"));
    }

    @Test
    void rejectsNonHttpProfileImageUrl() throws Exception {
        mockMvc.perform(put("/api/user/me").with(asUser()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Grace\",\"lastName\":\"Hopper\","
                                + "\"profileImageUrl\":\"ftp://example.com/a.png\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Profile image URL must be an http or https URL"));
        verifyNoInteractions(userService);
    }

    @Test
    void ignoresAttemptToChangeRole() throws Exception {
        when(userService.updateProfile(any(), any())).thenReturn(user);

        mockMvc.perform(put("/api/user/me").with(asUser()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Ada\",\"lastName\":\"Lovelace\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.email").value("ada@example.com"));
        verify(userService).updateProfile(any(), any());
    }
}
