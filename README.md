# Collaborative Task Manager

A full-stack, **Jira-like** microservices-based web application designed for teams to manage tasks, collaborate in real-time, and track project progress efficiently. Built with **Spring Boot** and **React**, this application features role-based security, real-time notifications, and file sharing capabilities.

## Author

* **Ilias Bolanakis** 
* **Technical University of Crete** - *Course: **COMP513***


## Features

### Core Functionality
* **User Management:** Secure registration, login, and profile management.
* **Role-Based Access Control:** Distinct roles for **Admin**, **Team Leader**, and **Member** ensuring appropriate access levels.
* **Team Collaboration:** Functionality to create teams, add members, and manage team-specific boards.
* **Kanban Board:** Visual task management allowing users to track progress through lifecycle states (To Do, In Progress, Done).
* **Task Management:** Creation of tasks with detailed priorities, deadlines, and descriptions.

### Advanced Features
* **Real-Time Notifications:** Asynchronous updates using **Server-Sent Events (SSE)**. Users receive instant alerts without page refreshes when tasks are assigned, updated, or commented on.
* **File Attachments:** Task assignees can upload binary files (PDFs, Images) directly to tasks for better context sharing.
* **Interactive Comments:** Team members can discuss specific tasks via timestamped comments.
* **Admin Dashboard:** A dedicated interface for administrators to approve new user registrations and oversee system teams.
* **Tak Progress Visualization:** Each Team can see via Pie chart its task progress.
---

## Tech Stack

### Backend (Microservices)
* **Java 17**
* **Spring Boot 3** (Web, JPA, Data MongoDB, Security, Validation)
* **Apache Maven** for dependency management
* **JSON Web Tokens (JWT)** for stateless authentication
* **Server-Sent Events (SSE)** for real-time communication

### Frontend (Client)
* **React.js** (Hooks, Functional Components)
* **Axios** for API consumption
* **Bootstrap 5** for responsive user interface design

### Infrastructure & Data
* **MySQL:** Realational DB for managing **Users**
* **MongoDB:** Non-relational DB used for managing **Teams & Tasks**
* **Docker & Docker Compose** for containerization and orchestration

---

## Architecture

This project follows a **REST API** architecture where the frontend and backend are completely decoupled.

* **User Service (Port 8080):** Manages authentication, user registration, and administrative actions.
* **Team Service (Port 8081):** Manages team creation, membership logic, and assigning leaders.
* **Task Service (Port 8082):** Manages tasks, comments, file attachments, and real-time notifications.
* **Frontend UI (Port 3000):** A Single Page Application (SPA) that consumes the REST APIs.

---

## Security Implementation

To ensure data integrity and secure access, the application implements the following measures:

* **BCrypt Hashing:** User passwords are encrypted using the BCrypt algorithm before being stored in the MongoDB database, ensuring that even if the database is compromised, passwords remain secure.
* **JWT Authentication:** The application is stateless. Upon login, the server issues a JSON Web Token (JWT). The client must attach this token to the `Authorization` header (`Bearer <token>`) for all subsequent requests to protected endpoints.
* **Role-Based Access Control:** API endpoints are secured based on user roles. For example, only Leaders can assign tasks, and only Admins can activate users.
* **Input Validation:** All incoming API requests are validated using Java Bean Validation (`@Valid`) to prevent malformed data or injection attempts.

---

## Getting Started

### Prerequisites
* [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed and running.
* No local Java or Node.js installation is required as the application runs entirely within containers.

### Installation & Running

1.  **Clone the Repository**
    ```bash
    git clone [https://github.com/IliasBolanakis/PMS-Microservices.git](https://github.com/IliasBolanakis/PMS-Microservices.git)
    cd task-manager
    ```

2.  **Create Jars**
    ```bash
    cd ~/PMS-Microservices
    
    # 1. Rebuild User Service
    cd user-service
    mvn clean package -DskipTests
    cd ..
    
    # 2. Rebuild Task Service
    cd task-service
    mvn clean package -DskipTests
    cd ..
    
    # 3. Rebuild Team Service
    cd team-service
    mvn clean package -DskipTests
    cd ..
    ```

3.  **Start the Application**
    Run the following command in the root directory (where `docker-compose.yml` is located):
    ```bash
    docker compose up -d --build
    ```
    *This command compiles the source code, builds the Docker images, and starts the services.*

4.  **Access the Application**
    * **Frontend:** Open [http://localhost:3000](http://localhost:3000) in your web browser.
    * **CHANGE THE IP IN api.js** to `localhost` since the github repository has the external ip.
    * **API Documentation (Optional):** Backend services are accessible via ports `8080`, `8081`, and `8082`. 
---

## Default Credentials

When the application starts with an empty database, a **Super Admin** account is automatically created to facilitate initial setup.

| Role | Username | Password |
| :--- | :--- | :--- |
| **Super Admin** | `admin` | `admin123` |

**Recommended Setup Steps:**
1.  Login using the **Admin** credentials above.
2.  Navigate to the **Admin Panel**.
3.  Register a new user (e.g., "leader1") in a separate browser window.
4.  Approve the new user from the Admin Panel to activate their account.

---

## Project Structure

```text
task-manager-root/
├── docker-compose.yml      # Orchestration configuration
├── README.md               # Project documentation
├── frontend-ui/            # React Frontend Application
│   ├── src/
│   ├── public/
│   └── Dockerfile
├── user-service/           # User Microservice (Spring Boot)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── team-service/           # Team Microservice (Spring Boot)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
└── task-service/           # Task Microservice (Spring Boot)
    ├── src/
    ├── pom.xml
    └── Dockerfile