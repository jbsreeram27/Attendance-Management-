"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "../providers";

export default function LoginPage() {
  const router = useRouter();
  const { login, register } = useAuth();
  const [mode, setMode] = useState("login"); // "login" | "register"
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [form, setForm] = useState({
    name: "",
    rollNo: "",
    department: "",
    password: "",
  });

  function update(field) {
    return (e) => setForm((f) => ({ ...f, [field]: e.target.value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setBusy(true);
    try {
      if (mode === "login") {
        await login(form.rollNo.trim(), form.password);
      } else {
        await register({
          name: form.name.trim(),
          rollNo: form.rollNo.trim(),
          department: form.department.trim(),
          password: form.password,
        });
      }
      router.push("/");
    } catch (err) {
      setError(err.message || "Something went wrong.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="card" style={{ maxWidth: 460, margin: "0 auto" }}>
      <div className="tabs">
        <button
          className={mode === "login" ? "tab active" : "tab"}
          onClick={() => { setMode("login"); setError(""); }}
          type="button"
        >
          Login
        </button>
        <button
          className={mode === "register" ? "tab active" : "tab"}
          onClick={() => { setMode("register"); setError(""); }}
          type="button"
        >
          Register
        </button>
      </div>

      <h1 style={{ marginTop: 18 }}>
        {mode === "login" ? "Student Login" : "Create your account"}
      </h1>
      <p className="lead">
        {mode === "login"
          ? "Log in with your roll number to mark attendance."
          : "Register once with your roll number, then log in to mark attendance."}
      </p>

      {error && <div className="notice err">{error}</div>}

      <form onSubmit={handleSubmit}>
        {mode === "register" && (
          <>
            <div className="field">
              <label htmlFor="name">Full Name</label>
              <input id="name" type="text" required value={form.name}
                onChange={update("name")} placeholder="e.g. Priya Sharma" />
            </div>
            <div className="field">
              <label htmlFor="department">Department / Class</label>
              <input id="department" type="text" required value={form.department}
                onChange={update("department")} placeholder="e.g. B.Sc Computer Science" />
            </div>
          </>
        )}
        <div className="field">
          <label htmlFor="rollNo">Roll Number</label>
          <input id="rollNo" type="text" required value={form.rollNo}
            onChange={update("rollNo")} placeholder="e.g. 21CS045" autoComplete="username" />
        </div>
        <div className="field">
          <label htmlFor="password">Password</label>
          <input id="password" type="password" required value={form.password}
            onChange={update("password")} placeholder="••••••••"
            autoComplete={mode === "login" ? "current-password" : "new-password"} />
        </div>
        <button className="btn" type="submit" disabled={busy}>
          {busy ? "Please wait…" : mode === "login" ? "Log in" : "Register"}
        </button>
      </form>
    </div>
  );
}
