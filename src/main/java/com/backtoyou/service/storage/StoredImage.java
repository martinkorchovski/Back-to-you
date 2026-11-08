package com.backtoyou.service.storage;

public record StoredImage(String fileName, String contentType, long sizeBytes) {
}