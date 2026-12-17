
import { useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function ChangePassword() {
    const [formData, setFormData] = useState({
        currentPassword: "",
        newPassword: "",
    });

    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleChange = (event) => {
        setFormData({
            ...formData,
            [event.target.name]: event.target.value,
        });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setMessage("");
        setError("");

        if (formData.newPassword.length < 8) {
            setError("New password must be at least 8 characters.");
            return;
        }

        setLoading(true);

        try {
            const response = await api.put(
                "/users/change-password",
                formData
            );

            setMessage(response.data.message);
            setFormData({
                currentPassword: "",
                newPassword: "",
            });
        } catch (err) {
            setError(
                err.response?.data?.message || "Unable to change password."
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <form className="auth-card" onSubmit={handleSubmit}>
                <h2>Change Password</h2>
                <p>Update your account password.</p>

                {message && <div className="success-message">{message}</div>}
                {error && <div className="error-message">{error}</div>}

                <input
                    type="password"
                    name="currentPassword"
                    placeholder="Current Password"
                    value={formData.currentPassword}
                    onChange={handleChange}
                    required
                />

                <input
                    type="password"
                    name="newPassword"
                    placeholder="New Password (minimum 8 characters)"
                    value={formData.newPassword}
                    onChange={handleChange}
                    minLength={8}
                    required
                />

                <button type="submit" disabled={loading}>
                    {loading ? "Updating..." : "Update Password"}
                </button>

                <p className="auth-link">
                    <Link to="/profile">Back to Profile</Link>
                </p>
            </form>
        </div>
    );
}

export default ChangePassword;
