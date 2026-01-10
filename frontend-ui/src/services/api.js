import axios from 'axios';

// --- Configuration ---
export const SERVER_IP = "http://34.140.231.32"; // External IP is 34.140.231.32

// CRITICAL FIX: Added "/api" because Java Controller has @RequestMapping("/api/users")
const USER_API_URL = `${SERVER_IP}:8080/api/users`;
const TEAM_API_URL = `${SERVER_IP}:8081/api/teams`;
const TASK_API_URL = `${SERVER_IP}:8082/api/tasks`;


// Helper to get the JWT token from browser storage
const getAuthHeader = () => {
    const user = JSON.parse(localStorage.getItem('user'));
    if (user && user.token) {
        return { Authorization: `Bearer ${user.token}` };
    }
    return {};
};

// ==========================================
//  1. USER SERVICE (Port 8080)
// ==========================================

export const loginUser = async (credentials) => {
    const response = await axios.post(`${USER_API_URL}/login`, credentials);
    if (response.data.token) {
        localStorage.setItem('user', JSON.stringify(response.data));
    }
    return response.data;
};

export const registerUser = (userData) => {
    return axios.post(`${USER_API_URL}/register`, userData);
};

export const getAllUsers = () => {
    return axios.get(`${USER_API_URL}/all`, { headers: getAuthHeader() });
};

export const activateUser = (userId) => {
    return axios.put(`${USER_API_URL}/${userId}/activate`, {}, { headers: getAuthHeader() });
};

export const logout = () => {
    localStorage.removeItem('user');
};

export const getCurrentUser = () => {
    return JSON.parse(localStorage.getItem('user'));
};

// ==========================================
//  2. TEAM SERVICE (Port 8081)
// ==========================================

export const createTeam = (teamData) => {
    return axios.post(TEAM_API_URL, teamData, { headers: getAuthHeader() });
};

export const getAllTeams = (username) => {
    // Logic: If username is null/undefined (Admin), fetch ALL teams.
    // If username exists (Member), fetch filtered list.
    const url = username ? `${TEAM_API_URL}?username=${username}` : TEAM_API_URL;
    return axios.get(url, { headers: getAuthHeader() });
};

export const getTeamById = (id) => {
    return axios.get(`${TEAM_API_URL}/${id}`, { headers: getAuthHeader() });
};

export const addTeamMember = (teamId, username) => {
    return axios.post(`${TEAM_API_URL}/${teamId}/members`, { username }, { headers: getAuthHeader() });
};

// Ensure this function is present and exported!
export const deleteTeam = (teamId) => {
    return axios.delete(`${TEAM_API_URL}/${teamId}`, { headers: getAuthHeader() });
};

// ==========================================
//  3. TASK SERVICE (Port 8082)
// ==========================================

export const createTask = (taskData) => {
    return axios.post(TASK_API_URL, taskData, { headers: getAuthHeader() });
};

export const getTasksByTeam = (teamId) => {
    return axios.get(`${TASK_API_URL}?teamId=${teamId}`, { headers: getAuthHeader() });
};

export const getMyTasks = (username) => {
    return axios.get(`${TASK_API_URL}/assigned?username=${username}`, { headers: getAuthHeader() });
};

export const updateTask = (taskId, taskData) => {
    return axios.put(`${TASK_API_URL}/${taskId}`, taskData, { headers: getAuthHeader() });
};

export const addComment = (taskId, commentData) => {
    return axios.post(`${TASK_API_URL}/${taskId}/comments`, commentData, { headers: getAuthHeader() });
};

/**
 * Uploads a file to a specific task.
 * @param {string} taskId - The ID of the task.
 * @param {File} file - The file object from the input.
 * @param {string} username - The user performing the upload (for notifications).
 */
export const uploadTaskAttachment = (taskId, file, username) => {
    const formData = new FormData();
    formData.append("file", file);

    // We pass the username as a query parameter so the backend knows who to exclude from notifications
    return axios.post(`${TASK_API_URL}/${taskId}/attachments?username=${username}`, formData, { headers: getAuthHeader() });
};

// Notification Service
const NOTIFICATION_API_URL = `${SERVER_IP}:8082/api/notifications`;

export const getNotifications = (username) => {
    return axios.get(`${NOTIFICATION_API_URL}?username=${username}`, { headers: getAuthHeader() });
};

export const markNotificationRead = (id) => {
    return axios.put(`${NOTIFICATION_API_URL}/${id}/read`, {}, { headers: getAuthHeader() });
};