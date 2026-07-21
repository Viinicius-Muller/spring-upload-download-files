package com.example.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.UUID;

// store files in machine
@Service
@RequiredArgsConstructor
public class LocalImageStorageService {
    private final ImageStorageProperties properties;
    private final Path rootPath;

    // saves files
    public String storeFile(
            InputStream inputStream,
            String originalName) throws IOException {
        LocalDate today = LocalDate.now();

        //12 -> 12
        //5 -> 05
        //creating naming logic
        Path dateDir = Path.of(rootPath.resolve(
                today.getYear() + File.separator +
                        String.format("%02d", today.getMonthValue())) + File.separator +
                String.format("%02d", today.getDayOfMonth()));

        //creating directories
        Files.createDirectories(dateDir);

        //generating name and filePath
        String ext = this.getFileExtension(originalName);
        String storedName = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        Path filePath = dateDir.resolve(storedName);

        try(OutputStream outputStream = Files.newOutputStream(filePath, StandardOpenOption.CREATE_NEW)) {
            StreamUtils.copy(inputStream, outputStream);
        }

        return rootPath.relativize(filePath).toString();
    }

    // getting files
    public Resource getFileResource(String storedPath) throws IOException {
        Path filePath = rootPath.resolve(storedPath).normalize().toAbsolutePath();
        Path normalizedRoot = rootPath.normalize().toAbsolutePath();

        // not in file path
        if (!filePath.startsWith(normalizedRoot)) {
            throw new SecurityException("Acess denied");
        }

        // not found by Path
        if (!Files.exists(filePath)) {
            throw new FileNotFoundException("File not found");
        }

        return new UrlResource(filePath.toUri());
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot == -1 ? "" : fileName.substring(lastDot + 1); // no extension or get rest
    }
}
