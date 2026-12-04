# Arsitektur, SDLC Plan, OpenAPI, Cron Jobs, Infrastruktur, dan Manajemen Risiko

> Keputusan aktif 4 Desember 2026 untuk evolusi monorepo, KMP dan POS gratis ada di Research/CassyEvolutionDecisions.md dan Research/CassyEvolutionRoadmap.md. Batas stack, scope Owner dan harga pada bagian historis di bawah mengikuti keputusan tersebut; jangan mengubah billing live tanpa tahap entitlement dan bukti shift.


Dokumen acuan engineering lintas `CassyBackend`, `CassyClient`, dan `Docker` (2026-2027).

---

## 1. Evaluasi Tech Stack & Batasan Anti-FOMO

| Layer | Stack Terpilih & Versi Terverifikasi | Peran & Alasan Pemilihan | Yang Ditolak (Anti-Bloat / Anti-FOMO) |
|---|---|---|---|
| **Backend Core** | **Go `1.27.4`**, Gin Gonic `v1.12.0`, `pgx/v5`, `sqlx` | Modular monolith ringan, binary tunggal, koncurrency aman (`-race`), nol kompleksitas microservice prematur (`ADR-002`) | Microservice terpisah per domain, rewrite ke `.NET`, `C`, atau Node backend terpisah |
| **Database Utama** | **PostgreSQL 18 (`postgres:18-alpine`)** | 64+ policy RLS dengan runtime non-owner `cassy_app` (`NOBYPASSRLS`), `cassy_migrator` untuk skema, append-only ledger | Multi-DB NoSQL, SaaS DB mahal sebelum 20+ tenant berbayar |
| **Cache & Rate Limit** | **Redis 8 (`redis:8-alpine`)** via raw RESP TCP | Opsional sidecar berlatensi mikro: sliding-window `loginFailureLimiter` + cache 8-karakter short link struk `/r/{code}` dengan fallback otomatis in-memory/Postgres | `azure-resource-manager-redis-dotnet`, cluster Redis terkelola yang menambah fixed cost |
| **Web Guest PWA & Landing** | **Next.js `15.5.29`** (App Router), **React `19.2.7`**, Tailwind CSS `v4.3.5`, `lucide-react`, Playwright `1.65.0` + Axe | SSR metadata/SEO cepat, bottom-sheet `<dialog>` mobile-first, 0 biaya instalasi tamu, `openapi-typescript` | SPA client-only tanpa SSR, library state berat untuk alur QR yang cukup dengan custom hooks, **WASM berat** di keranjang tamu |
| **Android POS Tablet** | **Kotlin (JVM 17)**, Jetpack Compose BOM `2024.10.01` M3, **Koin `4.0.0`**, **Ktor `3.0.1`**, Tink `1.15.0` + DataStore `1.1.1`, Room (cache katalog dan antrean offline), CameraX `1.4.0` + MLKit, ZXing | Satu modul `:app` (`ui -> domain -> data`), shared Ktor client + single-flight refresh, key/token aman di Android Keystore (`PrdCassyV4 Q11`) | Hilt, Retrofit, atau Paging 3 pada Rilis Satu |
| **iOS Bridge** | **Objective-C (ARC)** (`apps/ios`) | Printer/hardware bridge native ringan tanpa overhead UI ganda | Rewrite penuh POS iOS sebelum traksi Android & Web mapan |
| **Infra & Edge** | **Docker Compose** (`Docker/`), Nginx `1.27-alpine`, Cloudflare Tunnel (`2026.10.2`), Cloudflare R2 & Pages, Grafana Alloy `v1.21.2` | Isolasi jaringan (`CassyEdgeNet`, `CassyDataNet`, `CassyMeshNet` `172.29.20.0/24`), zero in-place coding di server, biaya dev `$0` | Kubernetes / multi-region AWS ECS sebelum pilot 20+ gerai |

**Catatan Terukur WebAssembly (WASM):** Tidak dibutuhkan pada core kasir/QR saat ini. Satu-satunya kandidat sah di masa depan hanyalah utilitas parser ESC/POS atau kriptografi lokal PWA bila skenario offline menuntutnya dan terbukti lebih sederhana daripada implementasi JS/TS standar.

---

## 2. Strategi Database & Caching

1. **Isolasi Multi-Tenant (`database.WithTenantTx`):** Setiap transaksi bisnis berjalan memakai `cassy_app` (`NOBYPASSRLS`) dengan konteks `store_id` UUID terikat. Hanya fungsi `SECURITY DEFINER` teraudit milik `cassy_migrator` yang dapat memetakan token/QR publik sebelum masuk transaksi tenant.
2. **Integritas Migrasi:** Migrasi `000001..000064` bersifat immutable (`schema_migrations` SHA-256). Perubahan skema baru hanya boleh memakai migrasi aditif (seperti `20261116000065_rebrand_cassy_roles`).
3. **Cache Policy 3-Tier:**
   - *Browser/CDN (Cloudflare):* Aset statis `/brand/*` dan media R2 WebP immutable; rute `/catalog` publik gerai memakai header `Cache-Control` terukur, sedangkan endpoint pribadi/admin `private, no-cache`.
   - *Redis Sidecar:* Sliding window IP rate limiting (`login_limiter.go` sudah diperbaiki membaca 3 balasan RESP sebelum tutup socket) dan resolusi cepat `/r/{code}` (`receipt_service.go`). Seluruh fungsi Redis wajib fail-safe jatuh kembali ke PostgreSQL / in-memory map bila Redis mati.
   - *LAN Hardware Cache:* `print-agent` menyimpan cache konfigurasi printer lokal (`print-agent-cache.json`) agar dapur tetap mencetak saat WAN putus.

---

## 3. Audit OpenAPI (`routes.go` vs `OpenApi.yaml`)

- **Temuan Terverifikasi:** `CassyBackend/cmd/api/routes.go` mendaftarkan **227 deklarasi handler route**, sementara `CassyBackend/docs/Api/OpenApi.yaml` saat ini memuat **180 baris deklarasi path**.
- **Aturan SDLC Kontrak API:**
  1. Setiap penambahan/perubahan endpoint di `routes.go` atau DTO di `internal/handler/` wajib memperbarui `CassyBackend/docs/Api/OpenApi.yaml` di PR yang sama.
  2. Setelah `OpenApi.yaml` berubah, jalankan `pnpm --filter @azuredevid/cassy-web codegen:api` di `CassyClient/apps/web` untuk menyinkronkan `src/types/api.generated.ts`.
  3. **Status Kontrak (`v2.5.0`):** `PM-E7` selesai; rute inti `/health/live`, `/api/v1/health`, `/api/v1/mobile/bootstrap`, dan `/public/receipts/*` telah disinkronkan antara `routes.go` dan `OpenApi.yaml`.

---

## 4. Peta Background Workers & Cron Jobs

### 4.1 Worker In-Process (`CassyApi`)

| Worker | Interval Default | File Sumber (`CassyBackend`) | Fungsi & Guardrail |
|---|---|---|---|
| **Message Outbox (SMS/WA)** | `5 detik` | `cmd/api/main.go:251`, `internal/service/message_service.go` | Mengirim notifikasi/struk SMS & WhatsApp Cloud API dari outbox tenant |
| **Email Outbox** | `10 detik` | `cmd/api/main.go:201`, `internal/service/email_service.go` | Mengirim struk digital & reset token (target migrasi SMTP -> Amazon SES Jakarta/Sydney per `PM-O3`) |
| **Table Timer** | `30 detik` | `cmd/api/routes.go:145`, `internal/service/table_service.go` | Peringatan durasi meja dine-in (`v0.9`) |
| **Payment Reconciliation** | `30 detik` (cutoff `2 menit`, batch `50`) | `cmd/api/routes.go:178`, `internal/service/payment_reconcile.go` | Rekonsiliasi status Midtrans tertunda bila webhook terlambat/terlewat |
| **Invoice Reminders** | `1 jam` | `cmd/api/routes.go:133`, `internal/service/invoice_reminders.go` | Pengingat tagihan SaaS / B2B otomatis pada `H-3`, jatuh tempo, dan `H+7` |
| **Realtime Hub & Relay** | Event-driven + ticker poll/ping | `internal/service/realtime_service.go`, `internal/realtime/hub.go` | Menjaga WebSocket POS, KDS, Antrean TV, dan pelacak pesanan tetap hidup |

### 4.2 Cron OS (`Docker/Backup/CassyBackup.cron` & `CassyBackupDemo.cron`)

| Jadwal (UTC / WIB) | Tugas | Status & Catatan Pembenahan |
|---|---|---|
| `15 * * * *` (tiap jam) | Encrypted backup PostgreSQL ke Cloudflare R2 (`BackupToR2.sh` + `flock`) | Aktif; path standar `/opt/cassy`, `/etc/cassy/backup.env`, user `cassy` (`PM-E8` selesai) |
| `30 20 2 * *` (`03:30 WIB` tgl 2) | Monthly restore drill otomatis (`InvokeRestoreDrill.sh`) | Aktif; diuji pula pada CI `cassy-backend` dengan R2 stand-in |
| `0 20 * * *` (`03:00 WIB` harian) | Purge baris teknis kedaluwarsa (`migrate -action=purge`) | Aktif via `Docker/Core/DockerComposeProd.yml` & `/app/cassy-migrate` |
| `*/5 * * * *` (Demo only) | Probe `https://pos.abbdullaziz.online/health/ready` | Terpasang di `CassyBackupDemo.cron` + workflow terjadwal `Ops - Demo Uptime Check` |

---

## 5. SDLC, Branching, Testing Strategy, & CI/CD

![Alur SDLC dan CI/CD Cassy](Diagrams/CassySdlcCicdFlow.svg)

```mermaid
flowchart LR
    DEV["Branch Pendek (feat/*, fix/*, docs/*)"] --> PR["Pull Request ke main"]
    PR --> CI["GitHub Actions (Zero-Agentic CI)"]
    CI -->|"All Green + Director Approval"| MERGE["Merge ke main"]
    MERGE --> GHCR["Publish Immutable Digest ke GHCR"]
    GHCR --> VPS["VPS Pull Digest + migrate up"]
```

- **Branching Model:** Trunk-based di `main`. Kerja fitur/fix lewat branch berumur pendek `feat/*`, `fix/*`, `docs/*`, `chore/*` dengan Conventional Commits tanpa emoji.
- **Status Wave 3A Terverifikasi:** `cassy-docker#4` (4/4 checks), `cassy-backend#152` (4/4 checks), dan `cassy-client#99` (Android `testDevDebugUnitTest`, `bundleDevDebug`, `lintDevDebug`, `bundleProdRelease` R8).
- **Piramida Testing & Security Gates Terverifikasi (2-Stage CI/CD, Layered Zero-Trust `TB-0`..`TB-5`):**
  1. **Go Backend:** `gitleaks`, `gofmt`, `go vet ./...`, **`gosec v2.30.0`** (SHA-256 verified, `-severity high -confidence medium -exclude-generated -exclude-dir=.agents`), `govulncheck`, `go test -race ./...` (termasuk `security_negative_test.go`), plus PostgreSQL 18 live test (`verify_schema_constraints.sql`, `security_rls_idor_integration_test.go`, `rbac_integration_test.go`, rollback-reapply `up/down`, double seed idempotency, dan restore drill).
  2. **PWA Web (`apps/web`):** `pnpm audit --prod --audit-level=high`, `pnpm run tokens:verify` (WCAG 2.2 AA Light/Dark + 13 kunci i18n), `tsc --noEmit`, `test:unit` (19+ native `node --test` specs + `cart.test.mjs`), `next build`, Playwright Chromium + Mobile Safari (Axe a11y + TB-5 `localStorage` secret hygiene + 320px reflow).
  3. **Android (`apps/android`):** `./gradlew testDevDebugUnitTest lintDevDebug --no-daemon --max-workers=2` (JVM-only QA tanpa emulator/ADB pada perangkat RAM terbatas: `ktor-client-mock`, `kotlinx-coroutines-test`, `TinkSessionManagerTest`), dan `bundleProdRelease` (R8) di CI.
  4. **Docker (`Docker/`):** `gitleaks`, `docker compose config -q` untuk semua 5 profil (`Dev`, `Demo`, `Prod`, `DemoVps`, `VpsGateway`), validasi 5 header security Nginx Demo/Prod, `trivy config` (`CRITICAL,HIGH`), `sh -n Postgres/InitCassyRoles.sh`, `promtool test rules`, plus Tier 2 Nightly/Pre-Release k6 SLO (`MenuLoadTest.js`, `OrderStressTest.js`) & Toxiproxy chaos (`Invoke-ChaosBenchmark.ps1`).
  5. **Arsitektur Security Resmi:** [QaAndSecurityArchitecturePlan.md](QaAndSecurityArchitecturePlan.md), [ReleaseChecklistPrePr.md](ReleaseChecklistPrePr.md), dan diagram ISO/IEC 5807 [CassySecurityTrustBoundary.svg](Diagrams/CassySecurityTrustBoundary.svg).
- **Cloudflare & VPS Release Pipeline (Zero In-Place Coding, Zero Agentic CI):** Push/PR ke `main` memicu GitHub Actions (`cassy-backend`, `cassy-client`, `cassy-docker` publik semuanya berstatus hijau) **tanpa** menyertakan eksekusi agen AI di workflow CI/CD. Rilis produksi hanya menarik immutable image GHCR terverifikasi + `migrate -action=up`, dan seluruh pesan commit wajib mengikuti `/antislop-copywriting`.

---

## 6. Roadmap Infrastruktur & Manajemen Risiko

### Transisi Demo -> Pilot Berbayar
- **Fase Sekarang (Pra-Pilot `$0` infra):** WSL2 lokal + `CassyPostgresDev` + Cloudflare Tunnel (`pos.abbdullaziz.online`) + Cloudflare Pages (`cassy.abbdullaziz.online`) + Cloudflare R2 gratis.
- **Fase Pilot (3-5 Kafe Berbayar):** Migrasi ke **1 Single VPS Jakarta** (`Docker/Core/DockerComposeProd.yml`), pisahkan DB test vs dev, aktifkan **Amazon SES** (`PM-O3`) menggantikan Gmail SMTP, dan arahkan domain produksi ke `cassy.id` (`api.cassy.id`).

### Matriks Manajemen Risiko Utama

| Risiko | Dampak | Mitigasi Teknis & Bisnis |
|---|---|---|
| **Klasifikasi PJP Bank Indonesia** | Pembekuan rekening / teguran regulasi | Pemisahan mutlak Lane 1 (langganan AzureDevID) & Lane 2 (Midtrans BYOK milik merchant, 0% lewat rekening kita) |
| **Kebocoran Key BYOK Tenant (`CREDENTIAL_ENCRYPTION_KEY`)** | Seluruh key Midtrans merchant terpapar | Enkripsi Tink/AES-GCM, nol plaintext log, wajib siapkan rotasi/key-per-tenant sebelum tenant ke-10 |
| **DHCP Drift Printer Dapur di Gerai** | Struk pesanan gagal cetak saat router restart | Panel diagnostik `store_network_nodes` + `print-agent` cache lokal + rekomendasi IP statis / Ethernet TCP `9100` |
| **WebKit Hydration Timeout / Flake** | Kegagalan intermiten pada iPhone Safari | Audit `<Suspense>` fallback, optimasi prefetch `/catalog` (`W-8`, `W-10`), dan retry idempoten checkout |
| **Worktree / Environment Drift** | Agen mengedit path lama atau data dev kotor | Sinkronkan 4 worktree secara berkala via `ff-only`, tes integration DB selalu pakai container terpisah (`cassy-pg-integration`) |

---

## 7. Standar Vibe Coding 2026 & Prinsip Rekayasa Kode

1. **Kompas Anti-Overengineering & Arsitektur Kode (Wajib bersama SOLID & DRY)**:
   - **KISS & YAGNI:** Bangun solusi langsung yang aman; larang tabel/abstraksi spekulatif "untuk jaga-jaga".
   - **WET / AHA (*Avoid Hasty Abstractions*):** Tunggu 2-3 duplikasi nyata sebelum menarik fungsi abstraksi umum.
   - **SoC & Composition over Inheritance:** Pisahkan Handler/UI, Service/UseCase/ViewModel, dan Repository/Data; utamakan Go struct embedding/interface kecil dan hook/Composable modular.
   - **LoD (*Law of Demeter*), POLA & Fail Fast:** Hindari rantai getter panjang; fungsi `Get*` tidak boleh mutasi DB diam-diam; validasi input dengan guard clauses di awal fungsi.
   - **Boy Scout Rule:** Setiap menyentuh file, bersihkan dead code dan penamaan ambigu di sekitarnya secara surgical.

| Situasi Saat Ngoding | Prinsip Pegangan |
|---|---|
| Tergoda bikin arsitektur terlalu canggih di awal | **KISS & YAGNI** |
| Bingung apakah kode perlu dijadikan satu fungsi umum | **AHA** (*Avoid Hasty Abstractions*) |
| Mengatur struktur folder & lapisan aplikasi | **SoC & Composition** |
| Menangani validasi input & error handling | **Fail Fast & POLA** |

2. **Standar Docstring, Concurrency & Naming per Stack**:
   - **Go (`godoc` / `pkgsite`, `/go-concurrency-patterns`)**: Dokumentasikan kontrak bisnis dan batas concurrency pada paket/simbol ekspor. Pakai `*T` hanya untuk mutasi, struct besar, atau optional `nil` (dengan guard `nil` di awal). Ikat semua goroutine pada `context.Context` dan hentikan ticker via `defer ticker.Stop()`.
   - **TypeScript / React (`TSDoc`, `/typescript-expert`)**: Tulis `/** ... */` bernilai domain pada hook/utilitas publik. Pertahankan UI searah (UDF) dan nol kalkulasi harga di klien.
   - **Kotlin / Android (`KDoc`, `/kotlin-coroutines`)**: Tulis `/** ... */` pada repository, ViewModel intent, dan security wrapper (`Tink`/`Ktor`). Wajib structured concurrency (`viewModelScope`/injected dispatcher, nol `GlobalScope`), `StateFlow` read-only, `Channel` one-shot events, dan lambda hoisting (UDF).
   - **PowerShell & Shell (`/powershell-windows`)**: Script `.ps1` memakai `Verb-Noun` **PascalCase** (`4` spasi UTF-8, parameter `PascalCase`, variabel lokal `camelCase`); `.sh` memakai **PascalCase** (`2` spasi, `LF`, `set -eu`); `.md` memakai **PascalCase** (`LF`).
3. **Contract-First Before UI:** Lock `OpenApi.yaml` / domain types / design tokens (`tokens.json`) sebelum menumpuk komponen React atau Compose.
4. **Zero-Dummy Policy (`src/main` Clean):** Dilarang menaruh mock data, `TODO` tombol mati, atau perhitungan uang sisi klien di kode produksi. Fake test doubles hanya berada di folder test (`src/test`, `e2e/`).
5. **Dual-Environment Execution:** Gunakan **`Local -> This computer`** untuk Android/ADB, Playwright UI evidence, dan live PostgreSQL; gunakan **`Cloud -> Cassy`** (`Limited` network + pre-cached setup script) untuk refactor paralel atau PR lintas repo tanpa membebani laptop.
