'use client';

import { AlertSummary } from "../../lib/api/types";

interface Props {
  alerts: AlertSummary[];
}

export const AlertList = ({ alerts }: Props) => (
  <ul className="alert-list">
    {alerts.map((alert) => (
      <li key={alert.id}>
        <div>
          <p className="eyebrow">{alert.type}</p>
          <h4>{alert.endpoint}</h4>
          <p>{alert.serviceId}</p>
        </div>
        <div>
          <p>{alert.triggerValue}</p>
          <span>{new Date(alert.createdAt).toLocaleTimeString()}</span>
        </div>
      </li>
    ))}
  </ul>
);
