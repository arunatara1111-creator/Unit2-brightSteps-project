import { apiRequest } from "./api";

// GET all children belonging to a parent
export function getChildren(parentId) {
    return apiRequest(`/children/parent/${parentId}`);
}