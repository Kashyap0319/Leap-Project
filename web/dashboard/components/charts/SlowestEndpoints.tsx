'use client';

import { StatsSnapshot } from "../../lib/api/types";

export const SlowestEndpoints = ({ data }: { data: StatsSnapshot["slowestEndpoints"] }) => (
  <div className="chart-card">
    <div>
      <p className="eyebrow">Top offenders</p>
      <h3>Slowest endpoints</h3>
    </div>
    <ol className="slow-list">
      {data.map((item) => (
        <li key={item.endpoint}>
          <span>{item.endpoint}</span>
          <span>{item.latency} ms</span>
        </li>
      ))}
    </ol>
  </div>
);
