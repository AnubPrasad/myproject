package org.example.Controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.dto.DuplicateGroupResponse;
import org.example.entity.User;
import org.example.service.DuplicationService;
import org.example.service.FileService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/duplicates")
@SecurityRequirement(name = "bearerAuth")
public class DuplicationController {

    private final DuplicationService duplicationService;

    public DuplicationController(
            DuplicationService duplicationService
    ) {
        this.duplicationService =
                duplicationService;
    }


    @GetMapping
    public ResponseEntity<List<DuplicateGroupResponse>>
    getDuplicates(
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        return ResponseEntity.ok(
                duplicationService.getDuplicates(user)
        );
    }

    @PostMapping("/{id}/merge")
    public ResponseEntity<Void> mergeDuplicate(
            @PathVariable Long id,
            Authentication authentication
    ) throws Exception{

        User user =
                (User) authentication.getPrincipal();

        duplicationService.merge(id, user);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/link")
    public ResponseEntity<Void> linkDuplicate(
            @PathVariable Long id,
            Authentication authentication
    ) {

        User user =
                (User) authentication.getPrincipal();

        duplicationService.link(id, user);

        return ResponseEntity.noContent().build();
    }
}