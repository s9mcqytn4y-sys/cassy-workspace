# Competitor Research, SCAMPER Innovation, SWOT, dan Strategi Harga CFO (2026-2027)

Disusun dengan perspektif in-house brand agency dan CFO untuk **Cassy by AzureDevID**. Seluruh temuan kompetitor diverifikasi langsung terhadap situs publik dan catatan teknis per 2026-11-16.

---

## 1. Analisis Mendalam 5 Kompetitor

### 1.1 Perbandingan Positioning, Harga, & Budaya Produk

| Dimensi | AyaKasir (`ayakasir.petalytix.id`) | InterActive MyProfit (`interactive.co.id`) | InvoiceKami (`invoicekami.com`) | majoo (`majoo.id`) | Odoo Community / Enterprise (`odoo.com`) |
|---|---|---|---|---|---|
| **Positioning** | "ERP Ringan untuk UMKM Indonesia" | POS cloud + vendor hardware I-POS Surabaya | "POS Kasir Pintar Berbasis AI Paling Ramah UMKM" | Aplikasi wirausaha omnichannel super-lengkap (`45.000+` UMKM) | ERP modular open-source / SaaS per-user global |
| **Harga Resmi** | `Perintis` Gratis Selamanya; `Tumbuh` & `Mapan` (harga tidak dipajang publik di landing) | `Free Rp 0` (2 user), Basic `Rp 149rb`, Pro `Rp 249rb`, Ent `Rp 299rb`; **Add-on/device**: KDS `Rp 69rb`, Antrean TV `Rp 149rb`, Kitchen Print `Rp 69rb`, Complete Inv `Rp 199rb`, Kiosk `Rp 199rb` | Pay-As-You-Go Coin (`Rp 0/bln`, 25 coin awal): Starter `Rp 10rb`/70 coin (`~Rp 133/trx`), Bisnis `Rp 45rb`/400 coin (`Rp 100/trx`), Pro `Rp 80rb`/800 coin (`Rp 80/trx`), Ent `Rp 150rb`/1.700 coin (`~Rp 68/trx`), AI Analyst 15 coin | `Starter Rp 249rb` (2 terminal), `Advance Rp 499rb` (3 terminal), `Prime Rp 999rb` (5 terminal; KDS, denah meja & local server baru di Prime) | Community gratis (tanpa floor meja/IoT Box/accounting penuh); Enterprise Indonesia promo `~Rp 110rb-203rb/user/bln` (tahunan) |
| **Tone & Budaya** | Sangat akrab/komunitas (`"kak"`, `"abang"`, testimoni WhatsApp & Threads penuh emoji), direktori toko gratis `AyaNaon` | Korporat vendor B2B tradisional, fokus hardware terminal fisik + sertifikasi | Agresif pada ROI hemat biaya, fitur AI 1-klik, affiliate 15% seumur hidup | Campuran `"kamu/bisnismu"` di hero dengan dinding artikel SEO `"Anda"` yang kaku di footer | Formal teknis ERP global, kaku untuk kasir kafe jam sibuk |
| **Kelebihan Nyata** | Ringan di HP Android low-spec, offline sync, BOM, kedekatan komunitas | Ekosistem printer/kiosk matang, gratis pembuka kuat, PSE resmi | Nol biaya bulanan saat sepi, kalkulator hemat interaktif, template drag-and-drop WA | Brand trust tinggi, support 24 jam, modul lengkap | Ekosistem accounting & inventory ERP kelas menengah |
| **Kelemahan / Celah** | Terlalu mikro/warung untuk kafe menengah ke atas; harga tier berbayar kabur | **Pajak perangkat KDS/TV/dapur** + ketergantungan Android-only + white-label tidak transparan | **Mahal saat kafe ramai** (3.000 trx/bln = `Rp 204rb-300rb+` + cemas per klik); landing punya bug counter `0+`, `< 0 detik`, em-dash, AI-slop; tanpa kedalaman F&B KDS/meja | **Product bloat 40+ modul**, harga KDS/denah meja terkunci di `Rp 999rb/bln`, batasan terminal ketat | Community butuh dev Python/OCA; Enterprise mahal begitu kasir + barista + dapur punya akun sendiri |

---

## 2. Inovasi Kreatif via Metode SCAMPER (Timeless, Tanpa FOMO)

| Teknik SCAMPER | Yang Dilakukan Kompetitor | Inovasi Spesifik Cassy (Realistis di Atas Stack Saat Ini) |
|---|---|---|
| **S - Substitute** (Ganti) | InvoiceKami menagih koin per transaksi; InterActive mengenakan biaya add-on per layar KDS/TV; agator lain menahan dana gerai | Ganti model sewa layar & potongan transaksi menjadi **Hybrid PLG flat per outlet + 0% komisi BYOK Midtrans** (uang makan/minum 100% langsung masuk rekening gerai). |
| **C - Combine** (Gabungkan) | KDS, Antrean TV, QR Meja, dan Struk Email/WA sering dijual terpisah atau butuh aplikasi berbeda | Satukan **QR Meja + Split Bill per tautan (`/bagian/[token]`) + KDS Multi-Stasiun + Layar Antrean Web** dalam satu kontrak API Go & WebSocket tanpa add-on layar. |
| **A - Adapt** (Adaptasi) | InvoiceKami memakai kalkulator interaktif membandingkan biaya vs kompetitor; AyaKasir menyediakan simulator/tutorial langsung | Adaptasi **Kalkulator Transparansi Biaya Nyata** di landing `cassy.abbdullaziz.online` (membandingkan biaya 1 gerai + 1 KDS + 1 TV Antrean + 3.000 trx antara Cassy vs kompetitor tanpa klaim bintang palsu). |
| **M - Modify / Magnify** (Perbesar) | majoo memakai PIN kasir atau token email untuk approval void; kontrol LAN sering butuh teknisi saat DHCP IP printer berubah | Perbesar kendali pemilik via **Remote Approval PIN di ponsel (ADR-007)** terikat nominal persis + **Self-Diagnostic Jaringan LAN** (`store_network_nodes` + `print-agent` cache offline). |
| **P - Put to Another Use** (Alih Fungsi) | Struk digital hanya link statis atau gambar WhatsApp | Jadikan halaman struk `/r/[code]` (dipercepat cache Redis 8-karakter) dan `/legal/mitra` sebagai **bukti kepercayaan publik & jejak SHA-256 resmi** (meningkatkan skor review Midtrans & UU PDP). |
| **E - Eliminate** (Hilangkan) | Bloat 40+ modul majoo, iklan pop-up pinjaman/capital, memaksa tamu login/install app saat scan QR meja, counter animasi palsu (`0+`) | Hilangkan bloat non-F&B, pajak layar KDS/TV, login tamu saat pesan QR, serta nol AI-slop pada UI & copywriting. |
| **R - Reverse** (Balik) | Vendor mendesain menu QR penuh warna brand aplikasi kasir sehingga semua kafe terlihat seragam | Balik prioritas visual pada layar tamu: **Brand Gerai memimpin di depan (`store_cms_configs`)**, Cassy cukup menjadi lencana tenang di footer (dan hilang total pada paket White-Label `Rp 599rb`). |

---

## 3. Analisis SWOT Cassy by AzureDevID

### Strengths (Kekuatan Internal)
- Arsitektur teknis bersih & aman: Go 1.27 modular monolith, PostgreSQL 18 RLS dengan role non-owner `cassy_app`, uang integer `int64`, dan append-only audit/cash ledger.
- Kepatuhan hukum non-PJP Bank Indonesia lewat pemisahan ketat Lane 1 (AzureDevID SaaS) & Lane 2 (Midtrans BYOK gerai), plus legal audit SHA-256.
- Bebas biaya add-on layar (KDS & Queue TV berbasis browser/tablet) dan zero vendor lock-in hardware ESC/POS.

### Weaknesses (Kelemahan Saat Ini)
- Belum ada 3-5 kafe pilot berbayar aktif (`pos.abbdullaziz.online` masih staging lokal).
- Landing page `cassy.abbdullaziz.online` dan penegakan limit paket (`PM-E1`) belum tayang publik (sehingga review Midtrans Lane 1 sempat tertahan pada koreksi website).
- Kesenjangan dokumentasi endpoint (`227` route handler vs `180` path OpenAPI) dan penamaan cron/GHCR image warisan `mycaffe`.

### Opportunities (Peluang Pasar)
- Pemilik kafe modern & resto independen Indonesia jenuh dengan paket `Rp 999rb/bln` (majoo Prime) dan biaya add-on layar (InterActive `Rp 69rb-149rb`/device).
- Kenaikan adopsi QRIS (termasuk perluasan kebijakan MDR QRIS mikro BI) mendorong pesan meja mandiri tanpa tambah staf kasir.
- Celah segmen antara **AyaKasir** (mikro/warung) dan **Odoo/majoo Prime** (mahal/kompleks): segmen kafe & resto 1-10 gerai butuh rasa tenang, presisi angka, dan tampilan kelas butik.

### Threats (Ancaman)
- Perang paket gratis selamanya dari InterActive & AyaKasir membuat gerai sangat kecil enggan membayar dari hari pertama.
- Risiko kebergantungan pada pihak ketiga: persetujuan template Meta WhatsApp Cloud API (`PM-O4`) dan kelancaran review Midtrans per gerai saat onboarding BYOK.
- Kafe baru sering tidak sabar bila setup printer LAN atau onboarding Midtrans memakan waktu lebih dari 15 menit.

---

## 4. Strategi Harga CFO: Hybrid PLG + Uji Sensitivitas (`Â±20%`)

### 4.1 Desain Paket Resmi 2026-2027 (Semua Tanpa Add-On Layar KDS/TV & 0% Komisi Transaksi)

Tanpa tier gratis selamanya (FL-Q3). Satu-satunya pintu gratis adalah `trial_14d`. Tahunan = 10 x bulanan (FL-Q4). Starter dapat 1 stasiun KDS + 1 TV antrean, multi-stasiun tetap Pro (FL-Q5). Sumber kebenaran harga dan batas: tabel `subscription_plans` (migrasi backend 079), dibaca situs lewat `GET /api/v1/public/plans`.

| Paket | Harga Bulanan | Harga Tahunan (10 x bulanan, hemat 2 bln / ~17%) | Target & Batas Paket | Pemicu Upgrade Alami |
|---|---|---|---|---|
| **Uji Coba 14 Hari** (`trial_14d`) | `Rp 0` | | Sama dengan Starter, tanpa kartu kredit. Setelah 14 hari tanpa bayar: baca-saja (402 `SUBSCRIPTION_READ_ONLY`), data tidak dihapus | Hari ke-14 |
| **Starter UMKM** | `Rp 149.000` | `Rp 1.490.000` (`~Rp 124rb/bln`) | 1 outlet, 15 meja, 100 produk, 5 staf, 2 perangkat POS, 1 printer, **1 stasiun KDS + 1 TV antrean**, QR meja & split bill, BYOK Midtrans dinamis, ekspor laporan | Butuh KDS multi-stasiun, meja/printer lebih banyak, resep BOM, remote approval |
| **Pro Cafe & Resto** | `Rp 299.000` | `Rp 2.990.000` (`~Rp 249rb/bln`) | Semua fitur Starter tanpa batas meja/produk/staf/perangkat/printer + **KDS multi-stasiun**, **Remote Approval PIN**, Resep & HPP moving-average, multi-shift blind count | Butuh custom domain, hapus badge Cassy, konsolidasi 3+ cabang |
| **White-Label / Chain** | `Rp 599.000` | `Rp 5.990.000` (`~Rp 499rb/bln`) | Hapus lencana Cassy (`hide_powered_by_badge`), custom tema/domain penuh, multi-outlet terpusat, prioritas SLA | Negosiasi volume >10 outlet (Enterprise custom) |

### 4.2 Unit Economics & Sensitivitas Harga (`Â±20%`)

Asumsi baseline Single VPS Jakarta + Cloudflare R2/Tunnel + AWS SES pada kapasitas target 20-50 outlet aktif:
- **COGS Infrastruktur per outlet aktif**: estimasi `~Rp 20.000/bln` (rentang `Rp 15.000 - Rp 25.000/bln`).
- **Biaya Pembayaran SaaS (Midtrans Lane 1)**:
  - Bulanan via **QRIS (`0,7%`)**: `Rp 1.043` (Starter), `Rp 2.093` (Pro), `Rp 4.193` (White-Label).
  - Tahunan via **Virtual Account (`Rp 4.000 + PPN ~Rp 4.440` flat)**: ~`0,15%-0,30%` dari tagihan tahunan (`Rp 1,49 jt - Rp 5,99 jt`). Hindari pembayaran VA untuk paket bulanan `Rp 149rb` karena biaya flatnya menelan ~3% pendapatan!

| Paket | Harga -20% | Baseline | Harga +20% | Margin Kotor Baseline (stlh VPS Rp 25rb + MDR) | Keputusan CFO |
|---|---|---|---|---|---|
| **Uji Coba 14 Hari** | `Rp 0` | `Rp 0` | `Rp 0` | `-Rp 12.000` per pendaftar (setengah bulan COGS; berhenti di hari ke-14) | **Biaya akuisisi terbatas waktu**: kuota Starter berlaku, lalu baca-saja sampai bayar. Tidak ada subsidi berulang seperti tier gratis. |
| **Starter UMKM** | `Rp 119.200` | **`Rp 149.000`** | `Rp 178.800` | `Rp 122.957` (**82,5%**) | **Lock `Rp 149.000`**. Pada `-20%` (`Rp 119rb`), margin turun ke `Rp 93rb` tanpa menaikkan konversi karena sudah menantang InterActive Basic `Rp 149rb`. Arahkan pembayaran bulanan via QRIS. |
| **Pro Cafe & Resto** | `Rp 239.200` | **`Rp 299.000`** | `Rp 358.800` | `Rp 271.907` (**90,9%**) | **Engine profit utama**. Memberi fitur sekelas `majoo Prime (Rp 999rb)` + KDS di harga `30%`-nya. Uji kenaikan menuju `Rp 349rb` (`+17%`) baru setelah 20 outlet berbayar aktif. |
| **White-Label** | `Rp 479.200` | **`Rp 599.000`** | `Rp 718.800` | `Rp 569.807` (**95,1%**) | **Lock `Rp 599.000`**. Jangan beri diskon di luar skema tahunan (bayar 10 bulan untuk 12 bulan via VA). |

**Aturan Disiplin Diskon CFO:**
- Dilarang diskon seumur hidup tanpa batas waktu.
- Diskon maksimal hanyalah **tagihan tahunan (hemat 2 bulan = 16,7%)** atau program pilot **3-5 kafe pertama selama maksimal 3-6 bulan** dengan syarat feedback & izin studi kasus.
