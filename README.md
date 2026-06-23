# Notes Buddy

A full-stack academic note-sharing platform where students can upload, search, and download study notes categorized by college, course, semester, subject, and session.

## Tech Stack

**Backend:** Java 17, Spring Boot 3.5, Maven, PostgreSQL, JWT, S3-compatible storage (MinIO), ClamAV, Caffeine cache

**Frontend:** React 19, TypeScript, Vite, Tailwind CSS v4, React Router v7, Axios

## Features

- Email OTP verification for signup
- JWT-based stateless authentication with role-based access (user / admin)
- Upload notes (PDF) with metadata (semester, subject, topic, session, college, course)
- Virus scanning of uploaded files via ClamAV
- Search notes with search history logging
- Download notes from S3-compatible storage
- Public analytics dashboard (total notes, users, colleges, courses)
- Admin panel for managing users, notes, and content

## Project Structure

```
notes-buddy-java/
├── notes-buddy-backend-java/          # Spring Boot REST API
│   └── src/main/java/com/notesbuddy/
│       ├── config/                     # Security config, CORS
│       ├── controller/                 # Auth, Note, Search, Analytics, Admin, College, Course, User
│       ├── dto/                        # Request/response DTOs
│       ├── entity/                     # JPA entities: User, Note, College, Course, SearchLog
│       ├── exception/                  # Global exception handler
│       ├── repository/                 # Spring Data JPA repositories
│       ├── security/                   # JWT provider, authentication filter, user details
│       └── service/                    # Business logic, Storage (S3), Scanner (ClamAV), Email, OTP cache
└── notes-buddy-frontend/               # React SPA
    └── src/
        ├── components/                 # Navbar, RouteGuards, ConfirmModal
        ├── context/                    # AuthContext (JWT token management)
        ├── pages/                      # Home, Login, Signup, Dashboard, Upload, Search, MyNotes, NoteDownload, Profile, Admin
        └── services/                   # Axios client and API endpoints
```

## Prerequisites

- Java 17+
- Maven
- Node.js 20+
- PostgreSQL
- MinIO (or any S3-compatible storage)
- ClamAV (optional, for virus scanning)

## Running Locally

### Backend

1. Configure `application.properties` (or use environment variables) for database, MinIO, SMTP, ClamAV, and JWT secrets.
2. Start the backend:

```bash
cd notes-buddy-backend-java
mvn spring-boot:run
```

### Frontend

```bash
cd notes-buddy-frontend
npm install
npm run dev
```

The frontend dev server runs on `http://localhost:5173` and proxies API requests to the backend.

## API Overview

| Endpoint              | Method | Description              |
| --------------------- | ------ | ------------------------ |
| `/auth/login`         | POST   | Login                    |
| `/auth/signup`        | POST   | Register                 |
| `/auth/get-otp`       | POST   | Send OTP email           |
| `/auth/verify-otp`    | POST   | Verify OTP               |
| `/note/upload`        | POST   | Upload a note (PDF)      |
| `/note/my-notes`      | GET    | List user's notes        |
| `/note/download/{id}` | GET    | Download note PDF        |
| `/note/college-notes` | GET    | List college-wide notes  |
| `/note/{id}`          | PATCH  | Update note metadata     |
| `/note/{id}`          | DELETE | Delete a note            |
| `/search`             | GET    | Search notes             |
| `/search/history`     | GET    | Get search history       |
| `/analytics/get-analytics` | GET | Public analytics      |
| `/admin/analytics`    | GET    | Admin analytics          |
| `/college/**`         | GET    | List colleges            |
| `/course/**`          | GET    | List courses             |

## License

MIT
