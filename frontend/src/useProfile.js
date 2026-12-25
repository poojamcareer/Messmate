import { useCallback, useEffect, useState } from "react";
import { api } from "./api";

// Loads the logged-in user's real profile from the database and saves changes to it
export default function useProfile() {
  const [profile, setProfile] = useState(null);
  const [error, setError] = useState("");

  const reload = useCallback(async () => {
    try {
      setProfile(await api("/api/auth/me"));
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  // Throws an Error with a readable message if the server says no
  async function save(changes) {
    const updated = await api("/api/profile", {
      method: "PUT",
      body: JSON.stringify(changes),
    });
    setProfile(updated);
    return updated;
  }

  return { profile, error, save };
}
