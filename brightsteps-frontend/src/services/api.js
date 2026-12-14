
const BASE_URL = "http://localhost:8080/api";

// Get CSRF token from Spring Security
export async function getCsrfToken() {
    const response = await fetch(`${BASE_URL}/auth/csrf`, {
        method: "GET",
        credentials: "include",
    });

    if (!response.ok) {
        throw new Error("Unable to get CSRF token");
    }

    return response.json();
}

// Common API request function
export async function apiRequest(endpoint, options = {}) {

    const method = (options.method || "GET").toUpperCase();

    const headers = new Headers(options.headers || {});

    // CSRF token required for write operations
    if (!["GET", "HEAD", "OPTIONS"].includes(method)) {

        const csrf = await getCsrfToken();

        headers.set(csrf.headerName, csrf.token);
    }

    const response = await fetch(`${BASE_URL}${endpoint}`, {
        ...options,
        method,
        headers,
        credentials: "include",
    });

    if (!response.ok) {

        let message = `API request failed: ${response.status}`;

        if (response.status === 401) {
            message = "Authentication required";
        }

        if (response.status === 403) {
            message = "Access denied or invalid CSRF token";
        }

        const error = new Error(message);
        error.status = response.status;

        throw error;
    }

    const text = await response.text();

    return text ? JSON.parse(text) : null;
}
