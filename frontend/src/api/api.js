import axios from "axios";

export const api = axios.create({
    baseURL: "http://localhost:8080/api",
    timeout: 10000, // 10 seconds timeout
});

api.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem("token");
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    (error) => Promise.reject(error)
);

api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response) {
            if (error.response.status === 401) {
                localStorage.removeItem('token');
                // Uncomment the line below to redirect users to login
                // window.location.href = '/login';
            } else if (error.response.status === 500) {
                // Handle internal server errors
                console.error("Internal Server Error", error);
            }
        }
        return Promise.reject(error);
    }
);

// Fetch using a full URL
export const fetchWithFullUrl = (url, config = {}) =>
    api({ ...config, url, baseURL: "" });

export default api;
