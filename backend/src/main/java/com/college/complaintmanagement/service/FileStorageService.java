package com.college.complaintmanagement.service;

import java.nio.file.Path;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String storeImage(MultipartFile file, String subFolder);
    Resource loadAsResource(String storedFilename, String subFolder);
    void deleteQuietly(String storedFilename, String subFolder);
    Path resolvePath(String storedFilename, String subFolder);
}
