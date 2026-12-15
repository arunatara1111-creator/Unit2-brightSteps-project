import { Navigate } from "react-router";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute({
    children,
    allowedRole
}) {
    const { user, loading } = useAuth();

    if (loading) {
        return <p>Checking authentication...</p>;
    }

    // User is not logged in
    if (!user) {
        return <Navigate to="/login" replace />;
    }

    // User does not have the required role
    if (user.role !== allowedRole) {
        return (
            <Navigate
                to={user.role === "PARENT"
                    ? "/parent-profile"
                    : user.role === "CHILD"
                    ? "/child-profile"
                    : "/"}
                replace
            />
        );
    }

    return children;
}