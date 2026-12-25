import { useState } from "react";
import "./students.css";
import useStudents from "./useStudents";

const floorNames = { 1: "1st floor", 2: "2nd floor", 3: "3rd floor" };
const statusText = { INVITED: "Invited", ACTIVE: "Active", DEACTIVATED: "Deactivated" };

export default function AdminStudents() {
  const { students, hostel, error, addStudent, moveStudent, setActive, newCode } = useStudents();

  const [form, setForm] = useState({ name: "", email: "", phone: "", roomNo: "" });
  const [message, setMessage] = useState("");
  const [issued, setIssued] = useState(null); // { name, email, code }
  const [filter, setFilter] = useState("All");
  const [search, setSearch] = useState("");
  const [busy, setBusy] = useState(false);

  const rooms = hostel ? hostel.rooms : [];
  const floors = [...new Set(rooms.map((r) => r.floor))].sort();
  const freeRooms = rooms.filter((r) => r.emptyBeds > 0);

  function field(name, value) {
    setForm({ ...form, [name]: value });
    setMessage("");
  }

  async function add(e) {
    e.preventDefault();
    setMessage("");
    setBusy(true);
    try {
      const result = await addStudent({
        name: form.name.trim(),
        email: form.email.trim(),
        phone: form.phone.trim(),
        roomNo: form.roomNo,
      });
      setIssued({ name: result.student.name, email: result.student.email, code: result.activationCode });
      setForm({ name: "", email: "", phone: "", roomNo: "" });
    } catch (err) {
      setMessage(err.message);
    }
    setBusy(false);
  }

  async function giveNewCode(student) {
    setMessage("");
    try {
      const result = await newCode(student.id);
      setIssued({ name: student.name, email: student.email, code: result.activationCode });
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function move(student, roomNo) {
    setMessage("");
    try {
      await moveStudent(student.id, roomNo);
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function toggleActive(student) {
    setMessage("");
    try {
      await setActive(student.id, student.status === "DEACTIVATED");
    } catch (err) {
      setMessage(err.message);
    }
  }

  async function copyCode() {
    try {
      await navigator.clipboard.writeText(issued.code);
    } catch {
      /* copying is optional */
    }
  }

  const q = search.trim().toLowerCase();
  const shown = students.filter(
    (s) =>
      (filter === "All" || s.status === filter.toUpperCase()) &&
      (q === "" || [s.name, s.email, s.roomNo || ""].some((v) => v.toLowerCase().includes(q)))
  );

  return (
    <section>
      <div className="section-head">
        <h2>Students and Beds</h2>
        <p>Add each student's email, give them a bed, and hand over their activation code. Only emails added here can sign up.</p>
      </div>

      {error && <p className="field-error">{error}</p>}

      {hostel && (
        <>
          <div className="bed-summary">
            <div className="stat-card"><span className="stat-label">🛏️ Total beds</span><strong className="stat-number">{hostel.totalBeds}</strong></div>
            <div className="stat-card"><span className="stat-label">👥 Occupied</span><strong className="stat-number">{hostel.occupiedBeds}</strong></div>
            <div className="stat-card"><span className="stat-label">✅ Empty beds</span><strong className="stat-number ok">{hostel.emptyBeds}</strong></div>
          </div>

          <div className="setting-card free-panel">
            <h3>Where there is space</h3>
            <p className="label">Tap a room to put it in the form below.</p>
            {floors.map((f) => {
              const free = rooms.filter((r) => r.floor === f && r.emptyBeds > 0);
              return (
                <div className="free-row" key={f}>
                  <strong>{floorNames[f] || `Floor ${f}`}</strong>
                  <div className="free-chips">
                    {free.length === 0 && <span className="meta">All beds taken</span>}
                    {free.map((r) => (
                      <button key={r.roomNo} type="button"
                              className={`free-chip ${form.roomNo === r.roomNo ? "picked" : ""}`}
                              onClick={() => field("roomNo", r.roomNo)}>
                        Room {r.roomNo} · {r.emptyBeds} free
                      </button>
                    ))}
                  </div>
                </div>
              );
            })}
          </div>
        </>
      )}

      {issued && (
        <div className="code-box">
          <strong>Activation code for {issued.name}</strong>
          <div className="code-row">
            <span className="code">{issued.code}</span>
            <button type="button" onClick={copyCode}>Copy</button>
          </div>
          <p>
            Give this code to the student. It is shown <b>only once</b> and works for 7 days.
            They open the login page, choose <b>Student</b>, press <b>Activate your account</b>,
            and enter <b>{issued.email}</b>, this code, and a password of their own.
          </p>
          <button type="button" className="plan-btn" onClick={() => setIssued(null)}>Done</button>
        </div>
      )}

      <form className="post-box" onSubmit={add}>
        <h3>➕ Add a student</h3>
        <div className="form-row">
          <input type="text" placeholder="Full name" value={form.name}
                 onChange={(e) => field("name", e.target.value)} />
          <input type="text" placeholder="Email (their login ID)" value={form.email}
                 onChange={(e) => field("email", e.target.value)} />
        </div>
        <div className="form-row">
          <input type="text" placeholder="Phone (optional)" value={form.phone}
                 onChange={(e) => field("phone", e.target.value)} />
          <select value={form.roomNo} onChange={(e) => field("roomNo", e.target.value)}>
            <option value="">Choose a room with an empty bed</option>
            {freeRooms.map((r) => (
              <option key={r.roomNo} value={r.roomNo}>
                Room {r.roomNo} · {r.emptyBeds} bed{r.emptyBeds > 1 ? "s" : ""} free ({floorNames[r.floor] || `floor ${r.floor}`})
              </option>
            ))}
          </select>
        </div>
        {message && <p className="field-error">{message}</p>}
        <button type="submit" className="post-btn" disabled={busy}>
          {busy ? "Adding..." : "Add student and get code"}
        </button>
      </form>

      <div className="student-tools">
        <div className="chips">
          {["All", "Invited", "Active", "Deactivated"].map((f) => (
            <button key={f} className={filter === f ? "chip active" : "chip"} onClick={() => setFilter(f)}>
              {f}
            </button>
          ))}
        </div>
        <input type="text" className="search-box" placeholder="Search name, email or room..."
               value={search} onChange={(e) => setSearch(e.target.value)} />
      </div>

      <div className="table-wrap">
        <table className="week-table student-table">
          <thead>
            <tr><th>Name</th><th>Email</th><th>Room</th><th>Status</th><th>Actions</th></tr>
          </thead>
          <tbody>
            {shown.length === 0 && (
              <tr><td colSpan={5} className="meta">No students found.</td></tr>
            )}
            {shown.map((s) => (
              <tr key={s.id}>
                <td className="day">{s.name}</td>
                <td>{s.email}</td>
                <td>
                  <select value={s.roomNo || ""} onChange={(e) => move(s, e.target.value)}>
                    {!s.roomNo && <option value="">No room</option>}
                    {rooms
                      .filter((r) => r.roomNo === s.roomNo || r.emptyBeds > 0)
                      .map((r) => (
                        <option key={r.roomNo} value={r.roomNo}>Room {r.roomNo}</option>
                      ))}
                  </select>
                </td>
                <td><span className={`status-pill ${s.status.toLowerCase()}`}>{statusText[s.status]}</span></td>
                <td className="row-actions">
                  <button type="button" onClick={() => giveNewCode(s)} title="New activation code or password reset">
                    🔑 New code
                  </button>
                  <button type="button" onClick={() => toggleActive(s)}>
                    {s.status === "DEACTIVATED" ? "✅ Reactivate" : "⛔ Deactivate"}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
