package org.example.dto;

import java.time.LocalDateTime;

public class FolderResponse {
    private Long id;
    private String name;
    private Long parentFolderId;
    private LocalDateTime createdAt;

    public FolderResponse(Long id, String name, Long parentFolderId, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.parentFolderId = parentFolderId;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getParentFolderId() {
        return parentFolderId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
