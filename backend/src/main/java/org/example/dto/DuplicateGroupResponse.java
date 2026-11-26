
package org.example.dto;

import java.util.List;

public class DuplicateGroupResponse {

    private Long id;
    private String checksum;
    private Long totalSize;
    private String reason;
    private List<DuplicateFileResponse> files;

    public DuplicateGroupResponse(
            Long id,
            String checksum,
            Long totalSize,
            String reason,
            List<DuplicateFileResponse> files
    ) {
        this.id = id;
        this.checksum = checksum;
        this.totalSize = totalSize;
        this.reason = reason;
        this.files = files;
    }

    public Long getId() {
        return id;
    }

    public String getChecksum() {
        return checksum;
    }

    public Long getTotalSize() {
        return totalSize;
    }

    public String getReason() {
        return reason;
    }

    public List<DuplicateFileResponse> getFiles() {
        return files;
    }
}