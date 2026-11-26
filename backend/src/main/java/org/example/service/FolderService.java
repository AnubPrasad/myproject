package org.example.service;

import org.example.dto.CreateFolderRequest;
import org.example.dto.FolderResponse;
import org.example.entity.Folder;
import org.example.entity.User;
import org.example.repository.FolderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FolderService {
    private final FolderRepository folderRepository;
    public FolderService(FolderRepository folderRepository){
        this.folderRepository=folderRepository;
    }
    public FolderResponse createFolder(CreateFolderRequest request,
                                       User user){
        Folder folder=new Folder();
        folder.setName(request.getName());
        folder.setOwner(user);
        if(request.getParentFolderId()!=null){
            Folder parent=folderRepository.findByIdAndOwnerId(request.getParentFolderId(),user.getId()).orElseThrow(()->new RuntimeException("parent folder not found"));
            folder.setParentFolder(parent);
        }
        return toResponse(folderRepository.save(folder));
    }
    public List<FolderResponse> getFolders(Long parentFolderId, User user){
        List<Folder> folders;
        if(parentFolderId==null){
            folders = folderRepository.findByOwnerIdAndParentFolderIsNull(user.getId());
        } else {
            folders = folderRepository.findByOwnerIdAndParentFolderId(user.getId(),parentFolderId);
        }
        return folders.stream().map(this::toResponse).toList();
    }
    public FolderResponse getFolder(Long id, User user){
        Folder folder=folderRepository.findByIdAndOwnerId(id,user.getId())
                .orElseThrow(()->new RuntimeException("Folder not found"));
        return toResponse(folder);
    }
    public void deleteFolder(Long id,User user){
        Folder folder=folderRepository.findByIdAndOwnerId(id,user.getId())
                .orElseThrow(()->new RuntimeException("Folder not found"));
    folderRepository.delete(folder);
    }
    private FolderResponse toResponse(Folder folder){
        Long parentId=null;
        if(folder.getParentFolder()!=null){
            parentId=folder.getParentFolder().getId();
        }
        return new FolderResponse(folder.getId(),folder.getName(),
                parentId,folder.getCreatedAt());
    }
}
