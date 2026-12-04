# Kurasi Toolchain, Skills (Claude Code & Antigravity), dan MCP Servers

> Keputusan aktif 4 Desember 2026 untuk evolusi monorepo, KMP dan POS gratis ada di Research/CassyEvolutionDecisions.md dan Research/CassyEvolutionRoadmap.md. Batas stack, scope Owner dan harga pada bagian historis di bawah mengikuti keputusan tersebut; jangan mengubah billing live tanpa tahap entitlement dan bukti shift.


Hasil audit terhadap **1.764 skill** di `~/.gemini/config/skills`, **54 skill + 35+ plugin** di `~/.claude/`, dan **28 direktori MCP** di `~/.gemini/antigravity/mcp/`. Kebijakan Director: pertahankan seluruh paket di disk tanpa penghapusan destruktif, namun gunakan **Allowlist Terkurasi** berikut agar konteks agen tetap tajam, cepat, dan bebas bloat.

---

## 1. MCP Servers Esensial (Terpasang di `.mcp.json` Workspace)

| MCP Server | Peran Resmi di CassyWorkspace | Status / Catatan |
|---|---|---|
| `filesystem` | Akses terkendali ke `C:\Projects\CassyWorkspace` dan `AzureDevId` | Aktif |
| `github` | Kelola issue, PR, status CI Actions, dan metadata 3 repo (`cassy-backend`, `cassy-client`, `cassy-docker`) | Aktif |
| `postgres` | Inspeksi skema RLS, constraint, dan query read-only terhadap DB lokal (`cassy_app` / `cassy_migrator`) | Aktif |
| `playwright` | Automasi browser E2E, inspeksi DOM/aksesibilitas, dan riset kompetitor | Aktif |
| `context7` | Verifikasi dokumentasi library versi terbaru (Ktor 3, Compose M3, Next.js 15, Gin, pgx v5) sebelum menulis API baru | Aktif |
| `sequential-thinking` | Pemecahan masalah arsitektur, race condition, dan audit skema berisiko tinggi | Aktif |
| `memory` | Penyimpanan memori entitas/keputusan jangka panjang lintas sesi | Aktif |
| `agentic-awesome-skills` | Pencarian & komposisi skill saat membutuhkan pola spesifik | Aktif |
| `inspo` | Referensi screen, komponen JSX, sistem desain, dan palet untuk **UI/UX Taste Design**, animasi, & micro-interactions (tetap patuh palet `tokens.json`) | Aktif (Design & Landing) |
| `stitch` | Revisi dan sinkronisasi UI/UX serta Design System berbasis `DESIGN.md` & `tokens.json` (`https://stitch.googleapis.com/mcp`) | Aktif (UI/UX & Screenshots Audit) |
| `figma` | Inspeksi desain Figma dan sinkronisasi token/komponen (`https://mcp.figma.com/mcp` + `mcp-server-guide`) | Aktif (OAuth via Claude Code) |
| `mermaid-api` | Validasi sintaks dan render SVG diagram arsitektur/ERD/sequence/state ke `Docs/Diagrams/` | Aktif (`~/.config/mermaid-api/credentials`) |
| `modern-web-guidance` | Audit pola web modern dan pencegahan API web lawas pada `apps/web` | Aktif (Skill & Plugin) |
| `artemis` / `blender` | Khusus tugas spesifik: pengujian device Android (ARTEMIS) & pipeline aset 3D landing (`PrdCassyV4 I1`) | On-demand |

**MCP yang Diabaikan untuk Rutin Cassy:** `Roblox_Studio`, `Neon`, `n8n`, `data-agent-kit` (kecuali ada proyek khusus di luar workspace Cassy).
**Wewenang Aset Grafis Agen:** Agen berwenang mengunduh, me-rename (konvensi rapi PascalCase/kebab-case sesuai direktori target), mengompresi (`WebP`/`SVG`/`GLB`), dan memetakan aset grafis UI/UX ke `apps/web/public/brand/`, `apps/landing/`, `apps/android/app/src/main/res/`, serta bucket Cloudflare R2 `cassy-media` selama bebas lisensi bermasalah dan lolos cek aksesibilitas.

---

## 2. Allowlist Skills per Layer & Workflow

### A. Disiplin Kerja & Meta (Aktif di Semua Sesi)
- `caveman` + `karpathy-skills` (`think before coding`, `simplicity first`, `surgical changes`)
- `ponytail` (perubahan terkecil yang lengkap) & `antislop` (nol klise, nol em-dash, desain rapi)
- `grill-me` (wawancara cabang keputusan) & `writing-plans` / `concise-planning`
- `verification-before-completion` & `systematic-debugging`

### B. Backend Go & PostgreSQL (`CassyBackend`)
- `golang-pro` / `go-concurrency-patterns`: race safety, worker context, channel/ticker lifecycle.
- `postgres-best-practices` / `database`: PostgreSQL 18 RLS, composite FK `(store_id, id)`, anti-N+1 query.
- `openapi-spec-generation` & `api-patterns`: menjaga sinkronisasi `routes.go` dengan `docs/Api/OpenApi.yaml`.
- `differential-review` & `security-audit`: review perubahan webhook Midtrans, auth, dan RBAC.

### C. Client PWA (`CassyClient/apps/web`)
- `nextjs-best-practices` / `nextjs-app-router-patterns`: batas Server vs Client Component, metadata SEO/sitemap, `<Suspense>` fallback.
- `react-patterns`, `react-ui-patterns`, `react-state-management`, `react-component-performance`: hook modular (`useOrderCheckout`, `useOrderData`), nol duplikasi kalkulasi harga.
- `tailwind-design-system`: sinkronisasi token CSS dari `packages/design-tokens/tokens.json`.
- `seo`, `seo-geo`, `seo-plan`, `web-design-guidelines`, `webapp-testing`: JSON-LD, meta, Axe WCAG 2.2 AA, Playwright screenshot parity.

### D. Android & iOS (`CassyClient/apps/android` & `apps/ios`)
- `android-skills` (khusus sub-topik Compose, Koin, Ktor, DataStore, Coroutines, Flows, Testing, UX, Debugging; **tolak saran Hilt/Retrofit**; Room hanya untuk cache dan antrean offline per `PrdCassyV4 Q11`).
- `claude-android-ninja` (SDK 26-35 & izin runtime Android 12+), `android-production-architect` (zero-dummy policy).
- `swiftui-ui-patterns` / `apple-skills` (hanya bila bridge printer Apple diperluas ke SwiftUI; saat ini `apps/ios` tetap Objective-C ARC).

### E. Infrastruktur, Strategi Produk & CFO (`Docker` & Root `Docs/`)
- `docker-expert` & `cloudflare`: hardening container non-root, isolasi network, Tunnel & Pages.
- `github-automation`: standardisasi workflow Actions, `concurrency`, dan permissions minimal.
- `agency-pricing-analyst`, `analytics-product`, `legal-advisor`, `documentation`, `web-scraper`: analisis unit economics, kepatuhan BI/UU PDP, riset kompetitor, dan kerapian dokumen Markdown.

### F. QA Automation, Security Audit & Performance Benchmarks (2026)
- **Backend Security & Pen-Test (`CassyBackend`):** `security-audit`, `differential-review`, `api-security-testing`, `idor-testing`, `broken-authentication`, `postgres-best-practices` + MCP `postgres`, `context7`.
- **Web PWA QA & Security (`CassyClient/apps/web`):** `webapp-testing`, `modern-web-guidance`, `web-design-guidelines`, `frontend-mobile-security-xss-scan` + MCP `playwright`.
- **Android POS Low-RAM JVM QA (`CassyClient/apps/android`):** `android-testing`, `android-debugging`, `claude-android-ninja`, `mobile-security-coder` (JVM `ViewModel + Ktor MockEngine + Koin` tanpa emulator/ADB/ARTEMIS untuk rutinitas PR; `artemis` ditunda hanya untuk verifikasi fisik pra-rilis besar).
- **Infra, Load & Chaos (`Docker`):** `k6-load-testing`, `pentest-checklist`, `sast-configuration`, `gha-security-review` + MCP `mermaid-api`, `github`.

---

## 3. Evaluasi Penolakan Skill Non-Relevan (Pushback Anti-FOMO)

| Skill yang Disebut / Terpasang | Keputusan | Alasan Teknis |
|---|---|---|
| `azure-resource-manager-redis-dotnet` | **Ditolak** | Cassy tidak memakai .NET maupun Azure Managed Redis. Redis di Cassy hanya container `redis:8-alpine` via raw RESP TCP. |
| `agency-webassembly-engineer` | **Ditunda / Non-Core** | Aplikasi tamu & kasir tidak membutuhkan WASM. Memasukkan pipeline Rust/C -> WASM untuk cart atau menu akan menambah ukuran bundle dan kompleksitas build tanpa ROI nyata. |
| `c-pro` | **Tidak Diperlukan di App Layer** | Bridge printer iOS memakai Objective-C (`apps/ios`) dan Go/Kotlin menangani socket TCP `9100`. Tidak perlu menulis daemon C baru. |
| `roblox-*`, `odoo-*`, `shopify-*`, `health-analyzer`, `moodle-*`, `wordpress-*` | **Diabaikan** | Berasal dari paket marketplace umum (`1.764` skill global). Tidak relevan dengan F&B POS & QR ordering Cassy. |

---

## 4. Evaluasi Hermes & Claude Code Environment (Checklist Operasional)

Codex CLI di workstation memakai RTK `1.2.1`. Setup global mendaftarkan `PreToolUse` hook dan rujukan `RTK.md` dari `AGENTS.md`; buka ulang Codex agar konfigurasi baru dimuat. Skill `ponytail`, `ponytail-review`, `antislop`, dan `antislop-ui` tersedia di direktori skill Codex dari paket lokal Claude dan agy. Untuk Cassy, konteks kerja dimulai dari `cassy-workflow`, aturan repo, dan [rencana eksekusi pilot](CassyPilotReleaseExecution.md). Diagram pembayaran dirender melalui Mermaid API. Bukti UI Android mengikuti batas sesi perangkat dan disimpan di folder audit Android.

- **Claude Code (`~/.claude/settings.json`):** Sudah dilengkapi `rtk hook claude`, `CLAUDE_AUTOCOMPACT_PCT_OVERRIDE=80`, dan daftar `additionalDirectories` mencakup `CassyWorkspace`, 3 repo, dan `AzureDevId`. Cloud Environment `Cassy` memakai mode jaringan **`Limited`**, setup script pre-cache Go/pnpm/Playwright, dan nol rahasia di variabel environment UI.
- **VS Code & Antigravity IDE:** Menggunakan `Dracula Theme Soft`, Tab/Window UX konsisten (`wrapTabs`, `highlightModifiedTabs`, `enablePreview: false`), `dotenv.enableAutocloaking: true`, `agentYoloMode: false`, dan formatter terpasang (`ms-vscode.powershell`, `foxundermoon.shell-format`, `timonwong.shellcheck`, `esbenp.prettier-vscode`, `golang.go`, `rnoro.vscode-ktlint-formatter`).
- **Android Studio (`AndroidStudio2026.2.2`) & Android CLI (`1.1.16919734`):** Plugins aktif (`dotenv`, `EnvMasker`, `intellij-powershell`, `kmm-plugin`), `studiobot-v2.xml` aman (`antigravity-acp:mode = default`), dan `mcp.json` terhubung ke `github/github-mcp-server`, `com.googleapis.stitch/mcp`, `context7`, `filesystem`, `sequential-thinking`, `memory` + official skills di `~/.android-studio/skills/`.
- **Hermes Agent v0.23.5 (`C:\Users\Acer\AppData\Local\hermes\`, lokal saja, per 2026-12-01):** home legacy `~/.hermes` sudah dihapus. Satu pintu `chief` (Claude Sonnet 5.5 via OAuth) mengorkestrasi 7 profile lewat board Kanban `cassy`: `backend`, `client`, `qa-sec`, `pm` (DeepSeek V4 Pro), `architect` (Claude Opus 5.5), `release` (DeepSeek V4 Pro, VPS di luar scope), `growth` (DeepSeek V4.1 Flash). Fallback semua worker: Claude Sonnet lalu Gemini Flash. Approvals `off` hanya untuk `backend`, `client`, `qa-sec`, `pm`; profile lain `smart`. Skill custom terkunci di `hermes\shared\azuredevid-skills\` (`python-advanced`, `kotlin-multiplatform`, `play-store-release`, `cassy-dispatch`, `shift-brief`, `cassy-go-gate`, `cassy-client-gate`, `cassy-prepr-gate`). Cron di `chief`: watchdog CI dan demo tanpa LLM, brief 18:45, sweep 23:30, wrap 02:45, review mingguan Minggu 20:00. Detail: [HermesAgentOpsPlan.md](HermesAgentOpsPlan.md).
