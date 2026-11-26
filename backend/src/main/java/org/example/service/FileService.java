package org.example.service;

import org.example.entity.FileVersion;
import org.example.repository.FileVersionRepository;
import org.springframework.core.io.Resource;
import org.example.dto.FileResponse;
import org.example.entity.File;
import org.example.entity.Folder;
import org.example.entity.User;
import org.example.repository.FileRepository;
import org.example.repository.FolderRepository;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FileService {

    private final FileRepository fileRepository;
        private final FileVersionRepository fileVersionRepository;
        private final FolderRepository folderRepository;
        private final Path uploadDirectory;

    public FileService(
            FileRepository fileRepository,
            FileVersionRepository fileVersionRepository,
            FolderRepository folderRepository,
            @Value("${app.upload-directory:uploads}") String uploadDirectory
    ) {
        this.fileRepository = fileRepository;
        this.fileVersionRepository = fileVersionRepository;
                this.folderRepository = folderRepository;
                this.uploadDirectory = Paths.get(uploadDirectory);
    }

        public FileResponse uploadFile(MultipartFile multipartFile, Long folderId) throws Exception {

        // 1. Validate file
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        // 2. Get logged-in user
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        User user = (User) authentication.getPrincipal();
        Folder folder = folderId == null ? null : folderRepository
                .findByIdAndOwnerId(folderId, user.getId())
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        // 3. Calculate SHA-256
        String hash = calculateSha256(multipartFile);
        String originalName = multipartFile.getOriginalFilename();

        var existingFiles = folder == null
                ? fileRepository.findByUserAndFolderIsNull(user)
                : fileRepository.findByUserAndFolder(user, folder);

        var existingByName = existingFiles.stream()
                .filter(file -> originalName.equals(file.getFileName()))
                .findFirst();

        if (existingByName.isPresent()) {
            File file = existingByName.get();
            return createVersion(file, multipartFile, hash, user);
        }

        // 4. Reuse an existing file record when the content is identical.
        var existingFile = existingFiles.stream()
                .filter(file -> hash.equals(file.getSha256Hash()))
                .findFirst();

        if (existingFile.isPresent()) {
            return createVersion(existingFile.get(), multipartFile, hash, user);
        }

        // 5. Create upload directory
        if (!Files.exists(uploadDirectory)) {
            Files.createDirectories(uploadDirectory);
        }

        // 6. Generate unique physical filename
        String storedFileName =
                UUID.randomUUID() + "_" + originalName;

        Path filePath =
                uploadDirectory.resolve(storedFileName);

        // 7. Save physical file
        Files.copy(
                multipartFile.getInputStream(),
                filePath
        );

        // 8. Save metadata in PostgreSQL
        File file = new File();

        file.setUser(user);
        file.setFolder(folder);
        file.setFileName(originalName);
        file.setFilePath(filePath.toString());
        file.setFileSize(multipartFile.getSize());
        file.setContentType(multipartFile.getContentType());
        file.setSha256Hash(hash);
        file.setCreatedAt(LocalDateTime.now());

        File savedFile = fileRepository.save(file);
        createVersionRecord(
                savedFile,
                filePath,
                multipartFile.getSize(),
                hash,
                user,
                0
        );

        // 9. Return response
        return new FileResponse(
                savedFile.getId(),
                savedFile.getFileName(),
                savedFile.getFileSize(),
                savedFile.getContentType(),
                savedFile.getSha256Hash(),
                savedFile.getCreatedAt(),
                false,
                "File uploaded successfully"
        );
    }

    private FileResponse createVersion(
            File file,
            MultipartFile multipartFile,
            String hash,
            User user
    ) throws Exception {
        if (!Files.exists(uploadDirectory)) {
            Files.createDirectories(uploadDirectory);
        }

        String storedFileName = UUID.randomUUID() + "_" + multipartFile.getOriginalFilename();
        Path filePath = uploadDirectory.resolve(storedFileName);
        Files.copy(multipartFile.getInputStream(), filePath);

        var existingVersions = fileVersionRepository
                .findByFileIdOrderByMajorVersionDescMinorVersionDesc(file.getId());

        if (existingVersions.isEmpty()) {
            createVersionRecord(
                    file,
                    Paths.get(file.getFilePath()),
                    file.getFileSize(),
                    file.getSha256Hash(),
                    user,
                    0
            );
        }

        int nextMinorVersion = existingVersions
                .stream()
                .mapToInt(version -> version.getMinorVersion())
                .max()
                .orElse(0) + 1;

        file.setFilePath(filePath.toString());
        file.setFileSize(multipartFile.getSize());
        file.setContentType(multipartFile.getContentType());
        file.setSha256Hash(hash);
        fileRepository.save(file);

        createVersionRecord(
                file,
                filePath,
                multipartFile.getSize(),
                hash,
                user,
                nextMinorVersion
        );

        return new FileResponse(
                file.getId(),
                file.getFileName(),
                file.getFileSize(),
                file.getContentType(),
                file.getSha256Hash(),
                file.getCreatedAt(),
                false,
                "File version uploaded successfully"
        );
    }

    private void createVersionRecord(
            File file,
            Path filePath,
            long size,
            String hash,
            User user,
            int minorVersion
    ) {
        FileVersion version = new FileVersion();
        version.setFile(file);
        version.setMajorVersion(1);
        version.setMinorVersion(minorVersion);
        version.setSize(size);
        version.setSha256(hash);
        version.setStoragePath(filePath.toString());
        version.setCreatedBy(user);
        fileVersionRepository.save(version);
    }

    private String calculateSha256(MultipartFile file)
            throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        byte[] fileBytes = file.getBytes();

        byte[] hashBytes =
                digest.digest(fileBytes);

        StringBuilder hexString =
                new StringBuilder();

        for (byte b : hashBytes) {

            String hex =
                    Integer.toHexString(0xff & b);

            if (hex.length() == 1) {
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }

        public List<FileResponse> getMyFiles(Long folderId) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new RuntimeException("User is not authenticated");
        }

        User user = (User) authentication.getPrincipal();
        Folder folder = folderId == null ? null : folderRepository
                .findByIdAndOwnerId(folderId, user.getId())
                .orElseThrow(() -> new RuntimeException("Folder not found"));

        List<File> files = folder == null
                ? fileRepository.findByUserAndFolderIsNull(user)
                : fileRepository.findByUserAndFolder(user, folder);

        return files
                .stream()
                .map(file -> new FileResponse(
                        file.getId(),
                        file.getFileName(),
                        file.getFileSize(),
                        file.getContentType(),
                        file.getSha256Hash(),
                        file.getCreatedAt(),
                        false,
                        "File found"
                ))
                .collect(Collectors.toList());
    }

    public File getFileForUser(Long fileId, Long userId) {
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException(("file not found")));
        if (!file.getUser().getId().equals(userId)) {
            throw new RuntimeException("Acess denined");
        }
        return file;
    }

    public Resource loadFile(File file) throws Exception {
        Path path = Paths.get(file.getFilePath());
        Resource resource = new UrlResource(path.toUri());
        if (!resource.exists()) {
            throw new RuntimeException("Physical file not found");
        }
        return resource;
    }
    public void deleteFile(
            Long fileId,
            Long userId
    ) throws Exception {

        File file =
                fileRepository.findById(fileId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "File not found"
                                )
                        );

        if (!file.getUser().getId().equals(userId)) {
            throw new RuntimeException(
                    "Access denied"
            );
        }

        Path path =
                Paths.get(file.getFilePath());

                if (fileRepository.countByFilePath(file.getFilePath()) == 1) {
                        Files.deleteIfExists(path);
                }

        fileRepository.delete(file);
    }

}