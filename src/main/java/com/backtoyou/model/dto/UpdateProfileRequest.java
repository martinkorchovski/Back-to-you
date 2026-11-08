package com.backtoyou.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 255, message = "Full name can have at most 255 characters")
        String fullName,

        @Size(max = 50, message = "Phone number can have at most 50 characters")
        String phoneNumber
) {
}