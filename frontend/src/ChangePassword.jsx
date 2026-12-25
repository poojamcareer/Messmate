import { useState } from "react";
import { api, setToken } from "./api";

// "Change my password" card, used on the profile page of students and admins
export default function ChangePassword() {
  const [form, setForm] = useState({ current: "", next: "", again: "" });
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [done, setDone] = useState(false);
  const [busy, setBusy] = useState(false);

  function change(field, value) {
    setForm({ ...form, [field]: value });
    setError("");
    setDone(false);
  }

  async function submit(e) {
    e.preventDefault();
    if (!form.current || !form.next) {
      setError("Please fill in all the boxes.");
      return;
    }
    if (form.next !== form.again) {
      setError("The two new passwords do not match.");
      return;
    }

    setBusy(true);
    try {
      const result = await api("/api/auth/change-password", {
        method: "POST",
        body: JSON.stringify({ currentPassword: form.current, newPassword: form.next }),
      });
      // The server gives a fresh token, so this device stays logged in
      setToken(result.token);
      setForm({ current: "", next: "", again: "" });
      setDone(true);
    } catch (err) {
      setError(err.message);
    }
    setBusy(false);
  }

  const type = show ? "text" : "password";

  return (
    <form className="setting-card" style={{ marginTop: 24, maxWidth: 560 }} onSubmit={submit}>
      <h3>🔒 Change password</h3>

      <div className="pfield">
        <label>Current password</label>
        <input type={type} value={form.current} autoComplete="current-password"
               onChange={(e) => change("current", e.target.value)} />
      </div>
      <div className="pfield">
        <label>New password</label>
        <input type={type} value={form.next} autoComplete="new-password"
               onChange={(e) => change("next", e.target.value)} />
        <span className="hint">At least 8 characters, with a letter and a number.</span>
      </div>
      <div className="pfield">
        <label>Type the new password again</label>
        <input type={type} value={form.again} autoComplete="new-password"
               onChange={(e) => change("again", e.target.value)} />
      </div>

      <label className="check" style={{ marginBottom: 12 }}>
        <input type="checkbox" checked={show} onChange={(e) => setShow(e.target.checked)} />
        Show passwords
      </label>

      {error && <p className="field-error">{error}</p>}
      {done && (
        <p className="thanks">
          ✅ Password changed. You were logged out of every other device.
        </p>
      )}

      <div className="btn-row">
        <button type="submit" className="save-btn" disabled={busy}>
          {busy ? "Saving..." : "Change password"}
        </button>
      </div>
    </form>
  );
}
