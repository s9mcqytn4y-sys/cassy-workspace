# Cassy Next-Step Audit, RBAC Matrix, and Multi-Phase Roadmap

Dokumen ini menjadi pegangan permanen lintas agen (`CassyBackend`, `CassyClient/apps/web`, `CassyClient/apps/android`, `Docker`) setelah sinkronisasi Guest PWA v4 dan Android POS v4.

---

## 1. Audit Integrasi WebSocket & Endpoint (Backend vs Android POS/KDS vs Guest PWA)

| Event / Endpoint | Emitted / Served By | Status Konsumsi | Catatan / Aksi |
|---|---|---|---|
| `kds.*`, `resync_required` | `CassyBackend` | Aktif (`KdsViewModel`, `PosViewModel`) | Stabil |
| `split.cashier_requested` | `CassyBackend` (`P-06`) | Aktif (`PosViewModel`, `SplitSettlementDialog`) | Audio cue + badge kasir |
| `order.cancelled`, `order.expired` | `CassyBackend` (`P-05`) | Aktif (`KdsViewModel`, `PosViewModel`, `TableManagementViewModel`) | Stabil |
| `order.item_voided`, `order.round_submitted` | `CassyBackend` | Aktif (`KdsViewModel`, `PosViewModel`) | Baru disambungkan di Pre-PR fix |
| `inventory.low_stock` | `CassyBackend` | Aktif (`PosViewModel`) | Warning toast + reload katalog |
| `table_session.*` | `CassyBackend` | Aktif (`TableManagementViewModel`) | Reload okupansi meja |
| `print_job.*` | `CassyBackend` | Backlog (Fase 1) | Tracking antrean cetak server di POS |
| `GET /api/v1/public/split-shares/{token}` | `CassyBackend` | Backlog (Fase 1) | Tambah `hide_powered_by_badge` untuk white-label `/bagian/[token]` |

---

## 2. Matriks RBAC & Batas Aplikasi (`Cassy POS` vs `Cassy Manager` A3)

### Kondisi RBAC Saat Ini (`CassyBackend/internal/pkg/rbac/rbac.go`)
- 4 role aktif: `owner`, `cashier`, `barista`, `kitchen`.
- `cashier`: `shift.open`, `shift.close`, `cash_movement.create`, `order.void`, `payment.refund`, `order.discount.apply`, `stock.override` (dengan eskalasi PIN Owner), `inventory.count`.
- Hanya `owner`: `shift.force_close`, `cash_drawer.manage`, `store.settings.manage`, `staff.manage`, `inventory.manage`, `report.finance.read`.

### Keputusan Arsitektur Pemisahan Aplikasi
1. **Tetap di `Cassy POS` (`com.azuredevid.cassy`)**: Operasional harian kasir/dapur (buka/tutup shift, kas masuk/keluar, X/Z shift report, transaksi POS, Open Tab, Split Bill, Void/Refund dengan PIN Owner, KDS, Meja & QR harian, Emergency Pause QR, Printer lokal, dan Preferensi Audio lokal DataStore).
2. **Dimigrasikan ke `Cassy Manager` A3 (`com.azuredevid.cassy.manager`, Fase 3)**: Midtrans BYOK, Brand CMS, White-Label, Operating Hours, 15 Feature Flags, Promo & Pricing Engine, Inventory Management (bahan, resep, supplier, PO), Team/Staff CRUD, dan Laporan Keuangan.
3. **Standar Design System**: Android (`apps/android` & Manager Android) mengikuti **Material 3 Expressive** (`hamen/material-3-skill`) dengan warna dari `packages/design-tokens/tokens.json`; **Apple HIG** hanya diterapkan pada aplikasi native **iOS/iPadOS**.

---

## 3. Roadmap 4 Fase Pasca-PR

### Fase 1: Hardware Resilience (Bluetooth ESC/POS) & Guest PWA Polish
- Dukungan printer thermal **Bluetooth ESC/POS 58mm/80mm** di Android POS (`BLUETOOTH_SCAN` & `BLUETOOTH_CONNECT` runtime permissions Android 12+).
- `SharePayView.tsx` (`/bagian/[token]`): tombol salin nomor VA, countdown kedaluwarsa, dan sinkronisasi white-label `hide_powered_by_badge` dari `CassyBackend`.
- Konsumsi WS `print_job.*` di POS dan selesaikan debt polling `TabItemVoidViewModel.kt:121` (`AND-06`).
- Jalankan `pnpm test:e2e` penuh terhadap stack Docker demo.

### Fase 2: Role `manager` / `supervisor` & Fleksibilitas Operasional
- Tambah role ke-5 `manager` di `CassyBackend/internal/pkg/rbac/rbac.go` (`shift.force_close`, emergency QR pause, CRUD menu & meja, laporan X/Z shift, tanpa akses Midtrans BYOK/Billing).
- Fleksibilitas routing multi-station KDS per gerai dan fallback polling offline `ServiceRequestViewModel.kt:51` (`AND-05`).

### Fase 3: Migrasi Owner Governance ke `Cassy Manager` A3 (`com.azuredevid.cassy.manager`)
- Pindahkan Midtrans BYOK, Brand CMS (termasuk live web preview + indikator white-label), Operating Hours, Feature Flags, Promo/Pricing Engine, Inventory Management, Team CRUD, dan Laporan Keuangan ke `Cassy Manager` (100% Native Android MD3 + iOS/iPadOS HIG).
- Rampingkan `StoreSettingsScreen.kt` di `Cassy POS` hanya untuk operasional gerai & hardware lokal.

### Fase 4: Growth, ASO, Aset UI & Optimasi Performa
- ASO Google Play Store, Baseline Profiles + R8 shrinking audit.
- Produksi aset ilustrasi empty-state & onboarding via `gemini-api-cli` sesuai palet Pandan/Kunyit/Putih Tulang/Tinta.
- Slim bootstrap endpoint untuk menghapus debt `KtorDeviceProfileRepository.kt:31` (`AND-04`).
