package com.testunictive.service.storage;

public record StoredFile(
        String path,
        long size,
        String contentType
) {
}
