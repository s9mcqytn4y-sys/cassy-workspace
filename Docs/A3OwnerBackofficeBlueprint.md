# Blueprint A3: Owner Control Center, Back-Office, Inventory, Keuangan, BI, & White-Label (2026)

Dokumen arsitektur, schema versioning, dan strategi bisnis ini menjadi fondasi sebelum memulai sprint **A3 (Owner & Back-Office)** untuk **Cassy by AzureDevID**.

---

## 1. Schema Versioning & GitHub Branching Strategy

| Dimensi | Standar Resmi A3 |
|---|---|
| **Database Migrations** | Migrasi SQL aditif mulai `000066+` di `CassyBackend/db/migrations/` (immutable `000001..000065`). Setiap tabel tenant wajib `store_id UUID NOT NULL`, `ENABLE ROW LEVEL SECURITY`, dan policy berbasis `current_store_id()` untuk role `cassy_app` (`NOBYPASSRLS`). |
| **API Versioning** | Tetap di `/api/v1/owner/*`, `/api/v1/store/*`, `/api/v1/inventory/*`, `/api/v1/reports/*` dengan pembaruan wajib di `docs/Api/OpenApi.yaml` + `pnpm codegen:api` di PR yang sama. |
| **Branching Model** | Trunk-based dari `main` dengan branch pendek per domain: `feat/a3-owner-control-center`, `feat/a3-inventory-hpp`, `feat/a3-finance-bi`, `feat/a3-whitelabel-tenant-mgmt`. Merge hanya dengan green CI + Director Approval. |
| **Release Tagging** | Semantic Versioning (`v2.6.0-pre-a3` -> `v3.0.0-a3-owner`) dengan immutable GHCR image digest untuk VPS produksi. |

---

## 2. Pilar Scope A3 Berbasis Riset F&B SaaS 2026

### A. Owner Control Center & Otoritas Owner (RBAC & Governance)
- **Multi-Outlet Switcher:** Ringkasan omzet, shift aktif, dan status konektivitas perangkat/printer per gerai.
- **Remote Approval Queue:** Persetujuan real-time (via Android/iOS Owner App) untuk void item setelah masuk dapur, refund parsial/penuh, diskon di atas batas kasir, dan force-close shift.
- **Audit Trail `Append-Only`:** Seluruh keputusan owner tercatat di `audit_logs` (`REVOKE DELETE`) dengan jejak `actor_id`, `device_id`, dan `trace_id`.

### B. Inventory, Resep, & HPP (Moving-Average Cost)
- **Auto-Deduct Resep:** Setiap pesanan `PAID` memotong bahan baku sesuai `recipe_items` dalam transaksi ACID (penguncian `ORDER BY id ASC FOR UPDATE` anti-deadlock).
- **Purchasing & Stock Opname:** Siklus lengkap `Purchase Order -> Goods Receipt -> Moving-Average Cost -> Payables -> Stock Opname Session` dengan persetujuan selisih stok oleh Owner/Manager.

### C. Keuangan, Pajak, & Rekonsiliasi BYOK Midtrans
- **Pemisahan Mutlak Non-PJP (Bank Indonesia):**
  - Lane 1: Langganan SaaS Cassy (`platform_invoices` -> Midtrans AzureDevID `G357841497`).
  - Lane 2: Penjualan gerai (`payments` -> Midtrans BYOK milik merchant, komisi platform 0%).
- **Rekonsiliasi Harian:** Perbandingan otomatis **Kas Laci Shift (Blind Count)** + **Pergerakan Kas Outlet** + **Settlement QRIS/VA Midtrans**, plus ekspor CSV/PDF siap akunting & pajak PB1/PPN.

### D. Business Intelligence (BI) & Entrepreneur Metrics (2026)
- **Menu Engineering Matrix (Kasavana & Smith):** Klasifikasi otomatis menu ke 4 kuadran (*Stars, Plowhorses, Puzzles, Dogs*) berbasis volume terjual dan margin kontribusi HPP.
- **Heatmap Jam Sibuk & Efisiensi Dapur:** Rata-rata waktu saji KDS (`order_paid -> kds_ready`), rata-rata nilai keranjang (AOV), dan tingkat retensi tamu (stamp/loyalty).

### E. Arsitektur 100% Native (`Cassy Manager` Android & iOS/iPadOS)
- Seluruh fitur Executive & Back-Office A3 dijalankan secara **100% Native** di Android (Kotlin 2.0.21 + Jetpack Compose Adaptive) dan iOS/iPadOS (Swift 6 + SwiftUI `horizontalSizeClass`), tanpa `apps/owner-web`.
- Layout wajib responsif untuk 3 ukuran layar (`Mobile Portrait`, `Tablet/iPad Landscape Split-Pane`, dan `Foldable/Expanded`) dengan patokan `/antislop-layoutmobile` dan `/building-native-ui`.

### F. Tenant Management & White-Label
- Pengaturan tema gerai (`store_cms_configs`: warna aksen tervalidasi WCAG 2.2 AA, logo, jam operasional, mode tutup sementara).
- Kontrol white-label (`hide_powered_by_badge` sesuai tier paket di `subscription_plans`) dan manajemen kredensial Midtrans BYOK terenkripsi AEAD.
