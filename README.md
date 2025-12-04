# API Monitoring & Observability Platform

## Architecture Diagram (ASCII)
```
[Tracker Lib] --batched--> [Collector Service] --writes--> [Mongo Primary]
      |                                               \
      |                                                -> [Mongo Secondary]
      |                                                       |
      v                                                       v
[Client APIs]                                          [Alerts / Issues]
                                                             |
                                                             v
                                                      [Next.js Dashboard]
```

## Repository Layout
- `clients/kotlin-tracker` – reusable Kotlin interceptor client.
- `services/collector-service` – Spring Boot microservice processing events, alerts, auth.
- `web/dashboard` – Next.js observability UI.
- `packages/shared-contracts` – OpenAPI specs + generated DTOs.
- `infrastructure/` – Docker + Terraform assets.
- `docs/` – ADRs, decision logs.

## Services Overview
| Component | Tech | Responsibilities |
| --- | --- | --- |
| Tracker Client | Kotlin, coroutines | Capture API metrics, batch send, retry queue, rate-limit notifications |
| Collector | Spring Boot, MongoDB | Dual persistence, rate limiting, alert engine, JWT auth, issue mgmt |
| Dashboard | Next.js 15, Recharts | Secure login, log explorer, charts, issue workflow |

## Core APIs
| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/v1/auth/login` | Issue JWT + refresh token for dashboard/service actors |
| `POST` | `/api/v1/events/batch` | Ingest batched `TrackingEvent` payloads from tracker libraries |
| `POST` | `/api/v1/rate-limit/hit` | Record gateway/detector rate-limit hits with window metadata |
| `GET` | `/api/v1/logs` | Filterable log explorer (service, endpoint, status, latency, date range) |
| `GET` | `/api/v1/stats/latency` | Aggregated latency series per endpoint for charts |
| `GET` | `/api/v1/stats/errors` | Error-rate graph data (windowed 5xx ratios) |
| `GET` | `/api/v1/issues` | Paginated issues with optimistic locking metadata |
| `PATCH` | `/api/v1/issues/{id}` | Update issue status/assignee (`If-Match` version header) |
| `GET` | `/api/v1/alerts` | Intelligent alert feed (slow, broken, rate-limit) |

## MongoDB Schemas (ASCII)
```
Primary Cluster (api-observability-primary)
┌──────────────────────────┐      ┌──────────────────────────┐
│  api_logs               │      │  rate_limit_events       │
│─────────────────────────│      │───────────────────────── │
│ _id ObjectId            │      │ _id ObjectId             │
│ serviceId (idx)         │      │ serviceId + window idx   │
│ endpoint                │      │ endpoint                 │
│ method                  │      │ windowStart / windowEnd  │
│ statusCode              │      │ hits / threshold         │
│ latencyMs               │      │ timestamp                │
│ traceId                 │      └──────────────────────────┘
│ timestamp (desc idx)    │
│ rateLimitHit flag       │
│ error (boolean idx)     │
└─────────────────────────┘

Secondary Cluster (api-observability-meta)
┌──────────────────────────┐      ┌──────────────────────────┐
│  alerts                 │      │  issues                  │
│─────────────────────────│      │──────────────────────────│
│ _id ObjectId            │      │ _id ObjectId             │
│ serviceId + endpoint    │      │ alertId                  │
│ alertType enum          │      │ summary, severity enum   │
│ triggerValue/threshold  │      │ status enum, assignee    │
│ status idx (OPEN, etc.) │      │ version (optimistic lock)│
│ metadata (traceId, etc.)│      │ updatedAt                │
└─────────────────────────┘      └──────────────────────────┘
┌──────────────────────────┐      ┌──────────────────────────┐
│ issue_history           │      │ service_configs          │
│─────────────────────────│      │──────────────────────────│
│ issueId + timestamp idx │      │ serviceId -> rate limits │
│ actor / action / notes  │      │ alert threshold overrides│
└─────────────────────────┘      └──────────────────────────┘
```

## Config & Environment
- Copy `.env.example` to `.env` and adjust secrets.
- Default rate limit: **100 req/sec** (overrides via `service_configs`).

## Running Locally
```powershell
# start mongo clusters
docker compose up -d

# build & run collector
cd services/collector-service
./gradlew bootRun

# run dashboard
cd web/dashboard
pnpm dev
```

## Testing & Quality Gates
```powershell
# Kotlin tracker + collector tests (includes Testcontainers integration)
./gradlew test

# Next.js lint + component tests
cd web/dashboard
npm run lint
npm test
```

CI pipeline (`.github/workflows/ci.yml`) orchestrates both Gradle and Next.js checks for pull requests.

## Decisions & Trade-offs (excerpt)
1. **Dual MongoDB clusters**: isolate hot log writes from metadata/issue workloads, enabling independent scaling.
2. **Async batching in tracker**: reduces per-request overhead and smooths bursts.
3. **Optimistic locking on issues**: prevents operator overwrites while keeping responsiveness.
4. **Rate limit soft enforcement**: requests continue but events recorded for observability-first posture.

See `docs/` for detailed ADRs and future enhancements.
