interface Metric {
  label: string;
  value: string;
  delta: string;
}

export const MetricGrid = ({ metrics }: { metrics: Metric[] }) => (
  <div className="metrics">
    {metrics.map((metric) => (
      <div key={metric.label} className="metric-card">
        <p className="eyebrow">{metric.label}</p>
        <h3>{metric.value}</h3>
        <span>{metric.delta}</span>
      </div>
    ))}
  </div>
);
