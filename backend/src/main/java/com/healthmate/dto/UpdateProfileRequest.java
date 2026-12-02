package com.healthmate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must be at most 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must be at most 100 characters")
    private String lastName;

    @Pattern(regexp = "^$|^(?=(?:\\D*\\d){7,15}\\D*$)\\+?[\\d\\s()-]+$", message = "Invalid phone number")
    private String phone;

    @Pattern(regexp = "^$|^https?://[^\\s/]+(?:[/?#]\\S*)?$", message = "Profile image URL must be an http or https URL")
    @Size(max = 500, message = "Profile image URL must be at most 500 characters")
    private String profileImageUrl;
}
