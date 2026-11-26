
import {useState} from "react";
import type {ChangeEvent} from "react"; // Changed to type import
import {uploadFile} from "../services/fileApi";
interface Props{
    folderId:number | null;
    onUploaded:()=>void;
}
function UploadFile({folderId,onUploaded}:Props){
    const [loading,setLoading]=useState(false);
    const handleUpload=async(
        e:ChangeEvent<HTMLInputElement>
    )=>{
        const selectedFile=e.target.files?.[0];
        if(!selectedFile){
            return;
        }try{
            setLoading(true);
            const response=await uploadFile(selectedFile, folderId);
            if(response?.duplicate){
                alert("duplicate file detected");
            }else{
                alert("File uploaded successfully")
            }
            onUploaded();
        }catch(error){
            console.error(error);
            alert("File upload failed")
        }finally{
            setLoading(false);
            e.target.value="";
        }
    };
    return(
        <div className="mb-3">
            <label className="btn btn-success">
                {loading ? "Uploading..." : "Upload File"}
                <input type="file" hidden onChange={handleUpload} disabled={loading}/>
            </label>
        </div>
    );
}
export default UploadFile;