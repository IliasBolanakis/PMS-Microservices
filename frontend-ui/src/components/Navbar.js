import React from 'react';
import { useNavigate } from 'react-router-dom';
import { logout, getCurrentUser } from '../services/api';

const Navbar = () => {
    const navigate = useNavigate();
    const user = getCurrentUser();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <nav className="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
            <div className="container">
                <a className="navbar-brand" href="/dashboard">PMS Microservices</a>

                <div className="d-flex align-items-center">
                    {user && (
                        <span className="text-light me-3">
                            Signed in as: <strong>{user.username}</strong> ({user.role})
                        </span>
                    )}
                    <button onClick={handleLogout} className="btn btn-outline-danger btn-sm">
                        Logout
                    </button>
                </div>
            </div>
        </nav>
    );
};

export default Navbar;