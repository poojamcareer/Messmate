// One place for everything that talks to the Java backend
// On your laptop the API is at localhost:8080. On the live site, VITE_API_URL points to the server.
const BASE = import.meta.env.VITE_API_URL || "http://localhost:8080";
const AUTH_KEY = "messmate-auth";

// The login token saved by the login page
export function getToken() {
  try {
    return JSON.parse(localStorage.getItem(AUTH_KEY))?.token || null;
  } catch {
    return null;
  }
}

// Saves a fresh token (used after the password is changed)
export function setToken(token) {
  try {
    const auth = JSON.parse(localStorage.getItem(AUTH_KEY)) || {};
    localStorage.setItem(AUTH_KEY, JSON.stringify({ ...auth, token }));
  } catch {
    /* ignore */
  }
}

export async function api(path, options = {}) {
  const token = getToken();

  let res;
  try {
    res = await fetch(BASE + path, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
    });
  } catch {
    throw new Error("Could not reach the server. Is the backend running?");
  }

  // Not logged in, or the token expired: go back to the login page
  if (res.status === 401 && path !== "/api/auth/login") {
    localStorage.removeItem(AUTH_KEY);
    window.location.assign("/login");
    throw new Error("Please log in again.");
  }

  if (!res.ok) {
    let message = "Something went wrong.";
    try {
      const data = await res.json();
      message = data.message || message;
    } catch {
      /* the server sent no JSON, keep the default message */
    }
    throw new Error(message);
  }

  return res.status === 204 ? null : res.json();
}

// How each meal type is shown in the UI
export const mealMeta = {
  BREAKFAST: { label: "Breakfast", icon: "🍳", time: "7:30 – 9:00 AM" },
  LUNCH: { label: "Lunch", icon: "🍛", time: "12:30 – 2:00 PM" },
  DINNER: { label: "Dinner", icon: "🌙", time: "7:30 – 9:00 PM" },
};