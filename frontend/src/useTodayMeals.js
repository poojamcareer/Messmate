import { useCallback, useEffect, useState } from "react";
import { api, mealMeta } from "./api";

// Today's meals with their real likes and comments, refreshed every 30 seconds
export default function useTodayMeals() {
  const [meals, setMeals] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const reload = useCallback(async () => {
    try {
      const data = await api("/api/reactions/today");
      setMeals(
        data.map((m) => ({
          id: m.id,
          type: mealMeta[m.mealType].label,
          icon: mealMeta[m.mealType].icon,
          time: mealMeta[m.mealType].time,
          items: m.items.split(",").map((s) => s.trim()),
          special: m.special,
          likes: m.likes,
          likedByMe: m.likedByMe,
          comments: m.comments,
        }))
      );
      setError("");
    } catch (e) {
      setError(e.message);
    }
    setLoading(false);
  }, []);

  useEffect(() => {
    reload();
    const timer = setInterval(reload, 30000);
    return () => clearInterval(timer);
  }, [reload]);

  // These throw an Error with a readable message if the server says no
  async function toggleLike(mealId) {
    await api(`/api/reactions/meals/${mealId}/like`, { method: "POST" });
    await reload();
  }

  async function addComment(mealId, text) {
    await api(`/api/reactions/meals/${mealId}/comments`, {
      method: "POST",
      body: JSON.stringify({ text }),
    });
    await reload();
  }

  async function deleteComment(commentId) {
    await api(`/api/reactions/comments/${commentId}`, { method: "DELETE" });
    await reload();
  }

  return { meals, error, loading, toggleLike, addComment, deleteComment };
}