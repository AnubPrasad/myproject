package org.example.dto;

public class DuplicateFileResponse {
    private Long fileId;
    private Long versionId;
    private String fileName;
    private String folderPath;
    private Long size;

    public DuplicateFileResponse(Long fileId, Long versionId, String fileName, String folderPath, Long size) {
        this.fileId = fileId;
        this.versionId = versionId;
        this.fileName = fileName;
        this.folderPath = folderPath;
        this.size = size;
    }

    public Long getFileId() {
        return fileId;
    }

    public Long getVersionId() {
        return versionId;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFolderPath() {
        return folderPath;
    }

    public Long getSize() {
        return size;
    }
}
