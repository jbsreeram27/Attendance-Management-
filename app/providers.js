"use client";

import { createContext, useContext, useEffect, useState } from "react";
import { apiFetch, setToken, getToken } from "@/lib/api";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // On load, if a token exists, fetch the current user.
  useEffect(() => {
    const token = getToken();
    if (!token) {
      setLoading(false);
      return;
    }
    apiFetch("/api/auth/me")
      .then((u) => setUser(u))
      .catch(() => {
        setToken(null);
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  async function login(rollNo, password) {
    const data = await apiFetch("/api/auth/login", {
      method: "POST",
      auth: false,
      body: { rollNo, password },
    });
    setToken(data.token);
    setUser(data);
    return data;
  }

  async function register(payload) {
    const data = await apiFetch("/api/auth/register", {
      method: "POST",
      auth: false,
      body: payload,
    });
    setToken(data.token);
    setUser(data);
    return data;
  }

  function logout() {
    setToken(null);
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
