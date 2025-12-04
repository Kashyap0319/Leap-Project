export type ApiStatus = "healthy" | "degraded" | "critical";

export interface ApiLog {
  id: string;
  serviceId: string;
  endpoint: string;
  method: string;
  statusCode: number;
  latencyMs: number;
  traceId: string;
  timestamp: string;
  rateLimitHit: boolean;
}

export interface AlertSummary {
  id: string;
  serviceId: string;
  endpoint: string;
  type: "SLOW_API" | "BROKEN_API" | "RATE_LIMIT";
  status: "OPEN" | "ACKED" | "RESOLVED";
  createdAt: string;
  triggerValue: number;
}

export interface Issue {
  id: string;
  alertId: string;
  summary: string;
  severity: "low" | "medium" | "high";
  status: "open" | "investigating" | "resolved";
  assignee?: string;
  updatedAt: string;
  version: number;
}

export interface StatsSnapshot {
  avgLatencyByEndpoint: { endpoint: string; avgLatency: number }[];
  errorRateSeries: { bucket: string; errorRate: number }[];
  slowestEndpoints: { endpoint: string; latency: number }[];
}

export interface LoginResponse {
  token: string;
  refreshToken: string;
  user: { id: string; name: string; roles: string[] };
}
