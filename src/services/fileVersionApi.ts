
import api from "./api";

export interface FileVersion{
    id:number;
    majorVersion:number;
    minorVersion:number;
    version:string;
    size:number;
    sha256:string;
    createdAt:string;
    createdBy:string;
}
export const getVersions=async(
    fileId:number
):Promise<FileVersion[]>=>{
    const response=await api.get<FileVersion[]>(
        `/files/${fileId}/versions`
    );
    return response.data;
};
export const downloadVersion=async(
    fileId:number,
    versionId:number,
    fileName:string,
    version:string
)=>{
    const response=await api.get(
        `/files/${fileId}/versions/${versionId}/download`,
        {
            responseType:"blob",
        }
    );
    const url=window.URL.createObjectURL(
        response.data
    );
    const link=document.createElement("a");
    link.href=url;
    link.download=`${fileName}_v${version}`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
};
export const deleteVersion=async(
    fileId:number,
    versionId:number
)=>{
    await api.delete(
        `/files/${fileId}/versions/${versionId}`
    );
};