# Brand Strategy, Guidelines, Copywriting, dan SEO/GEO: Cassy by AzureDevID

Dokumen ini menjadi sumber kebenaran tunggal identitas visual dan verbal **Cassy by AzureDevID**, menggantikan tema lama `Espresso` dan penyebutan produk `MyCaffe` di materi publik dan UI.

---

## 1. Brand Essence & Positioning

- **Arketipe Merek:** *The Dependable Sous-Chef & Ledger Keeper* (Tenang saat ramai, presisi soal angka, hangat bagi tamu).
- **Positioning Statement:** Bagi pemilik kafe dan restoran di Indonesia yang lelah menghadapi selisih kas, biaya add-on layar dapur, dan potongan transaksi tersembunyi, **Cassy by AzureDevID** adalah platform POS dan pemesanan meja QR yang menyatukan kasir, dapur, antrean, dan pembayaran langsung ke rekening gerai dalam satu harga jujur.
- **Culture Internal:** Anti-bloat, kejujuran angka (`int64`, zero fake counters), mengutamakan kejelasan di bawah tekanan jam makan siang, dan kepatuhan hukum sebagai fondasi kepercayaan.

---

## 2. Identitas Visual Resmi (Sumber: `packages/design-tokens/tokens.json`)

| Token | Nilai Hex Light | Nilai Hex Dark | Fungsi & Kontras WCAG 2.2 AA |
|---|---|---|---|
| `brandPrimary` (Pandan) | `#1F5F52` | `#5FB8A2` | CTA utama Cassy, tombol aksi kasir, header backoffice (`>= 7.4:1` dgn putih) |
| `brandAccent` (Kunyit) | `#E9A23B` | `#F2B65A` | Sorotan aktif, penanda fokus, badge promo (`>= 7.6:1` dgn Tinta) |
| `bgCanvas` (Putih Tulang) | `#F7F5F0` | `#0F1513` | Latar hangat ramah mata kasir sepanjang shift |
| `bgSurface` | `#FFFFFF` | `#18211E` | Kartu menu, panel checkout, struk digital |
| `textPrimary` (Tinta) | `#17211E` | `#ECEFEA` | Teks utama (`15.14:1` pada canvas, `16.50:1` pada surface) |
| `guestPrimary` | `#17211E` | `#ECEFEA` | Fallback netral tombol bayar tamu bila gerai belum atur warna |
| `okFg / okBg` | `#1E6B34` / `#E3F2E6` | `#7FD493` / `#16301F` | Status Lunas / Pesanan Siap (`6.55:1` / `9.21:1`) |
| `warnFg / warnBg` | `#8A5300` / `#FDF0D8` | `#F7C66B` / `#352710` | Status Menunggu / Sedang Disiapkan |
| `errFg / errBg` | `#B3261E` / `#FBE7E5` | `#FF8A80` / `#3A1714` | Status Gagal / Dibatalkan / Void |
| `azureDevIdCorporate` | `#0A4DA2` (Cyan `#00AEEF`) | `#07111F` | Portal Superadmin, invoice SaaS AzureDevID, halaman `/legal/mitra` |

**Tipografi & Angka:**
- **Brand Display:** `Bricolage Grotesque` (600, 700, 800) untuk wordmark & judul merek.
- **UI Produk & Struk:** `Plus Jakarta Sans` (400, 500, 600, 700) dengan wajib `font-variant-numeric: tabular-nums` untuk seluruh nominal (`Rp 28.000`), antrean (`A-014`), dan timer KDS (`04:12`).
- **Teknis / Hash / IP LAN:** `JetBrains Mono` (500).

---

## 3. Slogan, Tone of Voice, & Copywriting Anti-Slop

### Kandidat Slogan Resmi (Pilih 1 Utama per Kanal)
1. **Utama (Produk):** **"Kasir Rapi, Dapur Cekatan, Uang Langsung ke Gerai."**
2. **Alternatif Fungsional (POS & Owner):** **"Satu Harga untuk Kasir, Meja QR, dan Dapur."**
3. **Tagline Korporat Footer:** **"Cassy oleh AzureDevID"** / **"Ditenagai Cassy"**.

### Tone of Voice Matrix
- **Suara Bahasa Indonesia:** Sopan, singkat, kata kerja di depan, angka persis tanpa lebay. Bahasa Inggris (`en-US`) sejajar dan sama ringkasnya untuk tamu turis.
- **Aturan Anti-Slop:** Dilarang keras memakai emoji, tanda hubung em dash (`U+2014`), kata kosong (*"solusi revolusioner"*, *"di era digital"*, *"nikmati kemudahan"*), dan angka testimoni/counter palsu (`0+` atau tanpa bukti).

| Konteks | Tulis Seperti Ini (Benar) | Hindari (AI Slop / Kaku) |
|---|---|---|
| **Hero Landing** | "Kasir F&B dan pesan meja QR tanpa biaya tambahan per layar. Pembayaran QRIS langsung masuk ke akun Midtrans gerai Anda." | "Revolusi kuliner di era digital! Nikmati sistem POS serba otomatis tercanggih untuk bisnis impian Anda." |
| **Error Jaringan** | "Koneksi terputus. Kami coba sambung ulang otomatis." | "Ups! Terjadi kesalahan teknis yang tidak terduga pada sistem." |
| **Konfirmasi Bayar** | "Pesanan masuk dapur. Estimasi siap pukul 14.20." | "Selamat! Pesanan Anda telah berhasil diproses dengan sukses!" |
| **Maintenance** | "Sedang ada pemeliharaan singkat. Pesanan yang sudah dibayar tetap diproses gerai." | "Mohon maaf atas ketidaknyamanannya, server sedang dalam perbaikan." |
| **Pricing CTA** | "Mulai Gratis 1 Outlet" / "Lihat Simulasi Hemat" | "Daftar Sekarang Juga dan Raih Sukses Anda!!!" |

---

## 4. Strategi Digital Marketing, SEO, & GEO (AI Search Readiness)

Agar Cassy mudah ditemukan pemilik kafe di Google Indonesia maupun mesin pencari AI (ChatGPT Search, Perplexity, Gemini, Claude) tanpa mengulang wall-of-text SEO seperti kompetitor:

### 4.1 Arsitektur Halaman Publik (SEO + GEO Clean)
- **Domain Demo / Live PWA Saat Ini:** `pos.abbdullaziz.online` (live demo PWA/API).
- **Domain Produksi Target (Saat Pilot Berbayar):** `cassy.id` & `api.cassy.id`.
- **Halaman Publik yang Diindeks (`sitemap.xml`):** `/` (instruksi pindai QR meja), `/legal`, `/legal/mitra`.
- **Wajib `noindex` (`robots`):** Rute operasional gerai dan struk tamu (`/order/*`, `/r/*`, `/receipts/*`, `/bagian/*`) tidak boleh masuk `sitemap.xml` maupun terindeks mesin pencari demi privasi tamu dan UU PDP.

### 4.2 Taktik GEO (Generative Engine Optimization)
1. **Entitas & Fakta Terverifikasi JSON-LD:** Sertakan `SoftwareApplication`, `Organization` (`AzureDevID`, KBLI `62019`/`63122`), `Offer` (nominal IDR eksplisit `0`), dan `FAQPage` menjawab pertanyaan nyata seputar pemesanan QR meja dan validasi server.
2. **Paragraf Jawaban Langsung 40-60 Kata:** Setiap bagian ringkas dan faktual tanpa keyword stuffing.
3. **Bukti Nyata:** Arahkan ke halaman legal resmi dan alur demo gerai aktif.
