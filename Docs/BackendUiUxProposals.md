# Usulan Tim UI/UX ke Agent Backend & Matriks Integritas Endpoint/WebSocket

Dokumen ini mencatat temuan hasil validasi live terhadap stack Docker aktif (`https://pos.abbdullaziz.online`, `https://api.abbdullaziz.online`, dan `http://127.0.0.1:8088`), matriks konsumsi endpoint & WebSocket oleh **Guest PWA (`apps/web`)** dan **Android POS (`apps/android`, non-A3)**, serta usulan perubahan backend/infrastruktur untuk mendukung kebutuhan UX, sales, marketing, dan operasional owner.

---

## 1. Temuan Validasi Live Subdomain & Docker (`cassy-demo`)

- **Subdomain Aktif Terverifikasi**:
  - `https://pos.abbdullaziz.online` (`HTTP 200`, melayani Next.js Guest PWA + proxy `/api/v1/*` dan `/ws` melalui `cassy-demo-nginx-1` & `cassy-demo-tunnel-1`).
  - `https://api.abbdullaziz.online` (`HTTP 200`, menuju gateway API yang sama).
  - `http://127.0.0.1:8088` (`HTTP 200`, port lokal `cassy-demo-nginx-1`).
  - Subdomain lama `demo.abbdullaziz.online` sudah tidak dipakai.

---

## 2. Daftar Usulan Prioritas ke Agent Backend & DevOps

### Proposal B-01 (High - Kepatuhan Invarian Brand di `/api/v1/health` & DB Name) [DONE]
- **Status**: Terimplementasi (`"app": "Cassy POS Backend"` di `cmd/api/routes.go`, `DB_NAME=cassy_demo`, `DB_USER=cassy_app` di `.env.demo`).

### Proposal B-02 (High - Auto-Open Shift untuk `shift_mode = 'single_auto'` atau Seed Open Shift) [DONE]
- **Status**: Terimplementasi melalui Opsi B (seed shift `open` deterministik di `db/seeds/development.sql`). Opsi A (auto-open pada QR flow) dibatalkan karena melanggar invariant keamanan gerai tutup (`409 STORE_CLOSED` saat tidak ada shift terbuka).

### Proposal B-03 (High - Aktifkan `GUEST_SPLIT_ENABLED=true` di Demo/Staging) [DONE]
- **Status**: Terimplementasi (`GUEST_SPLIT_ENABLED: ${GUEST_SPLIT_ENABLED:-true}` di `Docker/Core/DockerComposeDemo.yml` & `.env.demo`).

### Proposal B-04 (Medium - Metadata Smart Pairing & Badge Rekomendasi di Katalog Publik) [DONE]
- **Status**: Terimplementasi pada Batch 2 (`cassy-backend#161` & `cassy-client#112`): migrasi `000075` (`badge_label` & `prep_minutes` di `products`, tabel many-to-many `product_recommendations` + RLS, tabel `kitchen_station_configs` + RLS, dan `estimated_prep_minutes` pada `track_order_by_token`), integrasi `OpenApi.yaml` + `pnpm codegen:api`, badge kartu menu, Smart Pairing server-first di `CartSheet`, dan tampilan estimasi siap di tracker pesanan.

### Proposal B-05 (Low - Pembaruan Fallback `APP_PUBLIC_URL` & Token Meja M04 di Dokumen/Compose) [DONE]
- **Status**: Terimplementasi (Fallback `APP_PUBLIC_URL` ke `https://pos.abbdullaziz.online` di `DockerComposeDemo.yml` & `.env.demo`, serta token M04 `qr_senopati_m04_7f8a9b2c3d4e5f6a7b8c9d04` di `ProsedurRestartDanDevWorkflow.txt`).

---

## 3. Matriks Cakupan Endpoint & WebSocket (PWA + Android POS Non-A3)

Seluruh endpoint publik, kasir POS, perangkat, KDS, dan WebSocket di `CassyBackend/docs/Api/OpenApi.yaml` (kecuali rute `/api/v1/platform/*`, `/api/v1/inventory/*`, `/api/v1/invoices/*`, `/api/v1/reports/*` yang merupakan domain **Cassy Manager A3 / Superadmin**) telah dipetakan ke **Guest PWA (`apps/web`)** dan **Android POS (`apps/android`)**:

| Kategori Endpoint (`OpenApi.yaml`) | Dikonsumsi Oleh | Status & Catatan Integritas |
|---|---|---|
| `GET /api/v1/public/qr/{token}` & `POST .../session` | Guest PWA (`useOrderData.ts`) | **Aktif & Tervalidasi Live** (`200 OK` di `pos.abbdullaziz.online`) |
| `GET /api/v1/public/stores/{slug}/catalog` & `.../cms` | Guest PWA (`useOrderData.ts`) & Android (`KtorCatalogRepository`) | **Aktif & Tervalidasi Live** (16 produk, 4 kategori, foto R2/seed) |
| `POST /api/v1/public/stores/{slug}/orders/quote` | Guest PWA (`useOrderData.ts`) | **Aktif & Tervalidasi Live** (kalkulasi `int64` subtotal, servis 5%, PB1 10%) |
| `GET/POST /api/v1/public/guest/orders` | Guest PWA (`OrderApp.tsx`, `useOrderCheckout.ts`) | **Aktif** (`GuestOrdersSheet` & pembuatan order baru) |
| `POST /api/v1/public/guest/orders/{id}/payments` | Guest PWA (`useOrderCheckout.ts`) | **Aktif** (QRIS, GoPay, ShopeePay, Transfer Bank VA) |
| `POST /api/v1/public/guest/orders/{id}/splits` | Guest PWA (`useOrderCheckout.ts`, `SplitView.tsx`) | **Terimplementasi di PWA** (butuh `GUEST_SPLIT_ENABLED=true` di backend demo - lihat Proposal B-03) |
| `GET/POST /api/v1/public/split-shares/{token}*` | Guest PWA (`SharePayView.tsx` `/bagian/[token]`) | **Terimplementasi di PWA** (lihat Proposal B-03) |
| `GET /api/v1/public/orders/track/{token}` | Guest PWA (`useOrderData.ts`) | **Aktif** (polling fallback & status tracker) |
| `POST /api/v1/public/guest/ws-ticket` & `GET /ws` | Guest PWA (`useOrderData.ts`) | **Aktif** (realtime order status & payment settlement) |
| `GET/POST /api/v1/public/guest/service-request*` | Guest PWA (`CallWaiter.tsx`) | **Aktif & Tervalidasi Live** (panggil pelayan + cooldown) |
| `GET /api/v1/public/queue` & `POST .../queue/ws-ticket` | Guest PWA (`QueueDisplay.tsx` `/antrean`) & Android TV Queue (Target) | **Aktif di PWA `/antrean`**; akan ditambahkan juga ke native Android TV `TvQueueDisplayScreen` pada roadmap Android |
| `GET /api/v1/public/receipts/{token}*` & `.../short/{code}*` | Guest PWA (`ReceiptView.tsx`, `/receipts/[token]`, `/r/[code]`) & `POST .../receipt/send` | **Aktif** (halaman struk, PDF, dan kirim struk) |
| `GET /api/v1/public/legal` | Guest PWA (`LegalView.tsx` `/legal`, `/legal/mitra`) | **Aktif & Tervalidasi Live** (`200 OK` dengan hash SHA-256) |
| `/api/v1/auth/staff/*` & `/api/v1/mobile/bootstrap` | Android POS (`KtorAuthRepository.kt`, `CassyHttpClientFactory.kt`) | **Aktif** (login, single-flight refresh, PIN setup/reset) |
| `/api/v1/pos/catalog`, `/api/v1/catalog/*`, `/api/v1/media/uploads*` | Android POS (`KtorCatalogRepository.kt`) | **Aktif** (katalog kasir, ketersediaan, varian, foto) |
| `/api/v1/pos/orders*`, `/api/v1/pos/tabs*`, `/api/v1/pos/tables*`, `/api/v1/pos/table-sessions*` | Android POS (`KtorPosOrderRepository`, `KtorTableTabRepository`, `KtorTableManagementRepository`, `KtorSplitBillRepository`) | **Aktif** (order kasir, penyelesaian pesanan siap saji `/pos/orders/:id/serve`, open tab terikat sesi meja, void item, unarchive meja, move/merge/split/extend/close sesi meja di `PosTableBoard`, split bill settlement) |
| `/api/v1/pos/shifts*`, `/api/v1/pos/drawers*` | Android POS (`KtorShiftRepository.kt`) | **Aktif** (buka/tutup shift, kas masuk/keluar, X/Z report) |
| `/api/v1/kds/tickets*` & `/api/v1/pos/ws-ticket` + `/ws` | Android POS/TV (`KdsViewModel.kt`, `CassyRealtimeClient.kt`) | **Aktif** (tiket dapur & transisi status realtime) |
| `/api/v1/store/service-requests*`, `/api/v1/store/settings`, `/api/v1/store/cms`, `/api/v1/store/payment-credentials`, `/api/v1/store/printers*`, `/api/v1/store/display-tokens*`, `/api/v1/device/*` | Android POS (`KtorServiceRequestRepository`, `KtorStoreGovernanceRepository`, `KtorStorePrinterRepository`, `KtorDisplayTokenRepository`, `KtorDeviceProfileRepository`, `OfflineSyncCoordinator`) | **Aktif** (panggilan pelayan, BYOK Midtrans, printer, display token TV, offline sync) |


---

## 4. Usulan Tambahan Fase v4 (Dari Audit 5 Screenshot Aktual & SCAMPER)

| ID | Usulan Fitur / Perbaikan Backend | Masalah / Root Cause | Kontrak API / Implementasi yang Diusulkan |
|---|---|---|---|
| **P-05** | **Guest Self-Cancel (Unpaid Only)** | Tamu tidak bisa membatalkan pesanan unpaid (reguler atau split), sehingga terblokir `UNPAID_ORDER_LIMIT` (maks 2 unpaid/session) dan harus menunggu 15 menit kedaluwarsa. | **[DONE - Backend]** `POST /api/v1/public/guest/orders/{id}/cancel` (`X-CSRF-Protection: 1`, optional `{reason?}`), gated oleh `guest_self_cancel_enabled`, tolak `409 ORDER_HAS_PAYMENTS` jika sudah `authorized`/`paid`/`partially_paid`/`refunded`, batalkan payment `pending` lokal + split unpaid + rounds, lepas stok, dan emit `order.cancelled`. |
| **P-06** | **Split Bill Multi-Payment (`QRIS`, `VA`, `Kasir`)** | `POST /api/v1/public/split-shares/{token}/payments` saat ini hanya mendukung dynamic QRIS, padahal beberapa tamu patungan hanya punya transfer VA atau ingin bayar sebagian di kasir. | **[DONE - Backend]** `POST /api/v1/public/split-shares/{token}/payments` mendukung `method: "qris" \| "va" \| "cashier"` (+ `bank` untuk VA), gated oleh `guest_split_multi_payment_enabled`; `method: "cashier"` menyimpan `payment_splits.cashier_requested_at` (migrasi `000076`) dan memancarkan WS `split.cashier_requested` ke POS. |
| **P-07** | **Email Template v2 (Light Editorial) & Anti-Spam Deliverability (All 9 Templates)** | Template email berlatar gelap di dark mode, merender raw `store_slug` (`central-cafe`) di header, dan rasio `text/plain` kurang seimbang. | **[DONE - Backend]** Diterapkan ke seluruh 9 template HTML+TXT (`layout.html` + 9 `.txt`): Light Editorial (`#F7F5F0` outer, `#FFFFFF` card, `#1F5F52` CTA), hapus dark-mode override & raw `store_slug` pill, tambah nomor meja + `tabular-nums` + CTA `Lihat Struk & Unduh PDF` & `Cek Status Pesanan`, parity `text/plain`, `Reply-To` dari `store_cms_configs`, dan footer UU PDP No. 27/2022. |
| **P-08** | **Owner/POS Feature Flags untuk Guest PWA** | Saat ini flag fitur tamu hanya via env global dan belum granular per gerai. | **[DONE - Backend]** Migrasi `000076` menambah 7 flag v4 ke `store_feature_flags` (default `true`), dikelola via `GET/PUT /api/v1/store/features` (`rbac.StoreSettingsManage`), dan diekspos aman di `GET /api/v1/public/qr/{token}` (`PublicTable.features`). |

---

## 5. Matriks Pemisahan Governance & Tech Debt Lintas-Repo (P-08)

Agar tidak terjadi pencampuran konsep antara pengaturan kasir, kebijakan pemilik usaha, preferensi lokal pengguna, otorisasi RBAC, dan kontrol UI, seluruh repositori mengikuti pemisahan batas berikut:

| Dimensi | Sumber Kebenaran | Scope Aplikasi | Otorisasi / Mekanisme | Contoh Konkret |
|---|---|---|---|---|
| **Feature Flags** | `store_feature_flags` (DB per-store, default Go) | **Cassy Manager / Owner (`com.azuredevid.cassy.manager`)** | `rbac.StoreSettingsManage` (Owner) | `guest_self_cancel_enabled`, `guest_split_equal_enabled`, `guest_split_by_item_enabled`, `guest_split_multi_payment_enabled`, `cart_pairing_enabled`, `guest_email_receipt_enabled`, `call_waiter`, `split_bill`, `kds`, `open_bill`, `stock`, `whatsapp` |
| **Settings (POS Operational)** | `store_settings` + `printers` + `cash_drawers` | **Cassy POS (`apps/android`)** | `rbac.TabManage` / `TableManage` / `ShiftManage` | `qr_ordering_paused` (emergency pause), `table_idle_close_minutes`, `table_time_limit_minutes`, `qr_service_mode`, pairing printer & laci kasir |
| **Settings (Owner Policy & CMS)** | `store_settings` + `stores` + `store_cms_configs` + BYOK | **Cassy Manager / Owner (`com.azuredevid.cassy.manager`)** | `rbac.StoreSettingsManage` (Owner) | `void_refund_owner_threshold`, `cashier_max_discount_bps`, `cash_variance_tolerance`, `tax_bps`, `service_bps`, `shift_mode`, `operating_hours`, `public_contact_email` (`Reply-To`), Midtrans BYOK keys |
| **User Preferences** | Lokal perangkat (`localStorage` PWA / DataStore Android / UserDefaults iOS) | **Per-Perangkat / Per-Pengguna** | Lokal client (nol mutasi DB tenant) | Mute/unmute aktual bunyi bel di browser tamu (flag `guest_bell_sound_enabled` di server hanya menjadi default/izin gerai), bahasa UI (`id`/`en`), ukuran font KDS/struk, preferensi audio kasir |
| **RBAC** | `internal/pkg/rbac` + `users.role` | **Backend Enforcement (Mutlak)** | Middleware `RequirePermission(...)` | Menentukan role (`owner`, `cashier`, `barista`, `kitchen`) yang boleh memanggil endpoint; tidak boleh hanya mengandalkan penyembunyian tombol UI |
| **UI Presentation** | `PublicTable.features` / `GET /api/v1/store/features` | **Guest PWA / Android POS / Cassy Manager** | Read-only hint render kondisional | Menampilkan/menyembunyikan tombol Cancel, Split, Pairing, Email Receipt di UI; backend tetap fail-closed (`403`) bila dipanggil saat flag `false` |

### Tech Debt Lintas-Repo untuk Tim Client (Tindak Lanjut Terpisah)
1. **Guest PWA (`CassyClient/apps/web`)**:
   - Regenerasi `src/types/api.generated.ts` dari `CassyBackend/docs/Api/OpenApi.yaml` (mencakup `PublicTable.features`, `closed_reason: "outside_operating_hours"`, `/public/guest/orders/{id}/cancel`, dan payload `method`/`bank` di `/public/split-shares/{token}/payments`).
   - Tambahkan tombol **Batalkan Pesanan** (unpaid/pending) yang hanya tampil bila `features.guest_self_cancel_enabled === true`.
   - Tambahkan opsi metode **Virtual Account** dan **Bayar di Kasir** pada `/bagian/[token]` (`SharePayView.tsx`) bila `features.guest_split_multi_payment_enabled === true`.
   - Pisahkan kontrol mute/unmute bel notifikasi di `localStorage` (User Preference) dari default gerai `features.guest_bell_sound_enabled`.
   - Tambahkan copy khusus `"outside_operating_hours"` pada `StoreClosedBanner`.
2. **Android POS (`CassyClient/apps/android`)**:
   - Tambahkan listener WebSocket untuk event `split.cashier_requested` agar kasir langsung melihat notifikasi tamu yang ingin melunasi bagian split bill di kasir.
   - Audit layar Settings POS agar hanya mengekspos **POS Operational Settings** (emergency pause QR, printer, laci, timer meja) dan tidak mencampur **Owner Policy / Feature Flags**.
3. **Cassy Manager / Owner (`com.azuredevid.cassy.manager`, A3)**:
   - Bangun layar khusus **Owner Governance & Feature Flags** yang mengonsumsi `GET/PUT /api/v1/store/features`, `store_settings` komersial, `store_cms_configs` (`operating_hours`, `public_contact_email`), serta tampilan audit log `FEATURE_FLAG_CHANGED`.
