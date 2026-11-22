package com.backtoyou.model.dto;

public record LoginResponse(
        String token,
        UserResponse user
) {
}