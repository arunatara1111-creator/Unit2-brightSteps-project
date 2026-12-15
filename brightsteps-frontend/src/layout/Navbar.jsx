
import { useState } from "react";
import { NavLink, useNavigate } from "react-router";
import { Menu, X } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import "./Navbar.css";

export default function Navbar() {

    const [menuOpen, setMenuOpen] = useState(false);
    const [error, setError] = useState("");
    const [loggingOut, setLoggingOut] = useState(false);

    const { user, logout, loading } = useAuth();

    const navigate = useNavigate();

    function closeMenu() {
        setMenuOpen(false);
    }

    async function handleLogout() {
      try{
        
        setError("");
        setLoggingOut(true);

        
            await logout();

            closeMenu();

            navigate("/login", { replace: true });

        } catch (err) {
          if (err.status === 0) {
            setError(
                "Unable to connect to the server. Please try again later."
            );
        } else {

            setError(err.message || "Unable to logout. Please try again.");
        }

        } finally {

            setLoggingOut(false);
        }
    }

    return (
        <nav className="navbar">

            <button
                className="menu-toggle"
                onClick={() => setMenuOpen(!menuOpen)}
                aria-label="Toggle navigation menu"
                aria-expanded={menuOpen}
            >
                {menuOpen ? <X /> : <Menu />}
            </button>

            <div className={`nav-links ${menuOpen ? "open" : ""}`}>

                <NavLink to="/" end onClick={closeMenu}>
                    Home
                </NavLink>

                <NavLink to="/about" onClick={closeMenu}>
                    About
                </NavLink>

                {!loading && !user && (
                    <NavLink to="/login" onClick={closeMenu}>
                        Login
                    </NavLink>
                )}

                {user?.role === "PARENT" && (
                    <NavLink
                        to="/parent-profile"
                        onClick={closeMenu}
                    >
                        Parent Profile
                    </NavLink>
                )}

                {user?.role === "CHILD" && (
                    <NavLink
                        to="/child-profile"
                        onClick={closeMenu}
                    >
                        Child Profile
                    </NavLink>
                )}

                {user && (
                    <button
                        className="logout-button"
                        onClick={handleLogout}
                        disabled={loggingOut}
                    >
                        {loggingOut ? "Logging out..." : "Logout"}
                    </button>
                )}

            </div>

            {error && (
                <p className="nav-error" role="alert">
                    {error}
                </p>
            )}

        </nav>
    );
}
