# Master PRD: Cassy by AzureDevID (Ekosistem v2.5.0 & Pilot Roadmap)

> Keputusan aktif 4 Desember 2026 untuk evolusi monorepo, KMP dan POS gratis ada di Research/CassyEvolutionDecisions.md dan Research/CassyEvolutionRoadmap.md. Batas stack, scope Owner dan harga pada bagian historis di bawah mengikuti keputusan tersebut; jangan mengubah billing live tanpa tahap entitlement dan bukti shift.


**Status:** Disetujui Director via `/grill-me` (2026-11-16)
**Entitas Hukum:** AzureDevID (KBLI `62019` & `63122`)
**Bundle & Package ID:** `com.azuredevid.cassy` (`Cassy POS` Operasional) & `com.azuredevid.cassy.manager` (`Cassy Manager` Executive & Back-Office A3)
**Sumber Token Visual:** `CassyClient/packages/design-tokens/tokens.json`

Dokumen ini mengonsolidasikan `PrdCassyV4.md`, kapabilitas backend (`Module1CustomerOrdering`, `Module2PosKdsQueue`, `Module3AdminBackoffice`, `v0.8`-`v0.12`), serta arah komersial 2026-2027 dalam satu sumber kebenaran.

---

## 1. Visi Produk & Posisi Pasar

**Cassy** adalah platform kasir (POS), pemesanan meja QR tamu, layar dapur (KDS), layar antrean TV, dan kendali pemilik untuk usaha makanan dan minuman di Indonesia (restoran, kafe, bakery, food court, cloud kitchen, kios).

**Tiga Janji Produk Inti:**
1. **Satu Harga Tanpa Pajak Per Layar:** POS tablet, QR meja, KDS dapur, dan monitor antrean TV tidak dikenai biaya add-on per perangkat.
2. **Keuangan Langsung ke Rekening Gerai (BYOK 0% Komisi):** Setiap gerai memakai akun Midtrans sendiri untuk transaksi makan/minum (Lane 2), sedangkan AzureDevID hanya menagih langganan SaaS (Lane 1) sesuai kepatuhan Non-PJP Bank Indonesia.
3. **Kontrol Pemilik Real-Time:** Void, refund, dan selisih kas memakai Remote Approval PIN dari ponsel pemilik, terikat pada nominal dan buku besar transaksi yang tidak dapat dihapus (`append-only`).

---

## 2. Arsitektur Merek 3 Lapis

| Lapisan | Identitas Tampil | Area Penerapan |
|---|---|---|
| **Lapis 1: Gerai (Tenant)** | Logo gerai, nama gerai, foto menu, 1 warna aksen tervalidasi WCAG `>= 4.5:1` (fallback ke Tinta Netral `#17211E`) | Menu QR tamu (`apps/web`), struk digital, header toko |
| **Lapis 2: Produk (`Cassy`)** | Wordmark Cassy, Palet **Pandan `#1F5F52`** & **Kunyit `#E9A23B`**, `Putih Tulang #F7F5F0`, badge *"Ditenagai Cassy"* | Landing page, Android POS, KDS, Queue TV, Backoffice, onboarding |
| **Lapis 3: Korporat (`AzureDevID`)** | `Azure Primary #0A4DA2`, `Electric Cyan #00AEEF`, watermark resmi | Dokumen legal (ToS/Privacy/DPA), invoice langganan SaaS B2B, portal Superadmin, kop surat |

---

## 3. Target Pengguna (Persona) & Masalah yang Diselesaikan

1. **Pemilik Usaha F&B Independen / Multi-Cabang (1-10 gerai)**
   - *Masalah:* Takut kebocoran kas saat tidak di tempat, muak dengan biaya add-on KDS/TV (`Rp 69rb-149rb/layar`), dan tidak mau dana transaksi tertahan di agregator pihak ketiga berhari-hari.
   - *Solusi Cassy:* Audit log + blind cash count + Remote Owner Approval PIN (ADR-007) + BYOK Midtrans 0% potongan Cassy + self-governance topologi LAN.
2. **Kasir Jam Sibuk**
   - *Masalah:* Aplikasi lambat saat jam makan siang, salah pencet tombol kecil, atau panik ketika internet kedai mendadak putus.
   - *Solusi Cassy:* Target sentuh >= `48dp` pada tablet Android, tabular numbers pada nominal `Rp` dan antrean, mode kasir offline tunai terenkripsi + auto-sync (ADR-005).
3. **Juru Masak & Barista (Dapur / Bar)**
   - *Masalah:* Kertas pesanan dapur hilang atau printer putus karena DHCP router berubah IP.
   - *Solusi Cassy:* Ticket routing per stasiun di KDS real-time via WebSocket (`realtime_service`), fallback cetak LAN langsung TCP `9100` + `print-agent` cache offline + panel diagnostik jaringan.
4. **Tamu di Meja**
   - *Masalah:* Malas antre hanya untuk memesan tambah kopi, bingung bayar patungan, atau dipaksa mengunduh aplikasi / membuat akun sebelum pesan.
   - *Solusi Cassy:* PWA QR meja nol-instalasi (`apps/web`), pilihan Bahasa Indonesia/Inggris instan, QRIS dinamis / e-wallet / split-bill tautan per orang, dan pelacakan status pesanan real-time.

---

## 4. Matriks Kapabilitas & Cakupan Sistem Saat Ini

| Domain | Status | Implementasi Utama |
|---|---|---|
| **Auth, RBAC & Multi-Tenant RLS** | Tersedia | JWT + single-flight refresh, PIN lockout (`login_limiter` + Redis optional), role non-owner `cassy_app` dengan 64+ policy RLS PostgreSQL 18 |
| **Katalog, Varian, Modifier & Resep BOM** | Tersedia | Harga varian di server (ADR-004), modifier group & 1-level sub-addon, pemotongan stok bahan baku & HPP rata-rata bergerak |
| **Kasir POS, Shift, Laci Kas & Z-Report** | Tersedia | Buka/tutup shift, blind count, petty cash limit, multi-payment, pembulatan tunai, split bill rata & per item, void/refund Remote Approval PIN |
| **Lantai Meja & Pesan QR Tamu (`apps/web`)** | Tersedia | Token QR kriptografis per meja (`resolve_table_qr`), kuotasi harga server-authoritative, checkout QRIS/GoPay/ShopeePay/VA, tautan bagi tagihan `/bagian/[token]`, struk publik `/r/[code]` & `/receipts/[token]` |
| **KDS, Hardware & Multi-Platform POS** | Tersedia | WebSocket real-time hub per stasiun dapur, ESC/POS 58mm/80mm LAN `TCP:9100` + Bluetooth SPP + USB OTG + RJ11 Drawer Kick, Android POS (`Kotlin 2.0.21 Compose`) & iOS/iPadOS POS (`Swift 6 + SwiftUI`) |
| **Pemisahan Aplikasi SCAMPER: `Cassy POS` vs `Cassy Manager` (A3)** | Terkunci (`v2.6.0 -> v3.0.0`) | `Cassy POS` (`com.azuredevid.cassy`) khusus operasional lantai gerai (Kasir, Meja, KDS, Blind Count Shift, Printer, Toggle Stok Habis 86); `Cassy Manager` (`com.azuredevid.cassy.manager`, 100% Native Android & iOS/iPadOS responsif Mobile/Tablet/iPad) khusus Owner (Remote Approval Void/Refund, HPP Resep, Stock Opname, BYOK Midtrans, Laporan Keuangan/BI Menu Engineering Matrix, White-Label CMS) |
| **Governance, Legal & Billing SaaS** | Tersedia (Enforcement Lanjutan) | Persetujuan ToS/Privacy berjejak SHA-256 (`tenant_legal_acceptances`), clearance/retensi pajak 10 thn; penegakan limit paket (`PM-E1`) dijadwalkan sebelum pilot berbayar |

---

## 5. Edge Cases & Ketahanan Operasional F&B

1. **Harga / Stok Berubah Saat Tamu Checkout:** Server menghitung ulang total berdasarkan fingerprint kuotasi; bila berbeda, mengembalikan error terstruktur (`QUOTE_CHANGED`, `UNAVAILABLE`) sambil menjaga keranjang lokal tamu tetap utuh.
2. **Internet Putus Saat Jam Sibuk:** Android POS menerima transaksi tunai offline dengan verifikasi PIN lokal terenkripsi Tink + cetak LAN `print-agent` memakai konfigurasi printer yang ter-cache; transaksi disinkronkan idempoten saat koneksi pulih.
3. **Webhook Midtrans Ganda atau Terlambat:** Handler webhook melakukan verifikasi SHA-512, pengecekan idempotensi `payment_status`, plus worker rekonsiliasi 2-fase berjalan tiap `30 detik` untuk pembayaran tertunda di atas `2 menit`.
4. **Pemisahan Status Bayar vs Status Dapur:** `payment_status` tidak pernah disatukan dengan `order_status`; pesanan bagi tagihan yang baru dibayar sebagian tidak dikirim ke antrean KDS sebelum seluruh bagian lunas.
5. **Mode Pemeliharaan Nginx (`503 MAINTENANCE`):** Layar PWA menampilkan status pemeliharaan dengan ilustrasi khusus, menegaskan pesanan yang sudah dibayar tetap aman, dan menyediakan tombol coba lagi.

---

## 6. Explicit Non-Goals (Anti-Bloat Guardrails 2026-2027)

Hal berikut **sengaja tidak dibangun** di inti produk agar tetap fokus, cepat, dan mudah dirawat:
1. Fitur Ritel / Grosir Multi-Satuan Kompleks (karton/renceng/konsinyasi apotek) sampai kebutuhan inti F&B mapan.
2. Modul Payroll/Absensi HR berat, Jaringan Iklan (`Ads`), atau Pinjaman Modal (`Capital`) ala super-app wirausaha.
3. Menampung dana pembayaran makanan/minuman milik merchant di rekening AzureDevID (menjaga kepatuhan Non-PJP Bank Indonesia).
4. Rewrite engine ke `.NET`, microservice terdistribusi, atau Hilt/Retrofit di Android Rilis Satu (tetap patuh pada arsitektur `PrdCassyV4 Q11` dan `ADR-002`).
5. Target agresif ojol aggregator (`Klikit`/GrabFood/GoFood API penuh) sebelum ada minimal 3-5 kafe pilot berbayar yang memintanya.

---

## 7. Gerbang Sukses Menuju Pilot Berbayar

1. **Aktifkan Akun Produksi Midtrans Lane 1 (AzureDevID):** Lengkapi alur demo POS + QR PWA + struk dengan harga IDR & bukti visual (`BrandStrategyAndVoice.md` & screenshot `ui-v2.5.0`).
2. **Verifikasi PM-E1 saat onboarding pilot:** SKU, staf, perangkat, meja, dan printer sudah punya penegakan batas paket. Uji upgrade satu gerai dan tangani respons `PLAN_LIMIT_REACHED` di UI. Kuota outlet dibahas setelah model multigerai disetujui. Lihat [BacklogAndDebt.md](../CassyBackend/docs/ProjectManagement/BacklogAndDebt.md).
3. **Sinkronisasi OpenAPI (`227` route vs `180` path):** Tutup selisih dokumentasi `OpenApi.yaml` agar `codegen:api` ke Web/Android 100% akurat.
4. **Migrasi ke Single VPS Jakarta (`ADR-002`) + Amazon SES:** Saat 3-5 kafe pilot siap onboarding berbayar, pindahkan workload dari WSL demo ke Docker Compose produksi (`Docker/Core/DockerComposeProd.yml`) dan beralih dari `abbdullaziz.online` ke `cassy.id`.

## 8. Prioritas pengembangan setelah validasi sandbox

| Urutan | Fokus | Bukti selesai |
|---|---|---|
| 1 | Pilot satu gerai. Uji alur QR meja → checkout → pembayaran → KDS → struk → tutup shift pada satu menu nyata. Tes Android mendokumentasikan pemulihan koneksi dan printer dengan bukti layar. | Pemilik dan kasir menyelesaikan satu shift tanpa bantuan engineering. Struk, settlement, dan laporan shift cocok. Setiap status pembayaran tertunda punya tindakan yang jelas. |
| 2 | Onboarding dan brand. Gunakan satu demo gerai untuk landing serta panduan pemasangan. Tampilkan harga, perangkat yang tercakup, peran Midtrans, dan biaya provider secara eksplisit. Pertahankan pemisahan merek gerai, Cassy, dan AzureDevID pada menu, struk, dan invoice. | Pemilik dapat menyiapkan menu, meja QR, kasir, dan KDS dari satu checklist. Catat waktu hingga pesanan pertama dan alasan onboarding terhenti sebelum menetapkan target konversi. |
| 3 | Irisan pertama Cassy Manager native. Mulai dari persetujuan void/refund dan ringkasan shift. Urutkan laporan HPP, stok, dan multigerai sesuai kebutuhan yang muncul dalam pilot. | Pemilik dapat meninjau nominal, alasan, dan pelaku sebelum menyetujui. Status dan audit trail konsisten dengan Cassy POS. |
