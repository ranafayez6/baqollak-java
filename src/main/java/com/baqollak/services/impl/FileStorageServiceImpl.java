package com.baqollak.services.impl;

import com.baqollak.exceptions.ActionNotAllowedException;
import com.baqollak.services.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp"
    );

    private final Path uploadDir;

    public FileStorageServiceImpl(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String storeImage(MultipartFile file) {
        String extension = ALLOWED_TYPES.get(file.getContentType());
        if (extension == null) {
            throw new ActionNotAllowedException("Only JPG, PNG, GIF or WEBP images are allowed.");
        }
        try {
            Files.createDirectories(uploadDir);
            String fileName = UUID.randomUUID() + extension;
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new ActionNotAllowedException("Couldn't save the image, try again.");
        }
    }

    @Override
    public void delete(String publicPath) {
        if (publicPath == null || !publicPath.startsWith("/uploads/")) return;
        Path target = uploadDir.resolve(publicPath.substring("/uploads/".length())).normalize();
        if (!target.startsWith(uploadDir)) return;
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
        }
    }
}
