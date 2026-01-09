import React, { useEffect, useState } from 'react';
import { getMyTasks, updateTask } from '../services/api';

/**
 * Personal Task View.
 * Shows only tasks assigned to the current user.
 */
const MyTasks = ({ currentUser }) => {
    const [tasks, setTasks] = useState([]);

    useEffect(() => {
        loadMyTasks();
    }, [currentUser]);

    const loadMyTasks = async () => {
        try {
            const response = await getMyTasks(currentUser.username);
            setTasks(response.data);
        } catch (error) { console.error("Failed to load tasks", error); }
    };

    const handleStatusChange = async (task, newStatus) => {
        try {
            setTasks(tasks.map(t => t.id === task.id ? { ...t, status: newStatus } : t));
            await updateTask(task.id, { status: newStatus });
        } catch (error) { alert("Update failed"); loadMyTasks(); }
    };

    return (
        <div className="card shadow-sm border-0">
            <div className="card-header bg-white border-bottom">
                <h4 className="mb-0 text-primary">📝 My Assigned Tasks</h4>
            </div>
            <div className="card-body">
                {tasks.length === 0 ? <p className="text-muted">No tasks assigned to you.</p> : (
                    <table className="table table-hover align-middle">
                        <thead className="table-light">
                        <tr><th>Title</th><th>Priority</th><th>Deadline</th><th>Status</th><th>Action</th></tr>
                        </thead>
                        <tbody>
                        {tasks.map(task => (
                            <tr key={task.id}>
                                <td className="fw-bold">{task.title}</td>
                                <td>{task.priority}</td>
                                <td>{task.deadline ? new Date(task.deadline).toLocaleDateString() : '-'}</td>
                                <td><span className={`badge bg-${task.status === 'DONE' ? 'success' : 'secondary'}`}>{task.status}</span></td>
                                <td>
                                    {task.status !== 'DONE' && (
                                        <button className="btn btn-sm btn-outline-success" onClick={() => handleStatusChange(task, 'DONE')}>Mark Done ✅</button>
                                    )}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </div>
        </div>
    );
};

export default MyTasks;