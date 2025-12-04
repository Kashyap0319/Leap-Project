'use client';

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import toast from "react-hot-toast";
import { ApiClient } from "../../lib/api/client";
import type { LoginResponse } from "../../lib/api/types";

interface AuthContextProps {
  user?: LoginResponse["user"];
  token?: string;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextProps | undefined>(undefined);

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
  const [token, setToken] = useState<string | undefined>();
  const [user, setUser] = useState<LoginResponse["user"] | undefined>();
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    const stored = window.localStorage.getItem("observability-auth");
    if (stored) {
      const parsed = JSON.parse(stored) as { token: string; user: LoginResponse["user"] };
      setToken(parsed.token);
      setUser(parsed.user);
    }
    setLoading(false);
  }, []);

  const login = useCallback(async (email: string, password: string) => {
    setLoading(true);
    try {
      const result = await ApiClient.login(email, password);
      setToken(result.token);
      setUser(result.user);
      window.localStorage.setItem("observability-auth", JSON.stringify({ token: result.token, user: result.user }));
      toast.success("Welcome back, observability hero ✨");
    } catch (err) {
      toast.error((err as Error).message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const logout = useCallback(() => {
    setToken(undefined);
    setUser(undefined);
    window.localStorage.removeItem("observability-auth");
    toast("Signed out", { icon: "👋" });
  }, []);

  const value = useMemo(() => ({ token, user, loading, login, logout }), [token, user, loading, login, logout]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside AuthProvider");
  return ctx;
};
