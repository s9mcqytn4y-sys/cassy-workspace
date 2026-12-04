# Riset Kebutuhan Owner untuk Backoffice (A3)

Status: Draft riset sekunder 2026-11-20. Gerbang A3: dokumen ini harus divalidasi dengan wawancara 3 sampai 5 owner pilot (bagian 5) sebelum layar A3 dibangun.

## 1. Ringkasan Eksekutif dan Rekomendasi

Riset sekunder tidak cukup untuk memutuskan isi A3. Sumber publik tentang kebutuhan owner F&B Indonesia hampir semuanya blog vendor (majoo, HashMicro, Jurnal, Accurate), dan survei global yang ada sudah tua (2016) atau tidak mengukur fitur backoffice. Yang konsisten di semua sumber hanya tiga hal: owner melihat angka penjualan setiap hari, stok bahan baku harus berkurang otomatis per menu terjual, dan pencatatan terpusat dipakai untuk menekan kecurangan kasir.

Rekomendasi: A3 dibuka dengan tiga layar yang menjawab tiga hal itu (Hari Ini, Stok, Kontrol Kas dan Approval), lalu sisanya diurutkan dari hasil wawancara. Jangan bangun promo, invoice B2B, atau MikroTik sebelum ada owner pilot yang memintanya.

## 2. Metode dan Sumber

| Sumber | Jenis | Bobot |
|---|---|---|
| `MasterPrdCassy.md` persona 1 (owner 1-10 gerai) | Internal | Tinggi, sudah menjadi arah produk |
| `CompetitorScamperAndPricing.md` | Internal, analisis kompetitor | Sedang |
| Backend Cassy (`EndpointGapAudit.md`, 97 operasi backoffice belum punya layar) | Kode | Tinggi untuk kelayakan |
| Artikel vendor Indonesia: [majoo](https://majoo.id/blog/detail/memahami-seluk-beluk-aplikasi-kasir-restoran), [HashMicro](https://www.hashmicro.com/id/blog/manfaat-software-kasir/), [Jurnal](https://www.jurnal.id/id/aplikasi-kasir-restoran/), [Accurate](https://accurate.id/aplikasi-kasir/rekomendasi-aplikasi-kasir-restoran-terbaik/) | Sekunder, promosi | Rendah, hanya sinyal |
| [FSR Magazine: operator melihat metrik setiap hari](https://www.fsrmagazine.com/feature/48-percent-full-service-restaurateurs-look-metrics-every-day-do-you/) (2016) | Survei, tua | Rendah |
| [72 owner restoran tentang POS](https://nation.bluestarinc.com/articles/we-asked-72-restaurant-owners-about-their-point-of-sale-system) | Survei kecil | Rendah, sinyal "mudah dipakai" |

Keterbatasan: tidak ada data independen tentang frekuensi kecurangan kasir di Indonesia atau pemakaian laporan selisih stok. Semua prioritas di bawah adalah hipotesis.

## 3. Hipotesis Pekerjaan Owner (Jobs To Be Done)

Diurutkan dari frekuensi dugaan. Kolom terakhir menunjuk endpoint yang sudah ada di backend.

| # | Saat ... | Owner ingin ... | Supaya ... | Frekuensi dugaan | Endpoint siap |
|---|---|---|---|---|---|
| J1 | Malam setelah tutup atau pagi berikutnya | Melihat penjualan, transaksi, rata-rata, menu terlaris | Tahu hari ini untung atau tidak | Harian | `reports/summary`, `reports/sales`, `reports/channels` |
| J2 | Kasir minta void, diskon, atau refund | Menyetujui atau menolak dari ponsel | Uang tidak bocor tanpa jejak | Beberapa kali sehari | `approvals/{id}/approve`, `approvals/{id}/reject` |
| J3 | Shift ditutup dengan selisih | Melihat selisih per kasir dan riwayatnya | Tahu siapa dan kapan | Harian | `pos/shifts`, `pos/outlet-cash` |
| J4 | Bahan menipis atau stok fisik dicek | Melihat bahan di bawah minimum dan selisih opname | Belanja tepat dan tahu bahan hilang | Harian sampai mingguan | `inventory/ingredients`, `inventory/stock-sessions`, `inventory/recipes` |
| J5 | Belanja ke pemasok | Mencatat pembelian dan utang pemasok | HPP benar | Mingguan | `inventory/purchase-orders`, `inventory/payables`, `inventory/suppliers` |
| J6 | Karyawan baru atau keluar | Tambah staf, atur peran, reset PIN | Akses sesuai orang | Bulanan | `staff/{id}`, `auth/staff/pin/*` |
| J7 | Tablet baru atau dipindah | Ganti nama dan peran perangkat | Tablet tahu dirinya kasir, dapur, atau backoffice | Jarang | `store/devices` |
| J8 | Ganti kebijakan toko | Nyalakan atau matikan fitur (split bill, panggil pelayan) | Operasional sesuai gaya toko | Jarang | `store/features` |
| J9 | Musim promo atau happy hour | Buat promo dengan jadwal dan kuota | Penjualan jam sepi naik | Bulanan | `catalog/promotions` |
| J10 | Pelanggan korporat | Buat invoice dan tagih | Penjualan B2B tercatat | Jarang, hanya sebagian toko | `invoices/*` |
| J11 | Jaringan toko bermasalah | Buat skrip MikroTik | Teknisi tidak perlu datang | Sangat jarang | `store/network/*` |

## 4. Usulan Urutan A3

| Irisan | Isi | Dasar |
|---|---|---|
| A3.1 | Kerangka backoffice, Hari Ini (J1), Approval (J2), Kas dan Shift (J3) | Konsisten di semua sumber; endpoint siap; nilai harian |
| A3.2 | Stok dan opname (J4), Pembelian dan pemasok (J5) | Konsisten di sumber; butuh validasi alur opname |
| A3.3 | Staf dan PIN (J6), Perangkat (J7), Fitur toko (J8) | Kebutuhan administratif, dibutuhkan sebelum toko kedua |
| A3.4 | Promo (J9) | Engine sudah ada; layar menunggu bukti owner pilot memakainya |
| Tunda | Invoice B2B (J10), MikroTik (J11) | Hanya bila owner pilot meminta |

## 5. Panduan Wawancara Owner Pilot (gerbang A3)

Wawancara 30 menit, tatap muka di toko bila bisa. Rekam jawaban apa adanya, jangan arahkan ke fitur Cassy.

1. Ceritakan hari kemarin dari buka sampai tutup. Kapan Anda melihat angka penjualan, dan di mana?
2. Kapan terakhir uang kas tidak cocok? Apa yang Anda lakukan untuk mencari tahu?
3. Siapa yang boleh membatalkan pesanan atau memberi diskon? Bagaimana Anda tahu kalau itu terjadi?
4. Bagaimana Anda tahu bahan mana yang harus dibeli? Seberapa sering stok fisik dihitung?
5. Promo apa yang pernah Anda jalankan dalam 3 bulan terakhir? Bagaimana Anda menilai berhasil atau tidak?
6. Perangkat apa yang Anda pegang saat mengecek toko (ponsel, tablet, laptop)? Di mana posisi Anda saat itu?
7. Laporan apa yang Anda kirim ke orang lain (akuntan, mitra, bank)? Dalam format apa?
8. Dari semua hal di atas, mana yang paling menyita waktu atau paling membuat khawatir?

Kriteria keluar: sebuah pekerjaan (J1-J11) naik prioritas bila minimal 3 owner menyebutnya tanpa dipancing, dan turun bila tidak ada yang menyebutnya.

## 6. Keputusan Terbuka

| # | Pertanyaan | Rekomendasi sementara |
|---|---|---|
| R1 | Backoffice di ponsel owner atau tablet di toko? | Keduanya: ponsel portrait untuk J1-J3, tablet untuk J4-J9. Validasi lewat pertanyaan 6 |
| R2 | Laporan perlu diekspor (PDF/CSV)? | Tunda sampai pertanyaan 7 menjawab ya |
| R3 | Approval perlu notifikasi push? | Ya, tanpa push J2 tidak berjalan; perlu FCM atau polling saat aplikasi terbuka |
