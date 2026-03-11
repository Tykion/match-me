import {Navigate, Outlet, useLocation} from "react-router-dom";
import { useAuth } from "../context/authContext.jsx";
import ProfileCompletionCheck from "./ProfileCompletionCheck";

const PrivateRoute = () => {
    const { currentUser, loading } = useAuth();
    const location = useLocation();

    if (loading) {
        return <div className="loading">Loading...</div>;
    }

    if (!currentUser) {
        return <Navigate to="/login" />
    }

    return location.pathname === "/edit_profile" ? (
        <Outlet />
    ) : (
        <ProfileCompletionCheck>
            <Outlet />
        </ProfileCompletionCheck>
    )
};
export default PrivateRoute;