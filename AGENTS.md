# CassyWorkspace: Root Agent Instructions

Dokumen ini adalah titik masuk aturan lintas repositori di `C:\Projects\CassyWorkspace` untuk produk **Cassy by AzureDevID** (`com.azuredevid.cassy`). `CLAUDE.md` dan `GEMINI.md` di root mengimpor file ini. Untuk pekerjaan di dalam satu repositori, `AGENTS.md` milik repositori tersebut (`CassyBackend/AGENTS.md`, `CassyClient/AGENTS.md`, atau `Docker/AGENTS.md`) tetap menang pada detail teknis lokalnya.

## Keputusan aktif 4 Desember 2026

Workspace integrasi ini adalah satu Git monorepo. Keputusan pengguna terbaru pada Docs/Research/CassyEvolutionDecisions.md dan CassyEvolutionRoadmap.md menggantikan batas lama tentang native-only iOS, satu modul Android, Next 15 dan Owner di luar scope. Gunakan KMP shared core dengan UI Compose/SwiftUI native, POS inti gratis dan cloud berbayar; Owner-controlled, POS-coordinated, Station-executed. Target baru tidak otomatis berarti seluruh fitur sudah diimplementasikan. Aturan uang integer, server authoritative, RLS/BYOK, rahasia, diagram-first dan CI deterministik tetap berlaku. Local ADB dilarang; emulator CI boleh. Workflow aktif ada di .github/workflows root, bukan folder .github di komponen.
## 1. Hirarki Dokumen Kebenaran Tunggal

Mulai dari [daftar kerja Cassy SaaS](Docs/Research/CassyDevelopmentTasks.md) untuk pekerjaan harian dan [status evolusi](Docs/Research/CassyEvolutionStatus.md) untuk bukti. Gunakan Bahasa Indonesia langsung dengan hasil di awal. Buat tugas pendek dengan kata kerja, satu hasil dan kriteria selesai yang bisa dicek. Jelaskan singkatan saat pertama dipakai. Jika terhambat, sebutkan penyebab dan apa yang masih bisa dikerjakan.

Untuk pekerjaan UI operasional dan Owner, baca [audit layar POS dan outline Owner](Docs/Research/CassyPosUxAndOwnerModuleAudit.md). Fixture visual Compose dipakai untuk screenshot, sedangkan Android dan Guest PWA memakai seed backend bersama untuk E2E. APK operasional membaca data outlet terikat. Gunakan UDF dan optimistic UI yang dapat dipulihkan untuk draf atau perubahan yang dapat dibalik. Pembayaran, refund, tutup shift dan pencabutan akses menunggu konfirmasi backend.

1. **Global User Rules** (`~/.gemini/GEMINI.md`, `~/.claude/CLAUDE.md`): Persona kerja, gaya komunikasi Bahasa Indonesia lugas / Caveman mode, batasan keamanan kredensial, dan aturan ARTEMIS.
2. **Root Hub Docs** (`C:\Projects\CassyWorkspace\Docs\*.md` & `Docs/Diagrams/`):
   - [MasterPrdCassy.md](Docs/MasterPrdCassy.md)
   - [CompetitorScamperAndPricing.md](Docs/CompetitorScamperAndPricing.md)
   - [BrandStrategyAndVoice.md](Docs/BrandStrategyAndVoice.md)
   - [ArchitectureAndSdlc.md](Docs/ArchitectureAndSdlc.md)
   - [ToolchainAndSkills.md](Docs/ToolchainAndSkills.md)
   - [QaAndSecurityArchitecturePlan.md](Docs/QaAndSecurityArchitecturePlan.md) (Arsitektur Layered Zero-Trust `TB-0`..`TB-5`, Threat Model F&B POS, Testing Pyramid, SLO k6/Toxiproxy)
   - [ReleaseChecklistPrePr.md](Docs/ReleaseChecklistPrePr.md) (Pre-PR Tier 1 & Pre-Release Tier 2 Checklist + `Scripts/Invoke-PrePrGate.ps1`)
   - [CassyUnifiedUmlAndRoadmap.md](Docs/CassyUnifiedUmlAndRoadmap.md)
   - [UiUxHandoffSpec.md](Docs/UiUxHandoffSpec.md) (Master UI/UX Handoff, Google Stitch PWA `13375593037028476163` [12 layar 1:1] & Android POS `12425184884442557609` [17 layar 1:1], plus Figma `6BpADz2c4BUBHQSyeXhBJH` / `TSky4PgFFJIxmZibT3JgIQ`)
   - [PwaUiUxDissection.md](Docs/PwaUiUxDissection.md) (Bedah komponen aktual Guest PWA + indeks 92 screenshot 4-viewport dari `pos.abbdullaziz.online`)
   - [BackendUiUxProposals.md](Docs/BackendUiUxProposals.md) (Matriks integritas endpoint/WebSocket & usulan tim UI/UX ke agent Backend/DevOps)
   - [Diagrams/](Docs/Diagrams/): Sumber `.mmd` dan render `.svg` resmi (`CassySystemArchitecture.svg`, `CassySecurityTrustBoundary.svg`, `CassyDomainErd.svg`, `CassyOrderPaymentSequence.svg`, `CassyOrderLifecycleState.svg`, `CassySdlcCicdFlow.svg`, `CassyNetworkAndHardwareTopology.svg`).
   - **Aturan Diagram-First:** Setiap perubahan arsitektur, skema database, atau state machine wajib memperbarui diagram Mermaid dan merender ulang `.svg` di `Docs/Diagrams/` via `mermaid-api` sebelum perubahan kode diimplementasikan.
3. **Repo Local Rules**: `CassyBackend/AGENTS.md`, `CassyClient/AGENTS.md`, `Docker/AGENTS.md`.
4. **Design Tokens Tunggal & Pemisahan Aplikasi SCAMPER**: `CassyClient/packages/design-tokens/tokens.json` adalah satu-satunya sumber warna, kontras WCAG 2.2 AA, dan identifier aplikasi (`com.azuredevid.cassy` untuk **Cassy POS** Operasional Gerai, serta `com.azuredevid.cassy.manager` 100% Native Android & iOS/iPadOS dengan tema `cassyManagerExecutive` untuk **Cassy Manager** Executive & Back-Office A3, tanpa web portal `apps/owner-web`).
5. **Toolchain & MCP Aktif**: Selain daftar di [ToolchainAndSkills.md](Docs/ToolchainAndSkills.md), agen `agy` dan `claude code` memakai `stitch` MCP (revisi UI/UX), `figma` MCP, `mermaid-api` (validasi & render diagram), `windows-mcp` + Adobe Illustrator ExtendScript bridge (`Scripts/Export-IllustratorSvg.ps1`), serta `modern-web-guidance` (audit standar web).

## 2. Invarian Non-Negosiasi Lintas Repo

- **Identitas & Brand**: Nama produk resmi adalah **Cassy** (oleh entitas hukum **AzureDevID**, NIB KBLI `62019` / `63122`). Palet resmi adalah **Pandan (`#1F5F52`)**, **Kunyit (`#E9A23B`)**, **Putih Tulang (`#F7F5F0`)**, dan **Tinta (`#17211E`)**. Dilarang mengembalikan tema `Espresso` atau nama `MyCaffe` pada materi baru.
- **Uang Integer**: Seluruh perhitungan harga, pajak, servis, dan pembayaran menggunakan integer rupiah (`int64` / `BIGINT` / `Long` / integer `number`), bukan floating point. Klien dilarang menghitung total otoritatif; backend Go adalah sumber kebenaran via kuotasi server.
- **Isolasi Multi-Tenant**: Query dan mutasi tenant wajib berjalan di transaksi PostgreSQL 18 dengan RLS (`ENABLE ROW LEVEL SECURITY`) memakai role non-owner `cassy_app` (`NOBYPASSRLS`).
- **Kepatuhan Non-PJP Bank Indonesia (BYOK)**: Langganan SaaS Cassy (Lane 1) diproses melalui merchant Midtrans AzureDevID. Pembayaran konsumen gerai F&B (Lane 2) memakai kredensial Midtrans BYOK milik gerai sendiri (terenkripsi di server) dengan komisi platform 0%.
- **Anti-Slop & Format Copy**: Nol em dash (`U+2014`), nol emoji di kode, UI copy, log, dan commit. Pesan commit wajib mengikuti Conventional Commits + aturan `/antislop-copywriting` (ringkas, faktual, tanpa superlatif). Penamaan file Markdown dan infrastruktur memakai `PascalCase`.
- **Aset Grafis & `inspo` MCP**: Agen memiliki wewenang penuh mengunduh, me-rename sesuai konvensi (`PascalCase` / asset naming per stack), mengompresi (`WebP`/`SVG`/`GLB`), dan memetakan aset grafis UI/UX (`apps/web/public/brand/`, `apps/landing/`, `apps/android/app/src/main/res/`, R2 `cassy-media`) serta memakai `inspo` MCP untuk *UI/UX Taste Design* sambil tetap mengunci warna dari `tokens.json`.
- **Alur Kerja 3-Layer & Prosedur Restart**: Selalu prioritaskan *Inner Loop* untuk development harian (Docker postgres/redis + `go run ./cmd/api` + `pnpm dev` di host), gunakan *Outer Loop* (Docker demo multi-stage) hanya untuk demo/staging live. Dokumentasi prosedur restart tersedia di `Docs/ProsedurRestartDanDevWorkflow.txt`.
- **Zero-Agentic CI/CD**: Dilarang keras menyertakan eksekusi agen AI otonom (Claude/Gemini/Hermes/Codex/Copilot) di workflow GitHub Actions (`.github/workflows/*.yml`). CI hanya menjalankan build, lint, test, security scan (`gitleaks`, `govulncheck`), dan publish GHCR deterministik.
- **Kebersihan Rahasia**: Jangan pernah mencetak, menyalin ke docs, atau meng-commit isi `.env*`, key Midtrans, token JWT/OAuth, atau isi folder `SecurityRecovery/` dan `MerchantPaymentGateway/` di Vault kecuali atas instruksi eksplisit Director pada file target tertentu.
- **Anti-Bloat Stack**: Pertahankan `Go 1.27 + PG18 + Redis 8 opsional + Next.js 16 / React 19 / Tailwind 4 + Kotlin 2.3.21 KMP (:app dan :shared, Compose, Koin, Ktor, Tink, Room cache/outbox, no Hilt/Retrofit) + iOS/iPadOS Swift 6 + SwiftUI + Keychain + KMP + Docker Compose`. Tolak abstraksi spekulatif (`.NET`, Azure Redis, microservice berlebih, WASM berat di core).
- **Verifikasi Nyata**: Jangan pernah mengklaim build, test, migrasi, atau CI lulus tanpa menjalankan perintah aktual dan membaca keluarannya.

## 3. Prinsip Engineering & Coding Wajib

Selama menulis atau meninjau kode, agen wajib menerapkan `/antislop`, `/antislop-code`, `/antislop-ui`, `/antislop-copywriting`, `/clean-code`, serta menjaga nol dead code:

- **Anti-Overengineering**: **KISS** (solusi paling sederhana yang aman), **YAGNI** (jangan buat abstraksi/tabel spekulatif), **WET / AHA** (biarkan 2-3 contoh nyata muncul sebelum menarik abstraksi umum; penyeimbang **DRY** dan **SOLID**).
- **Struktur & Arsitektur**: **SoC** (pisahkan Handler/UI, Service/UseCase/ViewModel, Repository/Data), **LoD** (larang rantai getter dalam seperti `a.GetB().GetC().GetD()`), **Composition over Inheritance** (embedding/interface kecil di Go, komposisi Composable/hook di Client).
- **Kualitas & Eksekusi**: **POLA** (fungsi `Get*` dilarang diam-diam mutasi DB), **Fail Fast** (validasi input dan guard clauses di awal fungsi), **Boy Scout Rule** (rapikan dead code dan nama ambigu di sekitar area sentuhan tanpa melebar).
- **Ringkasan Pegangan**:
  - Ragu membuat arsitektur rumit di awal -> **KISS & YAGNI**
  - Bingung menarik fungsi umum -> **AHA** (*Avoid Hasty Abstractions*)
  - Menyusun struktur paket/layer -> **SoC & Composition**
  - Validasi input & error handling -> **Fail Fast & POLA**
- **Dokumentasi Kode, Pointer, Coroutine & Konvensi Penamaan**:
  - **Go (`godoc`/`pkgsite`)**: tulis komentar paket dan simbol ekspor yang menjelaskan kontrak, side effects, atau batas concurrency; pakai `*T` hanya untuk mutasi, struct besar, atau nilai opsional (`nil` wajib dijaga); setiap goroutine wajib terikat `context.Context` dan menutup `ticker`/`channel` (`defer ticker.Stop()`).
  - **TypeScript/React (`TSDoc`)**: tulis `/** ... */` bernilai bisnis/kontrak pada hook/helper ekspor tanpa mengulang tipe TS; pertahankan state UI searah (UDF) dan nol kalkulasi harga otoritatif di klien.
  - **Kotlin/Android (`KDoc`)**: tulis `/** ... */` pada repository interface, ViewModel intent, dan wrapper keamanan; wajib structured concurrency (`viewModelScope`/injected `CoroutineDispatcher`, nol `GlobalScope`), `StateFlow` read-only, lambda hoisting, dan Unidirectional Data Flow (UDF).
  - **PowerShell & Shell**: file `.ps1` memakai `Verb-Noun` **PascalCase** (`4` spasi, UTF-8, parameter `PascalCase`, variabel lokal `camelCase`); file `.sh` memakai **PascalCase** (`2` spasi, wajib `LF` + `set -eu`); file `.md` memakai `PascalCase` dan `LF`.
- **Pre-Push Quality Gate Wajib**: Sebelum melakukan `git push` ke cabang kerja/PR:
  1. **Go (CassyBackend)**: Wajib `gofmt -l .` bersih (0 file output) dan sinkronisasi Go version melalui `go-version-file: 'go.mod'` di GitHub Actions.
  2. **TypeScript / Android (CassyClient)**: Wajib lolos lint/typecheck dan test unit.
  3. **Sanitasi Kredensial & Dummy Token**: Dilarang meng-commit token/key mock ber-entropy tinggi (misal format `tk-xxx-yyyy`) di file artefak, preview HTML, atau dokumen yang memicu scanner `gitleaks`. Gunakan nama semantik seperti `demo-order-14`.

## 4. Batas Kerja Multi-Repo

- Kode API, migrasi SQL, dan backend worker hanya ditulis di `CassyBackend/`.
- Kode Web PWA, Android POS, iOS bridge, dan design tokens hanya ditulis di `CassyClient/`.
- File Compose, Nginx, monitoring Alloy, init role Postgres, backup cron, dan VPS Gateway hanya ditulis di `Docker/`.
- Jangan mengedit kode sumber langsung di server produksi; seluruh rilis melalui PR -> green GitHub Actions CI -> image GHCR.
