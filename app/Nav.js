"use client";

import { useAuth } from "./providers";

export default function Nav() {
  const { user, logout } = useAuth();

  return (
    <nav className="site-nav">
      <a href="/">Mark Attendance</a>
      {user?.role === "ADMIN" && <a href="/admin">Admin</a>}
      {user ? (
        <>
          <span className="nav-user">{user.name}</span>
          <button className="nav-btn" onClick={logout}>
            Log out
          </button>
        </>
      ) : (
        <a href="/login">Login</a>
      )}
    </nav>
  );
}
