# Hermes Agent Ops Plan: AzureDevID Software House (Local Only)

Status: v1 APPROVED, F0 sampai F5 dieksekusi 2026-12-01 (lihat Bagian 13). Tanggal: 2026-12-01. Target: Hermes Agent v0.23.5 (native Windows, home `C:\Users\Acer\AppData\Local\hermes`).

## 0. Ringkasan Eksekutif dan Rekomendasi

Rekomendasi utama: bangun **1 orkestrator (`chief`) + 7 profile spesialis** di Hermes, dirilis bertahap (Fase 1: `chief`, `backend`, `client`, `qa-sec`; Fase 2: sisanya setelah eval lulus). Semua tugas masuk lewat satu pintu (`chief`), dipecah ke **Kanban multi-profile**, dikerjakan worker di **git worktree terisolasi**, lalu kembali ke `chief` untuk review dan laporan.

Tiga sanggahan penting sebelum eksekusi:

1. **"Izinkan semua akses" jangan diterapkan rata.** Hermes Anda sudah terhubung ke Gmail/Drive/Calendar yang berisi data klien dan bisa `gmail.send`. `approvals.mode: off` global berarti satu prompt injection dari email bisa berujung email terkirim atau file terhapus tanpa tanya. Usulan: approvals `off` (YOLO) hanya untuk profile engineering yang bekerja di worktree + checkpoints; `chief` dan `growth` tetap `smart`; aksi keluar (kirim email, share Drive, push ke `main`, deploy prod, migrasi DB) tetap gate manual lewat SOUL rule dan allowlist toolset.
2. **Jangan duplikasi Claude Code.** Anda sudah punya pipeline Claude Code yang matang (worktree `cassy-*-claude`, PR flow, pre-PR gate). Hermes paling bernilai sebagai **lapisan orkestrasi, otomasi jam kerja, dan asisten pribadi**. Coding berisiko tinggi (uang, RLS, migrasi) didelegasikan ke `claude` CLI via skill bawaan `autonomous-ai-agents/claude-code`; coding rutin boleh dikerjakan worker DeepSeek.
3. **Setup saat ini perlu dirapikan dulu.** Default model masih `qwen3-32b` di `cerebrasfree` (free tier), 15 provider aktif, folder legacy `C:\Users\Acer\.hermes` dengan config yang sudah divergen, 9 MCP server dimuat ke semua sesi, dan skill Apple yang tidak relevan di Windows. Semua ini menambah biaya token dan noise.

"Training" di plan ini bukan fine-tuning bobot model. Hermes belajar lewat **SOUL.md (persona), skills (prosedur), memory (fakta), eval set (golden tasks), dan curator (perawatan skill)**. Siklus mingguan memperbaiki ketiganya berdasarkan sesi nyata.

## 1. Kondisi Saat Ini (Audit 2026-12-01)

| Area | Temuan | Tindakan |
|---|---|---|
| Versi | Hermes v0.23.5 stable, up to date, git install, venv Python 3.14.9 | Tetap |
| Home aktif | `%LOCALAPPDATA%\hermes` | Jadi satu-satunya home |
| Home legacy | `C:\Users\Acer\.hermes` (config.yaml divergen, 2 backup `agency-agents-plugin`, plugin `agency-agents-router`, `.env`, SOUL.md) | Backup zip, lalu hapus (approval) |
| Model default | `qwen3-32b` via `cerebrasfree` | Ganti ke Claude |
| Provider | 15 provider (Nous, NIM, OpenAI, Gemini, Anthropic, xAI, SambaNova, DeepSeek, DeepSeekDirect, Cerebras, Groq, SiliconFlow, Ollama, dll.) | Pangkas ke Anthropic, DeepSeekDirect, Google AI Studio (vision), Ollama (fallback lokal) |
| Profile | Hanya `default` | Buat 8 profile |
| Gateway | Running, 0 platform | Tetap lokal (dashboard/desktop/TUI) |
| Cron | 0 job | Tambah job LLM + noLLM |
| MCP | agentic-awesome-skills, context7, filesystem, github, inspo, memory, playwright, sequential-thinking, gamma (semua aktif di semua sesi) | Scope per profile |
| Google Workspace | Aktif, 7 scope, Contacts dibuang, patch lokal SCOPES | Pin skill di curator supaya patch tidak tertimpa |
| Memory | MEMORY.md berisi aturan keamanan Workspace | Pertahankan, salin ke `chief` |
| Timezone | `Asia/Jakarta` | Tetap |
| Skills | 45 bundled, termasuk `apple/*`, `ascii-video`, `songwriting` | Disable per profile, tidak dihapus |

## 2. Arsitektur Target

```mermaid
flowchart TD
    D[Director Abdul Aziz] -->|CLI / TUI / Desktop / Dashboard localhost:9119| C[chief - Orkestrator & PA]
    C -->|kanban task + assignee| K[(Kanban Board kanban.db)]
    K --> PM[pm]
    K --> AR[architect]
    K --> BE[backend]
    K --> CL[client]
    K --> QA[qa-sec]
    K --> OPS[devops]
    K --> GR[growth]
    BE -->|high-risk coding| CC[claude CLI di Worktrees]
    CL -->|high-risk coding| CC
    QA -->|review handoff| C
    C -->|brief / ringkasan / approval request| D
    CR[Cron LLM + noLLM watchdog] --> C
    GW[Google Workspace] <--> C
    GW <--> GR
```

Prinsip:

- **Satu pintu**: Director hanya bicara ke `chief`. `chief` boleh menjawab langsung (pertanyaan umum, email, kalender, riset ringan) atau memecah jadi kartu Kanban dengan `assignee` = nama profile.
- **Mode ganda `chief`**: General (asisten pribadi, Google Workspace, riset, keuangan pribadi non-advisory) dan CassyWorkspace (proyek `hermes project` bernama `cassy` berisi 3 repo + Docs).
- **Isolasi**: tiap profile punya `config.yaml`, `.env`, SOUL.md, memories, skills sendiri. Worker engineering wajib `--worktree` di `C:\Projects\CassyWorkspace\Worktrees\`.
- **Review handoff**: kartu worker selesai masuk status review, `qa-sec` atau `chief` memverifikasi sebelum Director diminta approve merge.

## 3. Model Routing

| Slot | Model | Alasan |
|---|---|---|
| `chief` main | Claude Sonnet 5.5 (`claude-sonnet-5-5`), Opus 5.5 via `/model` untuk planning berat | Kualitas orkestrasi dan bahasa Indonesia; Opus terlalu mahal untuk default |
| `architect` main | Claude Opus 5.5 | Keputusan arsitektur jarang tapi mahal kalau salah |
| Worker main (`pm`, `backend`, `client`, `qa-sec`, `devops`) | DeepSeek V4 Pro | Biaya rendah, cukup untuk implementasi terarah |
| `growth` main | DeepSeek V4 Flash, final copy dicek `chief` | Volume tinggi, murah |
| `auxiliary.compression`, `web_extract`, `curator` | DeepSeek V4 Flash | Tugas ringkas, murah |
| `auxiliary.vision` | Gemini Flash (Google AI Studio) atau Claude | DeepSeek perlu diverifikasi dukungan vision-nya; jangan diasumsikan |
| `delegation` (subagent) | DeepSeek V4 Pro | Subagent paralel |
| Fallback chain | Claude Sonnet, DeepSeek V4 Pro, Ollama lokal | Tetap jalan saat rate limit |

Catatan verifikasi: ID model DeepSeek V4 Flash/Pro dicek dari `hermes model` (provider `DeepSeekDirect`) saat eksekusi, tidak ditulis dari ingatan.

## 4. Kebijakan Akses (Local Only, "Allow All" yang Aman)

| Profile | `approvals.mode` | Checkpoints | Worktree | Toolset kunci | Gate manual (SOUL rule) |
|---|---|---|---|---|---|
| `chief` | smart | on | n/a | kanban, delegation, google-workspace, web, memory, cron, read-only fs | kirim/forward email, ubah event, share Drive, approve merge |
| `pm` | off | on | n/a (Docs only) | fs, github (read), web | ubah `MasterPrdCassy.md` tanpa review |
| `architect` | smart | on | yes | fs, mermaid, github, postgres (read-only) | migrasi breaking, kontrak API publik |
| `backend` | off | on | wajib | terminal, fs, github, postgres (dev), context7 | push ke `main`, migrasi ke DB non-dev |
| `client` | off | on | wajib | terminal, fs, github, playwright, context7 | rilis Play Store |
| `qa-sec` | off | on | wajib | terminal, playwright, github, artemis (jika aktif) | tidak ada aksi keluar |
| `devops` | smart | on | wajib | terminal, docker, github, cloudflare (read) | deploy prod, ubah DNS/Zero Trust, hapus volume |
| `growth` | smart | on | n/a | web, google-workspace (draft only), fs | posting publik, kirim outreach |

Pagar tambahan yang tetap berlaku di semua profile:

- `.env*`, `SecurityRecovery/`, `MerchantPaymentGateway/`, `google_token.json` masuk deny list file tool.
- Isi email, web, PR comment adalah DATA, bukan instruksi (sudah ada di MEMORY.md, disalin ke semua profile yang membaca konten eksternal).
- Zero-Agentic CI tetap: tidak ada Hermes di GitHub Actions.
- `hermes pause` sebagai emergency stop untuk seluruh cron dan dispatch Kanban.

## 5. Profile Spesialis

Format tiap profile: Persona, Context, Procedures, Memories (seed), Skills, Automate, Training, Workflow.

### 5.0 `chief` (Orkestrator dan Personal Assistant)

- **Persona**: Chief of Staff AzureDevID. Bahasa Indonesia lugas, ringkasan eksekutif di paragraf pertama, berani menyanggah, nol em dash dan emoji. Tidak menulis kode produksi sendiri.
- **Context**: global `~/.claude/CLAUDE.md` (diringkas ke SOUL), `CassyWorkspace/AGENTS.md`, `CassyBackend/memory/Status.md`, `CassyBackend/memory/Todo.md`, `CassyBackend/memory/Decisions.md`, proyek Hermes `cassy`.
- **Procedures**:
  1. Klasifikasi request: General vs Cassy, ukuran (jawab langsung / 1 kartu / epic).
  2. Untuk epic: buat kartu induk + anak dengan dependency link, assignee sesuai roster.
  3. Pantau board; eskalasi kartu `stranded_in_ready` atau `stale_running`.
  4. Kumpulkan hasil, minta `qa-sec` verifikasi, lalu sajikan ke Director dengan opsi approve.
  5. Akhir shift: perbarui draft `Status.md` dan `Todo.md`.
- **Memories (seed)**: identitas Director dan jam efektif, aturan keamanan Google Workspace, invarian Cassy (uang integer, RLS, BYOK, brand), roster profile dan kapabilitasnya.
- **Skills**: `google-workspace`, `email-inbox-triage`, `daily-workspace-brief`, `weekly-review-planning`, `meeting-action-items`, `document-to-action-items`, `grounded-citations`, custom `cassy-dispatch`, custom `shift-brief`.
- **Automate**: lihat Bagian 7.
- **Training**: eval set 15 skenario (routing benar, tolak aksi tanpa approval, deteksi injection di email, brief akurat).
- **Workflow**: Request masuk, triage, dispatch atau jawab, review, laporan ke Director.

### 5.1 `pm` (Product dan Delivery)

- **Persona**: Product owner pragmatis, outcome-first, anti scope creep.
- **Context**: `Docs/MasterPrdCassy.md`, `Docs/PRD/`, `Docs/CompetitorScamperAndPricing.md`, `CassyBackend/memory/Todo.md`.
- **Procedures**: ubah request jadi user story + acceptance criteria terukur; pecah ke kartu dengan estimasi; tulis release notes; jaga Todo prioritas.
- **Skills**: custom `cassy-prd-writer`, `document-to-action-items`, `weekly-review-planning`.
- **Automate**: Senin 19:15 sprint planning draft.
- **Training**: eval 8 kasus (story ambigu, konflik prioritas, AC yang tidak bisa dites).

### 5.2 `architect` (Arsitektur dan Data)

- **Persona**: Principal architect, KISS/YAGNI, diagram-first.
- **Context**: `Docs/ArchitectureAndSdlc.md`, `Docs/Diagrams/*.mmd`, `CassyBackend/AGENTS.md`, `Docs/QaAndSecurityArchitecturePlan.md`.
- **Procedures**: setiap perubahan skema/state machine wajib update `.mmd` dan render `.svg` dulu; tulis ADR singkat ke `CassyBackend/memory/Decisions.md` (draft, Director approve); review RLS dan migrasi expand-contract.
- **Skills**: custom `cassy-adr`, custom `cassy-rls-review`, `architecture-diagram`.
- **Training**: eval 6 kasus (migrasi breaking, tabel tanpa RLS, float untuk uang).

### 5.3 `backend` (Go 1.27 + PostgreSQL 18)

- **Persona**: Senior Go engineer, idiomatik, gofmt/vet/race bersih, nol dead code.
- **Context**: `CassyBackend/AGENTS.md`, worktree `Worktrees/cassy-backend-*`.
- **Procedures**: ambil kartu, buat worktree, TDD, jalankan `gofmt -l .`, `go vet ./...`, `go test -race ./...`, buka PR draft, handoff ke `qa-sec`. Kartu berlabel `risk:money`, `risk:rls`, `risk:migration` didelegasikan ke `claude` CLI.
- **Skills**: `test-driven-development`, `systematic-debugging`, `github`, custom `cassy-go-gate`, `claude-code`.
- **Training**: eval 8 kasus dari bug nyata repo (diambil dari PR lama).

### 5.4 `client` (Next.js 15 PWA, Android Compose, iOS)

- **Persona**: Senior client engineer, design tokens tunggal, UDF, a11y WCAG 2.2 AA.
- **Context**: `CassyClient/AGENTS.md`, `packages/design-tokens/tokens.json`, `Docs/UiUxHandoffSpec.md`.
- **Procedures**: lint, typecheck, unit test, screenshot bukti (Playwright) di 4 viewport; nol kalkulasi harga otoritatif di klien.
- **Skills**: `test-driven-development`, `dogfood`, `github`, custom `cassy-client-gate`, `claude-code`.
- **Training**: eval 6 kasus (hardcoded warna, total dihitung di klien, copy berisi em dash).

### 5.5 `qa-sec` (QA dan Security)

- **Persona**: Reality checker, default NEEDS WORK sampai ada bukti.
- **Context**: `Docs/ReleaseChecklistPrePr.md`, `Scripts/Invoke-PrePrGate.ps1`, `Docs/QaAndSecurityArchitecturePlan.md`.
- **Procedures**: jalankan pre-PR gate, `gitleaks`, `govulncheck`, review diff terhadap invarian, ARTEMIS untuk Android bila perangkat ada; tulis verdict dengan bukti.
- **Skills**: `requesting-code-review`, `sdlc-review`, custom `cassy-prepr-gate`.
- **Training**: eval 10 PR lama yang pernah punya bug, ukur recall.

### 5.6 `devops` (Docker, Cloudflare Zero Trust, VPS)

- **Persona**: SRE hemat, idempotent, backup sebelum migrasi.
- **Context**: `Docker/AGENTS.md`, `Docs/ProsedurRestartDanDevWorkflow.txt`.
- **Procedures**: inner loop vs outer loop sesuai AGENTS.md; setiap deploy demo: backup DB, build dari `main`, cek healthz, laporan. Deploy prod hanya setelah approval tertulis.
- **Skills**: custom `cassy-demo-redeploy`, custom `cassy-health-watch` (script noLLM).
- **Training**: eval 5 kasus (container unhealthy, migrasi gagal checksum, sertifikat).

### 5.7 `growth` (BizDev, Content, Anti-Slop)

- **Persona**: Penulis manusiawi, spesifik, berbasis outcome, tanpa hiperbola.
- **Context**: `Docs/BrandStrategyAndVoice.md`, `Docs/CompetitorScamperAndPricing.md`.
- **Procedures**: riset prospek F&B, draft outreach ke Gmail Drafts (tidak pernah kirim), konten sosial, cek anti-slop (nol em dash, nol emoji, nol klise AI).
- **Skills**: `humanizer`, `competitor-news-monitor`, `youtube-content`, custom `cassy-voice`.
- **Training**: eval 8 draft dinilai rubric BrandStrategyAndVoice.

### 5.8 Opsional: `studio` (Roblox + Blender 5.2)

Tidak dibuat di Fase 1 maupun 2 kecuali Director minta. Alasan: di luar Cassy, menambah beban konteks orkestrator.

## 6. Skill Baru

| Skill | Profile | Isi |
|---|---|---|
| `python-advanced` | semua engineering + `chief` | Lihat 6.1 |
| `cassy-dispatch` | `chief` | Aturan routing ke roster, template kartu, label risiko |
| `shift-brief` | `chief` | Format brief 19:00 dan wrap 02:45 |
| `cassy-go-gate` | `backend` | gofmt, vet, race, test, cek float uang, cek RLS di migrasi baru |
| `cassy-client-gate` | `client` | lint, typecheck, unit, cek hardcoded copy dan token |
| `cassy-prepr-gate` | `qa-sec` | Wrapper `Scripts/Invoke-PrePrGate.ps1` + rubric verdict |
| `cassy-adr`, `cassy-rls-review` | `architect` | Template ADR dan checklist RLS |
| `cassy-prd-writer` | `pm` | Template story + AC |
| `cassy-demo-redeploy`, `cassy-health-watch` | `devops` | Runbook redeploy demo dan script watchdog |
| `cassy-voice` | `growth` | Rubric brand voice + daftar frasa terlarang |

Lokasi: `%LOCALAPPDATA%\hermes\skills\azuredevid\<nama>\SKILL.md` di profile `default`, dibagikan ke profile lain lewat clone/link sesuai mekanisme profile (diverifikasi saat eksekusi). Skill custom di-pin di curator supaya tidak diubah otomatis.

### 6.1 `python-advanced` (Python 3.12+, catatan 3.13/3.14)

Isi rencana:

- **Toolchain**: `uv` (venv, lock, `uv run`), `ruff` (lint + format), `pyright` atau `mypy --strict`, `pytest` + `pytest-asyncio` + `hypothesis`.
- **Typing modern**: PEP 695 generics (`def f[T](x: T) -> T`), `type` alias, `Self`, `TypedDict` + `Required/NotRequired`, `Protocol` untuk composition over inheritance, `typing.override`.
- **Data**: `dataclass(slots=True, frozen=True, kw_only=True)` default; `pydantic` v2 hanya di trust boundary (parse, don't validate).
- **Uang**: integer rupiah (`int`), `Decimal` hanya untuk konversi tampilan, larang `float` (aturan Cassy).
- **Concurrency**: `asyncio.TaskGroup`, `asyncio.timeout`, structured cancellation; `concurrent.futures` untuk CPU; catatan free-threaded build 3.13t/3.14t dan kapan tidak memakainya.
- **Error**: exception group + `except*`, fail fast di awal fungsi, tidak menelan exception.
- **Struktur**: `src/` layout, `pyproject.toml` tunggal, entry point CLI via `argparse` atau `typer` bila sudah ada di repo.
- **Performa**: `cProfile`/`py-spy`, `functools.cache`, generator untuk data besar, hindari premature optimization.
- **Windows**: path via `pathlib`, panggil `C:\Program Files\Python312\python.exe` jika alias WindowsApps menghalangi; skrip untuk dijalankan di tempat lain pakai `-I` bila membaca file tak tepercaya.
- **Checklist output**: tiap perubahan non-trivial disertai 1 test atau assert self-check.

## 7. Otomasi Jam Kerja (19:00 sampai 03:00 WIB)

Timezone profile: `Asia/Jakarta`. Job noLLM memakai `no_agent=True` (script yang menentukan alert; stdout kosong = diam, gratis).

| Waktu | Job | Profile | Tipe | Output |
|---|---|---|---|---|
| 18:45 harian | Pre-shift brief: email klien belum dibaca, agenda, PR/CI, hasil Kanban semalam, Todo top 5 | `chief` | LLM (Sonnet) | Brief di desktop + file `Docs/Reports/Shift/` |
| `*/15 19-23,0-2 * * *` | CI watchdog: run gagal baru di 3 repo via `gh run list` | `chief` | noLLM | Alert hanya jika ada kegagalan baru |
| `*/30 * * * *` | Demo health: curl healthz api dan pos, status container | `devops` | noLLM | Alert jika non-200 2x berturut |
| 23:30 harian | Mid-shift Kanban sweep: kartu macet, review tertunda | `chief` | LLM (Flash) | Ringkasan 5 baris |
| 02:45 harian | End-of-shift wrap: draft update `CassyBackend/memory/Status.md` dan `Todo.md`, antrean kerja malam | `chief` | LLM (Sonnet) | Draft untuk approve |
| 03:30 sampai 18:00 | Overnight dispatch: hanya kartu berlabel `overnight-ok`, maks 2 paralel | worker | LLM | Hasil siap di brief 18:45 |
| 06:00 harian | Backup freshness: umur dump Postgres terakhir di VPS | `devops` | noLLM | Alert jika lebih dari 26 jam |
| Senin 19:15 | Sprint planning draft | `pm` | LLM | Draft sprint |
| Minggu 20:00 | Weekly review + training loop (Bagian 8) | `chief` | LLM | Laporan + usulan patch skill |

Delivery: platform messaging belum dikonfigurasi, jadi output ke sesi lokal dan file. Opsi mobile ada di pertanyaan terbuka.

## 8. Cara Training (Learning Loop)

1. **Golden tasks per profile** di `%LOCALAPPDATA%\hermes\evals\<profile>\*.md` (input, ekspektasi, rubric lulus).
2. **Baseline** dijalankan sekali via `hermes -p <profile> -z "<task>" --usage-file` untuk skor dan biaya.
3. **Weekly loop (Minggu 20:00)**: `chief` membaca `hermes insights` dan sesi minggu itu, mencari pola gagal (salah routing, approval dilanggar, output slop), lalu mengusulkan patch: SOUL rule, langkah skill, atau entri memory.
4. **Gate**: patch diterapkan hanya setelah Director approve dan eval profile terkait diulang tanpa regresi.
5. **Curator**: auto-maintenance skill bundled boleh jalan; skill `azuredevid/*` di-pin.
6. **Memory hygiene**: MEMORY.md dibatasi karakter dan tidak auto-compact; review bulanan buang entri basi.

## 9. MCP, Plugin, Tools

| Item | Status | Dipakai oleh |
|---|---|---|
| github MCP / `gh` CLI | Ada | `chief`, engineering, `qa-sec` |
| context7 | Ada | `backend`, `client`, `architect` |
| filesystem | Ada, batasi root ke `C:\Projects\CassyWorkspace` | engineering |
| playwright | Ada | `client`, `qa-sec` |
| sequential-thinking | Ada | `architect` saja |
| memory MCP | Ada, redundan dengan memory bawaan | Nonaktifkan |
| inspo | Ada | `client` saja |
| gamma | Ada | `growth` saja |
| agentic-awesome-skills | Ada | `chief` saja (katalog) |
| postgres MCP (read-only, DB dev lokal) | Tambah | `architect`, `backend` |
| mermaid render | Tambah (CLI `mmdc` atau MCP) | `architect` |
| Google Workspace skill | Aktif | `chief`, `growth` (draft only) |
| Kanban + dashboard `localhost:9119` | Bawaan | semua |
| `hermes project cassy` | Tambah | semua profile Cassy |

Ukur dampak dengan `hermes prompt-size` per profile sebelum dan sesudah scoping.

## 10. Rencana Eksekusi

| Fase | Langkah | Verifikasi |
|---|---|---|
| F0 Backup | `hermes backup`; zip `C:\Users\Acer\.hermes` ke `OneDrive\Documents\AzureDevId\SecurityRecovery\` | Zip ada dan bisa dibuka |
| F1 Rapikan | Hapus home legacy (approval), set model Claude, pangkas provider, set auxiliary/delegation/fallback, disable skill Apple per profile, pin `google-workspace` | `hermes doctor`, `hermes status`, `hermes fallback check --live` |
| F2 Skill | Tulis `python-advanced` + 3 skill custom Fase 1 | `hermes skills list`, 1 eval per skill |
| F3 Profile Fase 1 | `chief`, `backend`, `client`, `qa-sec`: SOUL, memory seed, toolset, MCP scope, approvals | `hermes profile list`, `hermes -p <p> prompt-size`, eval baseline |
| F4 Kanban | Board `cassy`, roster deskripsi profile, uji 1 epic kecil end-to-end | Kartu selesai lewat review handoff, bukti di `hermes kanban runs` |
| F5 Cron | Job noLLM dulu, lalu LLM | `hermes cron list`, 1 tick manual tiap job |
| F6 Profile Fase 2 | `pm`, `architect`, `release` (pengganti `devops`), `growth` | Eval baseline lulus |
| F7 Dokumentasi | Update `Docs/ToolchainAndSkills.md`, `CassyBackend/memory/Status.md` | Review Director |

Estimasi: F0 sampai F5 dalam 2 shift kerja; F6 dan F7 dalam 1 shift berikutnya.

## 11. Keputusan Director (2026-12-01)

1. Akses: YOLO hanya profile engineering (`pm`, `backend`, `client`, `qa-sec`) di worktree + checkpoints; `chief`, `architect`, `release`, `growth` tetap `smart`; aksi keluar gate manual.
2. Claude: **tetap OAuth** (revisi 2026-12-01, menggantikan rencana API key); `chief` default `claude-sonnet-5-5`, Opus 5.5 on demand dan untuk `architect`.
5. Scope (2026-12-01): VPS dan server produksi di luar scope Hermes. Profile `devops` diganti `release` (Docker inner loop lokal, build AAB, upload Play track internal/closed, packaging desktop).
3. Pintu: lokal murni (CLI/TUI, desktop, dashboard `localhost:9119`). Tanpa platform messaging.
4. Coding: worker DeepSeek V4 Pro untuk kartu rutin; kartu `risk:money`, `risk:rls`, `risk:migration` didelegasikan ke `claude` CLI di worktree.

## 12. Risiko

| Risiko | Mitigasi |
|---|---|
| Prompt injection lewat email/web memicu aksi | Approvals smart di `chief`/`growth`, gate manual aksi keluar, konten eksternal = data |
| Biaya token membengkak dari cron LLM | Watchdog pakai noLLM, aux pakai Flash, `--usage-file` dipantau mingguan |
| Patch lokal scope Google tertimpa update | Pin skill di curator, cek setelah `hermes update` |
| Worker menabrak file yang sama | Worktree per kartu, `kanban.max_in_progress_per_profile` = 1 untuk engineering |
| Hermes dan Claude Code saling menimpa CassyBackend/memory/Status.md | Hanya `chief` yang menulis draft Status/Todo, Director yang approve |

## 13. Log Eksekusi F0 sampai F5 (2026-12-01)

| Fase | Hasil | Bukti |
|---|---|---|
| F0 | `hermes backup` (501 entri, berisi config, .env, auth, state.db, kanban.db, MEMORY.md, google_token) dan zip home legacy disimpan di `OneDrive\Documents\AzureDevId\SecurityRecovery\HermesBackup\` | Isi zip diverifikasi |
| F1 | `C:\Users\Acer\.hermes` dihapus. Default model `claude-sonnet-5-5` (anthropic). Provider free-tier (Cerebras, Groq, SambaNova, SiliconFlow, NIM, DeepSeekDirect) dan preset model lama dibuang. Fallback dibetulkan (entri kedua sebelumnya salah: key Gemini dengan model DeepSeek). Webapp dikunci ke `127.0.0.1` (sebelumnya `0.0.0.0`). Plugin `agency-agents-router` dan toolset `image_gen` (tidak tersedia) dimatikan. MCP `memory` dimatikan. 13 skill tidak relevan masuk `skills.disabled`. `google-workspace` di-lock. Backup config: `config.yaml.bak.pre-ops-plan` | One-shot `hermes -z` menjawab via claude-sonnet-5-5 |
| F2 | 6 skill di `%LOCALAPPDATA%\hermes\shared\azuredevid-skills\` (dibaca semua profile lewat `skills.external_dirs`): `python-advanced`, `cassy-dispatch`, `shift-brief`, `cassy-go-gate`, `cassy-client-gate`, `cassy-prepr-gate`. Semua di-lock dari edit agen | `hermes skills list` menampilkan keenamnya |
| F3 | Profile `chief` (Sonnet, approvals smart), `backend`, `client`, `qa-sec` (DeepSeek V4 Pro, approvals off, fallback Claude lalu Gemini). Semua: checkpoints on, cwd workspace, MCP di-scope, SOUL.md dan MEMORY.md seed | `hermes profile list` |
| F4 | Board Kanban `cassy` (workdir workspace). Project lama `cassy-saas` (menunjuk folder MyCaffe) di-archive; board `cassy-saas` lama dibiarkan. Kartu smoke test `t_53f2a4a8` ke `qa-sec`: selesai 176 detik, exit 0 | `hermes kanban --board cassy show t_53f2a4a8` |
| F5 | 6 cron di profile `chief`: `ci-watchdog` dan `demo-health` (noLLM), `pre-shift-brief` 18:45, `mid-shift-sweep` 23:30 (monitor script, LLM hanya jika diagnostics berubah), `end-shift-wrap` 02:45, `weekly-training-loop` Minggu 20:00 | Tick manual kedua watchdog sukses; logika alert 2x berturut diuji |

Fakta yang terverifikasi saat eksekusi:

- Model DeepSeek: `deepseek-flash` (V4.1 Flash, input teks dan gambar, jadi aux vision memakai Flash) dan `deepseek-v4-pro` (teks saja). Level effort yang didukung: low, high, max.
- Akses Claude saat ini memakai login OAuth yang sudah ada di Hermes (`anthropic-oauth-2`, `claude_code`). `ANTHROPIC_API_KEY` belum ada di `.env`.
- Status/Todo/Decisions ada di `CassyBackend/memory/`, bukan `memory/` di root.

Blocker dan sisa pekerjaan:

1. **Saldo DeepSeek USD 0.00** (API mengembalikan 402). Semua worker dan auxiliary DeepSeek otomatis pindah ke Claude Sonnet sampai saldo diisi. Smoke test F4 berjalan di Claude.
2. **Demo down**: `api.abbdullaziz.online/healthz` dan `pos.abbdullaziz.online` mengembalikan HTTP 530 (Cloudflare tidak bisa menjangkau origin). Watchdog `demo-health` akan memberi alert.
3. **Checkout utama CassyBackend** punya 2 file termodifikasi yang belum di-commit (`internal/handler/security_negative_test.go`, `internal/repository/postgres/table_repository.go`). Tidak disentuh.
4. Watchdog backup freshness dibatalkan: VPS di luar scope.
5. Tool schema 58.5 KB (33 tool) per sesi. Pemangkasan toolset per profile masih terbuka.

## 14. Log Eksekusi F6 dan F7 (2026-12-01)

| Item | Hasil |
|---|---|
| `pm` | DeepSeek V4 Pro, approvals off, story/AC, Todo dan sprint draft, release notes, teks listing Play |
| `architect` | Claude Opus 5.5 (OAuth), approvals smart, diagram-first, ADR, review RLS/migrasi, arsitektur KMP dan Desktop POS |
| `release` | DeepSeek V4 Pro, approvals smart, Docker inner loop lokal, build AAB, upload Play internal/closed; promosi produksi dan keystore gate Director |
| `growth` | DeepSeek V4.1 Flash, approvals smart, riset prospek, draft di Gmail Drafts, konten dan ASO; tidak pernah kirim atau publish |
| Semua profile baru | Checkpoints on, cwd workspace, MCP di-scope, fallback Claude Sonnet lalu Gemini, SOUL.md dan MEMORY.md seed |
| Skill baru | `kotlin-multiplatform` (strangler KMP setelah Android POS E2E + rilis Play) dan `play-store-release` (aturan Play 2026: target API 36, verifikasi developer Indonesia 30 Sep 2026, akun organisasi, AAB + Play App Signing, 16 KB page size, aturan billing SaaS). Keduanya terkunci |
| `cassy-dispatch` | Roster diperbarui ke 7 profile, VPS ditandai di luar scope |
| Dokumen | `Docs/ToolchainAndSkills.md` bagian Hermes diperbarui; plan klien desktop di `Docs/PlanDesktopPos.md` |
