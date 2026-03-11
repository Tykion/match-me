import React, {useEffect, useState} from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/authContext.jsx";
import "../css/auth.css";

const Login = () => {
    const {currentUser, error, message} =  useAuth();
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [loading, setLoading] = useState(false);
    const { login } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        if (currentUser) {
            navigate("/");
        }
    }, [currentUser]);

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!email || !password) {
            return;
        }
        setLoading(true);
        const success = await login({ email: email, password: password });
        setLoading(false);
        if (success === true) {
            navigate("/profile");
        } else {
            console.log(success);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card">
                <h2>Login to your account</h2>

                {message ? (
                    <div className="error-message">{message}</div>
                ) : (
                    error ? (
                        <div className="error-message">{error}</div>
                        ) : null
                )}

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label htmlFor="email">Email</label>
                        <input type="text"
                               id="email"
                               name="email"
                               value={email}
                               onChange={(e) => setEmail(e.target.value)}
                               required
                        />
                    </div>
                    <div className="form-group">
                        <label htmlFor="password">Password</label>
                        <input type="password"
                               id="password"
                               name="password"
                               value={password}
                               onChange={(e) => setPassword(e.target.value)}
                               required
                        />
                    </div>
                    <button type="submit" className="btn btn-primary full-width disabled={loading}" disabled={loading}>
                        {loading ? "Logging in..." : "Login"}</button>
                </form>
                <div className="auth-footer">
                    Don't have an account?{" "}
                    <Link to="/register" className="link">Register here</Link>
                </div>
            </div>
        </div>
    );
};
export default Login;
