
import { apiRequest } from "./api";

// Login
export async function login(email, password) {

    const body = new URLSearchParams();

    body.append("email", email);
    body.append("password", password);

    await apiRequest("/auth/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded",
        },
        body: body.toString(),
    });

    return getCurrentUser();
}

// Get logged-in user
export async function getCurrentUser() {

    return apiRequest("/auth/me");
}

// Logout
export async function logout() {

    return apiRequest("/auth/logout", {
        method: "POST",
    });
}
