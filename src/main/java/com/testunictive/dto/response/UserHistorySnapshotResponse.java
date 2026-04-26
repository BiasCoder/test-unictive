package com.testunictive.dto.response;

public record UserHistorySnapshotResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String role,
        String profilePicturePath
) {
}
