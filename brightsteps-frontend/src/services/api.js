const BASE_URL = "http://localhost:8080/api";

// Handle network and backend connection failures
async function safeFetch(url, options = {}) {
    try {
        return await fetch(url, options);
    } catch (error) {
        if (error.name === "AbortError") {
            throw error;
        }

        const connectionError = new Error(
            "Unable to connect to the server. Please try again later."
        );

        connectionError.status = 0;

        throw connectionError;
    }
}

// Handle HTTP response errors
function handleResponseError(response) {

    let message;

    switch (response.status) {
        case 400:
            message = "Invalid request. Please check your input.";
            break;

        case 401:
            message = "Authentication required";
            break;

        case 403:
            message = "Access denied or invalid CSRF token";
            break;

        case 404:
            message = "The requested resource was not found.";
            break;

        case 409:
            message = "A conflict occurred. Please refresh and try again.";
            break;

        case 500:
            message = "Server error. Please try again later.";
            break;

        case 503:
            message = "Server is temporarily unavailable.";
            break;

        default:
            message = `API request failed: ${response.status}`;
    }

    const error = new Error(message);
    error.status = response.status;

    throw error;
}

// Get CSRF token from Spring Security
export async function getCsrfToken() {

    const response = await safeFetch(`${BASE_URL}/auth/csrf`, {
        method: "GET",
        credentials: "include",
    });

    if (!response.ok) {
        handleResponseError(response);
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

    const response = await safeFetch(`${BASE_URL}${endpoint}`, {
        ...options,
        method,
        headers,
        credentials: "include",
    });

    if (!response.ok) {
        handleResponseError(response);
    }

    const text = await response.text();

    return text ? JSON.parse(text) : null;
}