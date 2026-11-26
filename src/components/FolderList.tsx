
import type {FolderResponse} from "../services/folderApi"; // Changed to type import

interface Props{
    folders:FolderResponse[];
    onOpen:(folderId:number)=>void;
    onDelete:(folderId:number)=>void;
}
function FolderList({
    folders, onOpen, onDelete
}:Props){
    return(
        <div className="row g-3 mb-4">
            {folders.length === 0 && (
                <div className="col-12">
                    <p className="text-muted">
                        No folders found.
                    </p>
                </div>
            )}
            {folders.map(folder=>(
                <div className="col-md-4 col-lg-3" key={folder.id}
                >
                    <div className="card shadow-sm">
                        <div className="card-body">
                            <div className="fs-1">
                                📁
                            </div>
                            <h5 className="card-title">
                                {folder.name}
                            </h5>
                            <button className="btn btn-outline-primary btn-sm me-2" onClick={()=>
                                onOpen(folder.id)
                            }> Open</button>
                            <button className="btn btn-outline-danger btn-sm" onClick={()=>
                                onDelete(folder.id)
                            }> Delete</button>

                        </div>
                    </div>
                </div>
            ))}
        </div>
    )
}
export default FolderList;      
