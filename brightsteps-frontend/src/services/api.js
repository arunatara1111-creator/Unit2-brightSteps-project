const BASE_URL = "http://localhost:8080/api";

export async function apiRequest(endpoint, options = {}) {

    const response = await fetch(
        `${BASE_URL}${endpoint}`,
        options
    );

    if (!response.ok) {
        throw new Error(
            `API request failed: ${response.status}`
        );
    }

    const text = await response.text();

    return text ? JSON.parse(text) : null;
}