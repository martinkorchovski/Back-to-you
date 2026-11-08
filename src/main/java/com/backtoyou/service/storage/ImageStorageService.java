package com.backtoyou.service.storage;

import com.backtoyou.model.exception.InvalidFileException;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import com.backtoyou.model.exception.ResourceNotFoundException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.Collection;

@Service
public class ImageStorageService {
    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;

    private final Path root;

    public ImageStorageService(@Value("${app.storage.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create upload directory: " + root, e);
        }
    }

    public StoredImage store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File is empty");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new InvalidFileException("File is too large (max 5 MB)");
        }

        try {
            byte[] header;
            try (InputStream in = file.getInputStream()) {
                header = in.readNBytes(12);
            }

            String contentType = detectContentType(header);
            if (contentType == null) {
                throw new InvalidFileException("Only JPEG, PNG and WebP images are allowed");
            }

            String fileName = UUID.randomUUID() + "." + extensionFor(contentType);
            Path target = root.resolve(fileName).normalize();

            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target);
            }

            return new StoredImage(fileName, contentType, file.getSize());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not store file", e);
        }
    }

    public void delete(String fileName) {
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {

        }
    }

    private String detectContentType(byte[] h) {
        if (h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G'
                && h[4] == 0x0D && h[5] == 0x0A && h[6] == 0x1A && h[7] == 0x0A) {
            return "image/png";
        }
        if (h.length >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F'
                && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') {
            return "image/webp";
        }
        return null;
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            default -> "webp";
        };
    }

    public Resource load(String fileName) {
        Path target = root.resolve(fileName).normalize();
        if (!target.startsWith(root) || !Files.isRegularFile(target)) {
            throw new ResourceNotFoundException("Image not found");
        }
        return new FileSystemResource(target);
    }

    public void deleteAfterCommit(Collection<String> fileNames) {
        List<String> names = List.copyOf(fileNames);
        if (names.isEmpty()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    names.forEach(ImageStorageService.this::delete);
                }
            });
        } else {
            names.forEach(this::delete);
        }
    }
}