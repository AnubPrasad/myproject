import { useEffect, useState } from "react";
import { getCurrentUser } from "../services/authApi";
import type { UserResponse } from "../services/authApi";
function Home(){
    const [user, setUser] = useState<UserResponse | null>(null);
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
    return (
        <div className="container mt-5">
            <p>File Management System</p>
            {user && (
                <div>
                    <p>Full Name: {user.fullName}</p>
                    <p>Email: {user.email}</p>
                </div>
            )}
        </div>
    );
}
export default Home;