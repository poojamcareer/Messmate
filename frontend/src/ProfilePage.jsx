import { useState } from "react";
import "./profile.css";
import ChangePassword from "./ChangePassword";

// One profile page for both roles.
//   Student: name and phone can be changed. Email and room are fixed.
//   Admin:   name, phone and employee ID can be changed. The company email is the login ID.
export default function ProfilePage({ user, onSave, isAdmin = false }) {
  const [form, setForm] = useState({
    name: user.name || "",
    phone: user.phone || "",
    employeeId: user.employeeId || "",
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState("");
  const [saved, setSaved] = useState(false);
  const [busy, setBusy] = useState(false);

  function change(field, value) {
    setForm({ ...form, [field]: value });
    setSaved(false);
    setServerError("");
  }

  function validate() {
    const found = {};
    const digits = form.phone.replace(/\D/g, "");
    if (!form.name.trim()) found.name = "Please enter your name.";
    if (!isAdmin || form.phone.trim() !== "") {
      if (digits.length < 10 || digits.length > 13) {
        found.phone = "Enter a valid phone number (10 to 13 digits).";
      }
    }
    if (isAdmin && !form.employeeId.trim()) found.employeeId = "Please enter your employee ID.";
    return found;
  }

  async function submit(e) {
    e.preventDefault();
    const found = validate();
    setErrors(found);
    setServerError("");
    if (Object.keys(found).length > 0) return;

    setBusy(true);
    try {
      await onSave({
        name: form.name.trim(),
        phone: form.phone.trim(),
        employeeId: isAdmin ? form.employeeId.trim() : null,
      });
      setSaved(true);
    } catch (err) {
      setServerError(err.message);
    }
    setBusy(false);
  }

  function reset() {
    setForm({ name: user.name || "", phone: user.phone || "", employeeId: user.employeeId || "" });
    setErrors({});
    setServerError("");
    setSaved(false);
  }

  return (
    <section>
      <div className="section-head">
        <h2>{isAdmin ? "Admin Profile" : "Edit Profile"}</h2>
        <p>
          {isAdmin
            ? "Keep your staff details up to date. Students and the college can see who manages the mess."
            : "Keep your details up to date so the mess admin can reach you."}
        </p>
      </div>

      <div className="profile-layout">
        <div className="setting-card profile-summary">
          <div className="avatar big">{(form.name.trim()[0] || "?").toUpperCase()}</div>
          <h3>{form.name || "Your name"}</h3>
          <p className="label">📧 {user.email}</p>
          {isAdmin ? (
            <p className="label">🪪 Employee ID: {user.employeeId || "not added yet"}</p>
          ) : (
            <p className="label">🏠 Room {user.room || "-"}</p>
          )}
        </div>

        <form className="setting-card" onSubmit={submit}>
          <div className="pfield">
            <label>Full name</label>
            <input value={form.name} onChange={(e) => change("name", e.target.value)} />
            {errors.name && <span className="field-error">{errors.name}</span>}
          </div>

          {isAdmin && (
            <div className="pfield">
              <label>Employee ID</label>
              <input value={form.employeeId}
                     placeholder="For example EMP-1024"
                     onChange={(e) => change("employeeId", e.target.value)} />
              {errors.employeeId && <span className="field-error">{errors.employeeId}</span>}
            </div>
          )}

          <div className="pfield">
            <label>{isAdmin ? "Company email" : "College email"}</label>
            <input value={user.email} disabled />
            <span className="hint">
              This is your login ID. It is your official {isAdmin ? "company" : "college"} account and can't be changed here.
            </span>
          </div>

          <div className="pfield">
            <label>Phone number{isAdmin ? " (optional)" : ""}</label>
            <input type="tel" value={form.phone} onChange={(e) => change("phone", e.target.value)} />
            {errors.phone && <span className="field-error">{errors.phone}</span>}
          </div>

          {!isAdmin && (
            <div className="pfield">
              <label>Room number</label>
              <input value={user.room || "-"} disabled />
              <span className="hint">Your room is assigned by the mess admin.</span>
            </div>
          )}

          {serverError && <p className="field-error">{serverError}</p>}

          <div className="btn-row">
            <button type="button" className="ghost-btn" onClick={reset}>Reset</button>
            <button type="submit" className="save-btn" disabled={busy}>
              {busy ? "Saving..." : "Save changes"}
            </button>
          </div>

          {saved && <p className="thanks">✅ Profile updated.</p>}
        </form>
      </div>

      <ChangePassword />
    </section>
  );
}