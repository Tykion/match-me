import React, { useState, useEffect } from "react";
import {Link, useNavigate} from "react-router-dom";
import { useAuth } from "../context/authContext.jsx";
import { userApi } from "../api/user.js";
import AuthenticatedImage from "../components/AuthenticatedImage";
import "../css/profile.css"

const Profile = () => {
    const {currentUser} = useAuth();
    const [aboutMe, setAboutMe] = useState("");
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const navigate = useNavigate();

    useEffect(() => {
        const fetchProfileData = async () => {
            try {
                const response = await userApi.getCurrentUserProfile();
                currentUser.aboutMe = response.data;
                setAboutMe(response.data.aboutMe);
                setLoading(false);
            } catch (err) {
                setError("Failed to fetch profile " + err.response.data);
                console.error("Profile fetch error:", err);
            }
        };
        fetchProfileData();
    }, []);

    if (loading) {
        return <div className="loading-container">Loading profile...</div>;
    }
    if (error) {
        return (
            <div className="error-container">
                <h2>Error</h2>
                <p>{error}</p>
                <button onClick={() => window.location.reload()} className="btn btn-primary">
                    Try Again
                </button>
            </div>
        );
    }

    return (
        <div className="profile-container">
            <div className="profile-header">
                <h1>My profile</h1>
            </div>

            <div className="profile-card">
                <div className="profile-content">
                    <div className="profile-image-container">
                        {currentUser.profilePictureUrl ? (
                            <AuthenticatedImage
                                src={currentUser.profilePictureUrl}
                                alt="Profile"
                                className="profile-image"
                            />
                        ) : (
                            <div className="profile-image-placeholder">
                                {currentUser?.firstName?.charAt(0) || currentUser?.lastName?.charAt(0) || "?"}
                            </div>
                        )}
                    </div>
                    <div className="profile-info">
                        <div className="profile-selection">
                            <h2>Personal information</h2>

                            <div className="profile-details">

                                <div className="profile-detail">
                                    <span className="detail-label">Name:</span>
                                    <span className="detail-value">
                                {`${currentUser?.firstName} ${currentUser?.lastName ? currentUser.lastName : ""}`.trim() || "Not provided"}</span>
                                </div>

                                <div className="profile-detail">
                                    <span className="detail-label">About me:</span>
                                    <span
                                        className="detail-value">{ aboutMe || "Not provided" }
                                    </span>
                                </div>
                            </div>
                        </div>

                        <div className="profile-section">
                            <Link to={"/edit_profile"} className="btn btn-primary">Edit Profile</Link>
                        </div>
                    </div>
                </div>

            </div>
        </div>
    );
};
export default Profile;