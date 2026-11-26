package org.example.dto;

public class StorageAnalyticsResponse {
    private final long totalFiles;
    private final long totalVersions;
    private final long logicalBytes;
    private final long physicalBytes;
    private final long savedBytes;
    private final long duplicateGroups;
    private final long linkedFiles;

    public StorageAnalyticsResponse(
            long totalFiles,
            long totalVersions,
            long logicalBytes,
            long physicalBytes,
            long savedBytes,
            long duplicateGroups,
            long linkedFiles
    ) {
        this.totalFiles = totalFiles;
        this.totalVersions = totalVersions;
        this.logicalBytes = logicalBytes;
        this.physicalBytes = physicalBytes;
        this.savedBytes = savedBytes;
        this.duplicateGroups = duplicateGroups;
        this.linkedFiles = linkedFiles;
    }

    public long getTotalFiles() { return totalFiles; }
    public long getTotalVersions() { return totalVersions; }
    public long getLogicalBytes() { return logicalBytes; }
    public long getPhysicalBytes() { return physicalBytes; }
    public long getSavedBytes() { return savedBytes; }
    public long getDuplicateGroups() { return duplicateGroups; }
    public long getLinkedFiles() { return linkedFiles; }
}