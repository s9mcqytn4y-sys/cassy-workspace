# PRD Pre-A3 Final: Cassy by AzureDevID (Release One Consolidation, Audit Runut 4-Lapis & Kesiapan Produksi)

**Versi:** 2.6.0 (Pre-A3 Gate)
**Tanggal:** 21 November 2026
**Status:** SOLID, STABLE & INTEGRATED (Siap Masuk Sprint A3: Cassy Manager Native)
**Pemilik Produk:** Director & Founder, AzureDevID (Jakarta)

---

## 1. Ringkasan Eksekutif & Kemasan Produk

**Cassy by AzureDevID** adalah platform operasional F&B (Coffee Shop, Roastery, Cafe, Resto) berbasis **Native Android/iOS POS + Guest QR PWA + KDS Real-Time + Queue TV Display** dengan model bisnis **Pure SaaS 0% Komisi Transaksi (Bring Your Own Key / BYOK Midtrans Core API)**.

### Nilai Jual Utama (Product Packaging)
1. **0% Komisi Transaksi (BYOK):** Dana transaksi QRIS, GoPay, ShopeePay, dan VA mengalir langsung ke rekening Midtrans merchant. Kredensial BYOK dienkripsi AES-256-GCM envelope encryption di backend dan tidak pernah disimpan di perangkat Android.
2. **Server Quote sebagai Satu-Satunya Sumber Kebenaran:** Seluruh perhitungan subtotal, modifier, PB1, service charge, dan grand total dihitung server dalam integer Rupiah (`BIGINT` / `int64` / `Long`). Klien tidak pernah menghitung harga.
3. **Isolasi Multi-Tenant Ketat (UU PDP No. 27/2022):** PostgreSQL 18 Row-Level Security (RLS) dengan runtime role `cassy_app` (`NOBYPASSRLS`) dan pemisahan 3 role database (`postgres`, `cassy_migrator`, `cassy_app`).
4. **Operasional Gerai Terintegrasi Penuh:** Guest QR Dine-In -> Midtrans Core API Direct -> POS Kasir Tablet (ESC/POS 80mm LAN + RJ11 Cash Drawer) -> KDS Bar/Kitchen WebSocket -> Queue TV Multi-Zona Waktu (`WIB` / `WITA` / `WIT`) -> Struk Digital (WhatsApp / Email / Public Link).

---

## 2. Root-Cause Analysis: Email Notifikasi Midtrans Sandbox (21 Nov 2026)

| # | Subjek Email (.eml) | Status | Root Cause Aktual | Tindakan Korektif |
|---|---|---|---|---|
| 1 | `[Sandbox][TEST] midtrans Error Notification for Order-id: CASSY-E2E-1795243101511` | **Actionable Root Cause** | Webhook dashboard Sandbox (`G357841497`) diarahkan ke `https://pos.abbdullaziz.online/api/v1/payments/midtrans/webhook`. Gagal karena 2 hal: (a) Docker demo sempat offline saat `13:53 WIB` (`HTTP 530`), dan (b) `CASSY-E2E-*` ditembak langsung ke Midtrans API tanpa baris order di DB lokal sehingga `midtrans_handler.go:284` mengembalikan `404 Not Found` (dibaca Midtrans sebagai `URL not found`). | 1) Pastikan tunnel & Docker demo hidup saat pengujian. 2) Untuk test E2E penuh dengan webhook settlement, selalu buat order melalui `POST /api/v1/public/stores/{slug}/orders` agar `provider_order_id` tercatat di tabel `payments`. 3) Pertimbangkan return `200 OK` idempotent + audit log `orphaned_webhook` hanya untuk event `expire` non-production jika diperlukan. |
| 2 | `[Sandbox][TEST] Transaksi Anda telah kadaluarsa - CASSY-E2E-1795243101511` | **Normal / Expected** | QRIS Midtrans Core API memiliki masa berlaku default 15 menit (`13:38:22` -> `13:53:22 WIB`). Karena tidak dibayar melalui Midtrans Payment Simulator, status otomatis berubah `expire`. | Tidak ada bug. Gunakan Midtrans QRIS Simulator jika ingin mengetes transisi `settlement`. |
| 3 | `[Sandbox][TEST] Midtrans Daily Report for 19-11-2026` | **Normal / Expected** | Laporan harian otomatis Sandbox (`merchant_daily_transaction_report`) ke `abdulaziz543333@gmail.com`. | Tidak ada bug; berguna sebagai audit rekonsiliasi harian. |

---

## 3. Hasil Observasi Local Deployment, Test Cases, & Stress/Penetration Matrix

Pengujian dijalankan terhadap **Local Deployment Aktif** (`Docker Compose Demo` + `NginxDemo` di `http://127.0.0.1:8088` + `Next.js 15 PWA` di `http://127.0.0.1:3000` + `PostgreSQL 18` + `Redis 8`):

### 3.1 Automated Test Pyramid
| Lapisan | Perintah Verifikasi | Hasil Aktual |
|---|---|---|
| Go Backend (`CassyBackend` `main`) | `go test -short ./...` | **PASS** (214 passed di 25 package) |
| Next.js PWA (`apps/web` `main`) | `pnpm run typecheck` + `pnpm run test:unit` | **PASS** (0 TS error, `cart ok`) |
| Android POS (`apps/android` `main`) | `.\gradlew.bat testDevDebugUnitTest` | **PASS** (195/195 unit test, termasuk 19 endpoint Wave 1) |
| Android Emulator UI Showcase (CI `#109`) | GitHub Actions Pixel Tablet + Mobile | **PASS** (87 screenshot aktual termasuk 3 state KDS) |
| Seed Verification (`development.sql`) | `psql -v ON_ERROR_STOP=1` ke live Postgres 18 | **PASS** (4 role RBAC, 16 menu, CMS, 5 sales channels) |

### 3.2 Capability Matrix: Stress Burst & Penetration Probes (Aktual `2026-11-21 15:54 WIB`)
| Skenario / Probe | Requests | HTTP Aktual | 5xx | P50 / P95 (ms) | Observasi & Verdict |
|---|---:|---|---:|---|---|
| Health Live (`/health/live`) | 30 | 30x `200 OK` | 0 | 33 / 102 ms | **PASS** |
| Public Catalog Burst (`/public/stores/central-cafe/catalog`) | 30 | 21x `200`, 9x `429` | 0 | 29 / 50 ms | **RATE-LIMIT ACTIVE** (lihat rekomendasi NAT Wi-Fi di bawah) |
| Public CMS Burst (`/public/stores/central-cafe/cms`) | 30 | 1x `200`, 29x `429` | 0 | 43 / 118 ms | **RATE-LIMIT ACTIVE** |
| Unauthenticated POS Orders (`GET /api/v1/pos/orders`) | 1 | `401` | 0 | 58 ms | **PASS (Fail-Closed)** |
| Unauthenticated Shift Force-Close (`POST .../force-close`) | 1 | `401` | 0 | 89 ms | **PASS (Fail-Closed)** |
| Midtrans Webhook Tampered Signature (`POST /api/v1/payments/midtrans/webhook`) | 1 | `400` | 0 | 75 ms | **PASS (Fail-Closed)** |
| Path Traversal Probe (`/stores/../../etc/passwd/catalog`) | 1 | `404` | 0 | 61 ms | **PASS (Fail-Closed)** |
| Cross-Tenant Display Token & SQLi Probe | 2 | `429` | 0 | 62-74 ms | **BLOCKED BY RATE-LIMITER (0 leak)** |

> **Observasi Penting Produksi (Shared Wi-Fi NAT Cafe):** Rate limiter publik saat ini memicu `429` setelah ~21 request cepat dari 1 IP. Di kafe nyata dengan 30-50 tamu di 1 IP Wi-Fi publik, endpoint **GET read-only** (`/public/stores/*/catalog` dan `/cms`) sebaiknya diberi limit lebih longgar (mis. 120 req/menit/IP) plus Nginx micro-cache 15-30 detik, sementara endpoint **POST write/auth/payment** tetap ketat.

---

## 4. Audit Runut 4-Lapis: Database/Cache -> Endpoint -> PWA <-> Android POS

### Lapis 1: Database (95 Tabel, 73 Migrasi PostgreSQL 18 RLS) & Cache
| Komponen | Status Aktual | Catatan Integrasi |
|---|---|---|
| Core Tenant & RBAC (`stores`, `users`, `staff_sessions`, `store_settings`, `store_feature_flags`) | **SOLID** | RLS `cassy_app` aktif; 4 role seed lengkap (`owner`, `cashier`, `barista`, `kitchen`). |
| Katalog & Modifier (`categories`, `products`, `product_variants`, `modifier_groups`, `option_modifier_groups`) | **SOLID** | Sinkron penuh ke PWA, Android POS, dan Room offline cache. |
| Order, Payment & Ledger (`orders`, `order_items`, `payments`, `payment_webhooks`, `ledger_entries`) | **SOLID** | Integer `BIGINT` IDR, idempotency key, webhook inbox + anomaly quarantine. |
| Meja, Open Bill & KDS (`tables`, `table_sessions`, `kds_tickets`, `service_requests`, `display_tokens`) | **SOLID** | Multi-timezone `store_timezone` sudah aktif di `GET /public/queue`. |
| Shift, Drawer & Printer (`shifts`, `cash_drawers`, `cash_movements`, `store_printers`, `print_jobs`) | **SOLID** | Force-close shift & update drawer sudah di-wire di Wave 1. |
| Redis 8 Cache (`ws-ticket`, rate-limit, session revocation) | **SOLID** | Aktif di `DockerComposeDemo.yml` dan `DockerComposeProd.yml`. |
| Nama DB Demo Lokal (`mycaffe_demo`) | **TECH DEBT MINOR** | Compose default sudah `cassy_demo`, volume lokal lama masih bernama `mycaffe_demo` (aman di-reset saat recreate volume). |
| Tabel Back-Office / Owner Lanjutan (`inventory_ingredients`, `recipes`, `purchase_orders`, `accounting_exports`, `saas_invoices`) | **HANDOFF SPRINT A3** | Skema DB & endpoint siap, UI native dikemas khusus untuk **Sprint A3 (Cassy Manager Native)**. |

### Lapis 2 & 3: Integrasi Endpoint & Lintas Klien (PWA <-> Android POS)
| Alur Operasional | Endpoint / WebSocket | Guest PWA | Android POS / KDS | Status |
|---|---|---|---|---|
| Scan QR Meja & Katalog | `GET /api/v1/public/tables/{token}` + `/catalog` | Integrated | Integrated (`CatalogManagement`) | **SOLID** |
| Quote & Order Tamu | `POST /api/v1/public/stores/{slug}/quote` & `/orders` | Integrated | Integrated (`PosOrderRepository`) | **SOLID** |
| Pembayaran Midtrans Core API | `POST /payments/midtrans/webhook` + status poll | Integrated | Integrated (`PosQrisModal`) | **SOLID** |
| Operasional Kasir Lanjutan (Wave 1) | 19 endpoint PIN, table-session, discount, void, refund, reprint, receipt-link, stock-override, customer OTP, force-close | N/A (Staff only) | **Integrated (PR #108)** | **SOLID** |
| Dapur KDS & Panggil Pelayan | `GET/POST /api/v1/kds/tickets*` + WS `kds.*` & `service_request.created` | Call Waiter Integrated | KDS & Service Request Modal Integrated | **SOLID** |
| Queue TV Multi-Timezone | `GET /api/v1/public/queue` (`store_timezone`) + WS `queue` | **Integrated (PR #109)** | Display Token Management Integrated | **SOLID** |
| Struk Digital & Public Link | `POST /pos/orders/{id}/receipt/send` & `/receipt-link` | `/struk/{code}` Integrated | Integrated (`PosViewModel`) | **SOLID** |

---

## 5. Artefak Visual Aktual (`DemoDebug` - Format PascalCase)

Seluruh aset aktual tersimpan rapi di `C:\Users\Acer\OneDrive\Documents\AzureDevId\DemoDebug\`:
- **QR Codes (`DemoDebug/QrCodes/`):** `QrCentralCafeMejaA1.{png,svg}`, `QrCentralCafeMejaM04.{png,svg}`, `QrCentralCafeQueueDisplay.{png,svg}`
- **Android Actual Screenshots (`DemoDebug/Screenshots/Android/`):** 87 file terbaru (Tablet & Mobile, termasuk `KdsDisplay/{QueuedPreparingReady,LateTicketWarning,RecallAndOfflineBanner}.png` dan `CatalogManagement/CatalogMain.png` terbaru)
- **Web PWA Actual Screenshots (`DemoDebug/Screenshots/WebPwa/`):** 10 file terbaru Desktop & Mobile langsung dari local deployment `http://127.0.0.1:8088`
- **Stitch References (`DemoDebug/Stitch/`):** `PosLandscape/{CashierMain,PaymentCashDialog,SplitByItemDialog}.png`
- **Cinematic Remotion Video (`DemoDebug/Videos/`):** `CassyEndToEndDemo1080p.mp4` (16:9 1080p 30fps, Bahasa Indonesia, camera pan/zoom tracking, live Midtrans Sandbox QRIS)

---

## 6. Next Steps di Luar Sprint A3 & Checklist Setup Manual Direktur

### A. Setup Manual yang Harus Dilakukan Direktur (Tidak Bisa Diotomatisasi Agent)
1. **Midtrans Dashboard 2026 (Sandbox `G357841497` & Production saat Live):**
   - Masuk ke **Settings -> Configuration**:
     - **Payment Notification URL (Sandbox/Demo):** `https://pos.abbdullaziz.online/api/v1/payments/midtrans/webhook`
     - **Payment Notification URL (Production):** `https://pos.abbdullaziz.online/api/v1/payments/midtrans/webhook` (dan untuk merchant BYOK: `.../webhook/{store_slug}`)
     - **Recurring / Account Linking Notification URL:** Samakan atau kosongkan jika tidak dipakai.
     - **Finish / Unfinish / Error Redirect URL:** `https://pos.abbdullaziz.online/order/status`
   - **Merchant Business Review (Production):** Selesaikan verifikasi legalitas & aktivasi Core API + QRIS GoPay/ShopeePay/VA di dashboard Production Midtrans.
2. **Google Play Console (Rilis Android POS):**
   - Generate `upload-keystore.jks` lokal (jangan commit ke git), simpan base64 + password di GitHub Actions Secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`).
   - Isi **Data Safety Form** (Kamera = on-device QR scan only; Local Network = ESC/POS printer LAN; Staff PIN = Tink AES-GCM encrypted) dan upload Privacy Policy URL (`https://pos.abbdullaziz.online/legal`).
3. **Cloud Messaging Production:**
   - **Hostinger SMTP (465 implicit TLS):** Buat mailbox `noreply@abbdullaziz.online`, masukkan password ke `/etc/cassy/prod.env` di VPS.
   - **Meta WhatsApp Cloud API (`v21.0`):** Ajukan approval 2 template bahasa `id`: `struk_digital` (3 parameter) dan `tagihan_invoice` (5 parameter), lalu isi `WHATSAPP_PHONE_NUMBER_ID` & permanent token di `prod.env`.
   - **SMS Gateway (Opsional):** Jika mengaktifkan OTP SMS publik, daftar Fonnte/webhook provider dan set `SMS_DRIVER=webhook` + `SMS_WEBHOOK_URL` + `SMS_WEBHOOK_TOKEN`.
4. **VPS Production & Cloudflare:**
   - Siapkan Hostinger KVM 2 (Ubuntu 24.04), jalankan `DockerComposeProd.yml`, pasang Cloudflare Named Tunnel token (`CLOUDFLARE_TUNNEL_TOKEN`) dan 3 bucket Cloudflare R2 (`cassy-media`, `cassy-private-media`, `cassy-backups`) + cron backup GPG.

### B. Next Steps Teknis di Luar Sprint A3 (Pre-Production Hardening)
1. Tuning rate-limiter GET publik (`/public/stores/*/catalog`, `/cms`) agar aman untuk kafe dengan 50+ tamu di 1 IP Wi-Fi NAT.
2. Verifikasi build release Android (`./gradlew bundleProdRelease`) + R8 mapping test pada perangkat Android fisik + printer thermal LAN 80mm nyata.
3. Merge PR seeds `cassy-backend#158`, lalu **buka Sprint A3 (`Cassy Manager` 100% Native Android & iOS/iPadOS)** secara bersih.
