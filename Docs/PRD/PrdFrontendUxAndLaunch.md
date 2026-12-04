# PRD: Frontend UX, Peluncuran Play Store, dan Go-To-Market (FL1)

Status: Disetujui lewat grill 2026-11-25. A3 (Cassy Manager) tetap ditahan. Dokumen ini menggantikan urutan "buka A3" di `PrdOpsAndPwaClose.md` bagian 13.

## 1. Ringkasan Eksekutif

Ops dan PWA Close Gate sudah lulus simulasi. Yang menghalangi Cassy dijual sekarang bukan fitur, tetapi distribusi: belum ada halaman yang menjual Cassy ke pemilik gerai, aplikasi POS belum bisa dirilis ke Google Play, dan nama lama MyCaffe masih tampil di SMS dan dokumen hukum. Rekomendasi: bereskan merek dan gerbang owner di POS dulu, lalu jalankan rilis Play dan situs pemasaran secara paralel, dan tutup dengan gelombang micro-interaction saat layar sudah stabil.

## 2. Keputusan (grill 2026-11-25)

| ID | Keputusan |
|---|---|
| FL-Q1 | Fitur owner tetap menuju Cassy Manager native (K-03 tetap). Gelombang ini hanya mengklasifikasi dan memasang gerbang owner di POS; pemindahan fisik terjadi saat A3 dibuka |
| FL-Q2 | Urutan: W1 merek + W2 gerbang owner, lalu W3 Play + W4 situs pemasaran paralel, lalu W5 micro-interaction |
| FL-Q3 | Tanpa tier gratis selamanya. Satu-satunya pintu gratis: `trial_14d` (14 hari, tanpa kartu). Free Core dihapus dari `CompetitorScamperAndPricing.md` |
| FL-Q4 | Tahunan = 10 x bulanan ("bayar 10 bulan, pakai 12"). Migrasi seed `subscription_plans` (perlu approval Director di PR: kontrak harga SaaS) |
| FL-Q5 | Starter dapat 1 stasiun KDS + 1 TV antrean (`supports_kds_queue_tv = true`, limit baru `max_kds_stations`). Multi-stasiun tetap Pro |
| FL-Q6 | Situs pemasaran di `apps/web` sebagai route statis; harga dibaca dari API `subscription_plans` saat build |
| FL-Q7 | Luncurkan di `pos.abbdullaziz.online` sekarang; pindah ke `cassy.id` nanti dengan 301 (cukup ganti `NEXT_PUBLIC_APP_URL` + redirect Nginx) |
| FL-Q8 | Akun Google Play organisasi atas nama AzureDevID (butuh D-U-N-S). Bebas aturan 12 penguji x 14 hari |
| FL-Q9 | Hapus akun lewat `/hapus-akun` (OTP email, masa tenggang 30 hari, anonimisasi data pribadi, catatan keuangan/pajak disimpan sesuai masa retensi hukum) + tautan dari pengaturan POS |
| FL-Q10 | Token motion di `tokens.json` (dihasilkan ke CSS var dan konstanta Kotlin) + checklist micro-interaction per komponen. Tanpa dependency baru, tanpa `viewTransition` eksperimental Next 15 |
| FL-Q11 | Halaman perbandingan per kategori, bukan per merek pesaing. Tanpa nama, logo, atau harga pesaing |

Wear OS di luar lingkup: tidak ada modul Wear, dan tidak ada tugas kasir, dapur, atau tamu yang terbantu jam tangan.

## 3. Temuan Audit (2026-11-25)

| Area | Temuan |
|---|---|
| Lingkungan dev | Stack `cassy-demo` sehat (Nginx `127.0.0.1:8088`, tunnel `pos`/`api` 200). Wrangler login; R2 `cassy-backups`, `cassy-media`, `cassy-private-media` aktif; `mycaffe-*` (3 bucket) sisa lama, hapus butuh approval Director. Belum ada Workers/Pages |
| Merek | "MyCaffe" masih di `internal/pkg/sms/sms.go` (subjek + warna Espresso `#4a2c1d`), `customer_service.go` (SMS OTP pelanggan), `governance_service.go` (label hop jaringan), seed `legal_documents` migrasi 051 |
| SEO/GEO | Dasar ada: metadata, JSON-LD Organization/SoftwareApplication/FAQPage, `robots` dengan bot AI, `llms.txt`. Sitemap hanya 3 URL (`/`, `/legal`, `/legal/mitra`); tidak ada halaman fitur, harga, FAQ, atau panduan |
| Referensi UI | Stitch PWA `13375593037028476163` (20 layar) dan POS `12425184884442557609` (17 layar). Font: Bricolage Grotesque (display), Plus Jakarta Sans (body), JetBrains Mono (angka tabular). Stitch belum punya landing pemasaran untuk pemilik gerai (layar "Landing" hanya halaman tamu ringkas). Inspo: makrostruktur Feature Stack, grotesk-sans dominan (79%), aksen hangat; rujukan tabel perbandingan tipis tanpa zebra |
| Motion | Web: `animejs` dipakai 1 tempat (`OrderApp`), `prefers-reduced-motion` sudah dihormati. Android: 10 pemakaian animasi/haptic di seluruh `ui/`. Context7: `experimental.viewTransition` Next 15 tidak disarankan untuk produksi |
| Play Store | `targetSdk 36`, R8 aktif, izin lokasi dibatasi `maxSdkVersion=30` + `neverForLocation` (bersih). Belum ada: pipeline AAB rilis, `versionCode` otomatis (statis 1), alur hapus akun, Data Safety, listing |
| Harga | DB: `trial_14d`, `starter_umkm` 149rb, `pro_cafe` 299rb, `enterprise_whitelabel` 599rb, tahunan 9,6 x, Starter tanpa KDS. Batas paket (`max_tables`, `max_products`, `max_staff`, `max_devices`, `max_printers`) belum ditegakkan di endpoint |
| Fitur owner di POS | `MidtransCredentialsTab`, `StoreBrandCmsTab`, `StoreFeatureFlagsTab`, `StoreServiceModeTab`, `DisplayScreensTab`, `CatalogManagementScreen`, `TableManagementScreen` |

## 4. Pemisahan Fitur: POS vs Cassy Manager

POS = alat kerja harian di lantai toko. Manager = keputusan dan konfigurasi pemilik. Sampai A3, kolom "Manager" tetap di POS di belakang gerbang owner (W2).

| Fitur / layanan | Tetap di POS | Pindah ke Manager (A3) | Gerbang sekarang |
|---|---|---|---|
| Kasir, meja/tab, split, bayar, struk | Ya | | Kasir |
| KDS, antrean TV | Ya | | Kasir/kitchen |
| Shift, kas masuk/keluar, X-report | Ya | | Kasir |
| Z-report dan ringkasan hari | Cetak di POS | Analisis dan riwayat | Manager |
| Pairing, server config, printer perangkat | Ya (hardware lokal) | | Manager |
| Approval void/refund/diskon | Minta di POS | Putuskan di Manager (push) | Manager/owner PIN |
| Katalog, ketersediaan item | Ketersediaan harian | Edit menu, harga, modifier | Manager (K-04) |
| Meja dan QR | | Ya | Manager |
| Layar tampilan (display token) | | Ya | Manager |
| Flag toko (15 `store_feature_flags`) | Hanya dibaca | Ya | Owner |
| Brand/CMS toko, mode layanan | | Ya | Owner |
| Kredensial Midtrans BYOK | | Ya | Owner |
| Staf, PIN, peran | | Ya | Owner |
| Langganan, tagihan Lane 1, hapus akun | | Ya (web `/hapus-akun` sekarang) | Owner |
| Stok, resep, pembelian, laporan keuangan | | Ya | Owner |

Flag toko vs paket: `kds`, `queue_display` butuh `supports_kds_queue_tv`; flag lain bebas di semua paket berbayar dan trial. Penegakan di backend saat flag dinyalakan dan saat dipakai (403 dengan kode `PLAN_LIMIT`).

## 5. Skema Harga Final (CFO)

| Paket | Bulanan | Tahunan (10 x) | Batas utama | Catatan |
|---|---|---|---|---|
| Trial 14 hari | Rp 0 | | Sama dengan Starter | Tanpa kartu; setelah 14 hari baca-saja sampai bayar |
| Starter UMKM | Rp 149.000 | Rp 1.490.000 | 1 outlet, 15 meja, 100 produk, 5 staf, 2 perangkat, 1 printer, 1 KDS + 1 TV | BYOK Midtrans, 0% komisi |
| Pro Cafe & Resto | Rp 299.000 | Rp 2.990.000 | Tanpa batas meja/printer, multi-stasiun KDS | Mesin profit utama (margin kotor ~91%) |
| Enterprise White-Label | Rp 599.000 | Rp 5.990.000 | Pro + hapus lencana, tema/domain | Diskon hanya lewat skema tahunan |

Pembayaran Lane 1: bulanan via QRIS (MDR 0,7%), tahunan via VA (flat). Margin kotor baseline 82,5-95,1% (`CompetitorScamperAndPricing.md`).

Prasyarat sebelum halaman harga tayang: batas paket ditegakkan di backend (`max_*`, `supports_*`, `max_kds_stations`), dan trial yang habis menjadi baca-saja, bukan hapus data.

## 6. Arah Teknis (CTO)

- Tidak ada aplikasi, repo, atau pipeline baru. Situs pemasaran di `apps/web`, rilis Android lewat workflow `android-ci.yml` yang ada, token motion lewat pipeline token warna yang ada.
- Halaman pemasaran statis (SSG + revalidate harian), satu fetch harga saat build; Lighthouse CI diperluas ke `/`, `/harga`, `/fitur` dengan ambang yang sama (Perf >= 0,85, A11y >= 0,95, CLS < 0,1).
- Edge: Cloudflare cache untuk route pemasaran di depan Nginx (tanpa Workers baru). Pindah domain = env var + redirect 301.
- Cloudflare: bucket `mycaffe-*` dihapus setelah verifikasi isi dan approval Director.

## 7. Workstream

### W1. Kebersihan merek (backend)
- Ganti "MyCaffe" di SMS OTP pelanggan, jembatan SMS-email (termasuk warna `#4a2c1d` ke Pandan), label hop jaringan.
- Migrasi baru yang memperbarui `legal_documents` ke nama Cassy (versi dokumen naik, hash baru).
- Exit: `git grep -i mycaffe` di `internal/` dan migrasi baru hanya menyisakan identifier teknis lama yang terdaftar.

### W2. Gerbang owner di POS (Android)
- Area "Pengaturan Toko" dikunci peran owner/manager sesuai tabel bagian 4; kasir tidak melihat menu itu.
- Tiap layar yang pindah ke Manager diberi KDoc `Moves to Cassy Manager (A3)` dan dicatat di `docs/TechDebt.md`.
- Exit: test UI kasir tidak menemukan entri pengaturan owner; test live manager dan owner bisa masuk.

### W3. Rilis Google Play (Android + backend + web)
- Pipeline AAB rilis bertanda tangan (upload key dari secret CI), `versionCode` dari nomor run CI, `versionName` dari tag.
- Play App Signing, track internal, lalu closed, lalu produksi.
- Hapus akun: tabel permintaan + worker anonimisasi + audit log (backend), halaman `/hapus-akun` (web), tautan di pengaturan POS.
- Data Safety: data yang dikumpulkan (nama/telepon/email staf dan pelanggan, data transaksi), tujuan, enkripsi saat transit, URL hapus akun, URL kebijakan privasi `/legal`.
- Listing: ikon 512, feature graphic 1024 x 500, minimal 4 screenshot tablet 10 inci + 2 ponsel (dari CI `android-ui-screenshots`), deskripsi ID/EN, kategori Business.
- Ketentuan perangkat: deklarasi izin kamera (scan QR pairing) dan Bluetooth (printer).
- Exit: build di track internal terpasang dari Play di tablet uji; formulir Data Safety lulus tanpa peringatan.

### W4. Situs pemasaran + SEO/GEO (web + backend)
- Route: `/fitur`, `/harga`, `/faq`, `/panduan/memilih-kasir-kafe`, `/banding/kasir-langganan-vs-cassy`, `/hapus-akun`.
- Struktur Feature Stack: hero muat satu viewport (headline, CTA "Coba 14 hari", visual tablet kasir + ponsel tamu), lalu blok fitur dengan screenshot asli, tabel paket bergaya spesifikasi (garis tipis, angka JetBrains Mono, tanpa zebra), FAQ.
- SEO: metadata + canonical per halaman, sitemap diperluas, JSON-LD `Product`/`Offer` per paket (harga dari API), `FAQPage`, `BreadcrumbList`; `llms.txt` dan `llms-full.txt` memuat harga dan fitur.
- GEO: jawaban faktual singkat di atas tiap halaman (apa itu Cassy, berapa harganya, komisi 0%), tabel yang bisa dikutip, tanggal pembaruan terlihat.
- Copy lolos `/antislop-copywriting` dan `pnpm check:copy`, tanpa klaim superlatif, tanpa nama pesaing.
- Backend: batas paket ditegakkan (prasyarat `/harga`), migrasi harga tahunan dan Starter KDS.
- Exit: Lighthouse CI hijau di halaman baru, rich results test lulus untuk `Product` dan `FAQPage`, audit `/marketing:seo-audit` tanpa temuan kritis.

### W5. Gelombang micro-interaction (web + Android)
- Token motion di `packages/design-tokens/tokens.json`: `duration` (short 120 ms, medium 220 ms, long 360 ms), `easing` standard/emphasized, `spring` (damping, stiffness) untuk Compose.
- Checklist per komponen (berlaku untuk tombol, kartu produk, stepper jumlah, keranjang, sheet, toast, PIN pad, tiket KDS):
  1. Tekan: umpan balik skala/ripple di bawah 100 ms.
  2. Fokus/hover: terlihat, kontras AA.
  3. Memuat: skeleton lalu konten tanpa lompatan layout (CLS tetap di bawah ambang).
  4. Sukses: centang/angka berdetak; haptic di POS untuk bayar sukses dan tiket terkirim.
  5. Gagal: goyang singkat + pesan jelas; haptic error untuk PIN salah.
  6. Tambah ke keranjang: badge melompat.
  7. Toast/sheet: masuk dan keluar dengan easing token.
  8. `prefers-reduced-motion` (web) dan skala animasi sistem (Android) mematikan semua gerak non-esensial.
- Web: CSS transition dan `@starting-style`; `animejs` hanya di tempat yang sudah ada. Android: `AnimatedVisibility`, `animate*AsState`, `HapticFeedback` (Compose bawaan).
- Rujukan visual: layar Stitch PWA M1-M8, T1-T3 dan POS M1-M8, T1-T8, TV1.
- Exit: audit `/ui-consistency:verifying` per layar terhadap checklist ini, Lighthouse tidak turun, screenshot CI diperbarui.

Per layar, rencana UI dijalankan saat implementasi: `/ui-consistency:finding-patterns` lalu satu tugas per halaman dengan checklist-nya sendiri, diperiksa agen yang tidak menulis halaman itu.

## 8. Aksi Director (di luar engineering)

| Aksi | Memblokir |
|---|---|
| Ajukan D-U-N-S untuk AzureDevID, lalu daftar akun Play organisasi | W3 produksi |
| Konfirmasi masa retensi catatan keuangan/pajak dengan penasihat hukum | W3 `/hapus-akun` |
| Approve migrasi harga (`subscription_plans`) di PR | W4 `/harga` |
| Approve hapus bucket `mycaffe-*` setelah daftar isi ditunjukkan | Tidak memblokir |
| Amankan `cassy.id` + cek PDKI merek Cassy (kelas 9, 42) | Pindah domain nanti |

## 9. Risiko

1. D-U-N-S bisa makan beberapa minggu: rilis produksi Play mundur; track internal tetap jalan.
2. Batas paket yang baru ditegakkan bisa memblokir toko demo yang melebihi kuota: seed demo dan e2e dipindah ke Pro.
3. Domain sementara membangun otoritas SEO yang nanti dipindah: 301 per URL, bukan ke beranda.
4. Micro-interaction bisa menurunkan Performance di menu tamu: Lighthouse CI tetap required check.

## 10. Hasil (2026-11-26)

| Workstream | Status | PR |
|---|---|---|
| W1 Merek | Merged | backend #181 |
| W2 Gerbang owner POS | Merged. Printer dan layar antrean tetap khusus owner karena backend memakai `store.settings.manage`; staf lain hanya melihat tab printer | client #141 |
| W3 Play + hapus akun | Merged. Memperluas `tenant_clearance_requests` (grace 30 hari, worker anonimisasi tiap 15 menit, OTP email), `/hapus-akun`, tombol owner di POS, `android-release.yml` (AAB tanda tangan bila secret ada), `apps/android/docs/PlayStoreReadiness.md` | backend #183, client #143, #144 |
| W4 Harga + situs | Merged (harga disetujui Director). Migrasi 079, batas paket 402 `PLAN_LIMIT_REACHED`/`PLAN_FEATURE_UNAVAILABLE`/`SUBSCRIPTION_READ_ONLY`, 5 halaman pemasaran, Lighthouse `/` 0.99, `/fitur` 0.97, `/harga` 0.99 (A11y 1.00, CLS 0) | backend #182, client #142 |
| W5 Micro-interaction | Merged. Token motion 150/300 ms (mengikuti PRD v3 N10, bukan 120/220/360) di CSS dan `CassyMotionTokens.kt`; tekan tombol web, sheet naik, pop jumlah keranjang, goyang + haptic PIN salah, haptic per toast sukses/gagal di POS | client #145 |

Terbuka: D-U-N-S dan akun Play; konfirmasi upload key yang sudah ada di secret repo; masa retensi pajak; pengecualian HTTP LAN (`192.168.10.10`, `localhost`) di `network_security_config` prod sebelum menjawab Data Safety; trial baca-saja belum memblokir order QR tamu dan API perangkat; `/legal` dirender di klien; gambar OG 1200x630; sign-up mandiri untuk tombol "Coba 14 hari"; demo publik perlu deploy ulang agar migrasi 079 dan halaman baru tayang.
