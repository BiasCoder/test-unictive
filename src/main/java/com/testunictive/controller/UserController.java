package com.testunictive.controller;

import com.testunictive.dto.request.CreateUserRequest;
import com.testunictive.dto.request.UpdateUserRequest;
import com.testunictive.dto.response.MessageResponse;
import com.testunictive.dto.response.UserHistoryResponse;
import com.testunictive.dto.response.UserResponse;
import com.testunictive.service.UserService;
import com.testunictive.service.storage.StoredResource;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestPart("request") CreateUserRequest request,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture
    ) {
        return ResponseEntity.ok(userService.createUser(request, profilePicture));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getUsers() {
        return ResponseEntity.ok(userService.getUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new MessageResponse("User deleted"));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<UserHistoryResponse>> getUserHistory(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserHistory(id));
    }

    @PostMapping(value = "/{id}/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> uploadProfilePicture(
            @PathVariable Long id,
            @RequestPart("profilePicture") MultipartFile profilePicture
    ) {
        return ResponseEntity.ok(userService.uploadProfilePicture(id, profilePicture));
    }

    @GetMapping("/{id}/profile-picture")
    public ResponseEntity<org.springframework.core.io.Resource> getProfilePicture(@PathVariable Long id) {
        StoredResource storedResource = userService.loadProfilePicture(id);
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (storedResource.contentType() != null) {
            mediaType = MediaType.parseMediaType(storedResource.contentType());
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + storedResource.originalFileName() + "\"")
                .body(storedResource.resource());
    }
}
