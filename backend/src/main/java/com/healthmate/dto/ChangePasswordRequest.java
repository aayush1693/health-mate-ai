package com.healthmate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ChangePasswordRequest {

    /** Strong-password rule: 8+ chars with lowercase, uppercase and a digit. */
    public static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)[a-zA-Z\\d@$!%*?&]{8,}$";

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Pattern(regexp = PASSWORD_PATTERN, message = "New password must be at least 8 characters and include uppercase, lowercase and a number")
    private String newPassword;
}
