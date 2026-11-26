package org.example.service;

import org.example.dto.StorageAnalyticsResponse;
import org.example.entity.File;
import org.example.entity.User;
import org.example.repository.FileRepository;
import org.example.repository.FileVersionRepository;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {
    private final FileRepository fileRepository;
    private final FileVersionRepository fileVersionRepository;

    public AnalyticsService(
            FileRepository fileRepository,
            FileVersionRepository fileVersionRepository
    ) {
        this.fileRepository = fileRepository;
        this.fileVersionRepository = fileVersionRepository;
    }

    public StorageAnalyticsResponse getStorageAnalytics(User user) {
        List<File> files = fileRepository.findByUser(user);
        Map<String, Long> physicalFiles = new HashMap<>();
        Map<String, Integer> hashCounts = new HashMap<>();

        long logicalBytes = 0;
        for (File file : files) {
            logicalBytes += file.getFileSize();
            hashCounts.merge(file.getSha256Hash(), 1, Integer::sum);
            physicalFiles.putIfAbsent(file.getFilePath(), physicalSize(file));
        }

        long duplicateGroups = hashCounts.values().stream()
                .filter(count -> count > 1)
                .count();
        long linkedFiles = files.stream()
                .filter(file -> physicalFiles.get(file.getFilePath()) != null)
                .count() - physicalFiles.size();
        long physicalBytes = physicalFiles.values().stream()
                .mapToLong(Long::longValue)
                .sum();

        return new StorageAnalyticsResponse(
                files.size(),
                fileVersionRepository.findByCreatedBy(user).size(),
                logicalBytes,
                physicalBytes,
                Math.max(0, logicalBytes - physicalBytes),
                duplicateGroups,
                Math.max(0, linkedFiles)
        );
    }

    private long physicalSize(File file) {
        try {
            Path path = Paths.get(file.getFilePath());
            return Files.exists(path) ? Files.size(path) : file.getFileSize();
        } catch (Exception exception) {
            return file.getFileSize();
        }
    }
}