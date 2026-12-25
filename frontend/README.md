# 🍽️ MessMate (web app)

The React frontend of **MessMate**, a hostel mess management system. Students use it to see the menu, skip meals, comment, complain and get notifications. The mess admin uses it to plan the menu, manage students and beds and see the headcount.

> **Live demo:** _add your link here_ · **Backend repo:** _add your link here_

![Student](docs/screenshots/student-today.png)

## Tech stack

React 19 · Vite · React Router · plain CSS with design tokens (light and dark theme, 4 accent colours)

## Run it on your laptop

1. Start the backend first (see the backend README). It runs on `http://localhost:8080`.
2. Install and start:
   ```
   npm install
   npm run dev
   ```
3. Open `http://localhost:5173`. In development the login page shows buttons for the demo accounts.

## Settings

| Variable | Meaning |
|---|---|
| `VITE_API_URL` | Address of the backend. Default `http://localhost:8080`. Set it when you build for the live site. |

## Build for the live site

```
npm run build
```
This creates the `dist` folder. Upload it to Netlify, Vercel or Cloudflare Pages. The file `public/_redirects` makes page addresses like `/admin` work after a refresh.

## How the app is organised

- `App.jsx` decides what each login role can open (`/login`, `/student`, `/admin`)
- `StudentApp.jsx` and `AdminApp.jsx` hold the two sides, each tab is its own component
- Small hooks like `useTodayMeals`, `useComplaints` and `useNotifications` load data and refresh it every 30 or 60 seconds
- `api.js` is the only place that talks to the backend, and adds the login token to every request
