import { useCallback, useEffect, useState } from "react";
import { api } from "./api";

// "Today, 2:30 PM", "Yesterday, 8:45 PM" or "9 Dec, 6:10 PM"
function when(iso) {
  const d = new Date(iso);
  const time = d.toLocaleTimeString("en-IN", { hour: "numeric", minute: "2-digit" });
  const dayKey = (x) => x.toLocaleDateString("en-CA");
  const yesterday = new Date();
  yesterday.setDate(yesterday.getDate() - 1);

  if (dayKey(d) === dayKey(new Date())) return `Today, ${time}`;
  if (dayKey(d) === dayKey(yesterday)) return `Yesterday, ${time}`;
  return `${d.toLocaleDateString("en-IN", { day: "numeric", month: "short" })}, ${time}`;
}

const TWELVE_HOURS = 12 * 60 * 60 * 1000;

// The notification bell: real announcements from the admin, refreshed every 30 seconds
export default function useNotifications() {
  const [notifications, setNotifications] = useState([]);

  const reload = useCallback(async () => {
    try {
      const data = await api("/api/notifications");
      setNotifications(
        data.map((n) => ({
          id: n.id,
          // SPECIAL_MEAL becomes "special-meal", FOOD_OVER becomes "food-over"...
          type: n.type.toLowerCase().replace("_", "-"),
          title: n.title,
          message: n.message,
          time: when(n.createdAt),
          read: n.read,
          // The red alert bar is only for fresh news
          fresh: Date.now() - new Date(n.createdAt).getTime() < TWELVE_HOURS,
        }))
      );
    } catch {
      /* keep the old list if the server cannot be reached */
    }
  }, []);

  useEffect(() => {
    reload();
    const timer = setInterval(reload, 30000);
    return () => clearInterval(timer);
  }, [reload]);

  // The screen updates at once, and the server is told in the background
  async function markRead(id) {
    setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    try {
      await api(`/api/notifications/${id}/read`, { method: "POST" });
    } catch {
      /* the next refresh will fix the screen if this failed */
    }
  }

  async function markAllRead() {
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
    try {
      await api("/api/notifications/read-all", { method: "POST" });
    } catch {
      /* the next refresh will fix the screen if this failed */
    }
  }

  return { notifications, markRead, markAllRead };
}
