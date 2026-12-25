import { useState } from "react";
import { api } from "./api";

const categories = ["Food quality", "Hygiene", "Quantity", "Timing", "Other"];

const when = (iso) =>
  new Date(iso).toLocaleString("en-IN", {
    day: "numeric", month: "short", hour: "numeric", minute: "2-digit",
  });

// One board for both sides:
//   mode="student": write a complaint, press "Me too"
//   mode="admin":   filter, and mark complaints resolved or open again
export default function ComplaintBoard({ mode, complaints, error, onChanged }) {
  const isAdmin = mode === "admin";

  const [text, setText] = useState("");
  const [category, setCategory] = useState(categories[0]);
  const [filter, setFilter] = useState("All");
  const [message, setMessage] = useState("");

  async function post(e) {
    e.preventDefault();
    if (!text.trim()) return;
    try {
      await api("/api/complaints", {
        method: "POST",
        body: JSON.stringify({ category, text: text.trim() }),
      });
      setText("");
      setMessage("");
      await onChanged();
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function agree(id) {
    try {
      await api(`/api/complaints/${id}/agree`, { method: "POST" });
      await onChanged();
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function setStatus(id, status) {
    try {
      await api(`/api/admin/complaints/${id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status }),
      });
      await onChanged();
    } catch (err) {
      setMessage(err.message);
    }
  }

  const shown = complaints.filter(
    (c) => filter === "All" || c.status === filter.toUpperCase()
  );

  return (
    <section>
      <div className="section-head">
        <h2>Complaint Board</h2>
        <p>
          {isAdmin
            ? "Everything students post appears here. Mark a complaint resolved when it is fixed."
            : "Posts here are visible to all students and the mess admin."}
        </p>
      </div>

      {!isAdmin && (
        <form className="post-box" onSubmit={post}>
          <select value={category} onChange={(e) => setCategory(e.target.value)}>
            {categories.map((c) => (
              <option key={c}>{c}</option>
            ))}
          </select>
          <textarea
            rows={3}
            maxLength={1000}
            placeholder="Write your complaint or suggestion..."
            value={text}
            onChange={(e) => setText(e.target.value)}
          />
          <button type="submit" className="post-btn">Post</button>
        </form>
      )}

      {isAdmin && (
        <div className="chips">
          {["All", "Open", "Resolved"].map((f) => (
            <button key={f} className={filter === f ? "chip active" : "chip"} onClick={() => setFilter(f)}>
              {f}
            </button>
          ))}
        </div>
      )}

      {(error || message) && <p className="field-error">{error || message}</p>}

      <div className="posts">
        {shown.length === 0 && <p className="empty">No complaints here yet.</p>}

        {shown.map((c) => (
          <div className="post" key={c.id}>
            <div className="post-head">
              <span className="avatar">{c.author[0]}</span>
              <div>
                <strong>{c.author}</strong>
                <span className="meta"> · Room {c.room} · {when(c.createdAt)}</span>
              </div>
              <span className={`status ${c.status.toLowerCase()}`}>
                {c.status === "OPEN" ? "Open" : "Resolved"}
              </span>
            </div>

            <span className="tag">{c.category}</span>
            <p className="post-text">{c.text}</p>

            <div className="post-foot">
              {isAdmin ? (
                <span className="meta">👥 {c.agrees} students agree</span>
              ) : (
                <button className={`agree ${c.agreedByMe ? "on" : ""}`} onClick={() => agree(c.id)}>
                  👍 Me too · {c.agrees}
                </button>
              )}

              {isAdmin && (
                <button
                  className={c.status === "OPEN" ? "resolve-btn" : "reopen-btn"}
                  onClick={() => setStatus(c.id, c.status === "OPEN" ? "RESOLVED" : "OPEN")}
                >
                  {c.status === "OPEN" ? "✔ Mark resolved" : "↩ Reopen"}
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
