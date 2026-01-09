import React, { useEffect, useState } from 'react';
import { getAllUsers, activateUser } from '../services/api';
import Navbar from '../components/Navbar';

const AdminDashboard = () => {
    const [users, setUsers] = useState([]);
    const [error, setError] = useState('');

    // Load users when component mounts
    useEffect(() => {
        fetchUsers();
    }, []);

    const fetchUsers = async () => {
        try {
            const response = await getAllUsers();
            setUsers(response.data);
        } catch (err) {
            setError("Failed to load users. Are you logged in as Admin?");
        }
    };

    const handleActivate = async (id) => {
        try {
            await activateUser(id);
            // Refresh the list to show the new status
            fetchUsers();
        } catch (err) {
            alert("Failed to activate user.");
        }
    };

    return (
        <div>
            <Navbar />
            <div className="container">
                <h2 className="mb-4">Admin Dashboard</h2>

                {error && <div className="alert alert-danger">{error}</div>}

                <div className="card shadow">
                    <div className="card-header bg-primary text-white">
                        User Management
                    </div>
                    <div className="card-body p-0">
                        <table className="table table-striped mb-0">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>Username</th>
                                <th>Email</th>
                                <th>Role</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            {users.map(user => (
                                <tr key={user.id}>
                                    <td>{user.id}</td>
                                    <td>{user.username}</td>
                                    <td>{user.email}</td>
                                    <td>
                                            <span className={`badge ${user.role === 'ADMIN' ? 'bg-danger' : 'bg-info'}`}>
                                                {user.role}
                                            </span>
                                    </td>
                                    <td>
                                        {user.active ? (
                                            <span className="badge bg-success">Active</span>
                                        ) : (
                                            <span className="badge bg-warning text-dark">Pending</span>
                                        )}
                                    </td>
                                    <td>
                                        {!user.active && (
                                            <button
                                                className="btn btn-success btn-sm"
                                                onClick={() => handleActivate(user.id)}
                                            >
                                                Approve
                                            </button>
                                        )}
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default AdminDashboard;