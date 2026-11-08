package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Role;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(
        @NotNull(message = "Role is required (USER, MODERATOR or ADMIN)")
        Role role
) {
}