# Plan: Revisi Haluan Cassy (Produk Lengkap Dulu, Harga Belakangan)

**Tanggal**: 2026-11-17
**Status**: Draft, menunggu keputusan grilling
**Menggantikan**: Fase 3 sampai 5 di [PlanPilotMidtransAndDemo.md](PlanPilotMidtransAndDemo.md). Fase 1 (landing di `apps/web`) sudah di-commit di `cassy-client` branch `feat/marketing-landing-v1` (`ac0396e`) dan akan dibongkar sesuai Q1.

Dokumen ini merekam keputusan dan usulan November. Status kandidat Desember, termasuk landing demo yang sudah aktif dan Cassy Manager di luar cakupan, ada di [Eksekusi rilis pilot Cassy](CassyPilotReleaseExecution.md#hambatan-dan-urutan-pilot).

## Ringkasan Eksekutif

Haluan baru dari Director: lengkapi seluruh solusi dan layanan Cassy (operasional lapangan sampai backoffice owner) sebelum menyusun harga dan modul. Prinsip pembagian platform:

| Platform | Cakupan |
|---|---|
| Web (`apps/web`) | QR order tamu dan web services publik saja |
| Web terpisah (subdomain baru) | Landing page, dibangun nanti |
| Native Android | Seluruh operasional dan manajemen: POS, dual screen, KDS, antrean, menu, backoffice owner, remote config |
| Backend Go | Sumber kebenaran harga, pembayaran, feature flag per tenant |

Feature flag dirancang sekarang (per tenant, dikontrol dari Android owner), tetapi harga dan paket modul diputuskan setelah fitur lengkap.

## Kondisi Saat Ini (Hasil Recon 2026-11-17)

- Android baru 5 layar: `PosLandscapeScreen`, `CatalogManagementScreen`, `StoreSettingsScreen`, `StorePairingScreen`, `ServerConfigScreen`. Belum ada KDS, layar antrean, dual screen pelanggan, backoffice owner.
- Backend sudah punya `KDSService`, `DisplayService`, `DeviceService`, entitlement plan berjenjang di `subscription_plans`.
- PWA: `bell.ts` hanya bunyi notifikasi (`ready`, `delivered`); fitur panggil pelayan belum ada.
- Ada 4 worktree (`Worktrees/cassy-{backend,client}-{agy,claude}`) di commit lama, tanpa perubahan unik. Kandidat hapus.
- CI: backend `ci.yml`, `demo-uptime.yml`, `release-ghcr.yml`; client `android-ci.yml`, `android-ui-screenshots.yml`, `ios-xcode-build.yml`, `web-ci.yml`, `web-publish.yml`; docker `ci.yml`.
- Env: `CassyBackend/.env` dan `.env.demo` berisi kredensial; client hanya `.env.example`.
- Vault bisnis: dokumen NIB, OSS, bukti Midtrans (`MerchantMidtransEvidence/01..08`) tersedia untuk pengisian identitas.

## Workstream

### W0. Bersih-bersih dan Kontrak (Wajib Pertama)

- Bongkar route group `(marketing)` dan halaman `/alur-pembayaran` dari `apps/web` (Q1).
- Hapus worktree redundan dan branch `chore/*-worktree` setelah verifikasi tidak ada commit unik (destruktif, minta konfirmasi).
- Audit dan hapus UI dummy, data hardcode, fitur palsu, docs basi (`docs/Archive`, duplikasi PM docs).
- Kontrak UI/UX brand Cassy (antislop UI): token warna, tipografi, spacing, komponen, copy, state (loading, kosong, error, offline) untuk web dan Android.

### W1. Riset dan Desain

- Audit pola UI Gojek dan Grab (alur pesan, status, pembayaran, error, ilustrasi) dan susun daftar pola yang diadopsi.
- Figma: design system Cassy dan layar kunci PWA serta Android tablet (butuh MCP Figma tersambung ulang).
- Riset jurnal: adopsi POS UMKM F&B, self-ordering QR, offline-first sync (CRDT/outbox), queueing di dapur, fraud kasir, UX pembayaran QR.

### W2. PWA QR Order (Lifecycle Tamu)

- Revisi pemilih metode bayar yang bertumpuk; ukuran logo GoPay dan whitespace; verifikasi redirect deeplink dan callback.
- Evaluasi dan perbaiki UX Virtual Account (salin nomor, hitung mundur, instruksi per bank).
- Komponen progress dan timeline lifecycle pesanan; micro-interaction yang menghormati `prefers-reduced-motion`.
- Fitur "Panggil Pelayan" (feature flag): template permintaan (tisu, air, alat makan, minta bill) diatur dari Android, realtime ke kasir.
- Halaman error baru dengan ilustrasi, tombol refresh, dan penanganan offline (service worker, antrean aksi).
- Foto menu katalog demo dari sumber berlisensi bebas (Q nanti).
- Keamanan anti tamu jahil: rate limit per sesi meja, batas pesanan terbuka, binding sesi meja, validasi panggilan pelayan, deteksi spam.

### W3. Android (Operasional dan Manajemen, Tablet Dulu)

- Revamp layout tablet POS (hapus blank space, grid responsif, brand Cassy).
- Dual screen pelanggan (Presentation API) untuk total dan QRIS.
- Layar KDS dan layar antrean (TV) sebagai mode perangkat.
- Manajemen menu dan katalog (foto via Coil, paging).
- Backoffice owner: laporan, shift, staf, perangkat, feature flag, template panggil pelayan, pengaturan pembayaran.
- Stack tetap: Compose, Koin, Ktor, DataStore + Tink (Retrofit tidak dipakai; Room dipakai untuk cache katalog dan antrean offline, keputusan Director 2026-11-18).

### W4. Backend

- Model feature flag per tenant (modul dan flag) menggantikan pengecekan plan berjenjang; tanpa harga dulu.
- API dan event realtime panggil pelayan dan template-nya.
- Perbaikan QRIS Lane 1 dan Lane 2 (dari plan lama Fase 2): error charge tidak ditelan, regenerasi QR, polling status cadangan.
- Review auth (pairing perangkat, token, rotasi) dan networking (LAN, mDNS, WebSocket backoff).
- Observability: log terstruktur, metrik pembayaran, tracing jalur order.

### W5. Infra, Env Lokal, CI/CD

- Evaluasi env lokal: satu sumber `.env` per repo, sandbox Midtrans untuk lokal dan demo.
- Stack demo untuk review Midtrans memakai key Midtrans Director (mode ditentukan Q nanti).
- CI/CD: pipeline landing (saat ada), bersihkan workflow tak terpakai, cache, gate test.
- Bersihkan direktori dan worktree.

## Urutan

W0, lalu W1 dan W4 (feature flag) paralel, lalu W2 dan W3, lalu W5. Harga dan modul setelah W2 dan W3 lengkap.

## Keputusan Terkunci (Grilling 2026-11-17)

| No | Keputusan | Status |
|---|---|---|
| Q1 | Landing dibongkar dari `apps/web` (revert `0811854`); dibangun ulang nanti di app dan subdomain terpisah | Selesai |
| Q2 | Lokal dan demo memakai key Midtrans sandbox (sudah `SB-` di `CassyBackend/.env` dan `.env.demo`); key produksi hanya di stack prod via secret deploy setelah approve; server key tidak pernah masuk APK | Terkunci |
| Q3 | Hapus 4 worktree + branch `chore/*-worktree`, hapus `docs/Archive` di backend (`b7150a0`, link keputusan jadi permalink `3861188`) dan client (`bef3a04`) | Selesai |
| Q4 | Foto menu Unsplash/Pexels khusus seed demo (WebP di bawah 80 KB); ilustrasi error unDraw warna Pandan; daftar file diajukan sebelum unduh | Terkunci |
| Q5 | Satu APK multi-mode; `devices.role` (`pos`, `kds`, `queue_display`, `backoffice`) di-assign owner dari server; dual screen = kemampuan perangkat POS; feature flag tenant membatasi mode | Terkunci |
| Q6 | Urutan: W4 inti (role, feature flag, panggil pelayan, fix QRIS Lane 1), lalu W2 PWA, lalu W3 Android; desain Figma Android paralel; W5 bertahap | Terkunci |

## Usulan Kontrak W4.2 dan W4.3 (Menunggu Approval)

### W4.2 Feature Flag per Tenant

- Tabel `store_feature_flags (store_id, flag_key, enabled, updated_by, updated_at)`, PK `(store_id, flag_key)`, RLS.
- Kunci awal: `call_waiter`, `kds`, `queue_display`, `dual_screen`, `open_bill`, `split_bill`, `stock`, `whatsapp`. Nilai default per kunci di kode Go; baris hanya ada bila owner mengubahnya.
- `GET /api/v1/store/features` (staf), `PUT /api/v1/store/features/{key}` `{enabled}` (owner, diaudit).
- Flag ikut di `GET /api/v1/device/catalog` (semua flag) dan di resolve QR publik (hanya flag yang relevan untuk tamu: `call_waiter`).
- `subscription_plans.supports_*` dibiarkan sampai fase harga; gating paket ditambahkan nanti di atas flag.

### W4.3 Panggil Pelayan

- `service_request_templates (id, store_id, label, sort_order, is_active)`: dikelola owner dari Android.
- `service_requests (id, store_id, table_id, table_session_id, template_id, label_snapshot, note, status, created_at, acknowledged_by, acknowledged_at, done_at)`, status `open`, `acknowledged`, `done`, `cancelled`.
- Tamu: template ikut di resolve QR; `POST /api/v1/public/qr/{token}/service-requests` `{template_id, note?}` wajib sesi meja aktif. Anti jahil: maksimal 1 permintaan `open` per template per meja, maksimal 5 permintaan per 10 menit per sesi (429), `note` maksimal 80 karakter dan disanitasi, hanya saat flag `call_waiter` aktif dan meja buka.
- Staf: `GET /api/v1/store/service-requests?status=open`, `POST .../{id}/acknowledge`, `POST .../{id}/done`; event realtime `service_request.created` dan `service_request.updated` di kanal toko.
- Tamu melihat status permintaannya lewat `GET /api/v1/public/qr/{token}/service-requests` (hanya milik sesi itu).

## Prasyarat Tooling

MCP Figma, Playwright, ADB, dan ARTEMIS harus tersambung sebelum W1 desain dan bukti screenshot Android.

## Bukti

Setiap item ditutup dengan output build/test nyata dan screenshot (web via Playwright, Android via emulator atau ARTEMIS).
