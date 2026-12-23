package com.college.complaintmanagement.util;

import com.college.complaintmanagement.exception.FileStorageException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import javax.imageio.ImageIO;
import org.springframework.web.multipart.MultipartFile;

public final class FileValidationUtil {

    public static final long MAX_IMAGE_SIZE_BYTES = 5L * 1024 * 1024;
    public static final int MAX_IMAGES_PER_COMPLAINT = 5;
    private static final int MIN_DIMENSION = 16;
    private static final int MAX_DIMENSION = 10000;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private FileValidationUtil() {}

    public static String validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Empty file cannot be uploaded.");
        }
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new FileStorageException("File exceeds maximum allowed size of 5 MB.");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.contains("..") || !originalName.contains(".")) {
            throw new FileStorageException("Invalid image filename.");
        }

        String ext = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new FileStorageException("Only JPEG and PNG images are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new FileStorageException("Unsupported image content type.");
        }

        try {
            byte[] bytes = file.getBytes();
            if (!hasValidImageSignature(bytes, ext)) {
                throw new FileStorageException("File content does not match an authentic JPEG or PNG image.");
            }
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null || img.getWidth() < MIN_DIMENSION || img.getHeight() < MIN_DIMENSION
                    || img.getWidth() > MAX_DIMENSION || img.getHeight() > MAX_DIMENSION) {
                throw new FileStorageException("Image dimensions are invalid or corrupted.");
            }
            return ext.equals("jpg") ? "jpeg" : ext;
        } catch (IOException ex) {
            throw new FileStorageException("Unable to read uploaded image.", ex);
        }
    }

    private static boolean hasValidImageSignature(byte[] bytes, String ext) {
        if (bytes.length < 8) {
            return false;
        }
        if (ext.equals("png")) {
            return (bytes[0] & 0xFF) == 0x89 && bytes[1] == 0x50 && bytes[2] == 0x4E && bytes[3] == 0x47
                && bytes[4] == 0x0D && bytes[5] == 0x0A && bytes[6] == 0x1A && bytes[7] == 0x0A;
        }
        return (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF;
    }
}
