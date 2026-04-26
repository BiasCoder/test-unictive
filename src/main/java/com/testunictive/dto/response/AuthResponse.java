package com.testunictive.dto.response;

import com.testunictive.enums.Role;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String username,
        Role role
) {
}
