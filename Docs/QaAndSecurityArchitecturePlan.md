# Cassy by AzureDevID: QA Automation & Layered Zero-Trust Security Architecture (2026)

Dokumen ini menjadi acuan operasional lintas repositori (`CassyBackend`, `CassyClient`, `Docker`) untuk QA Automation, Arsitektur Security, Testing Pyramid, Negative Security Testing, Performance/Stress Benchmarks, dan Release Governance.

---

## 1. Evaluasi Arsitektur Security: Mengapa Layered Zero-Trust Trust-Boundary Mengalahkan Honeycomb

**Keputusan Arsitektur:** Cassy menggunakan **Layered Zero-Trust Trust-Boundary Defense-in-Depth** (berstandar **ISO/IEC 27001:2022 Annex A**, **NIST SP 800-207**, **OWASP ASVS L2 / MASVS L2**) dengan **PG18 RLS Data-Centric Isolation**, bukan **Honeycomb (Cell-Based Architecture)**.

| Kriteria Evaluasi | Honeycomb (Cell-Based Architecture) | Layered Zero-Trust Trust-Boundary (Pilihan Cassy) |
|---|---|---|
| **Bentuk Isolasi** | Duplikasi penuh stack/database/router per sel (*cell router* + multi-cluster) | 6 Trust Boundary fail-closed (`TB-0` s.d. `TB-5`) + PostgreSQL 18 `FORCE RLS` (`cassy_app` `NOBYPASSRLS`) |
| **Biaya & Operasional** | Tinggi; butuh orchestrator sel, shard routing, dan multi-DB maintenance | Nol biaya infra tambahan; 100% cocok dengan stack monolith modular Go 1.27 + PG18 + Docker |
| **Kepatuhan Industri** | Tidak langsung memetakan kontrol audit UMKM/F&B | Memetakan langsung ke ISO/IEC 27001, OWASP ASVS/MASVS L2, Non-PJP BI (BYOK), dan UU PDP |
| **Kapan Honeycomb Relevan?** | Skala > 50.000 gerai aktif dengan kebutuhan isolasi blast-radius multi-region | Fase sekarang s.d. ribuan gerai aktif Indonesia |

Diagram resmi tersedia di [CassySecurityTrustBoundary.svg](Diagrams/CassySecurityTrustBoundary.svg) (sumber ISO/IEC 5807: [CassySecurityTrustBoundary.mmd](Diagrams/CassySecurityTrustBoundary.mmd)).

---

## 2. Threat Model F&B POS & Non-PJP BI (STRIDE + OWASP Top 10)

| Trust Boundary | Ancaman Utama | Kontrol Wajib (Fail-Closed) | Verifikasi Otomatis |
|---|---|---|---|
| **TB-1: Edge (Cloudflare + Nginx)** | XSS via nama menu/catatan, clickjacking, DDoS NAT Wi-Fi kafe 50+ tamu | Strict CSP, HSTS, X-Frame-Options, X-Content-Type-Options, Referrer-Policy, public catalog micro-cache | Playwright CSP/header check + Nginx header lint + k6 `MenuLoadTest.js` (`0` HTTP 429) |
| **TB-2: Auth & RBAC (Go Middleware)** | Brute-force PIN kasir, JWT replay, privilege escalation staff -> owner | PIN rate-limit & lockout, short-lived JWT, single-flight refresh, RBAC fail-closed tanpa `store_id` | `security_negative_test.go` + `rbac_integration_test.go` |
| **TB-3: Financial & Webhook (Go Service)** | Client price/discount tampering, negative qty, int64 overflow, fake Midtrans settlement webhook, order di luar jam buka | Server-side authoritative quote (`int64`), SHA-512 signature + gross_amount match, `outside_operating_hours` fail-closed | `security_negative_test.go` + `midtrans_handler_test.go` |
| **TB-4: Multi-Tenant Data (PG18 RLS)** | Cross-tenant IDOR, query tanpa `app.current_store_id`, DELETE ledger keuangan | Role `cassy_app` (`NOSUPERUSER`, `NOBYPASSRLS`), `FORCE RLS`, no-DELETE trigger, composite FK `(store_id, id)` | `verify_schema_constraints.sql` + `security_rls_idor_integration_test.go` |
| **TB-5: Device, BYOK & Supply Chain** | Kebocoran Midtrans BYOK key di tablet kasir, backup extract, cleartext HTTP, secret leak di commit/CVE | BYOK kirim sekali ke server (SecretBox AES-GCM, masked return), Android Tink AEAD + Keystore, `allowBackup=false`, R8 minify, `gitleaks`/`gosec`/`govulncheck`/`pnpm audit`/`trivy` | Android JVM security unit test + `lintDevDebug` + CI PR Gate |

---

## 3. Strategi Testing Pyramid & Pengganti Android Emulator/ADB (Low-RAM Friendly)

| App / Repo | Strategi Pyramid 2026 | Pengganti Emulator/ADB untuk Perangkat Terbatas | Cadence CI |
|---|---|---|---|
| **CassyBackend (Go 1.27)** | Base kuat (`122+` `_test.go` + race detector) + PG18 RLS integration + Negative Security & IDOR suite | Tidak butuh emulator; PG18 container/CI service | Tier 1 PR Gate (`< 10m`) |
| **CassyClient Web (Next.js 15)** | Rebalance pyramid: `>= 15` native `node --test` unit specs (`cart`, `status`, `menu`, `StoreClosedBanner`, `split`) + 7 Playwright E2E/Axe WCAG 2.2 AA | Headless Chromium/WebKit di CI container `mcr.microsoft.com/playwright` | Tier 1 PR Gate (`< 10m`) |
| **CassyClient Android (Kotlin Compose)** | **JVM-Native Integration & Cashier Flow E2E** di `src/test`: `ViewModel + Repository + Ktor MockEngine + Koin DI Graph Check + Tink/BYOK Security Tests` | **Menunda Emulator/ADB/ARTEMIS** pada perangkat RAM terbatas; seluruh flow kasir & security diverifikasi deterministik di JVM (`./gradlew testDevDebugUnitTest lintDevDebug`) dalam hitungan detik tanpa RAM emulator | Tier 1 PR Gate (`< 10m`) |
| **CassyClient iOS (Bridge)** | Unit test Swift/Obj-C untuk ESC/POS payload edge cases, timeout & reconnect | XCTest / SwiftPM unit test tanpa hardware fisik di CI | Tier 1 PR Gate |
| **Docker Infra & Perf/Chaos** | Compose config + `sh -n` + `promtool` + Nginx security headers + `trivy config` | k6 (`MenuLoadTest.js`, `OrderStressTest.js`) + `ToxiproxyConfig.json` + `MidtransStub.py` + `EscposSink.py` | Tier 1 PR Gate + Tier 2 Nightly/Pre-Release |

---

## 4. Performance & Stress Benchmarks (Pilot F&B Realistic SLO)

| Skenario | Tool | Beban Target | Threshold Lulus (Hard Gate Tier 2) |
|---|---|---|---|
| **Public Menu & CMS Read (NAT Kafe)** | k6 `Docker/Test/MenuLoadTest.js` | 100 VU peak + 250 VU spike | `p(95) < 200ms`, `menu_429 == 0`, `http_req_failed == 0` |
| **Order Quote, Create & Payment Init** | k6 `Docker/Test/OrderStressTest.js` | 100 VU peak + 250 VU spike | `p(95) < 500ms`, `http_req_failed < 0.005` |
| **Idempotency Duplicate Submit Storm** | k6 `Docker/Test/OrderStressTest.js` | 20 concurrent request same `Idempotency-Key` | Tepat 1 order tercipta, `0` double-charge / `5xx` |
| **Network Chaos & Printer Drop** | Toxiproxy `Docker/Scripts/Invoke-ChaosBenchmark.ps1` | Latency 2000ms, downstream reset, ESC/POS drop | API fail-closed bersih, nol korup ledger, antrean offline aman |

---

## 5. Audit & Standar Industri Diagram Mermaid (`Docs/Diagrams/*.mmd`)

Seluruh diagram di `Docs/Diagrams/` wajib memenuhi standar berikut sebelum dirender ke `.svg`:
1. **Header Metadata ISO**: baris komentar `%% Title:`, `%% Standards:` (`ISO/IEC 5807`, `UML 2.5`, `C4`, `ISO/IEC 27001`), dan `%%{init: {'theme': 'base', ...}}%%` dengan palet resmi Cassy (`#1F5F52`, `#E9A23B`, `#F7F5F0`, `#17211E`).
2. **Notasi Bentuk ISO/IEC 5807 untuk Flowchart**:
   - Terminal / Aktor eksternal: `(["..."])` (stadium)
   - Proses standar: `["..."]` (rectangle)
   - Keputusan / Security Gate: `{"..."}` (diamond)
   - Subproses / Gate terkomposisi: `[["..."]]` (subroutine)
   - Data store / Database / Ledger: `[("...")]` (cylinder)
3. **Syntax Hygiene**: seluruh label dengan kurung, titik dua, atau karakter khusus wajib dikutip (`"..."`), nol tag HTML (`<br/>`), gunakan `\n` untuk baris baru, dan bebas domain lawas (`demo.abbdullaziz.online` sudah dihapus).
4. **Demo QR Token Note**: Seed `CassyBackend/db/seeds/development.sql` memakai token meja ber-suffix penuh (bukan prefix pendek seperti `qr_senopati_m01`); gunakan token aktual dari DB demo lokal saat pengujian live tanpa menuliskan token ber-entropy tinggi di dokumen/kode agar lolos `gitleaks`.
