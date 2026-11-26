
import {useState,useEffect} from "react";
import {deleteFile,downloadFile,getFiles} from "../services/fileApi";
import type {FileResponse} from "../services/fileApi";

interface Props{
    folderId:number | null;
    onVersions:(fileId:number, fileName:string)=>void;
}
function formatSize(bytes:number){
    if(bytes==0){
        return "0 Bytes";
    }
    const units=["Bytes","KB","MB","GB","TB"];
    const index=Math.floor(Math.log(bytes)/Math.log(1024));
    return(
        (bytes/Math.pow(1024,index)).toFixed(2)+" "+units[index]
    );
}
function FileList({folderId,onVersions}:Props){
    const[files,setFiles]=useState<FileResponse[]>([]);
    const loadFiles=async()=>{
        try{
            const data=await getFiles(folderId);
            setFiles(data);
        }catch(error){
            console.error(error);
        }
    };
    useEffect(()=>{
        loadFiles();
    },[folderId]);
const handleDelete=async(id:number)=>{
    if(!window.confirm("Delete this files?")){
        return;
    }try{
        await deleteFile(id);
        await loadFiles();
    }catch(error){
        console.error(error);
        alert(
            "Failed to delete file"
        );
    }
};
return(
    <div className="table-responsive">
        <table className="table table-hover">
            <thead>
                <tr>
                    <th>File Name</th>
                    <th>Size</th>
                    <th>Created At</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                {files.length === 0?(
                    <tr>
                        <td colSpan={4} className="text-center">
                            No files found.
                        </td>
                    </tr>
                ):(
                    files.map(file=>(
                        <tr key={file.id}>
                            <td>{file.fileName}</td>
                            <td>{formatSize(file.fileSize)}</td>
                            <td>{new Date(file.createdAt).toLocaleString()}</td>
                            <td>
                                <button className="btn btn-sm btn-primary me-2" onClick={()=>downloadFile(file.id,file.fileName)}>
                                    Download
                                </button>
                                <button className="btn btn-sm btn-secondary me-2" onClick={()=>onVersions(file.id, file.fileName)}>
                                    Versions
                                </button>
                                <button className="btn btn-sm btn-danger" onClick={()=>handleDelete(file.id)}>
                                    Delete
                                </button>
                            </td>
                        </tr>
                    ))
                )}
            </tbody>
        </table>
    </div>
)
}export default FileList;