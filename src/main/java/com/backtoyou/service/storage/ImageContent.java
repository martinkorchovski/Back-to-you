package com.backtoyou.service.storage;

import org.springframework.core.io.Resource;

public record ImageContent(Resource resource, String contentType) {
}