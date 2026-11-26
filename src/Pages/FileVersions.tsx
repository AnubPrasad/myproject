
import {useEffect,useState} from "react";
import{deleteVersion,
    downloadVersion,
    getVersions
}from "../services/fileVersionApi";
import type {FileVersion} from "../services/fileVersionApi"; // Changed to type import

interface Props{
    fileId:number;
    fileName:string;
    onBack:()=>void;
}
function FileVersions({
    fileId,fileName,onBack
}:Props){
    const [versions,setVersions]=useState<FileVersion[]>([]);
    const loadVersions=async()=>{
        try{
            const data=await getVersions(fileId);
            setVersions(data);
        }catch(error){
            console.error(error);
        }
    };
    useEffect(()=>{
        loadVersions();
    },[fileId]);
    const handleDelete=
    async (versionId:number)=>{
        if(!window.confirm("Delete this version?")){
            return;
        }
        try{
            await deleteVersion(fileId,versionId);
            await loadVersions();
        }catch(error){
            console.error(error);
            alert(
                "Failed to delete versions"
            );
        }
    };
        return (
            <div className="container mt-4">
                <button className="btn btn-outline-secondary mb-3" onClick={onBack}>
                    Back
                </button>
                <h2>Versions: {fileName}</h2>
                <div className="table-responsive mt-3">
                    <table className="table table-bordered">
                        <thead>
                            <tr>
                                <th>Version</th>
                                <th>Size</th>
                                <th>SHA-256</th>
                                <th>Created</th>
                                <th>Created By</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {versions.map((version) => (
                                <tr key={version.id}>
                                    <td>{version.version}</td>
                                    <td>{version.size}</td>
                                    <td><small>{version.sha256}</small></td>
                                    <td>{new Date(version.createdAt).toLocaleDateString()}</td>
                                    <td>{version.createdBy}</td>
                                    <td>
                                        <button
                                            className="btn btn-sm btn-primary me-2"
                                            onClick={() => downloadVersion(fileId, version.id, fileName, version.version)}
                                        >
                                            Download
                                        </button>
                                        <button
                                            className="btn btn-sm btn-danger"
                                            onClick={() => handleDelete(version.id)}
                                        >
                                            Delete
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        );
}
export default FileVersions;