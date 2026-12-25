import { useCallback, useEffect, useState } from "react";
import "./reactions.css";
import { api } from "./api";

const mealLabels = {
  BREAKFAST: "🍳 Breakfast",
  LUNCH: "🍛 Lunch",
  DINNER: "🌙 Dinner",
};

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

const dayName = (dateText) =>
  new Date(dateText + "T00:00:00").toLocaleDateString("en-IN", { weekday: "short" });

// Three cards: breakfast, lunch and dinner for one day
function MealCards({ day }) {
  if (!day) return null;
  return day.meals.map((m) => {
    const pct = m.total === 0 ? 0 : Math.round((m.expected / m.total) * 100);
    return (
      <div className="stat-card" key={m.mealType}>
        <span className="stat-label">{mealLabels[m.mealType]}</span>
        <strong className="stat-number">{m.expected}</strong>
        <span className="stat-sub">students expected · {m.skipped} skipped</span>
        <div className="progress"><div style={{ width: `${pct}%` }} /></div>
        {!m.menuAdded && <span className="meta">No menu added yet</span>}
      </div>
    );
  });
}

export default function Overview({ openComplaints }) {
  const [days, setDays] = useState([]);
  const [top, setTop] = useState([]);
  const [recent, setRecent] = useState([]);
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    // This week, plus one more day so "tomorrow" is always included
    const monday = mondayOf(new Date());
    try {
      const [headcount, topMeals, comments] = await Promise.all([
        api(`/api/admin/headcount?from=${iso(monday)}&to=${iso(addDays(monday, 7))}`),
        api("/api/admin/reactions/top?days=7"),
        api("/api/admin/reactions/comments"),
      ]);
      setDays(headcount);
      setTop(topMeals);
      setRecent(comments);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, []);

  // Refresh every minute, so new skips, likes and comments show up on their own
  useEffect(() => {
    load();
    const timer = setInterval(load, 60000);
    return () => clearInterval(timer);
  }, [load]);

  async function removeComment(id) {
    try {
      await api(`/api/reactions/comments/${id}`, { method: "DELETE" });
      await load();
    } catch (e) {
      setError(e.message);
    }
  }

  const todayKey = iso(new Date());
  const tomorrowKey = iso(addDays(new Date(), 1));
  const today = days.find((d) => d.date === todayKey);
  const tomorrow = days.find((d) => d.date === tomorrowKey);
  const week = days.slice(0, 7);

  const totalStudents = today ? today.meals[0].total : 0;
  const dateText = new Date().toLocaleDateString("en-IN", {
    weekday: "long", day: "numeric", month: "long",
  });

  const maxVal = Math.max(1, ...week.flatMap((d) => d.meals.map((m) => m.expected)));
  const bar = (day, type) => day.meals.find((m) => m.mealType === type);
  const maxLikes = Math.max(1, ...top.map((m) => m.likes));

  return (
    <>
      <section className="hero">
        <h2>Today's Headcount</h2>
        <p>{dateText} · {totalStudents} students in the hostel</p>
      </section>

      {error && <p className="field-error">{error}</p>}

      <div className="section-head"><h3>Today</h3></div>
      <div className="stat-grid">
        <MealCards day={today} />
        <div className="stat-card alert-card">
          <span className="stat-label">📢 Open complaints</span>
          <strong className="stat-number">{openComplaints}</strong>
          <span className="stat-sub">waiting for a response</span>
        </div>
      </div>

      <div className="section-head">
        <h3>Tomorrow: what the kitchen should cook</h3>
        <p>Students can skip tomorrow's meals until 9:00 PM tonight, so these numbers can still go down.</p>
      </div>
      <div className="stat-grid">
        <MealCards day={tomorrow} />
      </div>

      <div className="two-col">
        <div className="setting-card">
          <h3>📊 Expected headcount this week</h3>
          <div className="legend">
            <span className="lg b">Breakfast</span>
            <span className="lg l">Lunch</span>
            <span className="lg d">Dinner</span>
          </div>
          <div className="chart">
            {week.map((d) => (
              <div className="chart-col" key={d.date}>
                <div className="bars">
                  {["BREAKFAST", "LUNCH", "DINNER"].map((type, i) => {
                    const m = bar(d, type);
                    return (
                      <div key={type} className={`bar ${["b", "l", "d"][i]}`}
                           style={{ height: `${(m.expected / maxVal) * 100}%` }}
                           title={`${mealLabels[type]}: ${m.expected}`} />
                    );
                  })}
                </div>
                <span className="chart-day">{dayName(d.date)}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="setting-card">
          <h3>❤️ Most liked meals (last 7 days)</h3>
          {top.length === 0 && <p className="empty">No likes yet.</p>}
          {top.map((m) => (
            <div className="like-row" key={`${m.mealDate}-${m.mealType}`}>
              <span title={m.items}>
                {dayName(m.mealDate)} {mealLabels[m.mealType].split(" ")[1]}
                <span className="meta"> · {m.items.length > 28 ? m.items.slice(0, 28) + "…" : m.items}</span>
              </span>
              <div className="like-track"><div style={{ width: `${(m.likes / maxLikes) * 100}%` }} /></div>
              <strong>{m.likes}</strong>
            </div>
          ))}
        </div>
      </div>

      <div className="setting-card" style={{ marginTop: 24 }}>
        <h3>💬 Latest comments from students</h3>
        {recent.length === 0 && <p className="empty">No comments yet.</p>}
        {recent.map((c) => (
          <div className="recent-comment" key={c.id}>
            <span className="avatar">{c.author[0]}</span>
            <div>
              <strong>{c.author}</strong>
              <span className="meta"> · Room {c.room} · {dayName(c.mealDate)} {mealLabels[c.mealType].split(" ")[1]}</span>
              <p>{c.text}</p>
            </div>
            <button className="del-comment" title="Delete this comment" onClick={() => removeComment(c.id)}>✕</button>
          </div>
        ))}
      </div>
    </>
  );
}