# Cassy POS vs Cassy Manager SCAMPER Architecture & 2026 ISO F&B Compliance Matrix

Dokumen ini mendefinisikan pembagian arsitektur SCAMPER antara **Cassy POS** (`com.azuredevid.cassy`) dan **Cassy Manager** (`com.azuredevid.cassy.manager`), ketahanan WebSocket/EventListener & Retry Safety, strategi Chunked Upload/Bulk Ops, serta pemetaan kepatuhan standar **ISO & Regulasi Aktual 2026**.

---

## 1. Pemisahan SCAMPER: Cassy POS vs Cassy Manager

Untuk menjaga **Zero Public Back-Office Attack Surface** (tanpa web portal CMS publik) sekaligus memastikan tablet kasir **Cassy POS** tetap ringan dan bebas dari beban form administrasi gudang:

| Domain Fitur | Cassy POS (`com.azuredevid.cassy`) | Cassy Manager (`com.azuredevid.cassy.manager`) |
|---|---|---|
| **Transaksi & Meja** | Order Dine-In/Takeaway, Open Tab, Split Bill (Bagi Rata / Per Item), Void Item, Guided Refund (`cash` / `bank_transfer`), Kirim Struk Digital. | Monitoring omzet multi-gerai real-time, persetujuan remote (`OwnerApproval` untuk void/refund/shift variance). |
| **Shift & Kalender** | Buka/Tutup Shift, Cash In/Out, Cetak X/Z Report (58/80mm + RJ11 Kick Pulse), Ekspor shift aktif ke kalender tablet via **Android `CalendarContract.Events`**. | Pembuatan **Shift Roster / Jadwal Mingguan Staf**, sinkronisasi dua arah **Google Calendar API (OAuth 2.0)**, dan histori audit Z-Report lintas bulan. |
| **Katalog & Media** | Quick toggle ketersediaan menu (*Habis/Tersedia*), edit cepat menu/varian, dan unggah foto produk tunggal (kompresi WebP `ImageCompressor` <= 10 MB ke R2 presigned URL). | **Bulk CSV/XLSX Catalog Import & Export**, **Chunked Multi-File Media Upload** (resumable R2 multipart), manajemen modifier bersarang, dan promosi terjadwal. |
| **Inventori & HPP** | Peringatan real-time `inventory.low_stock` via WebSocket dan toggle `restore_stock` saat void/refund. | Konsumsi penuh `/api/v1/inventory/*`: Master Bahan Baku (`ingredients`), Resep/BOM (`recipes/:kind/:id`), HPP (`unit-cost`), Supplier, dan Purchase Order (`purchase-orders`). |
| **Device & Security** | Zero-Config Cloud HTTPS default, **1-Scan Provisioning QR** reader, LocalPinVerifier (salted SHA-256) untuk Mode Edge LAN. | Generator **1-Scan Provisioning QR** (termasuk `endpoint_url` + `edge_ca_pem`), pencabutan perangkat (`RevokeDevice`), dan konfigurasi BYOK Midtrans Lane 2. |

---

## 2. Evaluasi Endpoint, WebSocket & EventListener Retry Safety

1. **Slim Device Profile (`GET /api/v1/device/profile`)**:
   - Menggantikan ketergantungan `KtorDeviceProfileRepository` pada `/api/v1/device/catalog` saat startup sehingga tablet hanya menarik `device_role`, `device_prefix`, dan `features` (< 1 KB JSON, tanpa serialisasi/SHA-256 seluruh katalog). Fallback otomatis ke `/api/v1/device/catalog` tetap tersedia bila terhubung ke Edge Server versi lama.
2. **WebSocket Sequence Watermark & Non-Blocking Buffer (`CassyRealtimeClient.kt`)**:
   - **Sequence Reset Otomatis**: `RealtimeSequenceTracker` kini me-reset `lastSeq = -1L` secara otomatis saat `stop()`, saat berpindah `store_id` atau server (`onEnvironmentChanged`), serta saat menerima frame `resync_required`. Hal ini mencegah bug *silent event drop* ketika server baru memiliki nomor urut `seq` lebih rendah dari sesi sebelumnya.
   - **Backpressure Protection**: `_events` menggunakan `BufferOverflow.DROP_OLDEST` dengan kapasitas buffer `64` sehingga lonjakan replay event saat reconnect tidak pernah mem-blokir coroutine pembaca socket WebSocket atau memicu *ping timeout*.
   - **Full-Jitter Exponential Backoff**: `ReconnectBackoff` (`base = 500ms`, `cap = 30.000ms`, random uniform `[0, ceiling]`) mencegah *thundering herd* ketika seluruh tablet gerai reconnect bersamaan pasca gangguan Wi-Fi/MikroTik.
   - **Refund Event Synchronization**: `PosViewModel.observeRealtimeEvents()` kini merespons event `refund` untuk memuat ulang status meja dan stok katalog secara real-time di seluruh terminal.

---

## 3. Standar ISO & Regulasi Aktual 2026 untuk Operasional SaaS F&B

| Standar / Regulasi (Edisi Aktif 2026) | Cakupan & Implementasi Aktual di Cassy |
|---|---|
| **ISO/IEC 27001:2022 + Amd 1:2024** (*Information Security & Climate Action Amendment*) | Enkripsi Tink AEAD (`AES256_GCM` dengan Android Keystore master key) untuk sesi lokal, `LocalPinVerifier` salted SHA-256 waktu konstan, PostgreSQL 18 RLS dengan runtime role `cassy_app` (`NOBYPASSRLS`), serta Composite `X509TrustManager` untuk Local CA Edge LAN. |
| **ISO/IEC 27701 & UU PDP RI No. 27 Tahun 2022** (*Penegakan Penuh 2024-2026*) | Minimisasi PII tamu pada Guest PWA (hanya nama pemesan terfilter karakter kontrol; email struk bersifat satu kali pakai dengan pembatas 3x kirim & cooldown 60 detik), serta masking nomor/email pada `ReceiptSendResult`. |
| **PCI-DSS v4.0.1 (Aktif Penuh 2025-2026) & Kepatuhan Non-PJP Bank Indonesia** | Arsitektur **Dual-Lane BYOK**: Lane 1 (SaaS AzureDevID) terpisah dari Lane 2 (transaksi F&B gerai yang langsung masuk ke akun Midtrans milik merchant sendiri dengan komisi platform 0%). Kredensial Midtrans gerai dienkripsi AES-GCM di server dan hanya dikembalikan dalam bentuk masked ke klien. |
| **ISO 9241-110:2020 & ISO/IEC 40500 (WCAG 2.2 AA:2023-2026)** (*Ergonomics of Human-System Interaction*) | Kontras warna terverifikasi otomatis melalui `pnpm run tokens:verify` (Light & Dark mode Pandan `#1F5F52`, Kunyit `#E9A23B`, Putih Tulang `#F7F5F0`, Tinta `#17211E`), touch target minimum `48dp` (`64dp` pada `PosNavRail`), dukungan `prefers-reduced-motion`, dan dialog native `<dialog>` bottom-anchored. |
| **ISO 22000:2018 + Amd 1:2024** (*Food Safety Management & Lot/Stock Traceability*) | Setiap pengurangan stok pesanan, pembatalan, void item, dan refund (`restore_stock`) tercatat secara atomik di transaksi database beserta alasan dan aktor (`payment_refunds` append-only ledger & `stock_movements`), mendukung penelusuran bahan baku (`ingredients` & `recipes`) hingga ke tingkat batch Purchase Order. |
