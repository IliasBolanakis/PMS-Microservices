import React, { useState, useEffect } from 'react';
import LoginPage from './pages/LoginPage';
import UserDashboard from './pages/UserDashboard';
import { getCurrentUser, logout } from './services/api';

const App = () => {
    const [user, setUser] = useState(null);

    // 1. Load user from LocalStorage when app starts
    useEffect(() => {
        const loggedInUser = getCurrentUser();
        if (loggedInUser) {
            setUser(loggedInUser);
        }
    }, []);

    // 2. This function is passed down to LoginPage
    const handleLogin = (userData) => {
        setUser(userData);
    };

    const handleLogout = () => {
        logout();
        setUser(null);
    };

    return (
        <div className="App">
            {!user ? (
                // FIX: Use LoginPage, which now handles both Login AND Register
                <LoginPage onLogin={handleLogin} />
            ) : (
                <UserDashboard user={user} onLogout={handleLogout} />
            )}
        </div>
    );
};

export default App;