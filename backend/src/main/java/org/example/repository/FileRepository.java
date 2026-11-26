

package org.example.repository;

import org.example.entity.File;
import org.example.entity.Folder;
import org.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileRepository extends JpaRepository<File, Long> {

    Optional<File> findByUserAndSha256Hash(User user, String sha256Hash);

    List<File> findAllByUserAndSha256Hash(User user, String sha256Hash);

    List<File> findByUser(User user);

    List<File> findByUserAndFolder(User user, Folder folder);

    List<File> findByUserAndFolderIsNull(User user);

    long countByFilePath(String filePath);

   Optional<File>findByIdAndUserId(Long id,Long userId);
}