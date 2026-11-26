package org.example.repository;

import org.example.entity.Folder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FolderRepository extends JpaRepository<Folder,Long> {
    List<Folder>findByOwnerIdAndParentFolderIsNull(Long ownerId);
    List<Folder> findByOwnerIdAndParentFolderId(Long ownerId, Long parentFolderId);
    Optional<Folder> findByIdAndOwnerId(Long folderId, Long ownerId);

}
