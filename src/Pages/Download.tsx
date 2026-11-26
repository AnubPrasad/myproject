import api from "../services/api";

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
    link.download=fileName;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);

};
