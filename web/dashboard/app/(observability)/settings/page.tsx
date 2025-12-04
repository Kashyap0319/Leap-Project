'use client';

import { useState } from "react";

export default function SettingsPage() {
  const [rps, setRps] = useState(100);

  return (
    <div className="stack">
      <h2>Rate limit configuration</h2>
      <p>YAML-backed config renders here for quick overrides per service.</p>
      <label>
        Default RPS
        <input type="number" value={rps} onChange={(evt) => setRps(Number(evt.target.value))} />
      </label>
      <button className="btn btn--primary">Save override</button>
    </div>
  );
}
