package com.example.demo.service;

import com.example.demo.model.ImageMetadata;
import com.example.demo.repository.ImageMetadataRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class ImageService {
    private final ImageStorageProperties properties;
    private final ImageMetadataRepository repository;
    private final LocalImageStorageService storageService;

    public ImageMetadata uploadImage(MultipartFile file, Long ownerId) throws IOException {
        this.validateImage(file);

        String storagePath;
        try(InputStream inputStream = file.getInputStream()) {
            storagePath = storageService.storeFile(inputStream, file.getOriginalFilename());
        }

        ImageMetadata imageMetadata = new ImageMetadata(
                file.getOriginalFilename(),
                storagePath,
                file.getContentType(),
                ownerId,
                file.getSize()
        );

        return repository.save(imageMetadata);
    }

    public Resource getImageResource(Long imageId) throws IOException {
        ImageMetadata metadata = this.getImageMetadata(imageId);
        return storageService.getFileResource(metadata.getStoredName());
    }

    public ImageMetadata getImageMetadata(Long imageId) throws IOException {
        return repository.findById(imageId).orElseThrow(() -> new FileNotFoundException("File not found"));
    }

    private void validateImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty.");
        }

        String mimeType = file.getContentType();
        if (mimeType == null || !properties.allowedMimeTypes().contains(mimeType)) {
            throw new IllegalArgumentException("Invalid mime type.");
        }
    }
}
