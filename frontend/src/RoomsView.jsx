import { useCallback, useEffect, useState } from "react";
import "./rooms.css";
import "./tomorrow.css";
import { api } from "./api";

const meals = [
  { id: "BREAKFAST", label: "🍳 Breakfast" },
  { id: "LUNCH", label: "🍛 Lunch" },
  { id: "DINNER", label: "🌙 Dinner" },
];

const floorNames = { 1: "1st floor", 2: "2nd floor", 3: "3rd floor" };
const iso = (d) => d.toLocaleDateString("en-CA"); // YYYY-MM-DD in local time

/* Student list for one room */
function RoomDetail({ room, mealLabel, onClose }) {
  return (
    <div className="setting-card room-detail">
      <div className="detail-head">
        <h3>Room {room.roomNo} · {mealLabel}</h3>
        <button className="link-btn" onClick={onClose}>Close</button>
      </div>
      <p className="meta">
        {room.members.length} of {room.capacity} beds used · {room.skipped} skipped
      </p>

      {room.members.length === 0 && <p className="empty">Nobody lives in this room yet.</p>}

      {room.members.map((m) => (
        <div className="student-row" key={m.id}>
          <span className="avatar">{m.name[0]}</span>
          <span className="name">
            {m.name}
            {m.status === "INVITED" && <span className="meta"> · not activated yet</span>}
          </span>
          <span className={m.skipped ? "chip-skip" : "chip-ok"}>
            {m.skipped ? "Skipped" : "Attending"}
          </span>
        </div>
      ))}
    </div>
  );
}

export default function RoomsView() {
  const [day, setDay] = useState("tomorrow");
  const [meal, setMeal] = useState("LUNCH");
  const [data, setData] = useState(null);
  const [selected, setSelected] = useState(null);
  const [error, setError] = useState("");

  const dateObj = new Date();
  if (day === "tomorrow") dateObj.setDate(dateObj.getDate() + 1);
  const date = iso(dateObj);

  const load = useCallback(async () => {
    try {
      setData(await api(`/api/admin/rooms-view?date=${date}&meal=${meal}`));
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, [date, meal]);

  // Refresh every minute, so new skips show up without pressing refresh
  useEffect(() => {
    load();
    const timer = setInterval(load, 60000);
    return () => clearInterval(timer);
  }, [load]);

  const rooms = data ? data.rooms : [];
  const floors = [...new Set(rooms.map((r) => r.floor))].sort();
  const mealLabel = meals.find((m) => m.id === meal).label;

  return (
    <section>
      <div className="section-head">
        <h2>Rooms</h2>
        <p>See who stays in each room and who has skipped the selected meal. Tap a room for names.</p>
      </div>

      <div className="segmented room-meals">
        <button className={day === "today" ? "active" : ""} onClick={() => setDay("today")}>Today</button>
        <button className={day === "tomorrow" ? "active" : ""} onClick={() => setDay("tomorrow")}>Tomorrow</button>
      </div>
      <div className="segmented room-meals">
        {meals.map((m) => (
          <button key={m.id} className={meal === m.id ? "active" : ""} onClick={() => setMeal(m.id)}>
            {m.label}
          </button>
        ))}
      </div>

      {error && <p className="field-error">{error}</p>}

      {data && (
        <>
          {!data.menuAdded && (
            <div className="tomorrow-note">
              The menu for this meal has not been added yet. Students can only skip meals that are on the menu.
            </div>
          )}

          <div className="room-summary">
            <div><strong>{data.total}</strong><span>students</span></div>
            <div><strong>{data.total - data.skipped}</strong><span>attending</span></div>
            <div><strong className="skip-num">{data.skipped}</strong><span>skipped</span></div>
          </div>

          <div className="room-legend">
            <span><i className="dot-s here" /> Attending</span>
            <span><i className="dot-s skipped" /> Skipped</span>
            <span><i className="dot-s empty" /> Empty bed</span>
          </div>

          {floors.map((f) => {
            const floorRooms = rooms.filter((r) => r.floor === f);
            const openRoom = floorRooms.find((r) => r.roomNo === selected);

            return (
              <div className="floor" key={f}>
                <h3>{floorNames[f] || `Floor ${f}`}</h3>

                <div className="room-grid">
                  {floorRooms.map((r) => (
                    <button key={r.roomNo}
                            className={`room-card ${selected === r.roomNo ? "selected" : ""}`}
                            onClick={() => setSelected(selected === r.roomNo ? null : r.roomNo)}>
                      <span className="room-no">Room {r.roomNo}</span>
                      <span className="room-count">👥 {r.members.length} members</span>
                      <span className={`room-skip ${r.skipped > 0 ? "has" : ""}`}>{r.skipped} skipped</span>
                      <div className="dots">
                        {Array.from({ length: r.capacity }).map((_, i) => {
                          const m = r.members[i];
                          const state = !m ? "empty" : m.skipped ? "skipped" : "here";
                          return <span key={i} className={`dot-s ${state}`} />;
                        })}
                      </div>
                    </button>
                  ))}
                </div>

                {openRoom && (
                  <RoomDetail room={openRoom} mealLabel={mealLabel} onClose={() => setSelected(null)} />
                )}
              </div>
            );
          })}
        </>
      )}
    </section>
  );
}