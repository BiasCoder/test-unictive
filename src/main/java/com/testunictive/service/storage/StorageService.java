package com.testunictive.service.storage;

import org.springframework.core.io.Resource;

public interface StorageService {

    StoredFile store(String directory, String fileName, byte[] content, String contentType);

    Resource loadAsResource(String path);

    void delete(String path);
}
