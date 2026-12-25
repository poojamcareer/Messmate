import { useState, useEffect } from "react";
import "./features.css";
import "./admin.css";
import RoomsView from "./RoomsView";
import WeeklyPlanner from "./WeeklyPlanner";
import ComplaintBoard from "./ComplaintBoard";
import useComplaints from "./useComplaints";
import ProfilePage from "./ProfilePage";
import useProfile from "./useProfile";
import AdminStudents from "./AdminStudents";
import Overview from "./Overview";
import AdminAnnouncements from "./AdminAnnouncements";
import AdminFeedback from "./AdminFeedback";

/* ---------- Main admin app ---------- */
export default function AdminApp({ onLogout }) {
  const [tab, setTab] = useState("overview");
  const { complaints, error: complaintError, reload: reloadComplaints } = useComplaints();
  const { profile, save: saveProfile } = useProfile();
  const adminName = profile?.name || "Admin";

  // Use the same theme the user picked in Settings
  useEffect(() => {
    try {
      const s = JSON.parse(localStorage.getItem("messmate-settings")) || {};
      document.documentElement.setAttribute("data-theme", s.theme || "light");
      document.documentElement.setAttribute("data-accent", s.accent || "orange");
    } catch {
      /* ignore */
    }
  }, []);

  const openCount = complaints.filter((c) => c.status === "OPEN").length;

  const tabs = [
    ["overview", "📊 Overview"],
    ["students", "👥 Students"],
    ["rooms", "🏠 Rooms"],
    ["menu", "📅 Weekly Menu"],
    ["announcements", "📣 Announcements"],
    ["feedback", "💬 Feedback"],
    ["complaints", `📢 Complaints (${openCount})`],
  ];

  return (
    <div className="app">
      <header className="navbar">
        <h1 className="brand">🍽️ MessMate <span className="admin-pill">Admin</span></h1>
        <div className="nav-right">
          <button className="admin-chip" onClick={() => setTab("profile")} title="My profile">
            <span className="avatar">{adminName[0]}</span>
            <span className="profile-name">{adminName}</span>
          </button>
          <button className="admin-logout" onClick={onLogout}>Logout</button>
        </div>
      </header>

      {profile && !profile.employeeId && tab !== "profile" && (
        <div className="complete-banner">
          <span>⚠️ Please complete your profile: add your employee ID.</span>
          <button onClick={() => setTab("profile")}>Complete profile</button>
        </div>
      )}

      <div className="tabs">
        {tabs.map(([id, label]) => (
          <button key={id} className={tab === id ? "tab active" : "tab"} onClick={() => setTab(id)}>
            {label}
          </button>
        ))}
      </div>

      <main>
        {tab === "overview" && <Overview openComplaints={openCount} />}
        {tab === "students" && <AdminStudents />}
        {tab === "rooms" && <RoomsView />}
        {tab === "menu" && <WeeklyPlanner />}
        {tab === "announcements" && <AdminAnnouncements />}
        {tab === "profile" && profile && (
          <ProfilePage
            key={profile.id}
            isAdmin
            user={{
              name: profile.name,
              email: profile.email,
              phone: profile.phone || "",
              employeeId: profile.employeeId || "",
            }}
            onSave={saveProfile}
          />
        )}
        {tab === "feedback" && <AdminFeedback />}
        {tab === "complaints" && (
          <ComplaintBoard
            mode="admin"
            complaints={complaints}
            error={complaintError}
            onChanged={reloadComplaints}
          />
        )}
      </main>
    </div>
  );
}