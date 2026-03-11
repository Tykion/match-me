import React, {useEffect, useState} from "react"
import {useAuth} from "../context/authContext.jsx";
import {Navigate} from "react-router-dom";
import {userApi} from "../api/user.js";

const ProfileCompletionCheck = ({ children }) => {
    const {currentUser} = useAuth();
    const [isChecking, setIsChecking] = useState(true);
    const [isProfileCompleted, setIsProfileCompleted] = useState(null);

    useEffect( () => {
        const check = async () => {
            try {
                const response = await userApi.getIsProfileComplete();
                setIsProfileCompleted(response.data);
            } catch (err) {
                console.error("Failed to check profile completion", err);
                setIsProfileCompleted(false);
            } finally {
                setIsChecking(false);
            }
        };

        if (currentUser) {
            check();
        }
    }, [currentUser]);

    if (isChecking) {
        return <div className="loading">Checking profile...</div>;
    }

    if (isProfileCompleted === false) {
        return <Navigate to="/edit_profile" state={{ isProfileCompleted: false }} />
    }

    return children;
}

export default ProfileCompletionCheck;