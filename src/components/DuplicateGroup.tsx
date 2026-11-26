import{
    mergeDuplicate,
    linkDuplicate
} from "../services/duplicateApi";
import type {DuplicateGroup as DuplicateGroupType} from "../services/duplicateApi"; // Changed to type import

interface Props{
    group: DuplicateGroupType;
    onChanged:()=>void;
}
function DuplicateGroup({
    group,
    onChanged
}:Props){
    const handleMerge=async()=>{
        if(!window.confirm("Merge these duplicate files?")){
            return;
        }
        try{
            await mergeDuplicate(group.id);
            onChanged();
        }catch(error){
            console.error(error);
            alert("Merge failed");
        }
    };

    const handleLink=async()=>{
    try{
        await linkDuplicate(
            group.id
        );
            onChanged();
    }catch(error){
        console.error(error);
        alert("Link filaed");
    }
};
return(
    <div className="card mb-3">
        <div className="card-body">
            <h5>
                Duplicate files
            </h5>
            <p className="text-muted">
                {group.reason}
            </p>
            <p>
                checkSum:
                <code className="ms-2">
                    {group.checksum}
                </code>
            </p>
            <div className="table-responsive">
                <table className="table">
                    <thead>
                        <tr>
                            <th>File</th>
                            <th>Folder</th>
                            <th>Size</th>
                        </tr>
                    </thead>
                    <tbody>
                        {group.files.map(
                            file=>(
                                <tr key={`${file.fileId}-${file.versionId}`}>
                                    <td>
                                        {file.fileName}
                                    </td>
                                    <td>
                                        {file.folderPath}
                                    </td>
                                    <td>
                                        {file.size.toLocaleString()} bytes
                                    </td>
                                </tr>
                            )
                        )}
                    </tbody>
                </table>
            </div>
            <button className="btn btn-danger me-2"
            onClick={handleMerge}>Merge</button>
            <button className="btn btn-outline-primary"
            onClick={handleLink}>Link</button>
        </div>
    </div>
    );
}

export default DuplicateGroup