# ADR-0001: Observability Platform Architecture

## Status
Accepted

## Context
Need production-grade API monitoring with strict performance, dual persistence, and alerting.

## Decision
Adopt multi-module repository with Kotlin tracker, Spring Boot collector, Next.js dashboard, and dual MongoDB connections.

## Consequences
- Enables isolated deployments and independent scaling.
- Increases complexity for configuration management, mitigated via shared contracts and Make targets.
