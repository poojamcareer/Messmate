import { useCallback, useEffect, useState } from "react";
import "./reactions.css";
import { api } from "./api";

const types = {
  SPECIAL_MEAL: { icon: "🎉", label: "Special meal", urgent: false },
  SPECIAL_SNACK: { icon: "🍪", label: "Special snack", urgent: false },
  FOOD_OVER: { icon: "⚠️", label: "Food over", urgent: true },
  EMERGENCY: { icon: "🚫", label: "Mess closed (emergency)", urgent: true },
};

const quickAlerts = [
  { label: "⚠️ Food over", type: "FOOD_OVER", title: "Food over",
    message: "Today's food has finished. More is being prepared, please wait." },
  { label: "🚫 Mess closed", type: "EMERGENCY", title: "Mess closed",
    message: "The mess is closed due to an emergency. We will update you as soon as it reopens." },
];

const when = (iso) =>
  new Date(iso).toLocaleString("en-IN", {
    day: "numeric", month: "short", hour: "numeric", minute: "2-digit",
  });

export default function AdminAnnouncements() {
  const [sent, setSent] = useState([]);
  const [type, setType] = useState("SPECIAL_MEAL");
  const [title, setTitle] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(async () => {
    try {
      setSent(await api("/api/admin/announcements"));
    } catch (e) {
      setError(e.message);
    }
  }, []);

  // Refresh every minute so the "read by" numbers keep growing
  useEffect(() => {
    load();
    const timer = setInterval(load, 60000);
    return () => clearInterval(timer);
  }, [load]);

  function quick(q) {
    setType(q.type);
    setTitle(q.title);
    setMessage(q.message);
    setError("");
    setNotice("");
  }

  async function submit(e) {
    e.preventDefault();
    setNotice("");
    if (!title.trim() || !message.trim()) {
      setError("Please add a title and a message.");
      return;
    }
    setError("");
    setBusy(true);
    try {
      await api("/api/admin/announcements", {
        method: "POST",
        body: JSON.stringify({ type, title: title.trim(), message: message.trim() }),
      });
      setTitle("");
      setMessage("");
      setNotice("Sent! Students will see it in their notification bell within 30 seconds.");
      await load();
    } catch (err) {
      setError(err.message);
    }
    setBusy(false);
  }

  async function remove(id) {
    if (!window.confirm("Delete this announcement? Students will no longer see it.")) return;
    try {
      await api(`/api/admin/announcements/${id}`, { method: "DELETE" });
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section>
      <div className="section-head">
        <h2>Announcements</h2>
        <p>
          Students get these in their notification bell. Urgent ones also show a red alert bar.
          A meal marked ⭐ Special in the weekly planner is announced automatically.
        </p>
      </div>

      <form className="post-box" onSubmit={submit}>
        <span className="label">Emergency? One tap to fill the form:</span>
        <div className="quick-row">
          {quickAlerts.map((q) => (
            <button type="button" key={q.type} className="quick-btn" onClick={() => quick(q)}>
              {q.label}
            </button>
          ))}
        </div>

        <select value={type} onChange={(e) => setType(e.target.value)}>
          {Object.entries(types).map(([key, t]) => (
            <option key={key} value={key}>{t.icon} {t.label}</option>
          ))}
        </select>
        <input type="text" placeholder="Title" maxLength={100}
               value={title} onChange={(e) => setTitle(e.target.value)} />
        <textarea rows={3} placeholder="Message for students..." maxLength={500}
                  value={message} onChange={(e) => setMessage(e.target.value)} />

        {error && <p className="field-error">{error}</p>}
        {notice && <p className="thanks">{notice}</p>}

        <button type="submit" className="post-btn" disabled={busy}>
          {busy ? "Sending..." : "Send to all students"}
        </button>
      </form>

      <div className="setting-card">
        <h3>Sent announcements</h3>
        {sent.length === 0 && <p className="empty">Nothing sent yet.</p>}
        {sent.map((a) => {
          const t = types[a.type];
          return (
            <div className="ann-item" key={a.id}>
              <span className="notif-icon">{t.icon}</span>
              <div style={{ flex: 1 }}>
                <strong>{a.title}</strong>{" "}
                <span className={`tag ${t.urgent ? "tag-urgent" : ""}`}>{t.label}</span>
                {a.automatic && <span className="tag"> automatic</span>}
                <p>{a.message}</p>
                <span className="meta">
                  {when(a.createdAt)} · by {a.postedBy} · read by {a.readCount} of {a.totalStudents} students
                </span>
              </div>
              <button className="del-comment" title="Delete this announcement" onClick={() => remove(a.id)}>✕</button>
            </div>
          );
        })}
      </div>
    </section>
  );
}
