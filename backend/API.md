# MessMate API

Base URL on your laptop: `http://localhost:8080`. Send the login token in the header `Authorization: Bearer <token>`.
Errors come back as JSON: `{ "message": "..." }`.

**Who can call it:** 🌐 anyone · 🔑 any logged-in user · 🎓 students · 🛠️ admin only (`/api/admin/**`).

## Login and account

| Method | URL | Who | What it does |
|---|---|---|---|
| POST | `/api/auth/login` | 🌐 | Email and password in, token and user out |
| POST | `/api/auth/activate` | 🌐 | A new student sets a password with the email and the one-time code from the admin |
| GET | `/api/auth/me` | 🔑 | The logged-in user |
| POST | `/api/auth/change-password` | 🔑 | Change the password (old tokens stop working, a new token is returned) |
| PUT | `/api/profile` | 🔑 | Change name and phone (admin: also employee ID) |

## Menus

| Method | URL | Who | What it does |
|---|---|---|---|
| GET | `/api/menus/today` | 🔑 | Today's meals |
| GET | `/api/menus/week` | 🔑 | This week, Monday to Sunday |
| GET | `/api/menus/next-week` | 🔑 | Next week. Answers only from Saturday 6 PM, otherwise 403 |
| GET | `/api/admin/menus?from=&to=` | 🛠️ | Menus in a date range (default: next 14 days) |
| POST | `/api/admin/menus` | 🛠️ | Create or update the menu for a date and meal (a ⭐ special meal also sends a notice) |
| DELETE | `/api/admin/menus/{id}` | 🛠️ | Delete a meal with its skips, likes, comments and notice |

## Skipping meals

| Method | URL | Who | What it does |
|---|---|---|---|
| GET | `/api/skips/tomorrow` | 🔑 | Tomorrow's meals with my skip choices, and whether skipping is still open |
| POST | `/api/skips/{mealId}` | 🔑 | Skip a meal (only before 9 PM the day before) |
| DELETE | `/api/skips/{mealId}` | 🔑 | Undo a skip (same cut-off) |
| GET | `/api/admin/headcount?from=&to=` | 🛠️ | Students, skipped and expected for every meal and day |
| GET | `/api/admin/rooms-view?date=&meal=` | 🛠️ | Every room with its students and who skipped |

## Likes and comments

| Method | URL | Who | What it does |
|---|---|---|---|
| GET | `/api/reactions/today` | 🔑 | Today's meals with likes and comments |
| POST | `/api/reactions/meals/{id}/like` | 🔑 | Like or unlike a meal |
| POST | `/api/reactions/meals/{id}/comments` | 🔑 | Add a comment (300 characters, 10 a day) |
| DELETE | `/api/reactions/comments/{id}` | 🔑 | Delete my comment (the admin can delete any) |
| GET | `/api/admin/reactions/top?days=7` | 🛠️ | Most liked meals |
| GET | `/api/admin/reactions/comments` | 🛠️ | Latest comments |

## Complaints

| Method | URL | Who | What it does |
|---|---|---|---|
| GET | `/api/complaints` | 🔑 | The shared complaint board |
| POST | `/api/complaints` | 🔑 | Post a complaint |
| POST | `/api/complaints/{id}/agree` | 🔑 | "Me too" (press again to take it back) |
| PATCH | `/api/admin/complaints/{id}/status` | 🛠️ | Mark `OPEN` or `RESOLVED` |

## Announcements and notifications

| Method | URL | Who | What it does |
|---|---|---|---|
| GET | `/api/notifications` | 🔑 | My notifications of the last 7 days, read or unread |
| POST | `/api/notifications/{id}/read` | 🔑 | Mark one as read |
| POST | `/api/notifications/read-all` | 🔑 | Mark all as read |
| GET | `/api/admin/announcements` | 🛠️ | Sent announcements with "read by" counts |
| POST | `/api/admin/announcements` | 🛠️ | Send an announcement (`SPECIAL_MEAL`, `SPECIAL_SNACK`, `FOOD_OVER`, `EMERGENCY`) |
| DELETE | `/api/admin/announcements/{id}` | 🛠️ | Delete an announcement |

## Feedback

| Method | URL | Who | What it does |
|---|---|---|---|
| POST | `/api/feedback` | 🔑 | Send a rating (1 to 4) and/or a message, optionally anonymous |
| GET | `/api/admin/feedback` | 🛠️ | Average rating, rating counts and the latest feedback |
| PATCH | `/api/admin/feedback/{id}/reviewed` | 🛠️ | Mark as reviewed |

## Students and beds

| Method | URL | Who | What it does |
|---|---|---|---|
| GET | `/api/admin/students` | 🛠️ | All students with status `INVITED`, `ACTIVE` or `DEACTIVATED` |
| POST | `/api/admin/students` | 🛠️ | Add a student (unique email, room with an empty bed). Returns the activation code once |
| PUT | `/api/admin/students/{id}/room` | 🛠️ | Move to another room (needs an empty bed) |
| PATCH | `/api/admin/students/{id}/active` | 🛠️ | Deactivate (frees the bed) or reactivate |
| POST | `/api/admin/students/{id}/reset-code` | 🛠️ | New activation code, also used as a password reset |
| GET | `/api/admin/hostel` | 🛠️ | Beds per room: capacity, occupied, empty |

**41 endpoints in total.**
