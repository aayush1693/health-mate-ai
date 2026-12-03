package com.healthmate.controller;

import com.healthmate.dto.ApiResponse;
import com.healthmate.dto.ChangePasswordRequest;
import com.healthmate.dto.UpdateProfileRequest;
import com.healthmate.model.User;
import com.healthmate.security.CustomUserDetails;
import com.healthmate.service.AuthService;
import com.healthmate.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "User", description = "Authenticated user profile endpoints")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @GetMapping("/me")
    @Operation(summary = "Get the current user's profile")
    public ResponseEntity<ApiResponse> getCurrentUser(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully",
                profileData(userDetails.getUser())));
    }

    @PutMapping("/me")
    @Operation(summary = "Update the current user's profile")
    public ResponseEntity<ApiResponse> updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                      @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully",
                profileData(userService.updateProfile(userDetails, request))));
    }

    @PostMapping("/me/change-password")
    @Operation(summary = "Change the current user's password")
    public ResponseEntity<ApiResponse> changePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @Valid @RequestBody ChangePasswordRequest request) {
        String token = authorizationHeader != null && authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7) : authorizationHeader;
        return ResponseEntity.ok(authService.changePassword(userDetails, token, request));
    }

    private static Map<String, Object> profileData(User user) {
        return Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "firstName", user.getFirstName(),
                "lastName", user.getLastName(),
                "phone", user.getPhone() != null ? user.getPhone() : "",
                "role", user.getRole().name(),
                "emailVerified", user.getEmailVerified(),
                "profileImageUrl", user.getProfileImageUrl() != null ? user.getProfileImageUrl() : "");
    }
}
