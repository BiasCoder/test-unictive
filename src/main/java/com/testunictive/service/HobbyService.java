package com.testunictive.service;

import com.testunictive.dto.request.CreateHobbyRequest;
import com.testunictive.dto.request.UpdateHobbyRequest;
import com.testunictive.dto.response.HobbyResponse;
import java.util.List;

public interface HobbyService {

    HobbyResponse createHobby(Long userId, CreateHobbyRequest request);

    List<HobbyResponse> getHobbies(Long userId);

    HobbyResponse updateHobby(Long userId, Long hobbyId, UpdateHobbyRequest request);

    void deleteHobby(Long userId, Long hobbyId);
}
