import { useState, useEffect } from "react";
import "./features.css";
import ProfilePage from "./ProfilePage";
import useTodayMeals from "./useTodayMeals";
import WeekMenu from "./WeekMenu";
import ComplaintBoard from "./ComplaintBoard";
import useComplaints from "./useComplaints";
import TomorrowMeals from "./TomorrowMeals";
import useProfile from "./useProfile";
import "./reactions.css";
import useNotifications from "./useNotifications";
import { api } from "./api";

/* Notification types: icon and whether it is urgent */
const typeMeta = {
  "special-meal": { icon: "🎉", urgent: false },
  "special-snack": { icon: "🍪", urgent: false },
  "food-over": { icon: "⚠️", urgent: true },
  emergency: { icon: "🚫", urgent: true },
};

const defaultSettings = { notifOn: true, emergencyOn: true, theme: "light", accent: "orange" };

const accents = [
  { id: "orange", color: "#ff6b35" },
  { id: "green", color: "#2ea36b" },
  { id: "purple", color: "#7c5cff" },
  { id: "blue", color: "#2f80ed" },
];

const faqs = [
  { q: "How do I skip a meal?",
    a: "Open the Today tab and scroll to Tomorrow's meals. Tap Skip on the meal you will not eat. Skipping closes at 9:00 PM the day before, so the mess cooks only what is needed." },
  { q: "When is next week's menu published?",
    a: "Every Saturday evening. Open the Week Menu tab to see it." },
  { q: "How do I raise a complaint?",
    a: "Open the Complaints tab, choose a category, write your complaint and press Post. All students and the mess admin can see it." },
  { q: "How do I change my password?",
    a: "Open the profile menu at the top right, press Edit profile, and use Change password at the bottom of the page." },
  { q: "Why am I not getting notifications?",
    a: "Open Settings and check that Notifications is turned on. Turn on Emergency alerts too if you want mess closure and food-over notices." },
];

function loadSettings() {
  try {
    return { ...defaultSettings, ...JSON.parse(localStorage.getItem("messmate-settings")) };
  } catch {
    return defaultSettings;
  }
}

/* ---------- Notification bell ---------- */
function NotificationBell({ items, enabled, onRead, onMarkAll }) {
  const [open, setOpen] = useState(false);
  const unread = items.filter((n) => !n.read).length;

  return (
    <div className="bell-wrap">
      <button className="icon-btn" onClick={() => setOpen(!open)} aria-label="Notifications">
        {enabled ? "🔔" : "🔕"}
        {enabled && unread > 0 && <span className="dot">{unread}</span>}
      </button>

      {open && (
        <div className="notif-panel">
          <div className="notif-head">
            <h4>Notifications</h4>
            {enabled && unread > 0 && (
              <button className="link-btn" onClick={onMarkAll}>Mark all as read</button>
            )}
          </div>

          {!enabled && (
            <p className="empty">Notifications are turned off. You can turn them on in Settings.</p>
          )}
          {enabled && items.length === 0 && <p className="empty">You're all caught up 🎉</p>}

          {enabled && items.map((n) => (
            <div key={n.id}
                 className={`notif ${n.read ? "" : "unread"} ${typeMeta[n.type].urgent ? "urgent" : ""}`}
                 onClick={() => onRead(n.id)}>
              <span className="notif-icon">{typeMeta[n.type].icon}</span>
              <div>
                <strong>{n.title}</strong>
                <p>{n.message}</p>
                <span className="meta">{n.time}</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

/* ---------- Profile menu (top right) ---------- */
function ProfileMenu({ user, onEdit, onLogout }) {
  const [open, setOpen] = useState(false);

  return (
    <div className="profile">
      <button className="profile-btn" onClick={() => setOpen(!open)}>
        <span className="avatar">{user.name[0]}</span>
        <span className="profile-name">{user.name}</span>
        <span className="chevron">{open ? "▲" : "▼"}</span>
      </button>

      {open && (
        <div className="profile-card">
          <div className="avatar big">{user.name[0]}</div>
          <h4>{user.name}</h4>
          <p>📧 {user.email}</p>
          <p>📞 {user.phone}</p>
          <p>🏠 Room {user.room}</p>
          <button className="edit-profile-btn" onClick={() => { setOpen(false); onEdit(); }}>
            ✏️ Edit profile
          </button>
          <button className="logout" onClick={onLogout}>Logout</button>
        </div>
      )}
    </div>
  );
}

/* ---------- One meal card with real likes and comments ---------- */
function MealCard({ meal, onLike, onComment, onDeleteComment }) {
  const [showComments, setShowComments] = useState(false);
  const [text, setText] = useState("");
  const [message, setMessage] = useState("");

  async function like() {
    setMessage("");
    try {
      await onLike(meal.id);
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function addComment(e) {
    e.preventDefault();
    if (!text.trim()) return;
    try {
      await onComment(meal.id, text.trim());
      setText("");
      setMessage("");
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function remove(id) {
    try {
      await onDeleteComment(id);
    } catch (err) {
      setMessage(err.message);
    }
  }

  const timeOf = (iso) =>
    new Date(iso).toLocaleTimeString("en-IN", { hour: "numeric", minute: "2-digit" });

  return (
    <div className={`meal-card ${meal.special ? "special" : ""}`}>
      <div className="meal-head">
        <span className="meal-icon">{meal.icon}</span>
        <div>
          <h3>{meal.type} {meal.special && <span className="special-badge">⭐ Special</span>}</h3>
          <p className="time">{meal.time}</p>
        </div>
      </div>

      <ul className="items">
        {meal.items.map((item) => (
          <li key={item}>{item}</li>
        ))}
      </ul>

      <div className="actions">
        <button className={`like ${meal.likedByMe ? "on" : ""}`} onClick={like}>
          {meal.likedByMe ? "❤️" : "🤍"} {meal.likes}
        </button>
        <button className="comment-btn" onClick={() => setShowComments(!showComments)}>
          💬 {meal.comments.length}
        </button>
      </div>

      {showComments && (
        <div className="comments">
          {meal.comments.length === 0 && <p className="time">No comments yet. Be the first!</p>}
          {meal.comments.map((c) => (
            <div className={`comment ${c.mine ? "mine" : ""}`} key={c.id}>
              <div>
                <strong>{c.mine ? "You" : c.author}</strong> {c.text}
                <span className="comment-time">{timeOf(c.createdAt)}</span>
              </div>
              {c.mine && (
                <button className="del-comment" title="Delete my comment" onClick={() => remove(c.id)}>✕</button>
              )}
            </div>
          ))}
          <form className="comment-form" onSubmit={addComment}>
            <input
              placeholder="Write a comment..."
              maxLength={300}
              value={text}
              onChange={(e) => setText(e.target.value)}
            />
            <button type="submit">Send</button>
          </form>
        </div>
      )}

      {message && <p className="comment-error">{message}</p>}
    </div>
  );
}

/* ---------- Settings ---------- */
function Switch({ on, onChange }) {
  return (
    <button className={`switch ${on ? "on" : ""}`}
            onClick={() => onChange(!on)}
            role="switch" aria-checked={on}>
      <span className="knob" />
    </button>
  );
}

function Feedback() {
  const [rating, setRating] = useState(0);
  const [text, setText] = useState("");
  const [anonymous, setAnonymous] = useState(false);
  const [sent, setSent] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function send(e) {
    e.preventDefault();
    if (!rating && !text.trim()) {
      setError("Please choose a rating or write a message.");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await api("/api/feedback", {
        method: "POST",
        body: JSON.stringify({ rating: rating || null, message: text.trim(), anonymous }),
      });
      setSent(true);
      setRating(0);
      setText("");
    } catch (err) {
      setError(err.message);
    }
    setBusy(false);
  }

  return (
    <div className="setting-card">
      <h3>💬 Feedback</h3>
      <span className="label">How is the mess working for you?</span>
      <div className="rating">
        {["😞", "😐", "🙂", "😍"].map((emoji, i) => (
          <button type="button" key={emoji}
                  className={rating === i + 1 ? "active" : ""}
                  onClick={() => { setRating(rating === i + 1 ? 0 : i + 1); setSent(false); setError(""); }}>
            {emoji}
          </button>
        ))}
      </div>
      <form onSubmit={send}>
        <textarea
          rows={3}
          maxLength={1000}
          placeholder="Tell the mess what to improve..."
          value={text}
          onChange={(e) => { setText(e.target.value); setSent(false); setError(""); }}
        />
        <label className="check" style={{ marginBottom: 12 }}>
          <input type="checkbox" checked={anonymous} onChange={(e) => setAnonymous(e.target.checked)} />
          Send anonymously (the admin will not see my name)
        </label>
        {error && <p className="field-error">{error}</p>}
        <button type="submit" className="post-btn" disabled={busy}>
          {busy ? "Sending..." : "Send feedback"}
        </button>
      </form>
      {sent && <p className="thanks">Thank you! Your feedback was sent to the mess admin. 🙏</p>}
    </div>
  );
}

function Settings({ settings, onChange }) {
  return (
    <section>
      <div className="section-head">
        <h2>Settings</h2>
        <p>Manage notifications, appearance, help and feedback.</p>
      </div>

      <div className="settings-grid">
        <div className="setting-card">
          <h3>🔔 Notifications</h3>
          <div className="setting-row">
            <div>
              <strong>Notifications</strong>
              <p>Special meals, special snacks and mess updates</p>
            </div>
            <Switch on={settings.notifOn} onChange={(v) => onChange("notifOn", v)} />
          </div>
          <div className={`setting-row ${settings.notifOn ? "" : "disabled"}`}>
            <div>
              <strong>Emergency alerts</strong>
              <p>Mess closed or food over. Recommended to keep on.</p>
            </div>
            <Switch on={settings.emergencyOn} onChange={(v) => onChange("emergencyOn", v)} />
          </div>
        </div>

        <div className="setting-card">
          <h3>🎨 Appearance</h3>
          <span className="label">Theme</span>
          <div className="segmented">
            <button className={settings.theme === "light" ? "active" : ""}
                    onClick={() => onChange("theme", "light")}>☀️ Light</button>
            <button className={settings.theme === "dark" ? "active" : ""}
                    onClick={() => onChange("theme", "dark")}>🌙 Dark</button>
          </div>
          <span className="label">Accent colour</span>
          <div className="swatches">
            {accents.map((a) => (
              <button key={a.id} aria-label={a.id}
                      className={`swatch ${settings.accent === a.id ? "active" : ""}`}
                      style={{ background: a.color }}
                      onClick={() => onChange("accent", a.id)} />
            ))}
          </div>
        </div>

        <div className="setting-card">
          <h3>❓ Help</h3>
          {faqs.map((f) => (
            <details key={f.q}>
              <summary>{f.q}</summary>
              <p>{f.a}</p>
            </details>
          ))}
          <p className="label" style={{ marginTop: 14 }}>
            Still stuck? Please ask the mess admin at the mess office.
          </p>
        </div>

        <Feedback />
      </div>
    </section>
  );
}

/* ---------- Main app ---------- */
export default function StudentApp({ onLogout }) {
  const { meals: todayMeals, error: menuError, loading: menuLoading,
          toggleLike, addComment, deleteComment } = useTodayMeals();
  const { complaints, error: complaintError, reload: reloadComplaints } = useComplaints();

  const [tab, setTab] = useState("today");
  const { notifications, markRead, markAllRead } = useNotifications();
  const [settings, setSettings] = useState(loadSettings);

  // The real profile from the database (the same record complaints and skips use)
  const { profile, save: saveProfile } = useProfile();
  const user = {
    name: profile?.name || "...",
    email: profile?.email || "",
    phone: profile?.phone || "",
    room: profile?.roomNo || "-",
  };

  // Apply theme and accent to the page, and remember them
  useEffect(() => {
    document.documentElement.setAttribute("data-theme", settings.theme);
    document.documentElement.setAttribute("data-accent", settings.accent);
    localStorage.setItem("messmate-settings", JSON.stringify(settings));
  }, [settings]);

  const today = new Date().toLocaleDateString("en-IN", {
    weekday: "long", day: "numeric", month: "long",
  });

  function updateSetting(key, value) {
    setSettings((prev) => ({ ...prev, [key]: value }));
  }

  // Which notifications the student should see, based on their settings
  const visibleNotifications = settings.notifOn
    ? notifications.filter((n) => settings.emergencyOn || !typeMeta[n.type].urgent)
    : [];

  const urgentUnread = visibleNotifications.find((n) => typeMeta[n.type].urgent && !n.read && n.fresh);

  const tabs = [
    ["today", "🍽️ Today"],
    ["week", "📅 Week Menu"],
    ["complaints", "📢 Complaints"],
    ["settings", "⚙️ Settings"],
  ];

  return (
    <div className="app">
      <header className="navbar">
        <h1 className="brand">🍽️ MessMate</h1>
        <div className="nav-right">
          <NotificationBell
            items={visibleNotifications}
            enabled={settings.notifOn}
            onRead={markRead}
            onMarkAll={markAllRead}
          />
          <ProfileMenu user={user} onEdit={() => setTab("profile")} onLogout={onLogout} />
        </div>
      </header>

      {urgentUnread && (
        <div className="alert-bar">
          <span>
            {typeMeta[urgentUnread.type].icon} <strong>{urgentUnread.title}:</strong>{" "}
            {urgentUnread.message}
          </span>
          <button onClick={() => markRead(urgentUnread.id)}>Dismiss</button>
        </div>
      )}

      <div className="tabs">
        {tabs.map(([id, label]) => (
          <button key={id}
                  className={tab === id ? "tab active" : "tab"}
                  onClick={() => setTab(id)}>
            {label}
          </button>
        ))}
      </div>

      <main>
        {tab === "today" && (
          <>
            <section className="hero">
              <h2>Today's Menu</h2>
              <p>{today}</p>
            </section>

            {menuError && <p className="empty">{menuError}</p>}
            {!menuLoading && !menuError && todayMeals.length === 0 && (
              <p className="empty">Today's menu has not been added yet.</p>
            )}

            <div className="meal-grid">
              {todayMeals.map((meal) => (
                <MealCard key={meal.id} meal={meal}
                          onLike={toggleLike} onComment={addComment}
                          onDeleteComment={deleteComment} />
              ))}
            </div>

            <TomorrowMeals />
          </>
        )}

        {tab === "week" && <WeekMenu />}

        {tab === "complaints" && (
          <ComplaintBoard
            mode="student"
            complaints={complaints}
            error={complaintError}
            onChanged={reloadComplaints}
          />
        )}

        {tab === "settings" && <Settings settings={settings} onChange={updateSetting} />}
        {tab === "profile" && profile && (
          <ProfilePage key={profile.id} user={user} onSave={saveProfile} />
        )}
      </main>
    </div>
  );
}