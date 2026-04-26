package com.testunictive.service.impl;

import com.testunictive.dto.request.CreateHobbyRequest;
import com.testunictive.dto.request.CreateUserRequest;
import com.testunictive.dto.request.UpdateUserRequest;
import com.testunictive.dto.response.UserHistoryResponse;
import com.testunictive.dto.response.UserResponse;
import com.testunictive.entity.Hobby;
import com.testunictive.entity.RevisionInfo;
import com.testunictive.entity.User;
import com.testunictive.exception.BadRequestException;
import com.testunictive.exception.ForbiddenException;
import com.testunictive.exception.ResourceNotFoundException;
import com.testunictive.mapper.UserMapper;
import com.testunictive.repository.UserRepository;
import com.testunictive.service.UserService;
import com.testunictive.service.storage.StorageService;
import com.testunictive.service.storage.StoredFile;
import com.testunictive.service.storage.StoredResource;
import com.testunictive.util.SecurityUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final long MAX_PROFILE_PICTURE_SIZE = 2L * 1024 * 1024;

    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final StorageService storageService;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public UserResponse createUser(CreateUserRequest request, MultipartFile profilePicture) {
        if (!SecurityUtils.isAdmin()) {
            throw new ForbiddenException("Only admin can create users");
        }
        validateUniqueFields(request.username(), request.email(), null);

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(request.role());

        if (request.hobbies() != null) {
            request.hobbies().forEach(hobbyRequest -> user.addHobby(toHobby(hobbyRequest)));
        }

        if (profilePicture != null && !profilePicture.isEmpty()) {
            StoredFile storedFile = saveProcessedProfilePicture(profilePicture);
            bindProfilePicture(user, storedFile, profilePicture.getOriginalFilename());
            registerRollbackDeletion(storedFile.path());
        }

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("users")
    public List<UserResponse> getUsers() {
        if (!SecurityUtils.isAdmin()) {
            throw new ForbiddenException("Only admin can list users");
        }
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        User user = getUserOrThrow(id);
        ensureAccess(id);
        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = getUserOrThrow(id);
        ensureAccess(id);
        validateUniqueFields(user.getUsername(), request.email(), user.getId());
        user.setEmail(request.email());
        user.setFullName(request.fullName());
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public void deleteUser(Long id) {
        User user = getUserOrThrow(id);
        ensureAccess(id);
        String oldProfilePicture = user.getProfilePicturePath();
        registerCommitDeletion(oldProfilePicture);
        userRepository.delete(user);
    }

    @Override
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public UserResponse uploadProfilePicture(Long id, MultipartFile profilePicture) {
        User user = getUserOrThrow(id);
        ensureAccess(id);
        if (profilePicture == null || profilePicture.isEmpty()) {
            throw new BadRequestException("Profile picture is required");
        }

        StoredFile newFile = saveProcessedProfilePicture(profilePicture);
        String oldPath = user.getProfilePicturePath();
        bindProfilePicture(user, newFile, profilePicture.getOriginalFilename());
        registerRollbackDeletion(newFile.path());
        registerCommitDeletion(oldPath);
        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public StoredResource loadProfilePicture(Long id) {
        User user = getUserOrThrow(id);
        ensureAccess(id);
        if (!StringUtils.hasText(user.getProfilePicturePath())) {
            throw new ResourceNotFoundException("Profile picture not found");
        }
        Resource resource = storageService.loadAsResource(user.getProfilePicturePath());
        return new StoredResource(resource, user.getProfilePictureContentType(), user.getProfilePictureOriginalName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserHistoryResponse> getUserHistory(Long id) {
        ensureAccess(id);
        getUserOrThrow(id);

        @SuppressWarnings("unchecked")
        List<Object[]> revisions = AuditReaderFactory.get(entityManager)
                .createQuery()
                .forRevisionsOfEntity(User.class, false, true)
                .add(AuditEntity.id().eq(id))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();

        User previousUser = null;
        List<UserHistoryResponse> responses = new ArrayList<>();
        for (Object[] revision : revisions) {
            User currentUser = (User) revision[0];
            RevisionInfo revisionInfo = (RevisionInfo) revision[1];
            RevisionType revisionType = (RevisionType) revision[2];

            var before = switch (revisionType) {
                case ADD -> null;
                case MOD -> UserMapper.toHistorySnapshot(previousUser);
                case DEL -> UserMapper.toHistorySnapshot(currentUser);
            };
            var after = switch (revisionType) {
                case ADD, MOD -> UserMapper.toHistorySnapshot(currentUser);
                case DEL -> null;
            };

            responses.add(new UserHistoryResponse(
                    revisionInfo.getId(),
                    Instant.ofEpochMilli(revisionInfo.getTimestamp()),
                    revisionInfo.getActor(),
                    revisionType.name(),
                    before,
                    after
            ));
            previousUser = currentUser;
        }
        return responses;
    }

    private void validateUniqueFields(String username, String email, Long currentUserId) {
        userRepository.findByUsername(username).ifPresent(existing -> {
            if (!existing.getId().equals(currentUserId)) {
                throw new BadRequestException("Username already exists");
            }
        });
        userRepository.findByEmail(email).ifPresent(existing -> {
            if (!existing.getId().equals(currentUserId)) {
                throw new BadRequestException("Email already exists");
            }
        });
    }

    private Hobby toHobby(CreateHobbyRequest request) {
        Hobby hobby = new Hobby();
        hobby.setName(request.name());
        hobby.setDescription(request.description());
        return hobby;
    }

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void ensureAccess(Long userId) {
        if (!SecurityUtils.canAccessUser(userId)) {
            throw new ForbiddenException("You are not allowed to access this user");
        }
    }

    private StoredFile saveProcessedProfilePicture(MultipartFile profilePicture) {
        validateProfilePicture(profilePicture);
        String extension = extractExtension(profilePicture.getOriginalFilename());
        String outputFormat = "jpeg".equals(extension) ? "jpg" : extension;
        String fileName = UUID.randomUUID() + "." + outputFormat;
        byte[] compressedContent = compressImage(profilePicture, outputFormat);
        return storageService.store("profile-pictures", fileName, compressedContent, profilePicture.getContentType());
    }

    private void bindProfilePicture(User user, StoredFile storedFile, String originalFilename) {
        user.setProfilePicturePath(storedFile.path());
        user.setProfilePictureOriginalName(originalFilename);
        user.setProfilePictureContentType(storedFile.contentType());
        user.setProfilePictureSize(storedFile.size());
    }

    private void validateProfilePicture(MultipartFile file) {
        if (file.getSize() > MAX_PROFILE_PICTURE_SIZE) {
            throw new BadRequestException("Profile picture must be smaller than 2MB");
        }
        String extension = extractExtension(file.getOriginalFilename());
        if (!List.of("jpg", "jpeg", "png").contains(extension)) {
            throw new BadRequestException("Only .jpg, .jpeg, and .png files are allowed");
        }
    }

    private String extractExtension(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            throw new BadRequestException("Invalid file name");
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private byte[] compressImage(MultipartFile file, String outputFormat) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Thumbnails.of(file.getInputStream())
                    .size(512, 512)
                    .outputQuality(0.8)
                    .outputFormat(outputFormat)
                    .toOutputStream(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new BadRequestException("Failed to process image");
        }
    }

    private void registerRollbackDeletion(String path) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    storageService.delete(path);
                }
            }
        });
    }

    private void registerCommitDeletion(String path) {
        if (!StringUtils.hasText(path) || !TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                storageService.delete(path);
            }
        });
    }
}
