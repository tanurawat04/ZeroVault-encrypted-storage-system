package com.zerovault.dto;

import java.time.LocalDateTime;

public class FileInfoResponse {

    private Long id;
    private String originalName;
    private String contentType;
    private long fileSize;
    private LocalDateTime uploadedAt;

    public FileInfoResponse(Long id, String originalName, String contentType, long fileSize, LocalDateTime uploadedAt) {
        this.id = id;
        this.originalName = originalName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalName() {
        return originalName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
