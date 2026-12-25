import { useCallback, useEffect, useState } from "react";
import { api } from "./api";

// Loads tomorrow's meals with this student's skip choices
export default function useTomorrowPlan() {
  const [plan, setPlan] = useState(null);
  const [error, setError] = useState("");

  const reload = useCallback(async () => {
    try {
      setPlan(await api("/api/skips/tomorrow"));
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  // Skip the meal, or undo the skip if it was already skipped
  async function toggle(meal) {
    try {
      await api(`/api/skips/${meal.id}`, { method: meal.skipped ? "DELETE" : "POST" });
      await reload();
    } catch (e) {
      setError(e.message);
    }
  }

  return { plan, error, toggle };
}
