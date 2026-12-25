import { useCallback, useEffect, useState } from "react";
import "./planner.css";
import { api } from "./api";

const MEALS = [
  { id: "BREAKFAST", label: "🍳 Breakfast", tamil: "காலை உணவு" },
  { id: "LUNCH", label: "🍛 Lunch", tamil: "மதிய உணவு" },
  { id: "DINNER", label: "🌙 Dinner", tamil: "இரவு உணவு" },
];

// Tap-to-add dishes so the staff type as little as possible
const DISHES = [
  "Idli", "Dosa", "Pongal", "Vada", "Upma", "Poori", "Chapati", "Parotta",
  "Rice", "Lemon rice", "Tomato rice", "Veg biryani", "Fried rice",
  "Sambar", "Rasam", "Dal", "Kurma", "Paneer curry", "Chutney", "Curd",
  "Poriyal", "Papad", "Payasam", "Boiled egg", "Tea", "Banana",
];

const iso = (d) => d.toLocaleDateString("en-CA"); // YYYY-MM-DD in local time

function addDays(date, n) {
  const d = new Date(date);
  d.setDate(d.getDate() + n);
  return d;
}

function mondayOf(date) {
  const d = new Date(date);
  d.setHours(0, 0, 0, 0);
  d.setDate(d.getDate() - ((d.getDay() + 6) % 7)); // Monday = 0
  return d;
}

const keyOf = (date, type) => `${date}|${type}`;
const EMPTY = { items: "", special: false };

export default function WeeklyPlanner() {
  const [weekStart, setWeekStart] = useState(() => mondayOf(new Date()));
  const [saved, setSaved] = useState({}); // what the server has
  const [draft, setDraft] = useState({}); // what is typed on screen
  const [active, setActive] = useState(null); // the box the staff clicked
  const [status, setStatus] = useState({ type: "", text: "" });
  const [busy, setBusy] = useState(false);

  const days = Array.from({ length: 7 }, (_, i) => addDays(weekStart, i));
  const today = iso(new Date());
  const isThisWeek = iso(weekStart) === iso(mondayOf(new Date()));

  const load = useCallback(async () => {
    const from = iso(weekStart);
    const to = iso(addDays(weekStart, 6));
    const data = await api(`/api/admin/menus?from=${from}&to=${to}`);

    const fromServer = {};
    const typed = {};
    data.forEach((m) => {
      const key = keyOf(m.mealDate, m.mealType);
      fromServer[key] = { id: m.id, items: m.items, special: m.special };
      typed[key] = { items: m.items, special: m.special };
    });
    setSaved(fromServer);
    setDraft(typed);
  }, [weekStart]);

  useEffect(() => {
    load().catch((e) => setStatus({ type: "error", text: e.message }));
  }, [load]);

  const cell = (date, type) => draft[keyOf(date, type)] || EMPTY;

  function setCell(date, type, changes) {
    const key = keyOf(date, type);
    setDraft((prev) => ({ ...prev, [key]: { ...(prev[key] || EMPTY), ...changes } }));
    setStatus({ type: "", text: "" });
  }

  // Tap a dish chip: add it to the box the staff clicked last
  function addDish(dish) {
    if (!active) {
      setStatus({ type: "error", text: "First tap the box where you want to add the food." });
      return;
    }
    const [date, type] = active.split("|");
    const current = cell(date, type).items.trim();
    setCell(date, type, { items: current ? `${current}, ${dish}` : dish });
  }

  // Works out what changed compared with the server
  function findChanges() {
    const toSave = [];
    const toDelete = [];
    days.forEach((d) => {
      const date = iso(d);
      MEALS.forEach((m) => {
        const now = draft[keyOf(date, m.id)] || EMPTY;
        const old = saved[keyOf(date, m.id)];
        const text = now.items.trim();

        if (text === "") {
          if (old) toDelete.push(old.id);
        } else if (!old || old.items !== text || old.special !== now.special) {
          toSave.push({ date, mealType: m.id, items: text, special: now.special });
        }
      });
    });
    return { toSave, toDelete };
  }

  const { toSave, toDelete } = findChanges();
  const pending = toSave.length + toDelete.length;

  async function save() {
    setBusy(true);
    try {
      await Promise.all([
        ...toSave.map((body) =>
          api("/api/admin/menus", { method: "POST", body: JSON.stringify(body) })
        ),
        ...toDelete.map((id) => api(`/api/admin/menus/${id}`, { method: "DELETE" })),
      ]);
      await load();
      setStatus({ type: "ok", text: "Saved! Students can see the new menu now." });
    } catch (e) {
      setStatus({ type: "error", text: e.message });
    }
    setBusy(false);
  }

  async function copyLastWeek() {
    const prevStart = addDays(weekStart, -7);
    try {
      const data = await api(
        `/api/admin/menus?from=${iso(prevStart)}&to=${iso(addDays(prevStart, 6))}`
      );
      if (data.length === 0) {
        setStatus({ type: "error", text: "Last week has no menu to copy." });
        return;
      }
      const copied = {};
      data.forEach((m) => {
        const date = iso(addDays(new Date(m.mealDate + "T00:00:00"), 7));
        copied[keyOf(date, m.mealType)] = { items: m.items, special: m.special };
      });
      setDraft(copied);
      setStatus({ type: "ok", text: "Copied from last week. Check it, then press Save." });
    } catch (e) {
      setStatus({ type: "error", text: e.message });
    }
  }

  const label =
    weekStart.toLocaleDateString("en-IN", { day: "numeric", month: "short" }) +
    " – " +
    addDays(weekStart, 6).toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });

  return (
    <section>
      <div className="section-head">
        <h2>Weekly Menu Planner</h2>
        <p>Type the food in each box, then press Save. Students see it straight away.</p>
      </div>

      <div className="planner-bar">
        <button className="plan-btn" onClick={() => setWeekStart(addDays(weekStart, -7))}>◀ Previous week</button>
        <strong className="week-label">{label}{isThisWeek ? " (This week)" : ""}</strong>
        <button className="plan-btn" onClick={() => setWeekStart(addDays(weekStart, 7))}>Next week ▶</button>
        <button className="plan-btn" onClick={copyLastWeek}>📋 Copy last week's menu</button>
      </div>

      <div className="dish-panel">
        <span className="label">Tap a box in the table, then tap the dishes to add them:</span>
        <div className="dish-chips">
          {DISHES.map((dish) => (
            <button key={dish} type="button" className="dish-chip"
                    onMouseDown={(e) => e.preventDefault()}
                    onClick={() => addDish(dish)}>
              {dish}
            </button>
          ))}
        </div>
      </div>

      <div className="table-wrap">
        <table className="week-table planner-table">
          <thead>
            <tr>
              <th>Day</th>
              {MEALS.map((m) => (
                <th key={m.id}>{m.label}<small>{m.tamil}</small></th>
              ))}
            </tr>
          </thead>
          <tbody>
            {days.map((d) => {
              const date = iso(d);
              return (
                <tr key={date} className={date === today ? "today-row" : ""}>
                  <td className="day">
                    {d.toLocaleDateString("en-IN", { weekday: "long" })}
                    <small>{d.toLocaleDateString("en-IN", { day: "numeric", month: "short" })}</small>
                  </td>
                  {MEALS.map((m) => {
                    const c = cell(date, m.id);
                    const key = keyOf(date, m.id);
                    return (
                      <td key={m.id}>
                        <textarea
                          rows={3}
                          maxLength={500}
                          className={`plan-box ${active === key ? "active" : ""}`}
                          placeholder="Type food here..."
                          value={c.items}
                          onFocus={() => setActive(key)}
                          onChange={(e) => setCell(date, m.id, { items: e.target.value })}
                        />
                        <label className="star">
                          <input type="checkbox" checked={c.special}
                                 onChange={(e) => setCell(date, m.id, { special: e.target.checked })} />
                          ⭐ Special
                        </label>
                      </td>
                    );
                  })}
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

      <div className="save-bar">
        <span>{pending === 0 ? "No changes" : `${pending} change${pending > 1 ? "s" : ""} not saved yet`}</span>
        {status.text && <span className={`status-msg ${status.type}`}>{status.text}</span>}
        <button className="save-big" disabled={busy || pending === 0} onClick={save}>
          💾 Save this week
        </button>
      </div>
    </section>
  );
}
