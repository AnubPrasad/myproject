package org.example.dto;

import java.time.LocalDateTime;

public class FileResponse {
    private Long id;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private String sha256Hash;
    private LocalDateTime createdAt;
    private boolean duplicate;
    private String message;
    public FileResponse(){}
    public FileResponse(Long id,String fileName,
                        Long fileSize, String contentType,
                        String sha256Hash,LocalDateTime createdAt,
                        boolean duplicate,String message){
        this.id = id;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.contentType = contentType;
        this.sha256Hash = sha256Hash;
        this.createdAt = createdAt;
        this.duplicate = duplicate;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getSha256Hash() {
        return sha256Hash;
    }

    public void setSha256Hash(String sha256Hash) {
        this.sha256Hash = sha256Hash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isDuplicate() {
        return duplicate;
    }

    public void setDuplicate(boolean duplicate) {
        this.duplicate = duplicate;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
