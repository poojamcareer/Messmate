import { useCallback, useEffect, useState } from "react";
import "./reactions.css";
import { api } from "./api";

const faces = ["😞", "😐", "🙂", "😍"];

const when = (iso) =>
  new Date(iso).toLocaleString("en-IN", {
    day: "numeric", month: "short", hour: "numeric", minute: "2-digit",
  });

export default function AdminFeedback() {
  const [data, setData] = useState(null);
  const [filter, setFilter] = useState("All");
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    try {
      setData(await api("/api/admin/feedback"));
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }, []);

  useEffect(() => {
    load();
    const timer = setInterval(load, 60000);
    return () => clearInterval(timer);
  }, [load]);

  async function toggleReviewed(item) {
    try {
      await api(`/api/admin/feedback/${item.id}/reviewed`, {
        method: "PATCH",
        body: JSON.stringify({ reviewed: !item.reviewed }),
      });
      await load();
    } catch (e) {
      setError(e.message);
    }
  }

  if (!data) {
    return <section>{error ? <p className="field-error">{error}</p> : <p className="empty">Loading...</p>}</section>;
  }

  const maxCount = Math.max(1, ...data.ratingCounts);
  const shown = data.items.filter(
    (f) => filter === "All" || (filter === "New" ? !f.reviewed : f.reviewed)
  );
  const newCount = data.items.filter((f) => !f.reviewed).length;

  return (
    <section>
      <div className="section-head">
        <h2>Student Feedback</h2>
        <p>What students think about the mess. Students who chose to stay anonymous show without a name.</p>
      </div>

      {error && <p className="field-error">{error}</p>}

      <div className="two-col" style={{ marginBottom: 24 }}>
        <div className="stat-card">
          <span className="stat-label">⭐ Average rating</span>
          <strong className="stat-number">
            {data.totalRatings === 0 ? "-" : data.average.toFixed(1)}
            <span className="meta"> / 4</span>
          </strong>
          <span className="stat-sub">from {data.totalRatings} rating{data.totalRatings === 1 ? "" : "s"} · {newCount} new message{newCount === 1 ? "" : "s"}</span>
        </div>

        <div className="setting-card">
          <h3>How students feel</h3>
          {[3, 2, 1, 0].map((i) => (
            <div className="like-row" key={i}>
              <span>{faces[i]}</span>
              <div className="like-track"><div style={{ width: `${(data.ratingCounts[i] / maxCount) * 100}%` }} /></div>
              <strong>{data.ratingCounts[i]}</strong>
            </div>
          ))}
        </div>
      </div>

      <div className="chips">
        {["All", "New", "Reviewed"].map((f) => (
          <button key={f} className={filter === f ? "chip active" : "chip"} onClick={() => setFilter(f)}>
            {f}
          </button>
        ))}
      </div>

      <div className="posts">
        {shown.length === 0 && <p className="empty">No feedback here yet.</p>}
        {shown.map((f) => (
          <div className="post" key={f.id}>
            <div className="post-head">
              <span className="avatar">{f.rating ? faces[f.rating - 1] : f.author[0]}</span>
              <div>
                <strong>{f.author}</strong>
                <span className="meta">
                  {f.room ? ` · Room ${f.room}` : ""} · {when(f.createdAt)}
                </span>
              </div>
              <span className={`status ${f.reviewed ? "resolved" : "open"}`}>
                {f.reviewed ? "Reviewed" : "New"}
              </span>
            </div>
            {f.message ? <p className="post-text">{f.message}</p> : <p className="post-text meta">Rating only, no message.</p>}
            <div className="post-foot">
              <span className="meta">{f.rating ? `Rating: ${faces[f.rating - 1]} ${f.rating} / 4` : ""}</span>
              <button className={f.reviewed ? "reopen-btn" : "resolve-btn"} onClick={() => toggleReviewed(f)}>
                {f.reviewed ? "↩ Mark as new" : "✔ Mark as reviewed"}
              </button>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
