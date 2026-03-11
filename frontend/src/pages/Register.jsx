import React, {useState} from "react";
import {Link, useNavigate} from "react-router-dom";
import {useAuth} from "../context/authContext.jsx";

const Register = () => {
    const [userData, setUserData] = useState({
        firstName: "",
        lastName: "",
        email: "",
        password: "",
        confirmPassword: "",
    });
    const {message, error} = useAuth();
    const [formError, setFormError] = useState(null);
    const [loading, setLoading] = useState(false);
    const {register} = useAuth();
    const navigate = useNavigate();

    const handleChange = (e) => {
        const {name, value} = e.target;
        setUserData(prev => ({
            ...prev,
            [name]: value
        }));
    };

    const validateForm = () => {
        const validFirstName = /^[a-zA-Z\s]+$/.test(userData.firstName);
        if (validFirstName === false) {
            setFormError("First name must contain only letters");
            return false;
        }
        const validLastName = userData?.lastName ? /^[a-zA-Z\s]*$/.test(userData.lastName) : true;
        if (validLastName === false) {
            setFormError("Last name must contain only letters");
            return false;
        }
        if (userData.password !== userData.confirmPassword) {
            setFormError("Passwords don't match");
            return false;
        }
        if (userData.password.length < 6) {
            setFormError("Password must be at least 6 characters");
            return false;
        }
        return true;
    }

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!validateForm()) return;

        setLoading(true);
        setFormError(null);

        try {
            const { confirmPassword, ...registrationData} = userData;
            const result = await register(registrationData);
            if (result === true) {
                navigate("/login", {
                    state: {message: "Registration successful"}
                });
            }
        } catch (error) {
            console.error("Registration error:", error);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-card">
                <h2>Create account</h2>


                { formError ? (
                    <div className="error-message">{formError}</div>
                    ) :
                    message ? (
                    <div className="error-message">{message}</div>
                ) : (
                    error ? (
                        <div className="error-message">{error}</div>
                    ) : null
                )}

                <form onSubmit={handleSubmit}>
                    <div className="form-group">
                        <label htmlFor="firstName">First name</label>
                        <input type="text"
                               id="firstName"
                               name="firstName"
                               value={userData.firstName}
                               onChange={handleChange}
                               required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="lastName">Last name</label>
                        <input type="text"
                               id="lastName"
                               name="lastName"
                               value={userData.lastName}
                               onChange={handleChange}
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="email">Email</label>
                        <input type="email"
                               id="email"
                               name="email"
                               value={userData.email}
                               onChange={handleChange}
                               required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="password">Password</label>
                        <input type="password"
                               id="password"
                               name="password"
                               value={userData.password}
                               onChange={handleChange}
                               required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="password">Confirm Password</label>
                        <input type="password"
                               id="confirmPassword"
                               name="confirmPassword"
                               value={userData.confirmPassword}
                               onChange={handleChange}
                               required
                        />
                    </div>

                    <button type="submit"
                            className="btn btn-primary full-width"
                            disabled={loading}>
                        {loading ? "Creating account..." : "Register"}
                    </button>
                </form>
                <div className="auth-footer">
                    Already have an account?{" "}
                    <Link to="/login" className="link">Login</Link>
                </div>
            </div>
        </div>
    );
};
export default Register;