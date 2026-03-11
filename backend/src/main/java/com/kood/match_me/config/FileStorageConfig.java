package com.kood.match_me.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

@Getter
@Component
public class FileStorageConfig {
    private final Path uploadPath;

    public FileStorageConfig(@Value("${file.upload-dir}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir);
    }
}
