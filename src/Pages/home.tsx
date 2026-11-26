import { useEffect, useState } from "react";
import { getCurrentUser } from "../../services/authApi";
import type { UserResponse } from "../../services/authApi";
import UploadFile from "../components/UploadFile";
import CreateFolder from "../components/CreateFolder";
import FolderList from "../components/FolderList";
import FileList from "../components/FileList";
import FileVersions from "./FileVersions";
import { deleteFolder, getFolders } from "../services/folderApi";
import type { FolderResponse } from "../services/folderApi";

function Home(){
    const [user, setUser] = useState<UserResponse | null>(null);
    const [currentFolderId, setCurrentFolderId] = useState<number | null>(null);
    const [folders, setFolders] = useState<FolderResponse[]>([]);
    const [fileListVersion, setFileListVersion] = useState(0);
    const [selectedFile, setSelectedFile] = useState<{ id: number; name: string } | null>(null);

    const loadFolders = async (parentFolderId: number | null) => {
        try {
            const data = await getFolders(parentFolderId);
            setFolders(data);
        } catch (error) {
            console.error("Failed to fetch folders:", error);
        }
    };

    useEffect(()=>{
        const loadUser = async () => {
            try {
                const response = await getCurrentUser();
                setUser(response);
            }catch(error){
                console.error("Failed to fetch user:", error);
            }
        };
        loadUser();
    }, []);

    useEffect(() => {
        loadFolders(currentFolderId);
    }, [currentFolderId]);

    const handleFolderCreated = () => {
        loadFolders(currentFolderId);
    };

    const handleFolderDeleted = async (folderId: number) => {
        if (!window.confirm("Delete this folder?")) {
            return;
        }
        try {
            await deleteFolder(folderId);
            await loadFolders(currentFolderId);
        } catch (error) {
            console.error(error);
            alert("Failed to delete folder");
        }
    };

    return (
        <main className="home-page">
            <header className="home-header">
                <div>
                    <p className="eyebrow">Workspace</p>
                    <h1>File Management System</h1>
                </div>
                {user && (
                    <div className="user-summary">
                        <strong>{user.fullName}</strong>
                        <span>{user.email}</span>
                        <a href="/duplicates">Review duplicates</a>
                        <a href="/analytics">View analytics</a>
                    </div>
                )}
            </header>

            <section className="workspace-toolbar">
                <div>
                    <p className="eyebrow">Your files</p>
                    <h2>{currentFolderId === null ? "All files" : "Folder contents"}</h2>
                </div>
                <div className="workspace-actions">
                    <UploadFile folderId={currentFolderId} onUploaded={() => setFileListVersion((version) => version + 1)} />
                    <CreateFolder parentFolderId={currentFolderId} onCreated={handleFolderCreated} />
                </div>
            </section>

            {currentFolderId !== null && (
                <button type="button" className="back-button" onClick={() => setCurrentFolderId(null)}>
                    Back to root folders
                </button>
            )}

            <section className="workspace-section">
                <div className="section-heading">
                    <h2>Folders</h2>
                    <span>{folders.length} {folders.length === 1 ? "folder" : "folders"}</span>
                </div>
                <FolderList folders={folders} onOpen={setCurrentFolderId} onDelete={handleFolderDeleted} />
            </section>

            <section className="workspace-section file-section">
                <div className="section-heading">
                    <h2>Files</h2>
                    <span>Upload a file to get started</span>
                </div>
                {selectedFile ? (
                    <FileVersions
                        fileId={selectedFile.id}
                        fileName={selectedFile.name}
                        onBack={() => setSelectedFile(null)}
                    />
                ) : (
                    <FileList
                        folderId={currentFolderId}
                        key={fileListVersion}
                        onVersions={(fileId, fileName) => setSelectedFile({ id: fileId, name: fileName })}
                    />
                )}
                
            </section>
        </main>
    );
}
export default Home;