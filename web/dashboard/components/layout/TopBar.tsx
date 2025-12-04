'use client';

import { useAuth } from "../providers/AuthProvider";

export const TopBar = () => {
  const { user, logout } = useAuth();
  return (
    <header className="topbar">
      <div>
        <p className="eyebrow">Realtime Status</p>
        <h2>Observability Command</h2>
      </div>
      <div className="user-pill">
        <span>{user?.name}</span>
        <button onClick={logout}>Sign out</button>
      </div>
    </header>
  );
};
