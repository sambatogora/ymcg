# [Observability] Proactive monitoring and traceability of APIs

**Type:** Technical story (could become an epic if many applications are in scope)
**Priority:** High
**Link:** *relates to* epic "Kibana log centralization"

## Context

When an API is down or slow, some business procedures can be blocked. Today, users are the ones who notice incidents. Analysis is done afterwards, without enough context to find the root cause.

## Goals

1. Detect API problems and alert the team **before** users are affected.
2. Have usable logs to find the root cause in future investigations.
3. Set up a **standard** approach: a new API is monitored without any specific development.

## Scope of work

1. **Inventory and criticality**: list the APIs of each application and classify them as *critical* or *standard*, with an SLO per class (availability, latency, error rate).
2. **Shared foundation**, through the parent POM or an internal starter:
   - Actuator (`health`, liveness/readiness, DB/Kafka/dependency indicators)
   - Micrometer: `http.server.requests` metrics are automatically broken down by `uri`, `method` and `status`, so every endpoint is monitored with no extra code
   - Metrics shipped to Elastic (APM or Metricbeat)
3. **Structured logs**, in the same foundation:
   - JSON ECS format (native since Spring Boot 3.4, otherwise `ecs-logging-java`)
   - `traceId`/`spanId` via Micrometer Tracing, propagated between services
   - One log line per request: service, endpoint, status, duration, non-sensitive business identifier
   - Full stack trace on errors
4. **Alerting** (Kibana rules grouped by service and endpoint):
   - *Critical*: 5xx > `<2%>` or p95 > `<X ms>` over 5 min
   - *Standard*: looser thresholds, grouped by service
   - Each alert shows the service, the endpoint and a link to the filtered logs
5. **Synthetic monitoring** (Heartbeat/Synthetics): critical endpoints only, every `<N>` minutes.
6. **Global Kibana dashboard**: view per application, service/endpoint filters, top errors, access to logs by `traceId`.
7. **Runbook**: what to do when an alert fires, and how to add an API to the setup.

## Acceptance criteria

- [ ] The API inventory and classification are approved.
- [ ] An application using the shared foundation reports its metrics, health checks and ECS logs with no specific code.
- [ ] When a critical API is shut down in the test environment, the alert arrives within `<5>` min.
- [ ] When 5xx errors are simulated on an endpoint, the alert names the right service and endpoint.
- [ ] From an alert, the logs of the failing request can be found using the `traceId`, including in downstream services.
- [ ] No sensitive data in the logs (tokens, passwords, personal data).
- [ ] The runbook is written.

## Dependencies

- Log ingestion into Elastic (Kibana epic)
- Access to APM/Heartbeat
- Alert channel configured

## To be decided with the team

- Thresholds per API class
- Who receives alerts (on-call or not)
- Log retention period

## Out of scope / rollout

Start with one pilot application, then roll out to the others through the parent POM.