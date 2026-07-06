"use client";

import { useEffect, useState } from "react";
import { useAuth } from "./providers";
import { apiFetch, getDeviceId } from "@/lib/api";

export default function Home() {
  const { user, loading } = useAuth();

  const [checking, setChecking] = useState(true);
  const [status, setStatus] = useState(null); // { marked, markedAt }
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  // When logged in, ask the backend whether this student already marked.
  useEffect(() => {
    if (loading) return;
    if (!user) {
      setChecking(false);
      return;
    }
    apiFetch("/api/attendance/status")
      .then((s) => setStatus(s))
      .catch(() => {})
      .finally(() => setChecking(false));
  }, [user, loading]);

  async function markPresent() {
    setError("");
    setSubmitting(true);
    try {
      const record = await apiFetch("/api/attendance/mark", {
        method: "POST",
        body: { deviceId: getDeviceId() },
      });
      setStatus({ marked: true, markedAt: record.markedAt });
    } catch (err) {
      // 409 => already marked (by this student or this device)
      if (err.status === 409) setStatus((s) => ({ ...(s || {}), marked: true }));
      setError(err.message || "Could not mark attendance.");
    } finally {
      setSubmitting(false);
    }
  }

  if (loading || (user && checking)) {
    return (
      <div className="card">
        <p className="muted">Loading…</p>
      </div>
    );
  }

  // Not logged in.
  if (!user) {
    return (
      <div className="card" style={{ textAlign: "center" }}>
        <h1>Welcome to Sriram College Attendance</h1>
        <p className="lead">Please log in with your roll number to mark attendance.</p>
        <a className="btn" href="/login" style={{ display: "inline-block", width: "auto", padding: "13px 28px", textDecoration: "none" }}>
          Go to Login
        </a>
      </div>
    );
  }

  // Already marked.
  if (status?.marked) {
    return (
      <div className="card">
        <div className="success-panel">
          <div className="check">✓</div>
          <h1>Attendance Marked</h1>
          <p className="lead">You are marked present, {user.name}.</p>
          <div className="summary">
            <div><span>Name</span><span>{user.name}</span></div>
            <div><span>Roll No</span><span>{user.rollNo}</span></div>
            <div><span>Department</span><span>{user.department}</span></div>
            {status.markedAt && (
              <div>
                <span>Time</span>
                <span>{new Date(status.markedAt).toLocaleString()}</span>
              </div>
            )}
          </div>
          <p className="muted" style={{ marginTop: 16 }}>
            Attendance can be marked only once per student and per device.
          </p>
        </div>
      </div>
    );
  }

  // Logged in, not yet marked.
  return (
    <div className="card">
      <h1>Mark Your Attendance</h1>
      <p className="lead">Confirm your details and mark yourself present.</p>

      {error && <div className="notice err">{error}</div>}

      <div className="summary" style={{ marginTop: 0, marginBottom: 20 }}>
        <div><span>Name</span><span>{user.name}</span></div>
        <div><span>Roll No</span><span>{user.rollNo}</span></div>
        <div><span>Department</span><span>{user.department}</span></div>
      </div>

      <button className="btn" onClick={markPresent} disabled={submitting}>
        {submitting ? "Submitting…" : "Mark Present"}
      </button>
      <p className="muted" style={{ marginTop: 12, textAlign: "center" }}>
        You can mark attendance only once, from one device.
      </p>
    </div>
  );
}
