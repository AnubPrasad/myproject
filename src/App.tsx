import { BrowserRouter,Routes,Route,Navigate } from "react-router-dom";
import Login from "./Pages/login";
import Home from "./Pages/home";
import Register from "./Pages/Register";
import Duplicates from "./Pages/Duplicates";
import Analytics from "./Pages/Analytics";

function App() {
  return (
    <BrowserRouter>
    <Routes>
    <Route path="login" element={<Login/>}/>
    <Route path="register" element={<Register/>}/>
    <Route path="home" element={<Home/>}/>
    <Route path="/duplicates" element={<Duplicates/>} />
    <Route path="/analytics" element={<Analytics/>} />

    <Route path="/" element={<Navigate to="/login"/>}/>
    </Routes>
    </BrowserRouter>
  );
}

export default App;