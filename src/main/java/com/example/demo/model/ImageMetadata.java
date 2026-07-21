package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.Instant;

@Entity
@Table(name = "images")
@Getter
@NoArgsConstructor
public class ImageMetadata {
    private String originalFilename;
    private String storedName;
    private String mimeType;
    private Long ownerId;
    private Long size;

    @CreatedDate
    Instant createdAt;
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public ImageMetadata(String originalFilename, String storedName, String mimeType, Long ownerId, Long size) {
        this.originalFilename = originalFilename;
        this.storedName = storedName;
        this.mimeType = mimeType;
        this.ownerId = ownerId;
        this.size = size;
    }
}
