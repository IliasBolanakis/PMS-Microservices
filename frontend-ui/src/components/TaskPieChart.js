import React, { useEffect, useState } from 'react';
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from 'chart.js';
import { Pie } from 'react-chartjs-2';
import axios from 'axios';
import {SERVER_IP} from "../services/api";

// Register specific Chart.js components to reduce bundle size
ChartJS.register(ArcElement, Tooltip, Legend);

const TaskPieChart = ({ teamId }) => {
    const [chartData, setChartData] = useState(null);

    useEffect(() => {
        const fetchStats = async () => {
            try {
                // IMPORTANT: Ensure this URL matches your Task Service location
                const token = localStorage.getItem("jwt_token");
                const response = await axios.get(`http://${SERVER_IP}:8082/api/tasks/stats/${teamId}`, {
                    headers: { Authorization: `Bearer ${token}` }
                });

                const stats = response.data;

                setChartData({
                    labels: ['To Do', 'In Progress', 'Done'],
                    datasets: [
                        {
                            label: '# of Tasks',
                            data: [stats.TO_DO, stats.IN_PROGRESS, stats.DONE],
                            backgroundColor: [
                                'rgba(255, 99, 132, 0.6)',  // Red
                                'rgba(54, 162, 235, 0.6)',  // Blue
                                'rgba(75, 192, 192, 0.6)',  // Teal
                            ],
                            borderColor: [
                                'rgba(255, 99, 132, 1)',
                                'rgba(54, 162, 235, 1)',
                                'rgba(75, 192, 192, 1)',
                            ],
                            borderWidth: 1,
                        },
                    ],
                });
            } catch (error) {
                console.error("Error loading chart data:", error);
            }
        };

        if (teamId) {
            fetchStats();
        }
    }, [teamId]);

    if (!chartData) return <div className="text-center p-3">Loading Chart...</div>;

    // Check if there is no data at all
    const totalTasks = chartData.datasets[0].data.reduce((a, b) => a + b, 0);
    if (totalTasks === 0) return <div className="text-center text-muted p-3">No tasks created yet.</div>;

    return (
        <div style={{ maxWidth: '250px', margin: '0 auto' }}>
            <h6 className="text-center mb-2">Project Status</h6>
            <Pie data={chartData} />
        </div>
    );
};

export default TaskPieChart;