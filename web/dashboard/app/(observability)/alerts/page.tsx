'use client';

import useSWR from "swr";
import { ApiClient } from "../../lib/api/client";
import { useAuth } from "../../components/providers/AuthProvider";
import { AlertList } from "../../components/alerts/AlertList";

export default function AlertsPage() {
  const { token } = useAuth();
  const { data: alerts = [] } = useSWR(token ? ["alerts"] : null, () => ApiClient.fetchAlerts(token!));

  return (
    <div className="stack">
      <h2>Intelligent Alerts</h2>
      <p>Slow latency, 5xx spikes, and rate-limit anomalies stream in here with full metadata.</p>
      <AlertList alerts={alerts} />
    </div>
  );
}
