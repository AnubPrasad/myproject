import api from "./api";
export interface FolderResponse{
    id:number;
    name:string;
    parentFolderId:number | null;
    createdAt:string;
}
export interface CreateFolderRequest{
    name:string;
    parentFolderId:number|null;
}
export const getFolders=async(
    parentFolderId:number | null
):Promise<FolderResponse[]>=>{
    const response=await api.get<FolderResponse[]>(
        "/folders",
        {
            params:parentFolderId !== null ? {parentFolderId} : {},
        }
    );
    return response.data;
}
export const createFolder=async(
    data:CreateFolderRequest
)=>{
    const response=await api.post<FolderResponse>(
        "/folders",
        data
    );
    return response.data;
};
export const deleteFolder=async(
    id:number
)=>{
    await api.delete(
        `/folders/${id}`
    );
}