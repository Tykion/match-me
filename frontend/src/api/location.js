import api from "./api";

export const locationApi = {
    getCurrentUserLocation: () => api.get("/me/location"),
    patchCurrentUserLocation: (location) => api.patch("/me/location", location),

    getCurrentUserMaxRadius: () => api.get("/me/location/max_radius"),
    patchCurrentUserRadius: () => api.patch("/me/location/max_radius"),
}