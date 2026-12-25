import { useEffect, useState } from "react";
import { api } from "./api";

const todayIso = () => new Date().toLocaleDateString("en-CA"); // YYYY-MM-DD

// Turns a flat list of meals into one row per day
function toRows(meals) {
  const byDate = {};
  meals.forEach((m) => {
    if (!byDate[m.mealDate]) byDate[m.mealDate] = { date: m.mealDate };
    byDate[m.mealDate][m.mealType] = m.items;
    byDate[m.mealDate][m.mealType + "_SPECIAL"] = m.special;
  });
  return Object.values(byDate).sort((a, b) => a.date.localeCompare(b.date));
}

// One table cell: the food, with a star when the staff marked it special
function MealCell({ items, special }) {
  return (
    <td className={special ? "special-cell" : ""}>
      {!items ? "—" : (
        <>
          {special && <span className="special-star">⭐ Special: </span>}
          {items}
        </>
      )}
    </td>
  );
}

export default function WeekMenu() {
  const [thisWeek, setThisWeek] = useState([]);
  const [nextWeek, setNextWeek] = useState(null); // null = not published yet
  const [view, setView] = useState("this");
  const [error, setError] = useState("");

  useEffect(() => {
    api("/api/menus/week")
      .then(setThisWeek)
      .catch((e) => setError(e.message));

    // The backend only answers after Saturday 6 PM, otherwise it says no
    api("/api/menus/next-week")
      .then(setNextWeek)
      .catch(() => setNextWeek(null));
  }, []);

  const showingNext = view === "next" && nextWeek !== null;
  const rows = toRows(showingNext ? nextWeek : thisWeek);
  const today = todayIso();

  return (
    <section>
      <div className="section-head">
        <h2>{showingNext ? "Next Week's Menu" : "This Week's Menu"}</h2>
        <p>The next week's chart is published every Saturday evening. ⭐ marks a special meal.</p>
      </div>

      {nextWeek !== null && (
        <div className="segmented" style={{ maxWidth: 360 }}>
          <button className={view === "this" ? "active" : ""} onClick={() => setView("this")}>
            This week
          </button>
          <button className={view === "next" ? "active" : ""} onClick={() => setView("next")}>
            Next week
          </button>
        </div>
      )}

      {error && <p className="empty">{error}</p>}
      {!error && rows.length === 0 && (
        <p className="empty">The menu for this week has not been added yet.</p>
      )}

      {rows.length > 0 && (
        <div className="table-wrap">
          <table className="week-table">
            <thead>
              <tr>
                <th>Day</th>
                <th>🍳 Breakfast</th>
                <th>🍛 Lunch</th>
                <th>🌙 Dinner</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((r) => (
                <tr key={r.date} className={r.date === today ? "today-row" : ""}>
                  <td className="day">
                    {new Date(r.date + "T00:00:00").toLocaleDateString("en-IN", {
                      weekday: "long", day: "numeric", month: "short",
                    })}
                    {r.date === today && <span className="badge">Today</span>}
                  </td>
                  <MealCell items={r.BREAKFAST} special={r.BREAKFAST_SPECIAL} />
                  <MealCell items={r.LUNCH} special={r.LUNCH_SPECIAL} />
                  <MealCell items={r.DINNER} special={r.DINNER_SPECIAL} />
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}