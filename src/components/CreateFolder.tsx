
import {useState} from "react";
import type {FormEvent} from "react";
import {createFolder} from "../services/folderApi";
interface Props{
    parentFolderId:number | null;
    onCreated:()=>void;
}
function CreateFolder({
    parentFolderId,
    onCreated
}:Props){
    const [name,setName]=useState("");
    const [loading,setLoading]=useState(false);
    const handleSubmit=async(e:FormEvent<HTMLFormElement>)=>{
        e.preventDefault();
        if(!name.trim()){
            return;
        }
        try{
            setLoading(true);
            await createFolder({
                name:name.trim(),
                parentFolderId,
            });
            setName("");
            onCreated();
        }catch(error){
            console.error(error);
            alert("Failed to create folder");
        }finally{
            setLoading(false);
        }
    };
    return(
        <form onSubmit={handleSubmit} className="d-flex gap-2 mb-3">
            <input type="text" className="form-control" placeholder="Folder name" value={name} onChange={ (e)=>setName(e.target.value)}/>
            <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? "Creating..." : "New Folder"}
            </button>
        </form>
    );
}
export default CreateFolder;