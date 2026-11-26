
import api from "./api";

export interface FileResponse{
    id:number;
    fileName:string;
    fileSize:number;
    createdAt:string;
}
export const getFiles=async(folderId:number | null):Promise<FileResponse[]>=>{
    const response=await api.get<FileResponse[]>("/files", {
        params: folderId === null ? {} : { folderId },
    });
    return response.data;
};
export const uploadFile=async(
    file:File,
    folderId:number | null
)=>{
    const formData=new FormData();
    formData.append("file",file);
    if (folderId !== null) {
        formData.append("folderId", String(folderId));
    }
    const response=await api.post("/files/upload",formData,
        {
            headers:{
                "Content-Type":"multipart/form-data",
            },
        }
    );
    return response.data;
};
export const downloadFile=async(
    fileId:number,
    fileName:string
)=>{
    const response=await api.get(
        `files/${fileId}/download`,
        {
            responseType:"blob",
        }
    );
    const url=window.URL.createObjectURL(
        response.data
    );
    const link=document.createElement("a");
    link.href=url;
    link.download=fileName;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
};
export const deleteFile=async(
    fileId:number,
)=>{
    await api.delete(
        `files/${fileId}`
    ); 
};
