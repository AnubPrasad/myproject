package org.example.Controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.dto.FileResponse;
import org.example.entity.File;
import org.example.entity.User;
import org.example.service.FileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@SecurityRequirement(name = "bearerAuth")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<FileResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folderId", required = false) Long folderId
    ) throws Exception {

        FileResponse response =
                fileService.uploadFile(file, folderId);

        if (response.isDuplicate()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<FileResponse>> getMyFiles(
            @RequestParam(value = "folderId", required = false) Long folderId
    ) {

        return ResponseEntity.ok(
                fileService.getMyFiles(folderId)
        );
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long id,
            Authentication authentication
    ) throws Exception {

        User user =
                (User) authentication.getPrincipal();

        File file =
                fileService.getFileForUser(
                        id,
                        user.getId()
                );

        Resource resource =
                fileService.loadFile(file);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                file.getFileName() +
                                "\""
                )
                .contentType(
                        MediaType.APPLICATION_OCTET_STREAM
                )
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable Long id,
            Authentication authentication
    ) throws Exception {

        User user =
                (User) authentication.getPrincipal();

        fileService.deleteFile(
                id,
                user.getId()
        );

        return ResponseEntity.noContent().build();
    }
}