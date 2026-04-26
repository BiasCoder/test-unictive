package com.testunictive.service;

import com.testunictive.dto.request.CreateUserRequest;
import com.testunictive.dto.request.UpdateUserRequest;
import com.testunictive.dto.response.UserHistoryResponse;
import com.testunictive.dto.response.UserResponse;
import com.testunictive.service.storage.StoredResource;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    UserResponse createUser(CreateUserRequest request, MultipartFile profilePicture);

    List<UserResponse> getUsers();

    UserResponse getUser(Long id);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    void deleteUser(Long id);

    UserResponse uploadProfilePicture(Long id, MultipartFile profilePicture);

    StoredResource loadProfilePicture(Long id);

    List<UserHistoryResponse> getUserHistory(Long id);
}
