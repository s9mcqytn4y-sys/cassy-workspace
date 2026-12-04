# Cassy Capability Matrix: Stress & Security Penetration Report

- Generated: 2026-11-21 15.46.49 +07:00
- Target: `http://127.0.0.1:8088` (store: `central-cafe`)
- Target Live: `False`

## 1. Throughput & Latency Matrix

| Scenario | Requests | 200 OK | 5xx | P50 (ms) | P95 (ms) | P99 (ms) | Verdict |
|---|---:|---:|---:|---:|---:|---:|---|
| Health Live | 30 | 0 | 0 | 1 | 2 | 5 | TARGET_OFFLINE |
| Public Catalog Burst | 30 | 0 | 0 | 2 | 6 | 6 | TARGET_OFFLINE |
| Public CMS Burst | 30 | 0 | 0 | 1 | 5 | 7 | TARGET_OFFLINE |

## 2. Security & Penetration Probes

| Probe | Method | HTTP Status | Latency (ms) | Verdict |
|---|---|---:|---:|---|
| Unauthenticated POS Orders Blocked | GET | 0 | 1 | TARGET_OFFLINE |
| Unauthenticated Shift Force-Close Blocked | POST | 401 | 128 | PASS |
| Forged Cross-Tenant Display Token Rejected | GET | 0 | 6 | TARGET_OFFLINE |
| Midtrans Webhook Tampered Signature Rejected | POST | 401 | 33 | PASS |
| SQL Injection Probe on Store Slug Rejected Cleanly | GET | 0 | 10 | TARGET_OFFLINE |
| Path Traversal Probe Rejected Cleanly | GET | 0 | 1 | TARGET_OFFLINE |
