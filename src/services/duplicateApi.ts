
import api from "./api";
export interface DuplciateFile{
    fileId:number;
    versionId:number;
    fileName:string;
    folderPath:string;
    size:number;
}
export interface DuplicateGroup{
    id:number;
    checksum:string;
    totalSize:number;
    reason:string;
    files:DuplciateFile[];
}
export const getDuplicates=async():Promise<DuplicateGroup[]>=>{
    const response=await api.get<DuplicateGroup[]>(
        "/duplicates"
    );
    return response.data;
};
export const mergeDuplicate = async(
    duplicateId:number
)=>{
    await api.post(
        `/duplicates/${duplicateId}/merge`
    );
};
export const linkDuplicate = async(
    duplicateId:number
)=>{
    await api.post(
        `/duplicates/${duplicateId}/link`
    );
};
