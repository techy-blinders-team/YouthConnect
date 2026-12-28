# 🌟 YouthConnect  
### A Centralized Digital Platform for SK Officials of Barangay 183

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.3-brightgreen.svg)
![Angular](https://img.shields.io/badge/Angular-20.3.0-red.svg)
![Java](https://img.shields.io/badge/Java-17-orange.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)

---

## 📌 Overview

YouthConnect is a comprehensive digital platform designed to modernize the operations of Sangguniang Kabataan (SK) officials of Barangay 183. The system streamlines event management, youth profiling, concerns tracking, and administrative tasks through a secure, user-friendly interface.

---

## ✨ Key Features

- **Multi-Role Authentication** - Youth Users, SK Officials, and Administrators
- **User Approval Workflow** - SK Official approval required for new registrations
- **Email Notification System** - Automatic notifications for registrations and approvals
- **Event Management** - Create, manage, and track events with attendance
- **Youth Profiling** - Comprehensive member database with analytics
- **Concerns Management** - Submit and track youth concerns with status updates
- **Task Management** - Assign and monitor tasks for SK officials
- **Dashboard & Analytics** - Real-time statistics and visual reports
- **Notification System** - Email notifications and in-app alerts
- **Password Reset** - Secure email-based password recovery
- **Data Export** - Generate PDF and Excel reports

---

## 🛠️ Technology Stack

**Frontend:** Angular 20.3.0, TypeScript, SCSS  
**Backend:** Spring Boot 4.0.3, Java 17  
**Database:** MySQL 8.0  
**Security:** JWT Authentication, Spring Security, Rate Limiting (Bucket4j)  
**Email:** Spring Mail (Gmail SMTP)

---

## � Prerequisites

- **Java JDK 17+**
- **Node.js 18+** and npm
- **MySQL 8.0+**
- **Maven 3.8+** (or use included wrapper)
- **Gmail account** (for email notifications)

---

## 🚀 Quick Start

### 1. Clone Repository
```bash
git clone https://github.com/your-username/YouthConnect.git
cd YouthConnect
```

### 2. Setup Database
```sql
CREATE DATABASE youthconnectdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The backend creates and updates the tables when it starts. See [database changes](docs/architecture.md#database-changes) to change them.

### 3. Configure Backend
Copy the example file and fill in your own values:
```bash
cd backend/youthconnect_id
cp .env.example .env
```

> **Note:** `JWT_SECRET` signs login tokens. Use a private random value of at least 32 characters, for example from `openssl rand -base64 48`. The backend does not start without it.

> **Note:** Generate Gmail App Password at [myaccount.google.com/apppasswords](https://myaccount.google.com/apppasswords)

### 4. Start Backend
```bash
cd backend/youthconnect_id
./mvnw spring-boot:run
```
Backend runs on: `http://localhost:8080`

### 5. Start Frontend
```bash
cd frontend/youthconnect-frontend
npm install
npm start
```
Frontend runs on: `http://localhost:4200`

### 6. GitHub MCP for Claude Code (Optional)
The repo includes an `.mcp.json` that connects [Claude Code](https://claude.com/claude-code) to GitHub (repos, issues, pull requests and Actions).

1. Create a [fine-grained personal access token](https://github.com/settings/personal-access-tokens/new) limited to this repository.
2. Save it as the `YOUTHCONNECT_GITHUB_PAT` environment variable. In PowerShell:
   ```powershell
   [Environment]::SetEnvironmentVariable("YOUTHCONNECT_GITHUB_PAT", "<your-token>", "User")
   ```
3. Reopen your terminal, run `claude` in the project folder, and approve the `github` server.

> **Note:** Never put the token itself in `.mcp.json`. That file is committed to a public repo.

---

## 🔄 User Approval Workflow

1. **User registers** → Account created with "pending" status
2. **SK Officials notified** → Receive email with user details
3. **SK Official reviews** → Approve or reject with reason
4. **User notified** → Receives email about decision
5. **Approved users** → Can login and access system

---

## 📚 Documentation

- [Architecture](docs/architecture.md) - layers, project structure, database changes
- [API endpoints](docs/api.md)
- [Team workflow](docs/TEAM_WORKFLOW.md) - roles, Jira, reviews, QA and how we use Claude
- [Docker setup](docs/docker-setup.md) - run the whole site on your computer with one command
- [Staging and releases](docs/staging.md) - test the whole site with fake data, and release a version

---

## 🔒 Security Features

- JWT-based authentication with role-based access control
- BCrypt password encryption
- Rate limiting to prevent API abuse
- Secure password reset with token expiration (1 hour)
- User approval workflow for new registrations
- CORS configuration
- SQL injection prevention with JPA

---

## 🧪 Backend Tests

```bash
cd backend/youthconnect_id
./mvnw test
```
The tests use an in-memory database, so they need neither MySQL nor a `.env` file.

---

## 🚢 Production Build

### Backend
```bash
cd backend/youthconnect_id
./mvnw clean package -DskipTests
```
Output: `target/youthconnect_id-0.0.1-SNAPSHOT.jar`

### Frontend
```bash
cd frontend/youthconnect-frontend
npm run build
```
Output: `dist/` directory

---

## 👥 Development Team

- **Marc Veslino** - Project Manager/Developer
- **Edriane Piadozo** - Technical Lead/Developer
- **Kirby Consultado** - UI/UX Designer/Developer
- **Kevin** - QA Engineer/Developer

**Contributor:** Michale Mosquito

How we work: [team workflow](docs/TEAM_WORKFLOW.md)

---
