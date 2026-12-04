# Cassy by AzureDevID: Evaluasi PRD/SRS/DESIGN/ERD, UML Final, Roadmap End-to-End, & Claude Code Cloud Playbook

Dokumen arsitektur terpadu ini menjadi referensi tunggal lintas `CassyBackend`, `CassyClient`, `Docker`, dan lingkungan Cloud/Workstation per `2026-11-16`.

---

## 1. Evaluasi PRD, SRS, DESIGN, & ERD (Hasil Audit Konsistensi)

| Artefak | Temuan Evaluasi | Tindakan & Status |
|---|---|---|
| **Master PRD & PRD v4** ([MasterPrdCassy.md](MasterPrdCassy.md), [PrdCassyV4.md](../CassyClient/docs/PrdCassyV4.md)) | `MasterPrdCassy.md` selaras dengan kapabilitas live. Namun `CassyClient/docs/RoadmapPilotOne.md` masih memuat teks basi (`Espresso & Crema`, `mycaffe_app`, `schema 000057`) dan tautan mati (`WpaReview2026-11.md`). | `RoadmapPilotOne.md` diarsipkan ke `CassyClient/docs/Archive/`; rujukan di [ReleaseOnePlan.md](../CassyClient/apps/android/docs/ReleaseOnePlan.md) dan [PrdCassyV4.md](../CassyClient/docs/PrdCassyV4.md) diperbarui. |
| **SRS & OpenAPI Kontrak** ([OpenApi.yaml](../CassyBackend/docs/Api/OpenApi.yaml)) | `OpenApi.yaml` sempat tertinggal dari `cmd/api/routes.go` (`/health/live`, `/api/v1/health`, `/api/v1/mobile/bootstrap`, `/public/receipts/{token}/pdf`, `short/{code}`). | Seluruh endpoint disinkronkan (`PM-E7` selesai) dan tipe klien diregenerasi via `codegen:api` (`api.generated.ts`). |
| **DESIGN System** ([DESIGN.md](../CassyClient/DESIGN.md), [tokens.json](../CassyClient/packages/design-tokens/tokens.json)) | Token tunggal `Pandan #1F5F52` + `Kunyit #E9A23B` + `Putih Tulang #F7F5F0` + `Tinta #17211E` lolos 100% WCAG 2.2 AA Light/Dark dan 13 key i18n ID/EN. Sisa PR visual berfokus pada Android (`PR 5/8/9`) dan `apps/landing` (`I1`/`L1`). | `inspo` MCP diaktifkan untuk Taste Design & referensi komponen UI/UX; agen diberi wewenang penuh unduh, rename, dan pemetaan aset grafis. |
| **ERD & Database Contract** ([Phase01DatabaseContract.md](../CassyBackend/docs/Architecture/Phase01DatabaseContract.md)) | Kontrak Phase 01 masih menyebut `"MyCaffe Core POS"`, `mycaffe_app`, dan `"17 tabel"`, sedangkan skema aktual (`000001..000065`) memiliki **91 tabel SQL** lintas 8 bounded context dengan role utama `cassy_app` (`NOBYPASSRLS`) dan `cassy_migrator`. | Header kontrak diperbarui agar merujuk `cassy_*`, [InitCassyRoles.sh](../Docker/Postgres/InitCassyRoles.sh), dan peta lengkap 91 tabel pada Bagian 3 di bawah. |
| **Repo & Debt Hygiene** (`BacklogAndDebt.md` + `TechDebt.md`) | `PM-E4`, `PM-E5`, `PM-E7`, `PM-E8`, dan `W-5`..`W-11` sudah dibereskan. Item tersisa yang terukur adalah `PM-E1` (plan quota), `PM-E2`/`A1`/`A2` (`pairing_token` 5 mnt), `PM-E3`/`S1` (masking token log Nginx), `PM-E6` (konkurensi `/catalog` & `/quote`), `P1` (`PR 8` KDS), serta `apps/android` `PR 5`, `PR 8`, `PR 9`, `PR 10`, dan `apps/landing`. | Dipetakan berurutan menjadi Roadmap PR End-to-End pada Bagian 6. |

---

## 2. Landasan Riset Jurnal Ilmiah per Modul (Real-World F&B Cases)

Keputusan arsitektur setiap modul Cassy berakar pada temuan studi peer-reviewed / engineering benchmark nyata di lapangan:

| Modul Cassy | Risiko Lapangan Nyata | Bukti Literatur Ilmiah & Engineering | Penerapan Konkret di Cassy |
|---|---|---|---|
| **1. Guest QR Ordering (`apps/web`)** | Antrean kasir memadat, salah dengar modifier tamu, dan tingginya drop-off bila tamu dipaksa unduh app atau form berbelit. | Studi SERVQUAL & Technology Acceptance Model (TAM) pada hospitality menemukan QR self-ordering menurunkan waktu siklus pesanan dan human error entri kasir bila UI ringan, cepat, dan bebas friksi instalasi ([MDPI](https://www.mdpi.com), studi implementasi QR hospitality). | PWA nol-instalasi (`/order/[token]`), 1 kolom foto-pertama, fallback netral kontras >= 4.5:1 (`guestPrimary`), kuotasi paralel (`useOrderData.ts`), dan error terstruktur `QUOTE_CHANGED` / `UNAVAILABLE` tanpa mengosongkan keranjang. |
| **2. Multi-Tenant Ledger & Payment (`order_service`, `payment_service`)** | Race condition saat retry jaringan, double-charge Midtrans, dan kebocoran data lintas gerai akibat query lupa `WHERE store_id`. | Pola **Transactional Outbox + API Idempotency + Append-Only Double-Entry Ledger** di PostgreSQL (dengan `SELECT ... FOR UPDATE SKIP LOCKED`) mencegah dual-write dan lost-update; benchmark PostgreSQL RLS membuktikan overhead per query hanya mikrodetik (~4.6 us) selama kolom `store_id` terindeks B-tree ([EDBT / ACM Multi-Tenant DB](https://openproceedings.org)). | `store_id` + `idempotency_key` + `request_hash` SHA-256, integer Rupiah `int64` / `BIGINT` & BPS tanpa float, `REVOKE DELETE` pada 10+ tabel finansial/audit, serta role non-owner `cassy_app` (`NOBYPASSRLS`) di transaksi `database.WithTenantTx`. |
| **3. Offline-First POS & Split Auth (`apps/android`)** | Wi-Fi kedai putus saat jam makan siang melumpuhkan kasir jika aplikasi menolak input lokal atau bentrok jam perangkat. | Penelitian **Offline-First Mobile POS & Intermittent Network Sync** (IEEE/Springer) menunjukkan event append-only lokal (*Write-Ahead Event Log*) dengan token/antrean rekonsiliasi deterministik dan backoff mencegah hilangnya transaksi tunai saat blackout tanpa merusak konsistensi server. | `offline_order_submissions` + `device_pin_verifiers` terenkripsi **Google Tink + Android Keystore**, PIN lockout lokal + sidik jari (`BiometricSecurityManager`), serta sinkronisasi idempoten saat koneksi pulih. |
| **4. KDS, Antrean TV & Ergonomi (`PosLandscape`, `KDS`, `QueueTV`)** | Juru masak melewatkan catatan alergi/addon di layar penuh sesak; kasir salah tekan target kecil saat shift padat (error & kelelahan). | Prinsip **Cognitive Load Theory** & **Hukum Fitts** ($MT = a + b \log_2(2D/W)$) dalam studi ergonomi *Applied Ergonomics / HCI* menegaskan layar dapur butuh pemisahan visual status waktu (*baru -> aging -> mendesak*) dan tombol aksi minimal `48dp` agar waktu gerak jari dan error rate turun drastis. | Target sentuh POS minimal `48dp` (tombol bayar PWA `56px`), angka `tabular-nums`, alur satu tugas per layar setup, serta rute KDS kontras tinggi yang terbaca dari jarak `2 meter` per stasiun (*Barista* vs *Hot Kitchen*). |
| **5. Real-Time WebSocket & Recon (`CassyRealtimeClient`, `outbox_events`)** | Koneksi Wi-Fi kedai sering putus diam-diam; bila ribuan perangkat reconnect serentak setelah gangguan ISP, server mengalami *thundering herd*. | Arsitektur **Monotonic Sequence Event Replay + Exponential Backoff with Full Jitter** ($\text{Sleep} = \text{Random}(0, \min(\text{Max}, \text{Base} \cdot 2^n))$) memastikan nol tiket dapur terlewat sekaligus menghindari lonjakan CPU gateway saat pulih. | `store_event_sequences` + `outbox_events` relay ke `/ws` lewat single-use `ws_tickets`, tracking `last_sequence` klien + catch-up polling `10 detik`, plus worker rekonsiliasi Midtrans tiap `30 detik` untuk pending > `2 menit`. |

---

## 3. Peta ERD Lengkap (91 Tabel SQL dalam 8 Bounded Context)

Skema aktual `CassyBackend/db/migrations/000001..000065` terdiri dari **91 tabel**. Seluruh tabel operasional bisnis dilindungi `ENABLE ROW LEVEL SECURITY` berbasis `current_store_id()` melalui role runtime `cassy_app` (`NOBYPASSRLS`).

![ERD Domain Cassy](Diagrams/CassyDomainErd.svg)

```mermaid
erDiagram
    stores ||--o{ users : "memiliki staf"
    stores ||--o{ store_settings : "konfigurasi pajak & mode QR"
    stores ||--o{ store_cms_configs : "brand & aksen warna"
    stores ||--o{ store_payment_credentials : "BYOK Midtrans terenkripsi"
    stores ||--o{ categories : "kategori menu"
    categories ||--o{ products : "berisi produk"
    products ||--o{ product_variants : "varian ukuran/suhu"
    products ||--o{ product_modifier_groups : "peta grup"
    modifier_groups ||--o{ product_modifier_groups : "grup opsi"
    modifier_groups ||--o{ modifier_options : "opsi"
    modifier_options ||--o{ option_modifier_groups : "sub-addon 1 level"
    stores ||--o{ tables : "meja + QR token"
    tables ||--o{ table_sessions : "sesi tamu"
    table_sessions ||--o{ guest_sessions : "perangkat tamu"
    stores ||--o{ orders : "pesanan server-authoritative"
    orders ||--o{ order_rounds : "putaran dine-in"
    orders ||--o{ order_items : "snapshot item"
    order_items ||--o{ order_item_options : "snapshot modifier/sub-addon"
    orders ||--o{ payment_splits : "full/equal/by_item/custom"
    payment_splits ||--o{ payment_split_items : "alokasi per item"
    payment_splits ||--o{ payments : "percobaan bayar & provider_order_id"
    orders ||--o{ kds_tickets : "tiket dapur per stasiun"
    orders ||--o{ receipt_tokens : "tautan struk publik 90 hari"
    stores ||--o{ shifts : "shift kasir & blind count"
    shifts ||--o{ cash_drawers : "laci kas"
    stores ||--o{ outbox_events : "relay realtime WebSocket"
    platform_tenant_registry ||--o{ platform_invoices : "billing SaaS Lane 1"
```

| Bounded Context | Daftar Tabel Aktual (Total: 91 Tabel) | Catatan Integritas & Keamanan |
|---|---|---|
| **1. Tenant & Governance (14)** | `stores`, `store_settings`, `store_cms_configs`, `store_mobile_profiles`, `store_network_nodes`, `store_mikrotik_profiles`, `store_notification_configs`, `store_payment_credentials`, `store_kyb_profiles`, `tenant_onboarding_applications`, `tenant_clearance_requests`, `tenant_legal_acceptances`, `legal_documents`, `governance_audit_logs` | BYOK Midtrans dienkripsi AEAD (`CREDENTIAL_ENCRYPTION_KEY`); toS/Privacy berjejak SHA-256. |
| **2. Identity, Auth & Devices (8)** | `users`, `auth_sessions`, `account_tokens`, `staff_badges`, `devices`, `device_pin_verifiers`, `approval_requests`, `audit_logs` | `audit_logs` `append-only` (`REVOKE DELETE`); PIN tersimpan hash, verifier offline di-wrap aman. |
| **3. Menu Catalog & Channels (11)** | `categories`, `products`, `product_variants`, `bundle_slots`, `modifier_groups`, `modifier_options`, `product_modifier_groups`, `option_modifier_groups`, `sales_channels`, `channel_prices`, `catalog_versions`, `promotions`, `media_uploads` *(13)* | Harga dihitung server (`int64`), foto produk/banner diverifikasi metadata-free di R2. |
| **4. Tables & Guest Sessions (6)** | `tables`, `table_sessions`, `table_session_links`, `guest_sessions`, `otp_challenges`, `display_tokens` | Token QR meja di-hash & hanya diresolusi lewat fungsi `SECURITY DEFINER`. |
| **5. Orders, Shifts & Cash (10)** | `orders`, `order_rounds`, `order_items`, `order_item_options`, `store_daily_sequences`, `offline_order_submissions`, `shifts`, `cash_drawers`, `cash_movements`, `outlet_cash_movements` | `orders` memiliki `request_hash` SHA-256; item menyimpan snapshot harga & kategori saat transaksi. |
| **6. Payments, Refunds & Invoices (14)** | `payment_splits`, `payment_split_items`, `guest_split_shares`, `payments`, `payment_notification_logs`, `payment_refunds`, `payment_refund_lines`, `gateway_refunds`, `invoices`, `invoice_payments`, `invoice_reminders`, `business_customers`, `receipt_tokens`, `receipt_deliveries` | Ledger `payments`, `payment_splits`, `payment_notification_logs` tanpa hak `DELETE`. |
| **7. KDS, Printing & Outbox Realtime (8)** | `kds_tickets`, `printers`, `print_jobs`, `outbox_events`, `store_event_sequences`, `ws_tickets`, `email_outbox`, `message_outbox` | Outbox dikirim dalam transaksi ACID yang sama dengan `orders` / `payments`. |
| **8. Inventory, Purchasing & CRM/SaaS (18)** | `ingredients`, `recipe_items`, `ingredient_movements`, `suppliers`, `purchase_orders`, `purchase_order_lines`, `goods_receipts`, `goods_receipt_lines`, `payables`, `payable_payments`, `stock_sessions`, `stock_session_lines`, `customers`, `stamp_programs`, `customer_stamps`, `subscription_plans`, `platform_tenant_registry`, `platform_invoices` | Moving-average cost pada `goods_receipts`, stok terkunci `ORDER BY id ASC FOR UPDATE` anti-deadlock. |

---

## 4. Diagram UML Final Sistem Cassy

Visualisasi render SVG resmi tersimpan di `Docs/Diagrams/`:
- [CassySystemArchitecture.svg](Diagrams/CassySystemArchitecture.svg)
- [CassyNetworkAndHardwareTopology.svg](Diagrams/CassyNetworkAndHardwareTopology.svg)
- [CassyDomainErd.svg](Diagrams/CassyDomainErd.svg)
- [CassyOrderPaymentSequence.svg](Diagrams/CassyOrderPaymentSequence.svg)
- [CassyOrderLifecycleState.svg](Diagrams/CassyOrderLifecycleState.svg)
- [CassySdlcCicdFlow.svg](Diagrams/CassySdlcCicdFlow.svg)
- [CassyTabSplitPrintSequence.svg](Diagrams/CassyTabSplitPrintSequence.svg)
- [CassyDeviceRoleGateState.svg](Diagrams/CassyDeviceRoleGateState.svg)

### 4.1 Component, Deployment & Hardware Network Topology Diagram

![Arsitektur Sistem Cassy](Diagrams/CassySystemArchitecture.svg)

![Topologi Jaringan dan Hardware Cassy](Diagrams/CassyNetworkAndHardwareTopology.svg)

```mermaid
flowchart LR
    Guest["Tamu Meja (PWA Next.js 15)"] -->|"HTTPS / QR Order"| CFEdge["Cloudflare Edge + Tunnel"]
    Cashier["Android POS & KDS (Kotlin Compose)"] -->|"HTTPS + WSS + LAN TCP:9100"| CFEdge
    Printer["Printer Thermal ESC/POS 80mm"] <-->|"LAN TCP:9100"| Cashier
    CFEdge -->|"HTTP / WS (No Exposed Host Port)"| Nginx["Nginx 1.27 (Maintenance Switch + Rate Limit)"]
    Nginx -->|"HTTP :3000"| Web["CassyWebProd (cassy-web)"]
    Nginx -->|"HTTP :8080 & /ws"| API["CassyApiProd (cassy-api Go 1.27)"]
    API -->|"WithTenantTx NOBYPASSRLS"| PG["CassyPostgresProd (PG 18)"]
    API -.->|"Sliding Window / Short Link Cache"| Redis["CassyRedisProd (Redis 8)"]
    API -->|"BYOK Charge & Webhook SHA-512"| Midtrans["Midtrans Core API"]
    API -->|"Presigned WebP & PDF"| R2["Cloudflare R2 (cassy-media / cassy-backups)"]
    API -->|"Scrape :9091 Internal"| Alloy["CassyAlloyProd (Grafana Cloud)"]
```

### 4.2 Class / Domain Layer Architecture Diagram (Backend Go + Android MVVM/UDF)

```mermaid
classDiagram
    class HttpHandler {
        +MobileBootstrap(ctx)
        +CreateGuestOrder(ctx)
        +HandleMidtransWebhook(ctx)
    }
    class OrderService {
        +ValidateAndPriceOrder(items) int64
        +CreateOrder(ctx, storeID, input) Order
    }
    class PaymentService {
        +InitiatePayment(ctx, splitID, key) Payment
        +ProcessWebhook(ctx, rawBody, sigSHA512)
        +ReconcilePendingLoop(ctx)
    }
    class TenantDatabase {
        +WithTenantTx(ctx, storeID, fn)
    }
    class PosViewModel {
        +StateFlow~PosUiState~ uiState
        +SharedFlow~PosEffect~ effects
        +onIntent(PosIntent)
    }
    class SessionManager {
        +StateFlow~StoredSession~ sessionFlow
        +saveLoginSession(...)
        +clearSession(preserveDeviceBinding)
    }
    class CassyRealtimeClient {
        +connectWithTicket(wsTicket)
        +eventsFlow() Flow
    }

    HttpHandler --> OrderService : delegates
    HttpHandler --> PaymentService : delegates
    OrderService --> TenantDatabase : ACID + RLS
    PaymentService --> TenantDatabase : ACID + Outbox
    PosViewModel --> SessionManager : Tink Keystore Auth
    PosViewModel --> CassyRealtimeClient : WSS Event Replay
```

### 4.3 Sequence Diagram: Guest Checkout, Split-Free Guard, Webhook SHA-512 & KDS Replay

![Sequence Diagram Guest Order dan Pembayaran](Diagrams/CassyOrderPaymentSequence.svg)

![State Diagram Siklus Hidup Order](Diagrams/CassyOrderLifecycleState.svg)

```mermaid
sequenceDiagram
    autonumber
    actor Tamu as Tamu (PWA)
    participant Web as Next.js PWA
    participant API as Go API (:8080)
    participant DB as PostgreSQL 18 (RLS)
    participant MT as Midtrans Core API
    participant KDS as Tablet KDS (Android)

    Tamu->>Web: Scan QR Meja
    Web->>API: GET /api/v1/public/qr/:token
    API-->>Web: TableInfo (store_slug, ordering_open)
    par Parallel Fetch (W-8 Fixed)
        Web->>API: GET /public/stores/:slug/catalog
    and
        Web->>API: GET /public/stores/:slug/cms
    and
        Web->>API: POST /public/qr/:token/session
    end
    Tamu->>Web: Pilih menu + Checkout (QRIS / VA / E-Wallet)
    Web->>API: POST /public/guest/orders (idempotency_key)
    API->>DB: WithTenantTx -> Lock product ORDER BY id ASC -> Quote Server int64 -> Insert order + payment_splits
    API->>MT: Core API /v2/charge (BYOK Store Key)
    MT-->>API: QR string / VA / Deeplink
    API-->>Web: PaymentView (clear toast W-5)

    MT->>API: POST /payments/midtrans/webhook/:slug (SHA-512 raw body)
    API->>DB: resolve_payment_webhook_context -> WithTenantTx -> Transition paid -> Insert kds_tickets + outbox_events
    API-->>KDS: WebSocket PUSH (kds.ticket.created + sequence)
    API-->>Web: WebSocket PUSH -> Status "Pesanan masuk dapur"
```

### 4.4 Sequence Diagram: Offline-First Android POS & Reconnect Recovery

```mermaid
sequenceDiagram
    autonumber
    actor Kasir as Kasir (Tablet POS)
    participant UI as PosLandscapeScreen
    participant VM as PosViewModel
    participant Tink as SessionManager (Tink Keystore)
    participant Print as PrinterPort9100Manager
    participant API as Go API (:8080)

    Kasir->>UI: Buka shift / Lock 300s idle
    Kasir->>UI: Masukkan PIN 6 digit (atau Biometrik ulang)
    VM->>Tink: Verifikasi offlinePinVerifier lokal
    Tink-->>VM: Valid (atau backoff 3x salah PIN)
    Kasir->>UI: Proses bayar tunai saat Wi-Fi WAN putus
    VM->>VM: Antre offline_order_submissions (idempotency_key)
    VM->>Print: Cetak struk & tiket dapur via LAN TCP:9100
    Note over VM,API: Saat koneksi WAN pulih
    VM->>API: POST /api/v1/pos/orders/offline-sync (batch idempoten)
    API-->>VM: Accepted / Deduped tanpa duplikasi stok & antrean
```

### 4.5 State Machine: Order, Payment & KDS Ticket Lifecycle

```mermaid
stateDiagram-v2
    [*] --> pending_payment : Order dibuat
    pending_payment --> queued : PaymentAttempt == paid (all splits)
    pending_payment --> cancelled : Expired / Cancel
    queued --> preparing : KDS Barista/Kitchen mulai
    preparing --> ready : KDS tandai siap
    ready --> served : Aksi "Sudah Diantar" (US3 - PR 8)
    ready --> completed : Ambil di bar selesai
    served --> completed : Selesai dine-in
    completed --> refunded : Void / Refund Remote Owner PIN
```

---

### 4.6 Sequence Diagram: Tutup Tab, Bagi Tagihan, dan Cetak (A1)

Flag `split_bill` ditegakkan di server; bagian `by_item` membawa item per orang; struk dan tiket mengikuti `copies` printer server.

![Sequence Tutup Tab, Split, dan Cetak](Diagrams/CassyTabSplitPrintSequence.svg)

### 4.7 State Machine: RoleGate Perangkat (A2)

![State RoleGate Perangkat](Diagrams/CassyDeviceRoleGateState.svg)

Celah endpoint klien terhadap OpenAPI: [EndpointGapAudit.md](EndpointGapAudit.md). Kebutuhan owner sebelum A3: [BackofficeOwnerRequirements.md](BackofficeOwnerRequirements.md).

## 5. UI/UX Taste Design, `inspo` MCP, & Wewenang Aset Grafis

- **Prinsip Visual Inti:** Pertahankan arsitektur **3 Lapis Brand** (*Gerai memimpin di PWA Tamu -> Cassy pada POS/KDS/Landing -> AzureDevID pada Legal/Billing*). Semua warna dasar tetap berasal dari [tokens.json](../CassyClient/packages/design-tokens/tokens.json), tanpa kembali ke tema `Espresso`.
- **Pemanfaatan `inspo` MCP Server:** Saat merancang komponen `apps/landing`, penyempurnaan layar tablet Android (`PR 5`, `PR 8`, `PR 9`), atau komponen PWA baru, agen **diizinkan dan dianjurkan** memakai tool `inspo` (`search_screens`, `get_design_system`, `find_components`, `get_reference_jsx`, `compare`) untuk riset tata letak editorial, animasi transisi spring/motion (`MOTION 1`, `150ms` untuk kontrol operasional, fallback `prefers-reduced-motion`), dan micro-interactions kartu menu/drawer tanpa meniru warna kompetitor.
- **Wewenang Manajemen Aset Grafis:** Agen berwenang mengunduh aset SVG/PNG/WebP/3D bebas lisensi atau mengekspor hasil render Blender (`I1`), lalu langsung me-rename dan memetakannya sesuai struktur baku:
  - PWA Web Brand & Ilustrasi Statis: `CassyClient/apps/web/public/brand/<Kategori>/<NamaPascalCase>.(svg|webp|png)`
  - Landing Page 3D & Scene: `CassyClient/apps/landing/public/assets/<NamaPascalCase>.(glb|webp|svg)` (maks `<= 1.5 MB` per GLB dengan kompresi Meshopt/Draco).
  - Android Resources: `CassyClient/apps/android/app/src/main/res/drawable*/ic_cassy_<nama>.xml` atau `<nama>.webp`.
  - Media Produk/Banner Runtime: Cloudflare R2 bucket **`cassy-media`** (`https://cdn.abbdullaziz.online`, target masa depan `https://cdn.cassy.id`).

---

## 6. Strategi Versioning, Branching, Anti-Slop Commit, & Zero-Agentic CI/CD

### 6.1 GitHub Versioning & Branch Pattern
- **SemVer Disiplin:** `v2.5.0` adalah baseline konsolidasi 3 repo (`cassy-backend`, `cassy-client`, `cassy-docker`). Rilis Pilot 1 Android + Landing menuju `v2.6.0` (minor feature) dan `v3.0.0` pada peluncuran komersial `cassy.id`.
- **Trunk-Based + Branch Pendek:** `main` selalu deployable (dilindungi branch protection `allow_force_pushes: false`, `allow_deletions: false`, `delete_branch_on_merge: true`, squash merge). Pekerjaan baru wajib memakai branch pendek:
  - `feat/<scope>-<ringkas>` (contoh: `feat/android-table-qr-pr5`)
  - `fix/<scope>-<ringkas>` (contoh: `fix/nginx-log-token-mask`)
  - `docs/<scope>-<ringkas>`, `chore/<scope>-<ringkas>`.

### 6.2 Aturan Commit Anti-Slop (`/antislop-copywriting`)
Setiap pesan commit wajib memakai **Conventional Commits** (`feat|fix|chore|docs|refactor|test(scope): ringkas`) dengan aturan:
- Fokus pada *apa* dan *kenapa* secara faktual, kata kerja imperatif spesifik, tanpa emoji, tanpa em dash (`U+2014`), dan tanpa buzzword AI (*comprehensive, seamless, robust, enhance, streamline*).
- **Contoh Benar:** `feat(android): add table CRUD, QR rotation, and 80mm tent-card poster print`
- **Contoh Ditolak:** `feat(android): seamlessly enhance comprehensive robust table experience`

### 6.3 Jaminan Zero-Agentic CI/CD
Seluruh workflow GitHub Actions di `.github/workflows/*.yml` pada ketiga repository telah diverifikasi **0 referensi agen AI/LLM** (`claude`, `anthropic`, `hermes`, `gemini`, `codex`, `copilot`). Agen bekerja hanya di workstation/Cloud dev loop untuk membuat PR; gerbang CI/CD tetap 100% deterministik (`go test -race`, `gitleaks`, `tokens:verify`, `playwright`, `gradlew test`, `docker compose config -q`, GHCR + SBOM/SLSA).

---

## 7. Roadmap End-to-End & Peta PR Lanjutan

| Tahap / PR | Repo Target | Ruang Lingkup Konkret & Kriteria Terima | Lingkungan Eksekusi Ideal |
|---|---|---|---|
| **PR-A1 (`PM-E3` / `S1` + `PM-E6`)** | `cassy-docker` + `cassy-backend` | Masking token bearer path `/r/*`, `/receipts/*`, `/bagian/*` pada `NginxProd.conf` + `NginxDemo.conf` log access; benchmark & cache header `/public/stores/:slug/catalog` serta pool tuning `orders/quote` untuk konkurensi WebKit. | Cloud `Cassy` (`test` CI) + Local Docker Nginx test (`TestMaintenance.sh`). |
| **PR-A2 (`PM-E1` + `PM-E2`)** | `cassy-backend` | Enforcement batas paket SaaS Hybrid PLG (`Free Core` batas meja/QR, `Starter`, `Pro`, `White-Label`) di Go service + endpoint `POST /api/v1/pos/devices/pairing-token` single-use TTL 5 menit (`SecurityQrPairingAdr.md`). | Cloud `Cassy` + Local PG18 integration test (`Invoke-CassyDev.ps1 test-int`). |
| **PR-C1 (`Android PR 5`)** | `cassy-client` (`apps/android`) | CRUD Meja, rotasi QR, audit guard sesi aktif fail-closed, cetak poster thermal ESC/POS 80mm port `9100` & export PDF tent-card A6 (`68:32` split layout), unit test `ktor-client-mock` + `./gradlew test bundleDebug`. | Cloud `Cassy` untuk kode + unit test; Local Windows untuk `assembleDevDebug` & emulator. |
| **PR-C2 (`Android PR 8` / US3)** | `cassy-client` (`apps/android`) | Layar KDS per stasiun (*Barista* vs *Hot Kitchen*) tersambung ke `CassyRealtimeClient` (`/ws`), kartu kontras tinggi terbaca 2 meter, filter `queued -> preparing -> ready -> served`, penanganan 409 `KDS_STALE_STATUS`, & banner koneksi putus. | Cloud `Cassy` + Local ARTEMIS verifikasi tablet. |
| **PR-C3 (`Android PR 9` + `PR 10`)** | `cassy-client` (`apps/android`) | Penyelesaian Split Bill oleh kasir (`equal` / `by_item` + bayar sisa tunai), mengaktifkan flag split tamu `GUEST_SPLIT_ENABLED`, uji E2E live end-to-end dengan backend `cassy-dev`, R8 minify & Play Internal Track checklist. | Hybrid Cloud + Local ADB/Emulator. |
| **PR-C4 (`apps/landing` + Aset 3D `I1`/`L1`)** | `cassy-client` | Build `apps/landing` (`Next.js 15` / React / Three Fiber / `inspo` MCP Taste Design), 8 scene Blender isometrik GLB `<= 1.5 MB` + fallback `prefers-reduced-motion`, kalkulator hemat vs kompetitor, SEO/GEO JSON-LD, deploy Cloudflare Pages `cassy.abbdullaziz.online`. | Cloud `Cassy` (UI/TSX/SEO/Playwright) + Local Blender (`I1`). |
| **Cutover Pilot 1 (`v2.6.0 -> v3.0.0`)** | `cassy-docker` + Ops | Migrasi DB & R2 (`mycaffe-*` -> `cassy-*` buckets + Amazon SES `PM-O3`), provisioning 1 Single VPS Jakarta (`DockerComposeProd.yml` + `VPS_STRICT_UPTIME=true`), domain produksi `cassy.id` & `api.cassy.id`. | VPS Production + Director sign-off. |

---

## 8. Advanced Setup: Claude Code Cloud Environment (`Cassy`)

Berdasarkan konfigurasi UI Cloud Environment Anda (`Edit cloud environment -> Cassy`):

| Field Konfigurasi | Pengaturan Direkomendasikan | Alasan Arsitektural & Keamanan |
|---|---|---|
| **Name** | `Cassy` | Selaras identitas produk resmi. |
| **Repositories** | `s9mcqytn4y-sys/cassy-backend`, `s9mcqytn4y-sys/cassy-client`, `s9mcqytn4y-sys/cassy-docker` | Memberi akses baca/edit lintas 3 repo untuk kontrak OpenAPI -> Client -> Infra sekaligus. |
| **Network access** | **`Limited`** (Allowlist domain esensial) *atau* `Full` sementara hanya saat warmup tool tertentu | Mode `Limited` mencegah risiko exfiltrasi data lewat prompt injection sambil mengizinkan dependensi: `github.com`, `api.github.com`, `objects.githubusercontent.com`, `proxy.golang.org`, `sum.golang.org`, `registry.npmjs.org`, `dl.google.com`, `services.gradle.org`, `repo.maven.apache.org`. |
| **Network secrets** | **Jangan pernah menaruh `.env`, Midtrans Prod Key, R2 Key, atau ROOT PAT**. Hanya pasang Bearer token read/PR terlingkup ke host `api.github.com` (atau Context7 key) bila container membutuhkan auth tambahan. | Mengikuti batas zero-leak `CassyWorkspace`. |
| **Environment variables** | *(Lihat blok di bawah; **jangan** memakai `NODE_ENV=production`)* | `NODE_ENV=production` membuat `pnpm install` melewatkan `devDependencies` (`typescript`, `playwright`, `vitest`)! |

### 8.1 Environment Variables (Tempel ke Modal `Environment variables`)

```dotenv
NODE_ENV=development
CGO_ENABLED=1
GOMAXPROCS=4
NEXT_TELEMETRY_DISABLED=1
COREPACK_ENABLE_DOWNLOAD_PROMPT=0
```

### 8.2 Setup Script (Tempel ke Modal `Setup script`, Cached <= 64 KB)

```bash
#!/usr/bin/env bash
set -euo pipefail

# Cari lokasi checkout multi-repo di sandbox Claude Cloud
ROOT_DIR="$(pwd)"
if [[ -d "${ROOT_DIR}/cassy-backend" ]]; then
  BE_DIR="${ROOT_DIR}/cassy-backend"
  FE_DIR="${ROOT_DIR}/cassy-client"
elif [[ -d "/workspace/cassy-backend" ]]; then
  BE_DIR="/workspace/cassy-backend"
  FE_DIR="/workspace/cassy-client"
else
  BE_DIR="$(find / -maxdepth 3 -type d -name "cassy-backend" 2>/dev/null | head -n 1 || true)"
  FE_DIR="$(find / -maxdepth 3 -type d -name "cassy-client" 2>/dev/null | head -n 1 || true)"
fi

if [[ -n "${BE_DIR}" && -f "${BE_DIR}/go.mod" ]]; then
  (cd "${BE_DIR}" && go mod download)
  if [[ -f "${BE_DIR}/cmd/wa-bridge/go.mod" ]]; then
    (cd "${BE_DIR}/cmd/wa-bridge" && go mod download)
  fi
fi

if [[ -n "${FE_DIR}" && -f "${FE_DIR}/package.json" ]]; then
  if command -v corepack >/dev/null 2>&1; then
    corepack enable || true
  fi
  (cd "${FE_DIR}" && pnpm install --frozen-lockfile)
  if [[ -d "${FE_DIR}/apps/android" && -x "${FE_DIR}/apps/android/gradlew" ]]; then
    (cd "${FE_DIR}/apps/android" && ./gradlew --version || true)
  fi
fi
```

### 8.3 Panduan Pembagian Kerja: Cloud (`Cassy`) vs WSL / Local Windows
- **Jalankan di Claude Code Cloud (`Cassy`):** Refactoring multi-file, implementasi fitur Kotlin PR 5 / PR 8 / PR 9 + unit test (`ktor-client-mock`), penambahan endpoint + unit test Go (`PM-E1`, `PM-E2`), pembuatan `apps/landing` + Playwright headless unit/component, serta review PR lintas repo.
- **Jalankan di Local (`This computer` / WSL2):** Semua test PostgreSQL 18 live (`Invoke-CassyDev.ps1 test-int` / `reset-db`), render/kompresi 3D Blender (`I1`), pengujian device/emulator Android (`ARTEMIS` + `adb`), Cloudflare Tunnel demo (`pos.abbdullaziz.online`), dan test Docker Compose live.

---

## 9. Block Prompts Siap Pakai untuk Eksekusi Roadmap di Claude Code

Salin satu blok prompt utuh per sesi / branch agar konteks fokus, terukur, dan bebas token bloat.

### Block Prompt 1: Hardening Security & Performance Backend + Nginx (`PR-A1` + `PR-A2`)

```text
Konteks Workspace: Cassy by AzureDevID (`cassy-backend` + `cassy-docker`).
Skills Injected: /golang-pro /postgres-best-practices /security-audit /differential-review /clean-code /antislop /antislop-copywriting

Tujuan:
Tutup backlog PM-E1 (enforcement kuota paket langganan Hybrid PLG), PM-E2 (endpoint `pairing_token` single-use TTL 5 menit), PM-E3/S1 (masking bearer token URL `/r/*`, `/receipts/*`, `/bagian/*` di access.log Nginx), dan PM-E6 (optimasi konkurensi GET `/public/stores/:slug/catalog` + POST `/orders/quote`).

Aturan Non-Negosiasi:
- Baca `AGENTS.md`, `CassyBackend/AGENTS.md`, `Docs/CassyUnifiedUmlAndRoadmap.md`, dan `CassyBackend/docs/Api/OpenApi.yaml` terlebih dahulu sebelum mengedit.
- Jangan sentuh migrasi historis `000001..000064`; perubahan skema wajib migrasi aditif baru `000066+`.
- Semua uang integer `int64` (`BIGINT`), semua query tenant memakai `database.WithTenantTx`, goroutine/ticker wajib terikat `context.Context`.
- Jangan ubah `.github/workflows/*.yml` menjadi agentic; seluruh CI wajib tetap deterministik.
- Jika menyentuh `cmd/api/routes.go`, wajib perbarui `docs/Api/OpenApi.yaml` di branch yang sama.

Langkah Kerja:
1. Buat branch baru `feat/backend-plan-quota-pairing-nginx-mask` di `cassy-backend` dan `cassy-docker`.
2. Di `cassy-docker`: tambahkan `map $request_uri $masked_request_uri` pada `Nginx/NginxProd.conf` dan `Nginx/NginxDemo.conf` agar token path `/r/`, `/receipts/`, `/bagian/` tercatat sebagai `<redacted>` di `access_log`.
3. Di `cassy-backend`: terapkan service-level limit guard (`subscription_plans` Free Core vs Starter/Pro/White-Label) + endpoint `POST /api/v1/pos/devices/pairing-token` sesuai `SecurityQrPairingAdr.md`, serta tambah unit test `-race`.
4. Tambahkan header cache terkontrol + audit query indeks untuk `/public/stores/:slug/catalog` dan `/orders/quote`.
5. Verifikasi wajib sebelum selesai:
   - `docker compose -f Core/DockerComposeProd.yml config -q`
   - `gofmt -l cmd internal` (kosong), `go vet ./...`, `go test -race ./...`
   - `pnpm --filter @azuredevid/cassy-web codegen:api` + `typecheck` jika kontrak berubah.
6. Format pesan commit mengikuti Conventional Commits + `/antislop-copywriting` (nol emoji, nol em-dash).
```

### Block Prompt 2: Android POS Tablet PR 5 - Meja, Rotasi QR, & Poster 80mm/A6 (`PR-C1`)

```text
Konteks Workspace: Cassy POS Android (`cassy-client/apps/android`).
Skills Injected: /android-skills /android-production-architect /claude-android-ninja /clean-code /antislop /antislop-copywriting

Tujuan:
Implementasikan PR 5 pada `ReleaseOnePlan.md`: manajemen meja, rotasi QR token meja dengan guard fail-closed jika masih ada sesi aktif, cetak poster QR thermal ESC/POS 80mm (`PrinterPort9100Manager`), dan ekspor PDF tent-card A6 (`68:32` split layout tablet).

Aturan Non-Negosiasi:
- Patuhi `CassyClient/AGENTS.md` dan `PrdCassyV4 Q11`: single `:app` module (`ui -> domain -> data`), Koin DI, shared Ktor `HttpClient`, Tink + DataStore, Room hanya untuk cache katalog dan antrean offline. Tolak Hilt dan Retrofit.
- Zero-dummy policy di `src/main`; pakai `ui/designsystem/` (`CassyButtons`, `CassyCards`, `CassyTextFields`, `CassyModals`), warna hanya dari `CassyTheme`, ikon hanya `androidx.compose.material.icons` Material Symbols, target sentuh >= 48dp, string dwibahasa `res/values` + `res/values-en`.
- Wajib tulis `KDoc` pada repository interface, ViewModel intent, dan class baru, serta state `@Immutable` + `SavedStateHandle`.

Langkah Kerja:
1. Checkout branch `feat/android-table-qr-pr5` di `cassy-client`.
2. Periksa kontrak API `/api/v1/pos/tables*` di `CassyBackend/docs/Api/OpenApi.yaml`.
3. Bangun `TableManagementRepository`, `KtorTableManagementRepository`, `TableManagementViewModel`, `TableManagementScreen` (<= 250-300 LOC, pecah modal/kartu ke `components/`), serta utilitas ESC/POS QR poster & PDF A6.
4. Hubungkan navigasi dari `CassyRoute` / `CassyNavHost`.
5. Tulis unit test lengkap di `app/src/test/...` menggunakan `ktor-client-mock` dan `kotlinx-coroutines-test` (termasuk skenario guard sesi aktif, rotasi QR sukses, dan gagal jaringan).
6. Verifikasi: `./gradlew testDevDebugUnitTest bundleDevDebug --no-daemon --max-workers=2` harus lulus 100%, nol grep placeholder/hardcode IP.
7. Commit memakai `/antislop-copywriting`.
```

### Block Prompt 3: Android POS Tablet PR 8 - KDS Real-Time WebSocket & Aksi US3 (`PR-C2`)

```text
Konteks Workspace: Cassy POS Android (`cassy-client/apps/android`).
Skills Injected: /android-skills /kotlin-coroutines /android-production-architect /clean-code /antislop /antislop-copywriting

Tujuan:
Bangun PR 8 (jalur kritis Pilot 1): Kitchen Display System (KDS) real-time per stasiun (*Barista* vs *Hot Kitchen*) tersambung ke `CassyRealtimeClient` (`/api/v1/pos/ws-ticket` -> `/ws`), mendukung transisi `queued -> preparing -> ready -> served` (US3 mode antar meja) serta penanganan error `409 KDS_STALE_STATUS`.

Aturan Landasan Ilmiah & UX:
- Terapkan prinsip Cognitive Load & Hukum Fitts: kartu tiket kontras tinggi terbaca dari jarak 2 meter, kode status usia tiket berbasis warna+teks eksplisit (bukan warna saja), tombol bump minimal 48dp, dan angka antrean `tabular-nums`.
- WebSocket reconnect wajib memakai exponential backoff + full jitter dengan event replay catch-up dan banner status koneksi jelas saat putus (tanpa `Toast`).
- Koin + single Ktor client + structured concurrency `viewModelScope` (nol `GlobalScope`).

Langkah Kerja:
1. Buat branch `feat/android-kds-websocket-us3` di `cassy-client`.
2. Cek kontrak endpoint `/api/v1/kds/tickets*` dan payload event `CassyRealtimeClient`.
3. Implementasikan `KdsRepository`, `KdsViewModel`, `KdsScreen` + `components/` (kartu stasiun, tab filter, dialog recall, banner offline).
4. Tulis unit test untuk state machine transisi tiket, deduplikasi WebSocket sequence, penolakan 409 `KDS_STALE_STATUS` dengan auto-reload, dan backoff reconnect.
5. Verifikasi `./gradlew testDevDebugUnitTest bundleDevDebug --no-daemon --max-workers=2`.
```

### Block Prompt 4: Android PR 9 Split Settlement & Pilot 1 E2E (`PR-C3`)

```text
Konteks Workspace: Cassy POS Android + PWA Web (`cassy-client`).
Skills Injected: /android-skills /nextjs-best-practices /webapp-testing /clean-code /antislop

Tujuan:
Implementasikan PR 9 (penyelesaian tagihan bagi rata & per item di kasir Android beserta pembayaran sisa tunai) dan verifikasi bahwa flag `GUEST_SPLIT_ENABLED` aman dinyalakan pada skenario E2E lintas Android POS <-> Backend <-> Guest PWA `/bagian/[token]`.

Langkah Kerja:
1. Buat branch `feat/android-split-settlement-pr9`.
2. Hubungkan rute staf split bill backend dengan `PosViewModel` / modal split kasir tanpa kalkulasi total lokal (wajib verifikasi quote/split server `int64`).
3. Tambahkan unit test repository & ViewModel untuk pelunasan sebagian, sisa tunai, dan pemblokiran tiket KDS sebelum seluruh bagian lunas.
4. Jalankan `./gradlew testDevDebugUnitTest bundleDevDebug --no-daemon --max-workers=2` dan `pnpm --filter @azuredevid/cassy-web test:unit typecheck build`.
```

---

## 10. Evaluasi Kesiapan Prompt dengan `/llm-evaluation`

Setiap Block Prompt di atas dirancang agar terukur lewat rubrik eval 5 dimensi sebelum Anda memicu eksekusi di Claude Code:
1. **Bounded Scope:** Tiap prompt dikunci pada 1 branch dan 1 PR logis (mencegah drift konteks antar-repo).
2. **Contract Grounding:** Selalu menginstruksikan baca `AGENTS.md` + `OpenApi.yaml` / `tokens.json` sebelum menulis kode.
3. **Invariant Guards:** Memuat pagar eksplisit (`int64`, `NOBYPASSRLS`, no-Hilt/no-Retrofit, zero-dummy `src/main`, zero-agentic CI/CD).
4. **Objective Verification Gate:** Setiap prompt mewajibkan output test nyata (`go test -race`, `gradlew testDevDebugUnitTest bundleDevDebug`, `tokens:verify`, `playwright`, `docker compose config -q`) sebelum boleh menyatakan selesai.
5. **Anti-Slop Output Control:** Menetapkan konvensi commit `/antislop-copywriting` serta larangan emoji/em-dash dan klaim tanpa bukti.
