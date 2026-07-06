# Sriram College — Student Attendance Management System

A full-stack attendance system where students **log in** and mark their own
attendance. **Each student — and each device — may enrol only once.**

- **Frontend:** Next.js (JavaScript, App Router) — `app/`, `lib/`
- **Backend:** Java + Spring Boot REST API with JWT login — `backend/`
- **Database:** H2 (file-based, created automatically — nothing to install)

> Why the frontend is JavaScript: Next.js is a JavaScript/TypeScript framework
> and cannot be written in Java. The **Java** part is the Spring Boot backend the
> frontend talks to over HTTP.

---

## What it does

- **Register / Login** (`/login`) — a student registers once with roll number +
  password, then logs in. Passwords are BCrypt-hashed; sessions use a JWT.
- **Mark attendance** (`/`) — a logged-in student marks present with one click.
  Blocked if **that student already marked** *or* **that device already marked**.
- **Admin** (`/admin`) — an administrator logs in and sees the live list of
  everyone present, with a count and **Export CSV**.

Default admin account (seeded on first backend startup):
**roll number `admin`, password `admin123`** — change these in
`backend/src/main/resources/application.properties` before real use.

---

## Prerequisites

| Tool | Needed for | Status on this machine | Get it |
|------|-----------|------------------------|--------|
| **JDK 17+** | backend | ✅ installed (17.0.2) | already present |
| **`JAVA_HOME`** | backend | ✅ fixed → `D:\Program Files\Java\jdk-17.0.2` | done — open a NEW terminal |
| **Maven 3.9+** | build backend | ❌ NOT installed | `winget install Apache.Maven` then reopen terminal |
| **Node.js 18+** | frontend | ❌ only old Node 6 present | install LTS from https://nodejs.org, reopen terminal |

After installing Maven and Node, open a **fresh** terminal so `mvn`, `node`, and
`npm` are on PATH, and so the corrected `JAVA_HOME` takes effect. Verify:

```bash
java -version   # 17.x
mvn -version    # 3.9.x, and "Java version: 17"
node --version  # v18+ or newer
```

---

## Run it (two terminals)

### 1) Backend — Java / Spring Boot (port 8080)

```bash
cd "D:\sriram-college-attendance\backend"
mvn spring-boot:run
```

Leave it running. It creates the H2 database under `backend/data/` and seeds the
admin account on first start.

### 2) Frontend — Next.js (port 3000)

```bash
cd "D:\sriram-college-attendance"
npm install      # first time only
npm run dev
```

Open **http://localhost:3000**. Register a student, log in, and mark attendance.
For the admin table, log out and log in as `admin` / `admin123`, then open
**http://localhost:3000/admin**.

> The frontend calls the backend at `http://localhost:8080` by default. To change
> it, copy `.env.local.example` to `.env.local` and set `NEXT_PUBLIC_API_URL`.

---

## API (backend)

| Method | Path | Auth | Purpose |
|--------|------|------|---------|
| POST | `/api/auth/register` | — | create a student account, returns JWT |
| POST | `/api/auth/login` | — | log in, returns JWT |
| GET  | `/api/auth/me` | student | current account |
| POST | `/api/attendance/mark` | student | mark present (once per student & device) |
| GET  | `/api/attendance/status` | student | has this student marked? |
| GET  | `/api/attendance/all` | **admin** | list all records |

H2 web console (dev): http://localhost:8080/h2-console — JDBC URL
`jdbc:h2:file:./data/attendancedb`, user `sa`, empty password.

---

## The "once per student & per device" rule — and its limits

Enforced authoritatively **on the server**:

1. **Once per student** — a student account can have only one attendance row.
   This is the strong guarantee: even a new device won't let the same account
   mark twice.
2. **Once per device** — a random device id (stored in the browser's
   `localStorage`) may be used only once. This stops one device being shared to
   mark many students.

Device ids live in browser storage, so a determined user could clear it or use
another browser/device — the **per-student** rule is what makes duplicates
impossible in practice. For even stronger control, restrict to campus Wi-Fi/IP.

---

## Project structure

```
sriram-college-attendance/
├─ app/                         # Next.js frontend
│  ├─ layout.js  providers.js  Nav.js
│  ├─ page.js                   # mark attendance (requires login)
│  ├─ login/page.js             # register + login
│  ├─ admin/page.js             # admin records + CSV export
│  └─ globals.css
├─ lib/api.js                   # backend fetch helper + JWT + device id
├─ package.json  next.config.mjs  .env.local.example
└─ backend/                     # Java Spring Boot API
   ├─ pom.xml
   └─ src/main/
      ├─ resources/application.properties
      └─ java/edu/sriram/attendance/
         ├─ AttendanceApplication.java
         ├─ model/      (Student, Attendance, Role)
         ├─ repo/       (StudentRepository, AttendanceRepository)
         ├─ dto/Dtos.java
         ├─ security/   (JWT service/filter, SecurityConfig, UserDetails)
         ├─ service/    (AuthService, AttendanceService)
         ├─ controller/ (AuthController, AttendanceController)
         └─ config/DataSeeder.java   # seeds the admin account
```

## Reset all data

Stop the backend and delete the `backend/data/` folder. It is recreated (with a
fresh admin account) on the next start.
