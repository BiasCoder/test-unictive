package com.testunictive.mapper;

import com.testunictive.dto.response.UserHistorySnapshotResponse;
import com.testunictive.dto.response.UserResponse;
import com.testunictive.entity.User;
import java.util.List;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user) {
        List<com.testunictive.dto.response.HobbyResponse> hobbies =
                user.getHobbies() == null ? List.of() : user.getHobbies().stream()
                .map(HobbyMapper::toResponse)
                .toList();
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.getProfilePicturePath(),
                hobbies,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public static UserHistorySnapshotResponse toHistorySnapshot(User user) {
        if (user == null) {
            return null;
        }
        return new UserHistorySnapshotResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getRole() == null ? null : user.getRole().name(),
                user.getProfilePicturePath()
        );
    }
}
