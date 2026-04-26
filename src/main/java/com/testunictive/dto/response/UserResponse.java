package com.testunictive.dto.response;

import com.testunictive.enums.Role;
import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(
        Long id,
        String username,
        String email,
        String fullName,
        Role role,
        String profilePicturePath,
        List<HobbyResponse> hobbies,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
