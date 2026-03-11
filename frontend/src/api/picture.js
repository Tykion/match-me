import api, { fetchWithFullUrl} from "./api";

export const pictureApi = {
    getProfilePicture: (url) => fetchWithFullUrl(url, {
        responseType: "blob"
    }),

    postProfilePicture: (formData) => api.post("/profile_pictures", formData, {
        headers: {
            "Content-Type": "multipart/form-data"
        }
    }),

    deleteProfilePicture: () => api.delete("/profile_pictures"),
}