package org.example.Controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.dto.CreateFolderRequest;
import org.example.dto.FolderResponse;
import org.example.entity.User;
import org.example.service.FolderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folders")
@SecurityRequirement(name = "bearerAuth")
public class FolderController {

    private final FolderService folderService;

    public FolderController(
            FolderService folderService
    ) {
        this.folderService = folderService;
    }

    @PostMapping
    public ResponseEntity<FolderResponse> createFolder(
            @RequestBody CreateFolderRequest request,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        FolderResponse response =
                folderService.createFolder(
                        request,
                        user
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<FolderResponse>> getFolders(
            @RequestParam(
                    required = false
            )
            Long parentFolderId,

            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                folderService.getFolders(
                        parentFolderId,
                        user
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<FolderResponse> getFolder(
            @PathVariable Long id,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                folderService.getFolder(
                        id,
                        user
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFolder(
            @PathVariable Long id,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        folderService.deleteFolder(
                id,
                user
        );

        return ResponseEntity.noContent().build();
    }
}