package com.example.demo.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

@Configuration
public class StorageConfiguration {

    @Bean
    public Path rootPath() {
        // Define the root path for file storage. Adjust this path as needed.
        return Path.of("C:/storage");
    }
}
