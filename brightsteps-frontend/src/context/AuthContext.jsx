
import {
    createContext,
    useContext,
    useEffect,
    useState
} from "react";

import {
    login as loginRequest,
    logout as logoutRequest,
    getCurrentUser
} from "../services/authService";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {

    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    // Check existing login session
    useEffect(() => {

        async function checkSession() {

            try {
                const currentUser = await getCurrentUser();
                setUser(currentUser);

            } catch (err) {
                setUser(null);

                if (err.status !== 401) {
                    setError("Unable to verify login session.");
                }

            } finally {
                setLoading(false);
            }
        }

        checkSession();

    }, []);

    // Login
    async function login(email, password) {

        setError("");

        const currentUser = await loginRequest(
            email,
            password
        );

        setUser(currentUser);

        return currentUser;
    }

    // Logout
    async function logout() {

        try {
            await logoutRequest();
            setUser(null);
            setError("");

        } catch (err) {

            if (err.status === 401) {
                setUser(null);
                return;
            }

            setError("Unable to logout. Please try again.");
            throw err;
        }
    }

    return (
        <AuthContext.Provider
            value={{
                user,
                loading,
                error,
                login,
                logout,
                isAuthenticated: Boolean(user),
                isParent: user?.role === "PARENT",
                isChild: user?.role === "CHILD"
            }}
        >
            {children}
        </AuthContext.Provider>
    );
}

// Custom hook
export function useAuth() {

    const context = useContext(AuthContext);

    if (!context) {
        throw new Error(
            "useAuth must be used inside AuthProvider"
        );
    }

    return context;
}
