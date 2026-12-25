import { useCallback, useEffect, useState } from "react";
import { api } from "./api";

// Loads the students and the beds, and holds the admin's actions on them
export default function useStudents() {
  const [students, setStudents] = useState([]);
  const [hostel, setHostel] = useState(null);
  const [error, setError] = useState("");

  const reload = useCallback(async () => {
    try {
      const [s, h] = await Promise.all([
        api("/api/admin/students"),
        api("/api/admin/hostel"),
      ]);
      setStudents(s);
      setHostel(h);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  // These throw an Error with a readable message if the server says no
  async function addStudent(body) {
    const result = await api("/api/admin/students", { method: "POST", body: JSON.stringify(body) });
    await reload();
    return result;
  }

  async function moveStudent(id, roomNo) {
    await api(`/api/admin/students/${id}/room`, { method: "PUT", body: JSON.stringify({ roomNo }) });
    await reload();
  }

  async function setActive(id, active) {
    await api(`/api/admin/students/${id}/active`, { method: "PATCH", body: JSON.stringify({ active }) });
    await reload();
  }

  async function newCode(id) {
    const result = await api(`/api/admin/students/${id}/reset-code`, { method: "POST" });
    await reload();
    return result;
  }

  return { students, hostel, error, addStudent, moveStudent, setActive, newCode };
}
