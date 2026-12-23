package com.college.complaintmanagement.service.impl;

import com.college.complaintmanagement.exception.FileStorageException;
import com.college.complaintmanagement.service.FileStorageService;
import com.college.complaintmanagement.util.FileValidationUtil;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path rootLocation;

    public FileStorageServiceImpl(@Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootLocation.resolve("complaints"));
            Files.createDirectories(this.rootLocation.resolve("profiles"));
        } catch (IOException ex) {
            throw new FileStorageException("Could not initialize upload storage directories.", ex);
        }
    }

    @Override
    public String storeImage(MultipartFile file, String subFolder) {
        String ext = FileValidationUtil.validateImage(file);
        String storedFilename = UUID.randomUUID() + "." + ext;
        Path target = resolvePath(storedFilename, subFolder);
        try {
            Files.createDirectories(target.getParent());
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return storedFilename;
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store image file.", ex);
        }
    }

    @Override
    public Resource loadAsResource(String storedFilename, String subFolder) {
        try {
            Path file = resolvePath(storedFilename, subFolder);
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new FileStorageException("Requested file could not be read.");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Invalid file path.", ex);
        }
    }

    @Override
    public void deleteQuietly(String storedFilename, String subFolder) {
        if (storedFilename == null || storedFilename.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(resolvePath(storedFilename, subFolder));
        } catch (IOException ignored) {
            // Best-effort cleanup for orphaned files
        }
    }

    @Override
    public Path resolvePath(String storedFilename, String subFolder) {
        if (storedFilename == null || storedFilename.contains("..") || storedFilename.contains("/") || storedFilename.contains("\\")) {
            throw new FileStorageException("Invalid filename path.");
        }
        Path dir = this.rootLocation.resolve(subFolder).normalize();
        Path resolved = dir.resolve(storedFilename).normalize();
        if (!resolved.startsWith(dir)) {
            throw new FileStorageException("Path traversal attempt blocked.");
        }
        return resolved;
    }
}
