import Link from "next/link";

export default function LandingPage() {
  // Landing page highlights product value and funnels to secure login.
  return (
    <main className="landing">
      <div className="landing__content">
        <p className="eyebrow">Leap API Monitoring</p>
        <h1>
          Stay ahead of slowdowns,<br /> errors, and noisy alerts.
        </h1>
        <p className="lede">
          Unified telemetry, intelligent alerts, and fast issue resolution workflows purpose-built for platform teams.
        </p>
        <div className="cta-row">
          <Link href="/login" className="btn btn--primary">
            Secure Login
          </Link>
          <Link href="/logs" className="btn btn--ghost">
            Explore Demo
          </Link>
        </div>
      </div>
      <div className="landing__panel">
        <div className="panel-card">
          <h3>Realtime Pulse</h3>
          <ul>
            <li>Latency heatmaps refreshed every 5 seconds</li>
            <li>Rate-limit breach insights</li>
            <li>Auto triage suggestions</li>
          </ul>
        </div>
      </div>
    </main>
  );
}
