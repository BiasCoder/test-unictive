package com.testunictive.mapper;

import com.testunictive.dto.response.HobbyResponse;
import com.testunictive.entity.Hobby;

public final class HobbyMapper {

    private HobbyMapper() {
    }

    public static HobbyResponse toResponse(Hobby hobby) {
        return new HobbyResponse(hobby.getId(), hobby.getName(), hobby.getDescription());
    }
}
