package com.example.demo.controller;

import com.example.demo.model.ImageMetadata;
import com.example.demo.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/image")
@RequiredArgsConstructor
public class ImageStorageController {
    private final ImageService imageService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadImage(
            @RequestParam("file")MultipartFile file
            ) {
        Long ownerId = 2L;
        try {
            ImageMetadata metadata = imageService.uploadImage(file, ownerId);

            return ResponseEntity
                    .ok(
                            Map.ofEntries(
                                    Map.entry("imageId", metadata.getId().toString()),
                                    Map.entry("originalName", metadata.getOriginalFilename()),
                                    Map.entry("size", metadata.getSize())
                            )
                    );
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<Resource> downloadImage(
        @PathVariable Long imageId
    ) {
        try {
            ImageMetadata metadata = imageService.getImageMetadata(imageId);
            Resource resource = imageService.getImageResource(imageId);

            return ResponseEntity
                    .ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + metadata.getOriginalFilename() + "\""
                    )
                    .contentType(MediaType.parseMediaType(metadata.getMimeType()))
                    .contentLength(metadata.getSize())
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
