package com.startup.taskmanager.service.impl;

import com.startup.taskmanager.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Path UPLOADS_ROOT = Paths.get("uploads");

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            Files.createDirectories(UPLOADS_ROOT);
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path target = UPLOADS_ROOT.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            throw new ApiException("Could not store attachment");
        }
    }
}
