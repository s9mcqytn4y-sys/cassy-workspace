# Cassy Capability Matrix: Stress & Security Penetration Report

- Generated: 2026-11-21 13.41.12 +07:00
- Target: `https://pos.abbdullaziz.online` (store: `central-cafe`)
- Target Live: `False`

## 1. Throughput & Latency Matrix

| Scenario | Requests | 200 OK | 5xx | P50 (ms) | P95 (ms) | P99 (ms) | Verdict |
|---|---:|---:|---:|---:|---:|---:|---|
| Health Live | 3 | 0 | 0 | 0 | 0 | 0 | TARGET_OFFLINE |
| Public Catalog Burst | 3 | 0 | 0 | 0 | 0 | 0 | TARGET_OFFLINE |
| Public CMS Burst | 3 | 0 | 0 | 0 | 0 | 0 | TARGET_OFFLINE |

## 2. Security & Penetration Probes

| Probe | Method | HTTP Status | Latency (ms) | Verdict |
|---|---|---:|---:|---|
| Unauthenticated POS Orders Blocked | GET | 0 | 1 | TARGET_OFFLINE |
| Unauthenticated Shift Force-Close Blocked | POST | 530 | 335 | FAIL |
| Forged Cross-Tenant Display Token Rejected | GET | 0 | 1 | TARGET_OFFLINE |
| Midtrans Webhook Tampered Signature Rejected | POST | 530 | 256 | FAIL |
| SQL Injection Probe on Store Slug Rejected Cleanly | GET | 0 | 15 | TARGET_OFFLINE |
| Path Traversal Probe Rejected Cleanly | GET | 0 | 0 | TARGET_OFFLINE |
