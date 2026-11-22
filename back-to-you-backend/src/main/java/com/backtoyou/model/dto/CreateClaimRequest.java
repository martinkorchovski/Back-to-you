package com.backtoyou.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateClaimRequest(
        @NotBlank(message = "Message is required")
        @Size(max = 1000, message = "Message can have at most 1000 characters")
        String message,

        @NotBlank(message = "Private proof is required")
        @Size(max = 1000, message = "Private proof can have at most 1000 characters")
        String privateProof
) {
}