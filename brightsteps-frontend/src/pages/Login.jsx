
import { useState } from "react";
import { useNavigate } from "react-router";
import { useAuth } from "../context/AuthContext";
import "./Login.css";

export default function Login() {

    const [role, setRole] = useState("PARENT");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const { login, logout } = useAuth();

    const navigate = useNavigate();

    async function handleSubmit(e) {

        e.preventDefault();

        setError("");
        setLoading(true);

        try {

            const user = await login(
                email.trim(),
                password
            );

            // Verify selected role against backend role
            if (user.role !== role) {

                try {
                    await logout();
                } catch {
                    setError(
                        "Role mismatch. Unable to end session. Please logout."
                    );
                    return;
                }

                setError(
                    "Please select the correct login role for your account."
                );

                setPassword("");
                return;
            }

            // Redirect based on authenticated role
            if (user.role === "PARENT") {

                navigate("/parent-profile", {
                    replace: true
                });

            } else if (user.role === "CHILD") {

                navigate("/child-profile", {
                    replace: true
                });

            } else {

                setError("Unknown user role.");
            }

        } catch (err) {

            if (err.status === 0) {

                setError(
                    "Unable to connect to the server. Please try again later."
                );

            } else if (error.status === 401) {
                setError("Invalid email or password.");
            } else if (error.status === 403) {
                setError("Access denied. Please try again.");
            } else if (error.status >= 500) {
                setError("Server error. Please try again later.");
            } else {
                setError("Unable to login. Please try again.");
            }

        } finally {

            setLoading(false);
        }
    }

    function handleRoleChange(e) {

        setRole(e.target.value);
        setEmail("");
        setPassword("");
        setError("");
    }

    return (

        <div className="login-page">

            <div className="login-card">

                <div className="login-star">⭐</div>

                <h1>Welcome to Bright Steps</h1>

                <p className="login-subtitle">
                    Every little step is a big achievement!
                </p>

                <form onSubmit={handleSubmit}>

                    {/* Role dropdown */}

                    <div className="login-field">

                        <label htmlFor="role">
                            Login as
                        </label>

                        <select
                            id="role"
                            value={role}
                            onChange={handleRoleChange}
                            disabled={loading}
                            required
                        >
                            <option value="PARENT">
                                Parent
                            </option>

                            <option value="CHILD">
                                Child
                            </option>

                        </select>

                    </div>

                    {/* Email */}

                    <div className="login-field">

                        <label htmlFor="email">
                            Email
                        </label>

                        <input
                            id="email"
                            type="email"
                            value={email}
                            onChange={(e) =>
                                setEmail(e.target.value)}
                            placeholder={
                                role === "PARENT"
                                    ? "Enter parent email"
                                    : "Enter child email"
                            }
                            autoComplete="username"
                            disabled={loading}
                            required
                        />

                    </div>

                    {/* Password */}

                    <div className="login-field">

                        <label htmlFor="password">
                            Password
                        </label>

                        <input
                            id="password"
                            type="password"
                            value={password}
                            onChange={(e) =>
                                setPassword(e.target.value)}
                            placeholder="Enter your password"
                            autoComplete="current-password"
                            disabled={loading}
                            required
                        />

                    </div>

                    {/* Error message */}

                    {error && (
                        <p
                            className="login-error"
                            role="alert"
                        >
                            {error}
                        </p>
                    )}

                    {/* Login button */}

                    <button
                        className="login-button"
                        type="submit"
                        disabled={loading}
                    >

                        {loading
                            ? "Logging in..."
                            : role === "PARENT"
                                ? "Login as Parent"
                                : "Login as Child"
                        }

                    </button>

                </form>

                <p className="login-footer">
                    Helping Kids Thrive 💚
                </p>

            </div>

        </div>
    );
}
