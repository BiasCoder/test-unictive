package com.testunictive.service;

import com.testunictive.dto.request.LoginRequest;
import com.testunictive.dto.request.RegisterRequest;
import com.testunictive.dto.response.AuthResponse;
import com.testunictive.dto.response.MessageResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    MessageResponse logout(String authorizationHeader);
}
