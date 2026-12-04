# Pre-A3 Deep Research: SOP Operasional F&B, Kebutuhan Bisnis Owner, & Analisis Kompetitor

Dokumen ini menjadi landasan produk dan operasional sebelum memasuki pengembangan **A3 (Owner & Back-Office)** untuk **Cassy by AzureDevID**.

---

## 1. SOP Operasional Harian Gerai F&B (Standar Lapangan Indonesia)

| Tahap Shift | Aktivitas Kunci Staf & Owner | Risiko Lapangan | Kebutuhan Fitur A3 Owner & Back-Office |
|---|---|---|---|
| **1. Buka Toko (Opening)** | Hitung modal awal laci kas (`opening_float`), cek koneksi printer dapur/kasir, aktifkan status gerai buka | Kasir lupa buka shift; printer DHCP bergeser | Dashboard status gerai live, log opening float, tombol buka/tutup pemesanan QR instan |
| **2. Operasional Jam Sibuk** | Pesanan QR masuk, tambah item dine-in, pindah/gabung meja, panggil pelayan, void/refund darurat | Fraud void kasir tanpa izin; stok bahan habis diam-diam | Remote Owner Approval (push/PIN untuk void > batas nominal), indikator stok kritis & toggle `Habis` cepat |
| **3. Rekonsiliasi Pembayaran** | Cocokkan total Tunai vs QRIS/VA Midtrans BYOK, cek transaksi pending/expired | Selisih setoran QRIS vs laporan POS | Laporan rekonsiliasi per metode bayar (Cash vs QRIS vs VA) + status settlement Midtrans real-time |
| **4. Tutup Shift (Closing)** | **Blind Count** uang fisik kasir tanpa melihat ekspektasi sistem, cetak X/Z-Report | Kasir memanipulasi setoran agar pas angka layar | Blind count wajib di kasir; Owner melihat selisih (`variance_idr`) dan riwayat pergerakan kas (`cash_movements`) |
| **5. Evaluasi Harian/Mingguan** | Cek margin HPP resep, produk terlaris/terlambat, jam ramai, performa staf | Kebocoran bahan baku & pemborosan stok | Analitik penjualan harian/per jam, laporan HPP & stok opname (`stock_sessions`), ekspor CSV/PDF siap akunting |

---

## 2. Kebutuhan Bisnis Owner & Business Development (Pre-A3 Scope)

1. **Kontrol Multi-Peran (RBAC Ketat):**
   - `Owner`: Akses penuh laporan keuangan, margin HPP, pengaturan Midtrans BYOK, manajemen staf/PIN, approval void/refund, dan pengaturan jam operasional/CMS.
   - `Manager / Supervisor`: Kelola katalog menu, stok opname, approval void terbatas, lihat laporan shift harian tanpa akses kredensial payment gateway.
   - `Cashier / Barista / Kitchen`: Hanya POS register, KDS, dan blind count shift sendiri.
2. **Kepatuhan Hukum & Regulasi Indonesia (`/legal-advisor`):**
   - **Non-PJP Bank Indonesia:** Pemisahan mutlak Lane 1 (langganan SaaS Cassy ke akun Midtrans AzureDevID `G357841497`) dan Lane 2 (transaksi konsumen masuk langsung ke akun Midtrans BYOK gerai, komisi platform 0%).
   - **UU PDP (Pelindungan Data Pribadi):** Retensi data struk & sesi tamu terukur (90 hari untuk struk publik), masking PII di log server/Nginx, dan audit trail `append-only` (`REVOKE DELETE`) untuk seluruh mutasi finansial.
3. **Strategi Retensi & Unit Economics:**
   - Hilangkan friksi onboarding gerai: wizard aktivasi BYOK Midtrans langkah demi langkah + template dokumen KYC.
   - Paket harga transparan tanpa potongan per transaksi (0% MDR tambahan dari Cassy) sebagai pembeda utama terhadap kompetitor yang memungut biaya platform per order.

---

## 3. Ringkasan Posisi Kompetitor F&B Indonesia (2026)

| Aspek | Kompetitor Incumbent (Majoo, Moka, ESB, InterActive) | Celah / Masalah Umum di Lapangan | Keunggulan Cassy (Target A3) |
|---|---|---|---|
| **Biaya & Skema Pembayaran** | Banyak yang mengikat ke payment aggregator bawaan atau biaya add-on QR order terpisah | Merchant kecil keberatan biaya langganan tinggi + potongan ganda | BYOK Midtrans 0% komisi platform + QR Order terintegrasi di satu paket |
| **UX Mobile & Tablet** | Back-office sering hanya nyaman di desktop; aplikasi kasir berat di tablet murah | Owner sulit memantau & approve void dari HP saat di luar gerai | Adaptive Mobile & Tablet (Android Kotlin 2.0.21 + iOS/iPadOS Swift 6) + PWA nol-instalasi |
| **Keandalan Saat Wi-Fi Putus** | POS web-based berhenti saat internet mati | Antrean menumpuk saat jam makan siang | Offline-first cash queue (Room/Tink di Android, Keychain/local queue di iOS) + rekonsiliasi idempoten |
| **Kejelasan Harga & Keamanan** | Beberapa klien menghitung diskon/pajak di frontend sehingga rawan selisih pembulatan | Selisih laporan kasir vs akuntansi | 100% Server-Authoritative Quote (`int64` Rupiah) + PostgreSQL 18 RLS (`cassy_app`) |
