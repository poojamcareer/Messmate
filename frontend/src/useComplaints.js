import { useCallback, useEffect, useState } from "react";
import { api } from "./api";

// Loads the shared complaint board and refreshes it every 30 seconds,
// so the admin sees new complaints without pressing refresh.
export default function useComplaints() {
  const [complaints, setComplaints] = useState([]);
  const [error, setError] = useState("");

  const reload = useCallback(async () => {
    try {
      setComplaints(await api("/api/complaints"));
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    reload();
    const timer = setInterval(reload, 30000);
    return () => clearInterval(timer);
  }, [reload]);

  return { complaints, error, reload };
}
