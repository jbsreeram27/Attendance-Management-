"use client";

import { useEffect, useState } from "react";
import { useAuth } from "../providers";
import { apiFetch } from "@/lib/api";

export default function AdminPage() {
  const { user, loading } = useAuth();
  const [records, setRecords] = useState([]);
  const [busy, setBusy] = useState(true);
  const [error, setError] = useState("");

  async function load() {
    setBusy(true);
    setError("");
    try {
      const data = await apiFetch("/api/attendance/all");
      setRecords(data || []);
    } catch (err) {
      setError(err.message || "Could not load records.");
    } finally {
      setBusy(false);
    }
  }

  useEffect(() => {
    if (loading) return;
    if (user?.role === "ADMIN") load();
    else setBusy(false);
  }, [user, loading]);

  function exportCsv() {
    const header = ["#", "Name", "Roll No", "Department", "Marked At"];
    const rows = records.map((r, i) => [
      i + 1, r.name, r.rollNo, r.department,
      new Date(r.markedAt).toLocaleString(),
    ]);
    const csv = [header, ...rows]
      .map((row) => row.map((c) => `"${String(c).replace(/"/g, '""')}"`).join(","))
      .join("\n");
    const blob = new Blob([csv], { type: "text/csv" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "sriram-college-attendance.csv";
    a.click();
    URL.revokeObjectURL(url);
  }

  if (loading) {
    return <div className="card"><p className="muted">Loading…</p></div>;
  }

  if (!user || user.role !== "ADMIN") {
    return (
      <div className="card" style={{ textAlign: "center" }}>
        <h1>Admin only</h1>
        <p className="lead">Please log in with an administrator account to view records.</p>
        <a className="btn" href="/login" style={{ display: "inline-block", width: "auto", padding: "13px 28px", textDecoration: "none" }}>
          Go to Login
        </a>
      </div>
    );
  }

  return (
    <div className="card">
      <div className="toolbar">
        <div>
          <h1 style={{ margin: 0 }}>Attendance Records</h1>
          <span className="muted">Sriram College — admin view</span>
        </div>
        <div style={{ display: "flex", gap: 8, alignItems: "center" }}>
          <span className="badge">{records.length} present</span>
          <button className="btn-secondary" onClick={load}>Refresh</button>
          <button className="btn-secondary" onClick={exportCsv} disabled={!records.length}>
            Export CSV
          </button>
        </div>
      </div>

      {error && <div className="notice err">{error}</div>}

      {busy ? (
        <p className="muted">Loading…</p>
      ) : records.length === 0 ? (
        <div className="empty">No attendance has been marked yet.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>#</th><th>Name</th><th>Roll No</th><th>Department</th><th>Marked At</th>
              </tr>
            </thead>
            <tbody>
              {records.map((r, i) => (
                <tr key={r.id}>
                  <td>{i + 1}</td>
                  <td>{r.name}</td>
                  <td>{r.rollNo}</td>
                  <td>{r.department}</td>
                  <td>{new Date(r.markedAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
