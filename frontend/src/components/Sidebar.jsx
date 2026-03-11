import React from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../context/authContext.jsx";
import AuthenticatedImage from "../components/AuthenticatedImage";
import "../css/sidebar.css";
import {useNotification} from "../context/notificationContext.jsx";

const Sidebar = ({ isOpen, setIsOpen }) => {
    const { currentUser, logout } = useAuth();
    const { hasChatNotification, hasConnectionNotification } = useNotification();

    const closeSidebar = () => {
        setIsOpen(false);
    };

    return (
        <>
            {isOpen && <div className="sidebar-overlay" onClick={closeSidebar}></div>}

            <div className={`sidebar ${isOpen ? "open" : ""}`}>
                <div className="sidebar-header">
                    <button className="close-btn" onClick={closeSidebar}>
                        &times;
                    </button>
                </div>
                <div className="sidebar-content">
                    {currentUser && (
                        <div className="user-info">
                            <div className="avatar">
                                {currentUser.profilePictureUrl ? (
                                    <AuthenticatedImage
                                        src={currentUser.profilePictureUrl}
                                        alt="Profile"
                                        className="avatar"
                                    />
                                ) : (
                                    <div className="avatar-placeholder">
                                        {currentUser?.firstName?.charAt(0) || currentUser?.lastName?.charAt(0) || "?"}
                                    </div>
                                )}
                            </div>
                            <p>Welcome, {currentUser?.firstName || "User"}</p>
                        </div>
                    )}
                    <div className="sidebar-menu">
                        {currentUser ? (
                            <>
                                <Link to="/profile" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">👤</span>
                                    Profile
                                </Link>
                                <Link to="/match_finder" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">❤️</span>
                                    Find a Match
                                </Link>
                                <Link to="/pending_matches" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">⏳</span>
                                    Pending Matches
                                    {hasConnectionNotification && <span className="notification-indicator"></span>}
                                </Link>
                                <Link to="/your_connections" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">🔗</span>
                                    Your connections
                                </Link>
                                <Link to="/chats" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">💬</span>
                                    Chats
                                    {hasChatNotification && <span className="notification-indicator"></span>}
                                </Link>
                                <Link to="/" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">🏠</span>
                                    Home
                                </Link>
                                <button onClick={() => { logout(); closeSidebar(); }} className="sidebar-item logout">
                                    <span className="sidebar-icon">🚪</span>
                                    Logout
                                </button>
                            </>
                        ) : (
                            <>
                                <Link to="/login" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">🔑</span>
                                    Login
                                </Link>
                                <Link to="/register" className="sidebar-item" onClick={closeSidebar}>
                                    <span className="sidebar-icon">✏️</span>
                                    Register
                                </Link>
                            </>
                        )}
                    </div>
                </div>
            </div>
        </>
    );
};

export default Sidebar;