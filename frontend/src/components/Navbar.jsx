import { useState} from "react";
import Sidebar from "./Sidebar";
import "../css/navbar.css"
import {useNotification} from "../context/notificationContext.jsx";
import {useAuth} from "../context/authContext.jsx";

const Navbar = () => {
    const { currentUser } = useAuth();
    const { hasChatNotification, hasConnectionNotification } = useNotification();
    const [sidebarOpen, setSidebarOpen] = useState(false);

    const toggleSidebar = () => {
        setSidebarOpen(!sidebarOpen);
    }

    return (
        <>
            <nav className="navbar">
                <div className="navbar-menu">
                    <button className="menu-toggle" onClick={toggleSidebar}>
                        ☰
                        {currentUser && (hasChatNotification || hasConnectionNotification) &&
                            <span className="notification-indicator"></span>}
                    </button>
                </div>

                <h1 className="navbar-brand">match-me</h1>
            </nav>
            <Sidebar isOpen={sidebarOpen} setIsOpen={setSidebarOpen}/>
        </>
    );
};
export default Navbar;