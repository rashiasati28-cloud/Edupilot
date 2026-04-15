# EduPilot - Study Planner

## Folder Structure
- `backend/`: Spring Boot REST API (Controller/Service/Repository layering)
- `frontend/`: Responsive HTML/CSS/JS dashboard
- `database-schema.sql`: PostgreSQL schema + sample data

## Core Features Implemented
- JWT auth with email/password and Google login endpoint
- Role-based system (`ADMIN`, `TEACHER`, `STUDENT`)
- Dashboard with role-specific messaging
- Task management (add, edit, delete, complete, priority, deadline)
- Notes module
- Smart study suggestion algorithm
- Progress analytics with Chart.js
- Google Calendar event sync endpoint

## API Endpoints
### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/google`

### Tasks
- `GET /api/tasks/user/{userId}`
- `POST /api/tasks/creator/{creatorId}`
- `PUT /api/tasks/{taskId}`
- `PATCH /api/tasks/{taskId}/complete?value=true`
- `DELETE /api/tasks/{taskId}`
- `POST /api/tasks/{taskId}/sync-google` (header `X-Google-Token`)

### Notes
- `GET /api/notes/user/{userId}`
- `POST /api/notes/user/{userId}`

### Planner
- `GET /api/planner/suggestions/{userId}`

### Admin
- `GET /api/admin/users`
- `GET /api/admin/subjects`
- `POST /api/admin/subjects`

### Timetable
- `GET /api/timetable/student/{studentId}`
- `POST /api/timetable`

### Reminders
- `GET /api/reminders/upcoming/{userId}`

## Setup & Run
1. Create database:
   - `CREATE DATABASE edupilot;`
2. Import schema:
   - `psql -U postgres -d edupilot -f database-schema.sql`
3. Backend run:
   - `cd backend`
   - `mvn spring-boot:run`
4. Frontend run:
   - Open `frontend/index.html` through a static server.
5. Sample users (`password123`):
   - `admin@edupilot.com`
   - `teacher@edupilot.com`
   - `student@edupilot.com`
