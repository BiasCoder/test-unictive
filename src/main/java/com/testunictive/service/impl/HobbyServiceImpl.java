package com.testunictive.service.impl;

import com.testunictive.dto.request.CreateHobbyRequest;
import com.testunictive.dto.request.UpdateHobbyRequest;
import com.testunictive.dto.response.HobbyResponse;
import com.testunictive.entity.Hobby;
import com.testunictive.entity.User;
import com.testunictive.exception.ForbiddenException;
import com.testunictive.exception.ResourceNotFoundException;
import com.testunictive.mapper.HobbyMapper;
import com.testunictive.repository.HobbyRepository;
import com.testunictive.repository.UserRepository;
import com.testunictive.service.HobbyService;
import com.testunictive.util.SecurityUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HobbyServiceImpl implements HobbyService {

    private final HobbyRepository hobbyRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public HobbyResponse createHobby(Long userId, CreateHobbyRequest request) {
        User user = getUser(userId);
        ensureAccess(userId);
        Hobby hobby = new Hobby();
        hobby.setUser(user);
        hobby.setName(request.name());
        hobby.setDescription(request.description());
        return HobbyMapper.toResponse(hobbyRepository.save(hobby));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HobbyResponse> getHobbies(Long userId) {
        ensureAccess(userId);
        return hobbyRepository.findByUserId(userId).stream()
                .map(HobbyMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public HobbyResponse updateHobby(Long userId, Long hobbyId, UpdateHobbyRequest request) {
        ensureAccess(userId);
        Hobby hobby = hobbyRepository.findByIdAndUserId(hobbyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hobby not found"));
        hobby.setName(request.name());
        hobby.setDescription(request.description());
        return HobbyMapper.toResponse(hobbyRepository.save(hobby));
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public void deleteHobby(Long userId, Long hobbyId) {
        ensureAccess(userId);
        Hobby hobby = hobbyRepository.findByIdAndUserId(hobbyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Hobby not found"));
        hobbyRepository.delete(hobby);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void ensureAccess(Long userId) {
        if (!SecurityUtils.canAccessUser(userId)) {
            throw new ForbiddenException("You are not allowed to access this user");
        }
    }
}
