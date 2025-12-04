'use client';

import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer } from "recharts";
import { StatsSnapshot } from "../../lib/api/types";

export const ErrorRateChart = ({ data }: { data: StatsSnapshot["errorRateSeries"] }) => (
  <div className="chart-card">
    <div>
      <p className="eyebrow">Reliability</p>
      <h3>Error-rate trend</h3>
    </div>
    <ResponsiveContainer width="100%" height={260}>
      <LineChart data={data}>
        <XAxis dataKey="bucket" stroke="#5f6783" />
        <YAxis unit="%" stroke="#5f6783" />
        <Tooltip />
        <Line type="monotone" dataKey="errorRate" stroke="#36c7b4" strokeWidth={2} dot={false} />
      </LineChart>
    </ResponsiveContainer>
  </div>
);
