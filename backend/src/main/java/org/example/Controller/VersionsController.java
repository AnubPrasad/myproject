package org.example.Controller;

import org.example.dto.FileVersionResponse;
import org.example.entity.User;
import org.example.service.VersionService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/files/{fileId}/versions")
public class VersionsController {
    private final VersionService versionService;
    public VersionsController(VersionService versionService){
        this.versionService=versionService;
    }
    @GetMapping
    public ResponseEntity<List<FileVersionResponse>>getVersions(
            @PathVariable Long fileId, Authentication authentication
    ){
        User user=(User)authentication.getPrincipal();
        return ResponseEntity.ok(versionService.getVersions(fileId,user));
    }
    @GetMapping("/{versionId}/download")
    public ResponseEntity<Resource>downloadVersion(@PathVariable Long fileId,@PathVariable Long versionId,Authentication authentication)
    throws Exception{
        User user=(User)authentication.getPrincipal();
        Resource resource=versionService.downloadVersion(fileId,versionId,user);
        String filename=versionService.getDownloadFileName(fileId,versionId,user);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; fileName]="+filename+"\"").contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);


    }
    @DeleteMapping("/{versionId}")
    public ResponseEntity<Void>deleteVersion(@PathVariable Long fileId,
                                             @PathVariable Long versionId,Authentication authentication)throws Exception{
        User user=(User)authentication.getPrincipal();
        versionService.deleteVersion(fileId,versionId,user);
        return ResponseEntity.noContent().build();
    }

}
