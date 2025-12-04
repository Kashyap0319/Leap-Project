'use client';

import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip } from "recharts";
import { StatsSnapshot } from "../../lib/api/types";

export const LatencyChart = ({ data }: { data: StatsSnapshot["avgLatencyByEndpoint"] }) => (
  <div className="chart-card">
    <div>
      <p className="eyebrow">Latency</p>
      <h3>Avg per endpoint</h3>
    </div>
    <ResponsiveContainer width="100%" height={260}>
      <BarChart data={data}>
        <XAxis dataKey="endpoint" stroke="#5f6783" />
        <YAxis stroke="#5f6783" />
        <Tooltip />
        <Bar dataKey="avgLatency" fill="#ff5f5d" radius={[4, 4, 0, 0]} />
      </BarChart>
    </ResponsiveContainer>
  </div>
);
