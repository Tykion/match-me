import api from "./api";

export const connectionApi = {
    getConnections: () => api.get("/connections"),
    getPendings: () => api.get("/connections/pending"),
    accept: (acceptedUserId) => api.post("/connections/accept", { acceptedUserId }),
    disconnectUser: (connectId) => api.delete(`/connections/disconnect/${connectId}`)
}