# 🍽️ MessMate API

Backend of **MessMate**, a hostel mess management system. Students see the menu, skip meals the day before, like and comment on meals, post complaints and get notifications. The mess admin plans the weekly menu, adds students to beds, sees the exact headcount for the kitchen and answers complaints and feedback.

> **Live demo:** _add your link here_ · **Frontend repo:** _add your link here_

## Screenshots

| Student: today and tomorrow | Admin: headcount | Admin: weekly planner |
|---|---|---|
| ![Student](backend/docs/students-dashboard.png) | ![Overview](backend/docs/admin-dashboard.png) | ![Planner](backend/docs/admin-weekly-planner.png) |

| Admin: rooms and beds | Complaint board | Notifications |
|---|---|---|
| ![Rooms](backend/docs/admin-room-board.png) | ![Complaints](backend/docs/admin-complaint-board.png) | ![Notifications](backend/docs/admin-announcement.png) |

## Features

**Students**
- Today's menu with ❤️ likes and 💬 comments (⭐ marks a special meal)
- Skip tomorrow's meals until **9 PM today**, so the kitchen does not cook for people who will not eat
- Week menu (next week appears on Saturday evening), complaint board with "Me too", notification bell, feedback (optionally anonymous), profile and password change

**Mess admin**
- Weekly menu planner built for non-technical staff: tap dishes to add them, copy last week, one Save button
- Students and beds: add a student's email, see which rooms have empty beds, move or deactivate students
- Headcount for today and tomorrow (students minus skips) and a room-by-room skip view
- Announcements (food over, mess closed, special snack), complaints with Resolve, feedback and latest comments

## Tech stack

Java 21 · Spring Boot 4 · Spring Security (JWT) · Spring Data JPA / Hibernate · MySQL 8 · Maven · JUnit 5 + Mockito · Docker. The frontend is React + Vite.

## Architecture

```mermaid
flowchart LR
  A["React app (Vite)"] -- "REST + JWT" --> B["Spring Boot API"]
  B --> C[("MySQL")]
```

Each feature follows the same layers: **Controller** (URLs) → **Service** (rules) → **Repository** (database).

## Database

```mermaid
erDiagram
    ROOMS ||--o{ USERS : "beds"
    USERS ||--o{ MEAL_SKIPS : makes
    MEALS ||--o{ MEAL_SKIPS : "skipped in"
    USERS ||--o{ MEAL_LIKES : gives
    MEALS ||--o{ MEAL_LIKES : receives
    USERS ||--o{ MEAL_COMMENTS : writes
    MEALS ||--o{ MEAL_COMMENTS : has
    USERS ||--o{ COMPLAINTS : posts
    COMPLAINTS ||--o{ COMPLAINT_AGREES : "backed by"
    USERS ||--o{ COMPLAINT_AGREES : gives
    ANNOUNCEMENTS ||--o{ ANNOUNCEMENT_READS : "read in"
    USERS ||--o{ ANNOUNCEMENT_READS : reads
    USERS ||--o{ FEEDBACK : sends
```

11 tables. Unique constraints stop duplicates where it matters: one login email per person, one like and one skip per student per meal, one meal per date and type.

## Security design

- Passwords are stored as **BCrypt hashes**, never as text. Login says "Invalid email or password" for both mistakes, so nobody can find out which emails exist.
- **Stateless JWT** login. `/api/admin/**` needs the `ADMIN` role, checked on the server and not only hidden in the screens.
- **Invite-only sign-up.** The admin adds a student's email and gets a one-time activation code (stored only as a hash, valid 7 days, locked after 5 wrong tries). Only the student who holds the code can set the password.
- Changing the password invalidates every older token, so a lost phone is logged out.
- The skip cut-off (9 PM the day before) and every limit (comments per day, feedback per day) are enforced by the server.
- Secrets come from environment variables. The `prod` profile refuses to start if one is missing.

## Run it on your laptop

1. Install JDK 21 or newer and MySQL 8. Create the database: `CREATE DATABASE messmate;`
2. Set your MySQL password for this window: `$env:DB_PASSWORD="your-password"` (PowerShell) or `export DB_PASSWORD=your-password`.
3. Start it: `./mvnw spring-boot:run` (`.\mvnw spring-boot:run` on Windows). The API runs on `http://localhost:8080`.

The `dev` profile is on by default and adds demo data: **student@college.edu / student123** and **admin@messmate.com / admin123**, 68 students in 15 rooms and a week of meals. These exist only in `dev`.

## Settings (environment variables for the live server)

| Variable | Meaning |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` on the live server |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | MySQL connection, for example `jdbc:mysql://host:3306/messmate?sslMode=REQUIRED` |
| `JWT_SECRET` | A long random text (32+ characters) used to sign login tokens |
| `CORS_ORIGINS` | The address of the frontend, for example `https://messmate.netlify.app` |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Creates the first admin on a fresh server (`ADMIN_NAME`, `ADMIN_EMPLOYEE_ID` are optional) |
| `PORT` | Set by most hosts automatically |

## Tests

`./mvnw test` runs the unit tests for the rules that matter most: the password policy, login tokens (valid, wrong secret, changed, expired), account activation (wrong code, lock after 5 tries, expiry) and student creation (duplicate email, full room).

## API

All 41 endpoints are listed in [API.md](API.md).

## What I would add next

Database migrations with Flyway, sending real emails for activation codes, rate limiting on login, refresh tokens, pagination on long lists, and integration tests with Testcontainers.
