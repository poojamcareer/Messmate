import { useState } from "react";
import "./login.css";
import { api } from "./api";

// Demo accounts created by the backend seeder. Remove this before you deploy.
const demoAccounts = {
  STUDENT: { email: "student@college.edu", password: "student123" },
  ADMIN: { email: "admin@messmate.com", password: "admin123" },
};

export default function Login({ onLogin }) {
  const [role, setRole] = useState("STUDENT");
  const [mode, setMode] = useState("login"); // "login" or "activate"
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [password2, setPassword2] = useState("");
  const [code, setCode] = useState("");
  const [show, setShow] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const activating = mode === "activate" && role === "STUDENT";

  function chooseRole(r) {
    setRole(r);
    setMode("login");
    setError("");
  }

  function finish(data) {
    onLogin({
      token: data.token,
      role: data.user.role,
      email: data.user.email,
      name: data.user.name,
      user: data.user,
    });
  }

  async function submit(e) {
    e.preventDefault();
    setError("");
    setBusy(true);

    try {
      // The Java backend checks the password and decides the real role
      const data = await api("/api/auth/login", {
        method: "POST",
        body: JSON.stringify({ email: email.trim().toLowerCase(), password }),
      });

      if (data.user.role !== role) {
        setError(
          role === "ADMIN"
            ? "This account is not an admin account."
            : "This is an admin account. Please choose Admin above."
        );
        setBusy(false);
        return;
      }
      finish(data);
    } catch (err) {
      setError(err.message);
    }
    setBusy(false);
  }

  async function activate(e) {
    e.preventDefault();
    setError("");

    if (password !== password2) {
      setError("The two passwords do not match.");
      return;
    }

    setBusy(true);
    try {
      const data = await api("/api/auth/activate", {
        method: "POST",
        body: JSON.stringify({
          email: email.trim().toLowerCase(),
          code: code.trim(),
          password,
        }),
      });
      finish(data);
    } catch (err) {
      setError(err.message);
    }
    setBusy(false);
  }

  function fillDemo() {
    setEmail(demoAccounts[role].email);
    setPassword(demoAccounts[role].password);
    setError("");
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-side">
          <span className="logo">🍽️</span>
          <h1>MessMate</h1>
          <p>
            Your hostel mess, made simple. See the menu, skip meals, share
            feedback and stay updated.
          </p>
        </div>

        <form className="login-form" onSubmit={activating ? activate : submit}>
          <h2>{activating ? "Activate your account 🔑" : "Welcome back 👋"}</h2>
          <p className="sub">
            {activating
              ? "Use the email and code the mess admin gave you, and choose your own password."
              : "Log in to continue"}
          </p>

          <div className="role-toggle">
            <button type="button" className={role === "STUDENT" ? "active" : ""}
                    onClick={() => chooseRole("STUDENT")}>
              🎓 Student
            </button>
            <button type="button" className={role === "ADMIN" ? "active" : ""}
                    onClick={() => chooseRole("ADMIN")}>
              🛠️ Admin
            </button>
          </div>

          <div className="field">
            <label>Email</label>
            <input type="email" placeholder="you@example.com"
                   value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>

          {activating && (
            <div className="field">
              <label>Activation code</label>
              <input type="text" placeholder="8 letters and numbers" maxLength={8}
                     value={code} onChange={(e) => setCode(e.target.value.toUpperCase())} />
            </div>
          )}

          <div className="field">
            <label>{activating ? "Choose a password" : "Password"}</label>
            <div className="pw-wrap">
              <input type={show ? "text" : "password"}
                     placeholder={activating ? "At least 8 characters, with a letter and a number" : "Your password"}
                     value={password} onChange={(e) => setPassword(e.target.value)} />
              <button type="button" onClick={() => setShow(!show)}>{show ? "🙈" : "👁️"}</button>
            </div>
          </div>

          {activating && (
            <div className="field">
              <label>Type the password again</label>
              <input type={show ? "text" : "password"} value={password2}
                     onChange={(e) => setPassword2(e.target.value)} />
            </div>
          )}

          {error && <p className="login-error">{error}</p>}

          <button type="submit" className="login-btn" disabled={busy}>
            {busy
              ? "Please wait..."
              : activating
                ? "Activate and log in"
                : `Log in as ${role === "ADMIN" ? "Admin" : "Student"}`}
          </button>

          {role === "STUDENT" && (
            <p className="demo-hint">
              {activating ? "Already activated? " : "First time here? "}
              <button type="button" onClick={() => { setMode(activating ? "login" : "activate"); setError(""); }}>
                {activating ? "Back to log in" : "Activate your account"}
              </button>
            </p>
          )}

          {/* The demo account buttons exist only while you run "npm run dev" on your laptop */}
          {import.meta.env.DEV && !activating && (
            <p className="demo-hint">
              Testing?{" "}
              <button type="button" onClick={fillDemo}>
                Use the demo {role.toLowerCase()} account
              </button>
            </p>
          )}
        </form>
      </div>
    </div>
  );
}