import { ApiLog, AlertSummary, Issue, LoginResponse, StatsSnapshot } from "./types";

const baseUrl = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

async function http<T>(path: string, init?: RequestInit): Promise<T> {
  // Shared fetch helper ensures headers + error handling stay uniform.
  const res = await fetch(`${baseUrl}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    },
    cache: "no-store"
  });

  if (!res.ok) {
    throw new Error(`API request failed (${res.status})`);
  }
  return res.json() as Promise<T>;
}

export const ApiClient = {
  async login(email: string, password: string): Promise<LoginResponse> {
    if (!process.env.NEXT_PUBLIC_API_BASE_URL) {
      // Provide deterministic mock response for local UI prototyping.
      return {
        token: "demo-token",
        refreshToken: "demo-refresh",
        user: { id: "1", name: "Demo Analyst", roles: ["ANALYST"] }
      };
    }
    return http<LoginResponse>("/api/v1/auth/login", {
      method: "POST",
      body: JSON.stringify({ email, password })
    });
  },
  async fetchLogs(params: Record<string, string | number | undefined>, token: string): Promise<ApiLog[]> {
    const query = new URLSearchParams();
    Object.entries(params).forEach(([key, value]) => {
      if (value) query.append(key, String(value));
    });
    if (!process.env.NEXT_PUBLIC_API_BASE_URL) {
      // When backend is offline we still render via curated dataset.
      return sampleLogs;
    }
    return http<ApiLog[]>(`/api/v1/logs?${query.toString()}`, {
      headers: { Authorization: `Bearer ${token}` }
    });
  },
  async fetchStats(token: string): Promise<StatsSnapshot> {
    if (!process.env.NEXT_PUBLIC_API_BASE_URL) {
      return sampleStats;
    }
    return http<StatsSnapshot>("/api/v1/stats/dashboard", {
      headers: { Authorization: `Bearer ${token}` }
    });
  },
  async fetchAlerts(token: string): Promise<AlertSummary[]> {
    if (!process.env.NEXT_PUBLIC_API_BASE_URL) {
      return sampleAlerts;
    }
    return http<AlertSummary[]>("/api/v1/alerts?status=OPEN", {
      headers: { Authorization: `Bearer ${token}` }
    });
  },
  async fetchIssues(token: string): Promise<Issue[]> {
    if (!process.env.NEXT_PUBLIC_API_BASE_URL) {
      return sampleIssues;
    }
    return http<Issue[]>("/api/v1/issues", {
      headers: { Authorization: `Bearer ${token}` }
    });
  }
};

const sampleLogs: ApiLog[] = Array.from({ length: 30 }).map((_, idx) => ({
  id: `log-${idx}`,
  serviceId: idx % 2 === 0 ? "payments" : "kyc",
  endpoint: idx % 2 === 0 ? "/api/pay" : "/api/kyc",
  method: "POST",
  statusCode: idx % 5 === 0 ? 502 : 200,
  latencyMs: 180 + idx * 8,
  traceId: `trace-${idx}`,
  timestamp: new Date(Date.now() - idx * 60000).toISOString(),
  rateLimitHit: idx % 7 === 0
}));

const sampleStats: StatsSnapshot = {
  avgLatencyByEndpoint: [
    { endpoint: "/api/pay", avgLatency: 280 },
    { endpoint: "/api/kyc", avgLatency: 340 },
    { endpoint: "/api/ledger", avgLatency: 190 }
  ],
  errorRateSeries: Array.from({ length: 10 }).map((_, idx) => ({
    bucket: `${idx + 1}m`,
    errorRate: Math.random() * 5
  })),
  slowestEndpoints: [
    { endpoint: "/api/kyc", latency: 610 },
    { endpoint: "/api/pay", latency: 540 },
    { endpoint: "/api/beneficiary", latency: 498 },
    { endpoint: "/api/ledger", latency: 470 },
    { endpoint: "/api/limits", latency: 455 }
  ]
};

const sampleAlerts: AlertSummary[] = [
  {
    id: "alt-1",
    serviceId: "kyc",
    endpoint: "/api/kyc",
    type: "SLOW_API",
    status: "OPEN",
    createdAt: new Date().toISOString(),
    triggerValue: 620
  },
  {
    id: "alt-2",
    serviceId: "payments",
    endpoint: "/api/pay",
    type: "BROKEN_API",
    status: "OPEN",
    createdAt: new Date().toISOString(),
    triggerValue: 502
  }
];

const sampleIssues: Issue[] = [
  {
    id: "iss-1",
    alertId: "alt-1",
    summary: "KYC latency spiking in Singapore region",
    severity: "high",
    status: "investigating",
    assignee: "A. Patel",
    updatedAt: new Date().toISOString(),
    version: 3
  },
  {
    id: "iss-2",
    alertId: "alt-2",
    summary: "Payments returning 5xx due to downstream gateway",
    severity: "medium",
    status: "open",
    assignee: "R. Lin",
    updatedAt: new Date(Date.now() - 3600000).toISOString(),
    version: 1
  }
];
