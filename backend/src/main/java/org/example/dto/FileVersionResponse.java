package org.example.dto;

import java.time.LocalDateTime;

public class FileVersionResponse {

    private Long id;
    private Integer majorVersion;
    private Integer minorVersion;
    private String version;
    private Long size;
    private String sha256;
    private LocalDateTime createdAt;
    private String createdBy;

    public FileVersionResponse(
            Long id,
            Integer majorVersion,
            Integer minorVersion,
            Long size,
            String sha256,
            LocalDateTime createdAt,
            String createdBy
    ) {
        this.id = id;
        this.majorVersion = majorVersion;
        this.minorVersion = minorVersion;
        this.version =
                majorVersion + "." + minorVersion;
        this.size = size;
        this.sha256 = sha256;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    public Long getId() {
        return id;
    }

    public Integer getMajorVersion() {
        return majorVersion;
    }

    public Integer getMinorVersion() {
        return minorVersion;
    }

    public String getVersion() {
        return version;
    }

    public Long getSize() {
        return size;
    }

    public String getSha256() {
        return sha256;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }
}