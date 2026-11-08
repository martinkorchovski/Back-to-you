package com.backtoyou.model.dto;

import com.backtoyou.model.domain.ComplaintReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateComplaintRequest(
        @NotNull(message = "Reason is required (SPAM, INAPPROPRIATE, FAKE or OTHER)")
        ComplaintReason reason,

        @Size(max = 1000, message = "Details can have at most 1000 characters")
        String details
) {
}