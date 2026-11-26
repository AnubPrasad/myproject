package org.example.service;

import org.example.dto.FileVersionResponse;
import org.example.entity.File;
import org.example.entity.FileVersion;
import org.example.entity.User;
import org.example.repository.FileRepository;
import org.example.repository.FileVersionRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class VersionService {

    private final FileRepository fileRepository;
    private final FileVersionRepository fileVersionRepository;

    public VersionService(
            FileRepository fileRepository,
            FileVersionRepository fileVersionRepository
    ) {
        this.fileRepository = fileRepository;
        this.fileVersionRepository =
                fileVersionRepository;
    }

    public List<FileVersionResponse> getVersions(
            Long fileId,
            User user
    ) {

        File file =
                fileRepository
                        .findByIdAndUserId(
                                fileId,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "File not found"
                                )
                        );

        return fileVersionRepository
                .findByFileIdOrderByMajorVersionDescMinorVersionDesc(
                        file.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Resource downloadVersion(
            Long fileId,
            Long versionId,
            User user
    ) throws Exception {

        FileVersion version =
                getVersionForUser(
                        fileId,
                        versionId,
                        user
                );

        Path path =
                Paths.get(
                        version.getStoragePath()
                );

        Resource resource =
                new UrlResource(
                        path.toUri()
                );

        if (!resource.exists()) {

            throw new RuntimeException(
                    "Version file not found"
            );
        }

        return resource;
    }

    public String getDownloadFileName(
            Long fileId,
            Long versionId,
            User user
    ) {

        FileVersion version =
                getVersionForUser(
                        fileId,
                        versionId,
                        user
                );

        return version
                .getFile()
                .getFileName();
    }

    public void deleteVersion(
            Long fileId,
            Long versionId,
            User user
    ) throws Exception {

        FileVersion version =
                getVersionForUser(
                        fileId,
                        versionId,
                        user
                );

        Path path =
                Paths.get(
                        version.getStoragePath()
                );

        Files.deleteIfExists(path);

        fileVersionRepository.delete(version);
    }

    private FileVersion getVersionForUser(
            Long fileId,
            Long versionId,
            User user
    ) {

        File file =
                fileRepository
                        .findByIdAndUserId(
                                fileId,
                                user.getId()
                        )
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "File not found"
                                )
                        );

        return fileVersionRepository
                .findByIdAndFileId(
                        versionId,
                        file.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Version not found"
                        )
                );
    }

    private FileVersionResponse toResponse(
            FileVersion version
    ) {

        return new FileVersionResponse(
                version.getId(),
                version.getMajorVersion(),
                version.getMinorVersion(),
                version.getSize(),
                version.getSha256(),
                version.getCreatedAt(),
                version.getCreatedBy()
                        .getFullName()
        );
    }
}