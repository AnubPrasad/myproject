package org.example.service;

import org.example.dto.DuplicateFileResponse;
import org.example.dto.DuplicateGroupResponse;
import org.example.entity.File;
import org.example.entity.User;
import org.example.repository.FileRepository;
import org.example.repository.FileVersionRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DuplicationService {

    private final FileRepository fileRepository;
        private final FileVersionRepository fileVersionRepository;

    public DuplicationService(
                        FileRepository fileRepository,
                        FileVersionRepository fileVersionRepository
    ) {
        this.fileRepository = fileRepository;
                this.fileVersionRepository = fileVersionRepository;
    }

    public List<DuplicateGroupResponse> getDuplicates(
            User user
    ) {

        List<File> files =
                fileRepository.findByUser(user);

        Map<String, List<File>> grouped =
                files.stream()
                        .filter(file ->
                                file.getSha256Hash() != null
                        )
                        .collect(
                                Collectors.groupingBy(
                                        File::getSha256Hash
                                )
                        );

        List<DuplicateGroupResponse> result =
                new ArrayList<>();

        for (Map.Entry<String, List<File>> entry :
                grouped.entrySet()) {

            List<File> duplicateFiles =
                    entry.getValue();

            if (duplicateFiles.size() < 2) {
                continue;
            }

            Long totalSize =
                    duplicateFiles.stream()
                            .mapToLong(
                                    File::getFileSize
                            )
                            .sum();

            List<DuplicateFileResponse> filesResponse =
                    duplicateFiles.stream()
                            .map(file ->
                                    new DuplicateFileResponse(
                                            file.getId(),
                                            null,
                                            file.getFileName(),
                                            "",
                                            file.getFileSize()
                                    )
                            )
                            .toList();

            Long groupId =
                    duplicateFiles.get(0).getId();

            result.add(
                    new DuplicateGroupResponse(
                            groupId,
                            entry.getKey(),
                            totalSize,
                            "Same SHA-256 checksum",
                            filesResponse
                    )
            );
        }

        return result;
    }

        @Transactional
        public void merge(
            Long groupId,
            User user
    ) throws Exception {

        File original =
                getUserFile(groupId, user);

        List<File> duplicates = fileRepository.findAllByUserAndSha256Hash(
                user,
                original.getSha256Hash()
        );

        for (File duplicate : duplicates) {
            if (duplicate.getId().equals(original.getId())) {
                continue;
            }

            fileVersionRepository.deleteAll(
                    fileVersionRepository.findByFileId(duplicate.getId())
            );

            if (!duplicate.getFilePath().equals(original.getFilePath())) {
                Files.deleteIfExists(Paths.get(duplicate.getFilePath()));
            }
            fileRepository.delete(duplicate);
        }
    }

        @Transactional
        public void link(
            Long groupId,
            User user
    ) {
                File original = getUserFile(groupId, user);
                List<File> duplicates = fileRepository.findAllByUserAndSha256Hash(
                                user,
                                original.getSha256Hash()
                );

                for (File duplicate : duplicates) {
                        if (duplicate.getId().equals(original.getId())) {
                                continue;
                        }
                        duplicate.setFilePath(original.getFilePath());
                        fileRepository.save(duplicate);
                         }
    }

    private File getUserFile(
            Long id,
            User user
    ) {

        return fileRepository
                .findById(id)
                .filter(file ->
                        file.getUser()
                                .getId()
                                .equals(user.getId())
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Duplicate group not found"
                        )
                );
    }
}