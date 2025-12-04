# MongoDB Schemas & Indexes

## Primary Cluster – `api-observability-primary`
| Collection | Key Fields | Indexes |
| --- | --- | --- |
| `api_logs` | `serviceId`, `endpoint`, `method`, `statusCode`, `latencyMs`, `traceId`, `timestamp`, `rateLimitHit`, `error` | `{serviceId:1, timestamp:-1}`, `{endpoint:1, timestamp:-1}`, `{latencyMs:-1}` partial for `latencyMs > 500`, TTL optional | 
| `rate_limit_events` | `serviceId`, `endpoint`, `windowStart`, `windowEnd`, `hits`, `threshold`, `timestamp` | `{serviceId:1, windowStart:1}` |

```
api_logs
└── ObjectId _id
    ├── serviceId (string)
    ├── endpoint (string)
    ├── method (string)
    ├── statusCode (int)
    ├── latencyMs (long)
    ├── traceId (string)
    ├── timestamp (epoch ms)
    ├── rateLimitHit (bool)
    └── error (bool)
```

## Secondary Cluster – `api-observability-meta`
| Collection | Key Fields | Indexes |
| --- | --- | --- |
| `alerts` | `serviceId`, `endpoint`, `alertType`, `triggerValue`, `threshold`, `status`, `metadata` | `{status:1, createdAt:-1}`, `{alertType:1, serviceId:1}` |
| `issues` | `alertId`, `summary`, `severity`, `status`, `assignee`, `version`, `updatedAt` | `{status:1}`, `{alertId:1}`, optimistic lock on `version` |
| `issue_history` | `issueId`, `action`, `actor`, `timestamp`, `notes` | `{issueId:1, timestamp:-1}` |
| `service_configs` | `serviceId`, `rateLimitRps`, `slowThreshold`, `errorRateThreshold` | `{serviceId:1}` unique |

```
issues
└── ObjectId _id
    ├── alertId (ObjectId)
    ├── summary
    ├── severity enum(low|medium|high)
    ├── status enum(open|investigating|resolved)
    ├── assignee
    ├── version (int, increment on update)
    └── updatedAt
```

## Rate Limit YAML Snippet
```yaml
rate-limits:
  default-rps: 100
  service-overrides:
    payments-service: 150
    kyc-service: 80
```

## Alert Threshold Defaults
| Rule | Condition | Action |
| --- | --- | --- |
| Slow API | latency `> 500ms` for single request or rolling p95 > 500ms | Create `SLOW_API` alert & issue suggestion |
| Broken API | HTTP status `>= 500` | Create `BROKEN_API` alert |
| Rate limit | `rateLimitHit == true` or gateway `/rate-limit/hit` | Create `RATE_LIMIT` alert & `rate_limit_events` document |
