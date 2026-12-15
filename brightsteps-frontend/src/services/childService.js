import { apiRequest } from "./api";

export async function getChildren(parentId) {
    return apiRequest(`/children/parent/${parentId}`);
}

export async function getChild(childId) {
    return apiRequest(`/children/${childId}`);
}