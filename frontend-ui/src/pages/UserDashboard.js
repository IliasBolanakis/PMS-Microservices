import React, { useEffect, useState } from 'react';
import TaskBoard from './TaskBoard';
import MyTasks from './MyTasks';
import {
    getAllUsers, getAllTeams, createTeam, addTeamMember, deleteTeam, getMyTasks, activateUser,
    getNotifications, markNotificationRead // <--- New Imports
} from '../services/api';

const UserDashboard = ({ user, onLogout }) => {
    const [activeTab, setActiveTab] = useState('DASHBOARD');
    const [users, setUsers] = useState([]);
    const [teams, setTeams] = useState([]);
    const [myTasks, setMyTasks] = useState([]);
    const [notifications, setNotifications] = useState([]); // <--- Notification State
    const [showNotifDropdown, setShowNotifDropdown] = useState(false);

    const [selectedTeam, setSelectedTeam] = useState(null);
    const [newTeamName, setNewTeamName] = useState('');
    const [newTeamDesc, setNewTeamDesc] = useState('');
    const [selectedLeader, setSelectedLeader] = useState('');
    const [memberInputs, setMemberInputs] = useState({});

    useEffect(() => {
        if (user) {
            // 1. Initial Data Load (Synchronous)
            fetchData();

            // 2. REAL-TIME NOTIFICATIONS (Asynchronous Bonus)
            // Opens a persistent connection to the backend stream
            const eventSource = new EventSource(`http://localhost:8082/api/notifications/stream?username=${user.username}`);

            // Listen for events named "notification"
            eventSource.addEventListener("notification", (event) => {
                const newNote = JSON.parse(event.data);

                // Update state immediately without refreshing
                setNotifications(prev => [newNote, ...prev]);

                // Optional: Play sound or show alert
                console.log("Real-time update received:", newNote.message);
            });

            eventSource.onerror = () => {
                // Handle connection errors (or page navigation) by closing cleanly
                eventSource.close();
            };

            // Cleanup: Close connection when component unmounts
            return () => {
                eventSource.close();
            };
        }
    }, [user]);

    const fetchData = async () => {
        try {
            if (user.role === 'ADMIN') {
                const uRes = await getAllUsers();
                setUsers(uRes.data);
            }
            const usernameParam = user.role === 'ADMIN' ? null : user.username;
            const tRes = await getAllTeams(usernameParam);
            setTeams(tRes.data);

            const tasksRes = await getMyTasks(user.username);
            setMyTasks(tasksRes.data);

            // Fetch Notifications
            loadNotifications();
        } catch (error) { console.error("Data Load Error", error); }
    };

    const loadNotifications = async () => {
        try {
            const res = await getNotifications(user.username);
            setNotifications(res.data);
        } catch (e) { console.error("Failed to load notifications"); }
    };

    const handleReadNotification = async (id) => {
        await markNotificationRead(id);
        loadNotifications(); // Refresh list
    };

    // --- Helpers ---
    const unreadCount = notifications.filter(n => !n.read).length; // Backend field is 'read' (boolean)

    const stats = {
        totalTeams: teams.length,
        myPendingTasks: myTasks.filter(t => t.status !== 'DONE').length,
        completedTasks: myTasks.filter(t => t.status === 'DONE').length
    };

    // --- Handlers (Existing) ---
    const handleCreateTeam = async (e) => {
        e.preventDefault();
        try {
            await createTeam({ name: newTeamName, description: newTeamDesc, leader: selectedLeader || user.username });
            setNewTeamName(''); setNewTeamDesc(''); setSelectedLeader(''); fetchData();
        } catch (e) { alert("Failed"); }
    };

    const handleDeleteTeam = async (id) => { if(window.confirm("Delete?")) { await deleteTeam(id); fetchData(); } };

    const handleAddMember = async (teamId) => {
        const usernameToAdd = memberInputs[teamId];
        if (!usernameToAdd) return;
        try {
            await addTeamMember(teamId, usernameToAdd);
            alert(`User '${usernameToAdd}' added!`);
            setMemberInputs({ ...memberInputs, [teamId]: '' });
            fetchData();
        } catch (error) { alert("Failed to add member."); }
    };

    const handleActivateUser = async (id) => { await activateUser(id); fetchData(); };

    // --- Render Views (Same as before) ---
    const renderDashboard = () => (
        <div className="row g-4">
            <div className="col-md-4"><div className="card p-3 text-center border-0 shadow-sm"><h3 className="text-primary">{stats.totalTeams}</h3><p className="text-muted">Active Teams</p></div></div>
            <div className="col-md-4"><div className="card p-3 text-center border-0 shadow-sm"><h3 className="text-warning">{stats.myPendingTasks}</h3><p className="text-muted">My Pending Tasks</p></div></div>
            <div className="col-md-4"><div className="card p-3 text-center border-0 shadow-sm"><h3 className="text-success">{stats.completedTasks}</h3><p className="text-muted">Tasks Completed</p></div></div>
        </div>
    );

    const renderTeams = () => (
        <div className="row">
            {user.role === 'ADMIN' && (
                <div className="col-12 mb-4"><div className="card p-3 shadow-sm border-0 bg-light"><h6 className="mb-3">🚀 Create New Team</h6><form onSubmit={handleCreateTeam} className="d-flex flex-column gap-2"><input className="form-control" placeholder="Name" value={newTeamName} onChange={e=>setNewTeamName(e.target.value)} required /><textarea className="form-control" placeholder="Description" value={newTeamDesc} onChange={e=>setNewTeamDesc(e.target.value)} rows="1" /><select className="form-select" value={selectedLeader} onChange={e=>setSelectedLeader(e.target.value)} required><option value="">Select Leader</option>{users.map(u=><option key={u.id} value={u.username}>{u.username}</option>)}</select><button className="btn btn-primary">Create</button></form></div></div>
            )}
            {teams.map(team => (
                <div key={team.id} className="col-md-4 mb-4">
                    <div className="card shadow-sm h-100 border-0">
                        <div className="card-header bg-white d-flex justify-content-between align-items-center"><span className="fw-bold text-primary">{team.name}</span>{user.role === 'ADMIN' && <button className="btn btn-sm btn-outline-danger" onClick={()=>handleDeleteTeam(team.id)}>🗑</button>}</div>
                        <div className="card-body">
                            <small className="text-muted">{team.description}</small>
                            <div className="mt-2 text-muted small">Leader: {team.leader}</div>
                            <h6 className="mt-2 text-muted small">Members:</h6>
                            <ul className="list-group list-group-flush mb-3">{team.members?.map((m,i)=><li key={i} className="list-group-item p-1 small">{m}</li>)}</ul>
                            {team.leader === user.username && (
                                <div className="input-group input-group-sm mb-3">
                                    <input type="text" className="form-control" placeholder="Add Member" value={memberInputs[team.id]||''} onChange={e=>setMemberInputs({...memberInputs,[team.id]:e.target.value})}/>
                                    <button className="btn btn-outline-secondary" onClick={()=>handleAddMember(team.id)}>+</button>
                                </div>
                            )}
                            <button className="btn btn-primary w-100" onClick={() => setSelectedTeam(team)}>Open Board</button>
                        </div>
                    </div>
                </div>
            ))}
        </div>
    );

    if (selectedTeam) return <TaskBoard team={selectedTeam} currentUser={user} onBack={() => { setSelectedTeam(null); fetchData(); }} />;
    if (!user) return <div className="p-5">Loading...</div>;

    return (
        <div className="container mt-4">
            {/* --- HEADER WITH NOTIFICATIONS --- */}
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="fw-bold">Welcome, {user.name || user.username}</h2>
                <div className="d-flex align-items-center gap-3">
                    {/* NOTIFICATION BELL */}
                    <div className="position-relative">
                        <button className="btn btn-light border position-relative" onClick={() => setShowNotifDropdown(!showNotifDropdown)}>
                            🔔
                            {unreadCount > 0 && <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">{unreadCount}</span>}
                        </button>

                        {/* DROPDOWN */}
                        {showNotifDropdown && (
                            <div className="position-absolute end-0 mt-2 bg-white shadow rounded border p-2" style={{ width: '300px', zIndex: 1000 }}>
                                <h6 className="border-bottom pb-2">Notifications</h6>
                                <div style={{ maxHeight: '250px', overflowY: 'auto' }}>
                                    {notifications.length === 0 ? <small className="text-muted">No notifications</small> :
                                        notifications.map(n => (
                                            <div key={n.id} className={`p-2 mb-1 rounded small ${n.read ? 'bg-light text-muted' : 'bg-white border border-primary'}`} style={{cursor: 'pointer'}} onClick={() => handleReadNotification(n.id)}>
                                                <div>{n.message}</div>
                                                <div style={{fontSize: '0.7rem'}} className="text-end mt-1">{new Date(n.timestamp).toLocaleTimeString()}</div>
                                            </div>
                                        ))
                                    }
                                </div>
                            </div>
                        )}
                    </div>

                    <button onClick={onLogout} className="btn btn-outline-danger">Logout</button>
                </div>
            </div>

            {/* TABS */}
            <ul className="nav nav-pills mb-4">
                <li className="nav-item"><button className={`nav-link ${activeTab === 'DASHBOARD' ? 'active' : ''}`} onClick={() => setActiveTab('DASHBOARD')}>📊 Dashboard</button></li>
                <li className="nav-item"><button className={`nav-link ${activeTab === 'TEAMS' ? 'active' : ''}`} onClick={() => setActiveTab('TEAMS')}>👥 Teams</button></li>
                <li className="nav-item"><button className={`nav-link ${activeTab === 'TASKS' ? 'active' : ''}`} onClick={() => setActiveTab('TASKS')}>✅ My Tasks</button></li>
                {user.role === 'ADMIN' && <li className="nav-item"><button className={`nav-link ${activeTab === 'ADMIN' ? 'active' : ''}`} onClick={() => setActiveTab('ADMIN')}>👑 Admin</button></li>}
            </ul>

            {activeTab === 'DASHBOARD' && renderDashboard()}
            {activeTab === 'TEAMS' && renderTeams()}
            {activeTab === 'TASKS' && <MyTasks currentUser={user} />}
            {activeTab === 'ADMIN' && (
                <div className="card shadow mb-5 border-warning"><div className="card-header bg-warning text-dark"><h4 className="mb-0">👑 Admin Panel</h4></div><div className="card-body"><table className="table table-hover"><thead><tr><th>Username</th><th>Role</th><th>Status</th><th>Action</th></tr></thead><tbody>{users.map(u => (<tr key={u.id}><td>{u.username}</td><td>{u.role}</td><td>{u.active ? <span className="badge bg-success">Active</span> : <span className="badge bg-danger">Pending</span>}</td><td>{!u.active && <button className="btn btn-sm btn-success" onClick={() => handleActivateUser(u.id)}>✅ Approve</button>}</td></tr>))}</tbody></table></div></div>
            )}
        </div>
    );
};

export default UserDashboard;