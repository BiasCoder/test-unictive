package com.testunictive.controller;

import com.testunictive.dto.request.CreateHobbyRequest;
import com.testunictive.dto.request.UpdateHobbyRequest;
import com.testunictive.dto.response.HobbyResponse;
import com.testunictive.dto.response.MessageResponse;
import com.testunictive.service.HobbyService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/hobbies")
@RequiredArgsConstructor
public class HobbyController {

    private final HobbyService hobbyService;

    @PostMapping
    public ResponseEntity<HobbyResponse> createHobby(
            @PathVariable Long userId,
            @Valid @RequestBody CreateHobbyRequest request
    ) {
        return ResponseEntity.ok(hobbyService.createHobby(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<HobbyResponse>> getHobbies(@PathVariable Long userId) {
        return ResponseEntity.ok(hobbyService.getHobbies(userId));
    }

    @PutMapping("/{hobbyId}")
    public ResponseEntity<HobbyResponse> updateHobby(
            @PathVariable Long userId,
            @PathVariable Long hobbyId,
            @Valid @RequestBody UpdateHobbyRequest request
    ) {
        return ResponseEntity.ok(hobbyService.updateHobby(userId, hobbyId, request));
    }

    @DeleteMapping("/{hobbyId}")
    public ResponseEntity<MessageResponse> deleteHobby(@PathVariable Long userId, @PathVariable Long hobbyId) {
        hobbyService.deleteHobby(userId, hobbyId);
        return ResponseEntity.ok(new MessageResponse("Hobby deleted"));
    }
}
