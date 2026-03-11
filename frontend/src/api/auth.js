import api from "./api";

export const authApi = {
    login: (credentials) => api.post("/auth/authenticate", credentials),
    register: (credentials) => api.post("/auth/register", credentials),
}