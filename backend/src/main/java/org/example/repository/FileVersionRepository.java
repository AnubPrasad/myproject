package org.example.repository;

import org.example.entity.FileVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileVersionRepository extends JpaRepository<FileVersion,Long> {
    List<FileVersion> findByFileIdOrderByMajorVersionDescMinorVersionDesc(Long fileId);
    Optional<FileVersion> findByIdAndFileId(Long versionId, Long fileId);

    List<FileVersion> findByFileId(Long fileId);

    List<FileVersion> findByCreatedBy(org.example.entity.User user);

}
