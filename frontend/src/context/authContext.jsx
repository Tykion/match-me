import React, { createContext, useState, useEffect } from "react";
import { userApi } from "../api/user.js";
import { authApi } from "../api/auth.js"
export const authContext = createContext();

export const AuthProvider = ({ children }) => {
    const [currentUser, setCurrentUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [message, setMessage] = useState(null);
    const [isAuthenticated, setIsAuthenticated] = useState(false);

    useEffect(() => {
        checkAuth();

        window.addEventListener("storage", handleStorageChange);
        return () => {
            window.removeEventListener("storage", handleStorageChange)
        }
    }, []);

    const checkAuth = async () => {
        const token = localStorage.getItem("token");

        if (token) {
            try {
                const response = await userApi.getCurrentUser();
                setCurrentUser(response.data);
                setIsAuthenticated(true)
            } catch (err) {
                console.log("Error fetching user data:", err);
                localStorage.removeItem("token");
                setCurrentUser(null)
                setIsAuthenticated(false)
            }
        } else {
            setCurrentUser(null)
            setIsAuthenticated(false)
        }
        setLoading(false);
    };

    const handleStorageChange = (e) => {
        if (e.key === "token") {
            checkAuth();
        }
    }

    const login = async (credentials) => {
        setLoading(true);
        setError(null);
        setMessage(null);
        try {
            const response = await authApi.login(credentials);
            const { token } = response.data;

            localStorage.setItem("token", token);

            const userResponse = await userApi.getCurrentUser();
            setCurrentUser(userResponse.data);
            setIsAuthenticated(true)
            return true;
        } catch (err) {
            console.error("Login failed", err);
            setError(err.response?.data?.error || "error");
            setMessage(err.response?.data?.message || "Failed to login");
            setIsAuthenticated(false)
            return err;
        } finally {
            setLoading(false);
        }
    };

    const register = async (userData) => {
        setLoading(true);
        setError(null);
        setMessage(null);
        try {
            const response = await authApi.register(userData);
            const { token } = response.data;
            localStorage.setItem("token", token);

            const userResponse = await userApi.getCurrentUser();
            setCurrentUser(userResponse.data);
            setIsAuthenticated(true)

            return true;
        } catch (err) {
            console.error("Registration failed", err);
            setError(err.response?.data?.error || "error");
            setMessage(err.response?.data?.message || "Failed to register");
            setIsAuthenticated(false)
            
            return false;
        } finally {
            setLoading(false);
        }
    };

    const logout = () => {
        localStorage.removeItem("token");
        setCurrentUser(null);
        setIsAuthenticated(false)
    };

    const value = {
        currentUser,
        isAuthenticated,
        login,
        register,
        logout,
        error,
        message,
        loading,
        setLoading,
        checkAuth
    };

    return (
        <authContext.Provider value={value}>
            {!loading && children}
        </authContext.Provider>
    );
};

export const useAuth = () => {
    return React.useContext(authContext);
};
