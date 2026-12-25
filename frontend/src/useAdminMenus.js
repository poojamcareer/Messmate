import { useCallback, useEffect, useState } from "react";
import { api } from "./api";

// Loads, saves and deletes menus through the admin API
export default function useAdminMenus() {
  const [menus, setMenus] = useState([]);

  const load = useCallback(async () => {
    const data = await api("/api/admin/menus");
    setMenus(
      data.map((m) => ({
        id: m.id,
        date: m.mealDate,
        mealType: m.mealType,
        items: m.items,
        special: m.special,
      }))
    );
  }, []);

  useEffect(() => {
    load().catch(() => {});
  }, [load]);

  // These throw an Error with a readable message if the server says no
  async function saveMenu(entry) {
    await api("/api/admin/menus", { method: "POST", body: JSON.stringify(entry) });
    await load();
  }

  async function deleteMenu(id) {
    await api(`/api/admin/menus/${id}`, { method: "DELETE" });
    await load();
  }

  return { menus, saveMenu, deleteMenu };
}
