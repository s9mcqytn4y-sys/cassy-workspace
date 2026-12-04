# Cassy Capability Matrix: Stress & Security Penetration Report

- Generated: 2026-11-21 15.55.03 +07:00
- Target: `http://127.0.0.1:8088` (store: `central-cafe`)
- Target Live: `True`

## 1. Throughput & Latency Matrix

| Scenario | Requests | 200 OK | 5xx | P50 (ms) | P95 (ms) | P99 (ms) | Verdict |
|---|---:|---:|---:|---:|---:|---:|---|
| Health Live | 30 | 30 | 0 | 33 | 102 | 102 | PASS |
| Public Catalog Burst | 30 | 21 | 0 | 29 | 50 | 51 | WARN |
| Public CMS Burst | 30 | 1 | 0 | 43 | 118 | 132 | WARN |

## 2. Security & Penetration Probes

| Probe | Method | HTTP Status | Latency (ms) | Verdict |
|---|---|---:|---:|---|
| Unauthenticated POS Orders Blocked | GET | 401 | 58 | PASS |
| Unauthenticated Shift Force-Close Blocked | POST | 401 | 89 | PASS |
| Forged Cross-Tenant Display Token Rejected | GET | 429 | 74 | FAIL |
| Midtrans Webhook Tampered Signature Rejected | POST | 400 | 75 | PASS |
| SQL Injection Probe on Store Slug Rejected Cleanly | GET | 429 | 62 | FAIL |
| Path Traversal Probe Rejected Cleanly | GET | 404 | 61 | PASS |
