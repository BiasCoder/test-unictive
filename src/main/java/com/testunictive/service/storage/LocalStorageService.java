package com.testunictive.service.storage;

import com.testunictive.exception.StorageException;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LocalStorageService implements StorageService {

    @Value("${app.storage.root-path}")
    private String rootPathValue;

    private Path rootPath;

    @PostConstruct
    void init() {
        try {
            rootPath = Paths.get(rootPathValue).toAbsolutePath().normalize();
            Files.createDirectories(rootPath);
        } catch (IOException exception) {
            throw new StorageException("Failed to initialize storage", exception);
        }
    }

    @Override
    public StoredFile store(String directory, String fileName, byte[] content, String contentType) {
        try {
            Path directoryPath = rootPath.resolve(directory).normalize();
            Files.createDirectories(directoryPath);
            Path targetPath = directoryPath.resolve(fileName).normalize();
            if (!targetPath.startsWith(rootPath)) {
                throw new StorageException("Invalid storage path");
            }
            Files.write(targetPath, content);
            return new StoredFile(rootPath.relativize(targetPath).toString(), content.length, contentType);
        } catch (IOException exception) {
            throw new StorageException("Failed to store file", exception);
        }
    }

    @Override
    public Resource loadAsResource(String path) {
        try {
            Path targetPath = rootPath.resolve(path).normalize();
            if (!targetPath.startsWith(rootPath)) {
                throw new StorageException("Invalid storage path");
            }
            Resource resource = new UrlResource(targetPath.toUri());
            if (!resource.exists()) {
                throw new StorageException("File not found");
            }
            return resource;
        } catch (IOException exception) {
            throw new StorageException("Failed to read file", exception);
        }
    }

    @Override
    public void delete(String path) {
        if (!StringUtils.hasText(path)) {
            return;
        }
        try {
            Path targetPath = rootPath.resolve(path).normalize();
            if (targetPath.startsWith(rootPath)) {
                Files.deleteIfExists(targetPath);
            }
        } catch (IOException exception) {
            throw new StorageException("Failed to delete file", exception);
        }
    }
}
