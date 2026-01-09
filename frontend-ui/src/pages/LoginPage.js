import React, { useState } from 'react';
import { loginUser, registerUser } from '../services/api';

const LoginPage = ({ onLogin }) => {
    const [isLoginMode, setIsLoginMode] = useState(true);

    // Form States
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [firstName, setFirstName] = useState('');
    const [lastName, setLastName] = useState('');
    const [email, setEmail] = useState('');

    const [error, setError] = useState(null);
    const [success, setSuccess] = useState(null);

    const handleLoginSubmit = async (e) => {
        e.preventDefault();
        setError(null);
        try {
            // 1. Call API
            const userData = await loginUser({ username, password });

            // 2. Notify App.js that we are logged in
            // (This triggers the switch to UserDashboard)
            onLogin(userData);
        } catch (err) {
            setError(err.response?.data?.message || "Login failed. Check credentials or account status.");
        }
    };

    const handleRegisterSubmit = async (e) => {
        e.preventDefault();
        setError(null);
        setSuccess(null);
        try {
            const userData = {
                username,
                password,
                email,
                firstName,
                lastName,
                role: "TEAM_MEMBER" // Default role
            };
            await registerUser(userData);
            setSuccess("Registration successful! Please ask an Admin to approve your account.");
            // Switch back to Login mode so they can try logging in
            setIsLoginMode(true);
        } catch (err) {
            setError("Registration failed. Username may already exist.");
        }
    };

    return (
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh', flexDirection: 'column' }}>
            <div style={{ padding: '20px', border: '1px solid #ccc', borderRadius: '8px', width: '300px' }}>
                <h2 style={{ textAlign: 'center' }}>{isLoginMode ? 'Login' : 'Sign Up'}</h2>

                {error && <div style={{ color: 'red', marginBottom: '10px' }}>{error}</div>}
                {success && <div style={{ color: 'green', marginBottom: '10px' }}>{success}</div>}

                <form onSubmit={isLoginMode ? handleLoginSubmit : handleRegisterSubmit}>
                    <div style={{ marginBottom: '10px' }}>
                        <label>Username</label>
                        <input
                            type="text"
                            style={{ width: '100%', padding: '5px' }}
                            value={username}
                            onChange={(e) => setUsername(e.target.value)}
                            required
                        />
                    </div>

                    {!isLoginMode && (
                        <>
                            <div style={{ marginBottom: '10px' }}>
                                <label>First Name</label>
                                <input type="text" style={{ width: '100%', padding: '5px' }} value={firstName} onChange={(e) => setFirstName(e.target.value)} required />
                            </div>
                            <div style={{ marginBottom: '10px' }}>
                                <label>Last Name</label>
                                <input type="text" style={{ width: '100%', padding: '5px' }} value={lastName} onChange={(e) => setLastName(e.target.value)} required />
                            </div>
                            <div style={{ marginBottom: '10px' }}>
                                <label>Email</label>
                                <input type="email" style={{ width: '100%', padding: '5px' }} value={email} onChange={(e) => setEmail(e.target.value)} required />
                            </div>
                        </>
                    )}

                    <div style={{ marginBottom: '10px' }}>
                        <label>Password</label>
                        <input
                            type="password"
                            style={{ width: '100%', padding: '5px' }}
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                        />
                    </div>

                    <button type="submit" style={{ width: '100%', padding: '10px', background: 'blue', color: 'white', border: 'none' }}>
                        {isLoginMode ? 'Login' : 'Create Account'}
                    </button>
                </form>

                <div style={{ textAlign: 'center', marginTop: '15px' }}>
                    <button
                        onClick={() => { setIsLoginMode(!isLoginMode); setError(null); setSuccess(null); }}
                        style={{ background: 'none', border: 'none', color: 'blue', cursor: 'pointer', textDecoration: 'underline' }}
                    >
                        {isLoginMode ? "Need an account? Sign Up" : "Already have an account? Login"}
                    </button>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;