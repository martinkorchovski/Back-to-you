package com.backtoyou.model.dto;

import com.backtoyou.model.domain.Role;
import com.backtoyou.model.domain.User;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phoneNumber,
        String profilePictureUrl,
        Role role,
        Instant createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getProfilePictureUrl(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
