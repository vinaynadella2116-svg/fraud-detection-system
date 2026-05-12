package com.fraud.auth.dto;

import com.fraud.auth.model.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        String userId,
        String email,
        String firstName,
        String lastName,
        Role role
) {
    public static AuthResponse of(String accessToken, String refreshToken,
                                   com.fraud.auth.model.User user) {
        return new AuthResponse(
                accessToken, refreshToken, "Bearer",
                user.getId(), user.getEmail(),
                user.getFirstName(), user.getLastName(),
                user.getRole()
        );
    }
}
