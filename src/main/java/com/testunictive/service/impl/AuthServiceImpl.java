package com.testunictive.service.impl;

import com.testunictive.dto.request.LoginRequest;
import com.testunictive.dto.request.RegisterRequest;
import com.testunictive.dto.response.AuthResponse;
import com.testunictive.dto.response.MessageResponse;
import com.testunictive.entity.User;
import com.testunictive.enums.Role;
import com.testunictive.exception.BadRequestException;
import com.testunictive.repository.UserRepository;
import com.testunictive.security.jwt.JwtService;
import com.testunictive.security.service.AuthenticatedUser;
import com.testunictive.service.AuthService;
import com.testunictive.service.TokenBlacklistService;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(Role.USER);

        User savedUser = userRepository.save(user);
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getPassword(),
                savedUser.getRole()
        );
        return new AuthResponse(
                jwtService.generateToken(authenticatedUser),
                "Bearer",
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole()
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password())
        );
        AuthenticatedUser principal = (AuthenticatedUser) authentication.getPrincipal();
        return new AuthResponse(
                jwtService.generateToken(principal),
                "Bearer",
                principal.getId(),
                principal.getUsername(),
                principal.getRole()
        );
    }

    @Override
    public MessageResponse logout(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader) || !authorizationHeader.startsWith("Bearer ")) {
            throw new BadRequestException("Authorization header is required");
        }
        String token = authorizationHeader.substring(7);
        String tokenId = jwtService.extractTokenId(token);
        Instant expiration = jwtService.extractExpiration(token);
        Duration ttl = Duration.between(Instant.now(), expiration);
        tokenBlacklistService.blacklist(tokenId, ttl);
        return new MessageResponse("Logout successful");
    }
}
