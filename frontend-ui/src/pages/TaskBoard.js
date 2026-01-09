import React, { useEffect, useState } from 'react';
import { createTask, getTasksByTeam, updateTask, addComment, uploadTaskAttachment } from '../services/api';

const TaskBoard = ({ team, currentUser, onBack }) => {
    const [tasks, setTasks] = useState([]);

    // Form States
    const [newTaskTitle, setNewTaskTitle] = useState('');
    const [newTaskDesc, setNewTaskDesc] = useState('');
    const [newTaskPriority, setNewTaskPriority] = useState('MEDIUM');
    const [newTaskDeadline, setNewTaskDeadline] = useState('');
    const [newTaskAssignee, setNewTaskAssignee] = useState('');

    // UI States
    const [commentInputs, setCommentInputs] = useState({});
    const [expandedComments, setExpandedComments] = useState({});

    useEffect(() => {
        if (team?.id) {
            loadTasks();
            setNewTaskAssignee(currentUser.username);
        }
    }, [team]);

    const loadTasks = async () => {
        try {
            const response = await getTasksByTeam(team.id);
            setTasks(response.data);
        } catch (error) { console.error("Failed to load tasks", error); }
    };

    const handleCreateTask = async (e) => {
        e.preventDefault();
        try {
            const payload = {
                title: newTaskTitle,
                description: newTaskDesc,
                status: "TO_DO",
                priority: newTaskPriority,
                deadline: newTaskDeadline ? new Date(newTaskDeadline).toISOString() : null,
                teamId: team.id,
                author: currentUser.username,
                assignedTo: newTaskAssignee || currentUser.username
            };
            await createTask(payload);
            setNewTaskTitle(''); setNewTaskDesc(''); setNewTaskPriority('MEDIUM'); setNewTaskDeadline('');
            setNewTaskAssignee(currentUser.username);
            loadTasks();
        } catch (error) { alert("Failed to create task"); }
    };

    const moveTask = async (task, newStatus) => {
        try {
            const updatedTasks = tasks.map(t => t.id === task.id ? { ...t, status: newStatus } : t);
            setTasks(updatedTasks);
            await updateTask(task.id, { status: newStatus });
        } catch (error) { loadTasks(); }
    };

    const handleAddComment = async (taskId) => {
        const text = commentInputs[taskId];
        if (!text || !text.trim()) return;
        try {
            await addComment(taskId, { author: currentUser.username, text: text });
            setCommentInputs({ ...commentInputs, [taskId]: '' });
            loadTasks();
        } catch (error) { alert("Failed to post comment"); }
    };

    const handleFileUpload = async (e, taskId) => {
        const file = e.target.files[0];
        if (!file) return;

        if (file.size > 5 * 1024 * 1024) { // 5MB limit
            alert("File is too large (Max 5MB)");
            return;
        }

        try {
            // We pass the username so the backend knows who uploaded it (for notifications)
            await uploadTaskAttachment(taskId, file, currentUser.username);
            alert("File uploaded successfully!");
            loadTasks();
        } catch (error) {
            alert("Upload failed. Check console.");
            console.error(error);
        }
    };

    // --- Helper to Download/View File ---
    const downloadFile = (attachment) => {
        try {
            // Convert Base64 string to a Blob
            const byteCharacters = atob(attachment.data);
            const byteNumbers = new Array(byteCharacters.length);
            for (let i = 0; i < byteCharacters.length; i++) {
                byteNumbers[i] = byteCharacters.charCodeAt(i);
            }
            const byteArray = new Uint8Array(byteNumbers);
            const blob = new Blob([byteArray], { type: attachment.fileType });

            // Create a temporary URL for the Blob
            const url = window.URL.createObjectURL(blob);

            // Create a hidden link and click it to trigger download/open
            const link = document.createElement('a');
            link.href = url;
            link.download = attachment.fileName; // Sets the filename for download
            document.body.appendChild(link);
            link.click();

            // Cleanup
            document.body.removeChild(link);
            window.URL.revokeObjectURL(url);
        } catch (e) {
            console.error("Download failed", e);
            alert("Could not open file.");
        }
    };

    const renderTaskCard = (task) => {
        // PERMISSION LOGIC
        const isAssignee = currentUser.username === task.assignedTo;
        const isLeader = currentUser.username === team.leader;

        // Status Edit: Assignee OR Leader can change status
        const canEditStatus = isAssignee || isLeader;

        return (
            <div key={task.id} className="card mb-3 shadow-sm border-0">
                <div className="card-body p-3">
                    <div className="d-flex justify-content-between align-items-start mb-2">
                        <h6 className="card-title mb-0 text-dark fw-bold">{task.title}</h6>
                        <span className={`badge bg-${task.priority === 'HIGH' ? 'danger' : 'secondary'}`}>{task.priority}</span>
                    </div>

                    {task.description && <p className="card-text small text-muted mb-2 text-truncate">{task.description}</p>}

                    <div className="text-muted small mb-2">
                        <div className="d-flex align-items-center gap-1">
                            <span>👤</span><span className={isAssignee ? "text-primary fw-bold" : ""}>{task.assignedTo}</span>
                        </div>
                        {task.deadline && <div className={new Date(task.deadline) < new Date() ? "text-danger fw-bold" : ""}>📅 {new Date(task.deadline).toLocaleDateString()}</div>}
                    </div>

                    {/* --- ATTACHMENTS LIST (Visible to Everyone) --- */}
                    {task.attachments && task.attachments.length > 0 && (
                        <div className="mb-3 bg-light p-2 rounded border">
                            <h6 className="small text-muted mb-2">📎 Attached Files:</h6>
                            <ul className="list-unstyled mb-0">
                                {task.attachments.map((file, idx) => (
                                    <li key={idx} className="small d-flex align-items-center gap-2 mb-1">
                                        <span className="badge bg-secondary" style={{fontSize: '0.6rem'}}>{file.fileType?.split('/')[1] || 'FILE'}</span>
                                        {/* THE LINK to open/download */}
                                        <a href="#" onClick={(e) => { e.preventDefault(); downloadFile(file); }} className="text-decoration-none fw-bold text-dark text-truncate" style={{maxWidth: '150px'}} title={file.fileName}>
                                            {file.fileName}
                                        </a>
                                        {file.uploadedBy && <span className="text-muted fst-italic" style={{fontSize: '0.7rem'}}>(by {file.uploadedBy})</span>}
                                    </li>
                                ))}
                            </ul>
                        </div>
                    )}

                    {/* --- UPLOAD BUTTON (STRICTLY ASSIGNEE ONLY) --- */}
                    {/* Requirement: Only the person assigned the task can upload */}
                    {isAssignee && (
                        <div className="mb-3">
                            <label className="btn btn-sm btn-outline-primary w-100" style={{cursor: 'pointer'}}>
                                📤 Upload File
                                <input type="file" hidden onChange={(e) => handleFileUpload(e, task.id)} />
                            </label>
                        </div>
                    )}

                    {/* STATUS BUTTONS (Assignee OR Leader) */}
                    {canEditStatus && (
                        <div className="mt-2 btn-group btn-group-sm w-100">
                            {task.status !== 'TO_DO' && <button className="btn btn-outline-secondary" onClick={() => moveTask(task, 'TO_DO')}>⬅ To Do</button>}
                            {task.status !== 'IN_PROGRESS' && <button className="btn btn-outline-primary" onClick={() => moveTask(task, 'IN_PROGRESS')}>In Prog</button>}
                            {task.status !== 'DONE' && <button className="btn btn-outline-success" onClick={() => moveTask(task, 'DONE')}>Done ✅</button>}
                        </div>
                    )}

                    {/* COMMENTS */}
                    <div className="mt-3 pt-2 border-top">
                        <button className="btn btn-link btn-sm p-0 text-decoration-none" onClick={() => setExpandedComments({ ...expandedComments, [task.id]: !expandedComments[task.id] })}>
                            💬 {task.comments?.length || 0} Comments {expandedComments[task.id] ? '▲' : '▼'}
                        </button>
                        {expandedComments[task.id] && (
                            <div className="mt-2 bg-light p-2 rounded">
                                <div style={{ maxHeight: '150px', overflowY: 'auto' }} className="mb-2">
                                    {task.comments?.map((c, idx) => (
                                        <div key={idx} className="mb-2 border-bottom pb-1 bg-white p-2 rounded shadow-sm">
                                            <div className="d-flex justify-content-between align-items-center mb-1">
                                                <strong className="text-primary" style={{ fontSize: '0.75rem' }}>{c.author}</strong>
                                                <small className="text-muted" style={{ fontSize: '0.65rem' }}>{c.timestamp ? new Date(c.timestamp).toLocaleString() : 'Just now'}</small>
                                            </div>
                                            <div className="small text-dark text-break">{c.text}</div>
                                        </div>
                                    ))}
                                </div>
                                <div className="input-group input-group-sm">
                                    <input type="text" className="form-control" placeholder="Write a comment..." value={commentInputs[task.id] || ''} onChange={(e) => setCommentInputs({ ...commentInputs, [task.id]: e.target.value })} />
                                    <button className="btn btn-primary" onClick={() => handleAddComment(task.id)}>Post</button>
                                </div>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        );
    };

    return (
        <div className="container mt-4">
            <div className="d-flex justify-content-between align-items-center mb-4"><button onClick={onBack} className="btn btn-outline-secondary">⬅ Dashboard</button><h2 className="mb-0 text-primary">{team.name} Board</h2></div>
            {team.leader === currentUser.username && (
                <div className="card shadow-sm mb-4 p-3 border-0">
                    <h5 className="card-title mb-3">✨ Create Task & Assign</h5>
                    <form onSubmit={handleCreateTask} className="row g-2 align-items-end">
                        <div className="col-md-3"><label className="form-label small text-muted">Title</label><input type="text" className="form-control" placeholder="Title" value={newTaskTitle} onChange={e => setNewTaskTitle(e.target.value)} required /></div>
                        <div className="col-md-3"><label className="form-label small text-muted">Description</label><input type="text" className="form-control" placeholder="Details..." value={newTaskDesc} onChange={e => setNewTaskDesc(e.target.value)} /></div>
                        <div className="col-md-2"><label className="form-label small text-muted">Assign To</label><select className="form-select" value={newTaskAssignee} onChange={e => setNewTaskAssignee(e.target.value)}>{team.members?.map(m => <option key={m} value={m}>{m} {m === currentUser.username ? '(Me)' : ''}</option>)}</select></div>
                        <div className="col-md-2"><label className="form-label small text-muted">Priority</label><select className="form-select" value={newTaskPriority} onChange={e => setNewTaskPriority(e.target.value)}><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option></select></div>
                        <div className="col-md-2"><label className="form-label small text-muted">Deadline</label><input type="datetime-local" className="form-control" value={newTaskDeadline} onChange={e => setNewTaskDeadline(e.target.value)} /></div>
                        <div className="col-12 mt-2"><button className="btn btn-primary w-100">Create Task</button></div>
                    </form>
                </div>
            )}
            <div className="row g-4">
                <div className="col-md-4"><div className="p-3 bg-white rounded shadow-sm h-100 border-top border-4 border-secondary"><h5 className="mb-3 text-secondary">To Do</h5>{tasks.filter(t => t.status === 'TO_DO').map(renderTaskCard)}</div></div>
                <div className="col-md-4"><div className="p-3 bg-white rounded shadow-sm h-100 border-top border-4 border-primary"><h5 className="mb-3 text-primary">In Progress</h5>{tasks.filter(t => t.status === 'IN_PROGRESS').map(renderTaskCard)}</div></div>
                <div className="col-md-4"><div className="p-3 bg-white rounded shadow-sm h-100 border-top border-4 border-success"><h5 className="mb-3 text-success">Done</h5>{tasks.filter(t => t.status === 'DONE').map(renderTaskCard)}</div></div>
            </div>
        </div>
    );
};

export default TaskBoard;