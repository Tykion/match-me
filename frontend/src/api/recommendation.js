import api from "./api";

export const recommendationApi = {
    getRecommendations: () => api.get("/recommendations"),
    accept: (acceptedUserId) => api.post("/recommendations/accept", { acceptedUserId }), // changed to object for ease
    dismiss: (dismissedUserId) => api.post("recommendations/dismiss", { dismissedUserId }),
}