import api from "./api";

export const userApi = {
    getUser: (userId) => api.get(`/users/${userId}`),
    getUserProfile: (userId) => api.get(`/users/${userId}/profile`),
    getUserBio: (userId) => api.get(`/users/${userId}/bio`),

    getCurrentUser: () => api.get("/me"),
    getCurrentUserProfile: () => api.get("/me/profile"),
    getCurrentUserBio: () => api.get("/me/bio"),
    getCurrentUserInterests: () => api.get("/me/interests"),
    getIsProfileComplete: () => api.get("/me/is_complete"),

    patchCurrentUser: (data) => api.patch("/me", data),
}