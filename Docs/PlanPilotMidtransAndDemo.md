# Plan: Pilot Midtrans, Landing v1, dan Demo Split-Screen

**Tanggal**: 2026-11-17
**Status**: Sebagian digantikan oleh [PlanRevisiHaluanCassy.md](PlanRevisiHaluanCassy.md)
**Sumber**: Sesi grilling Q1 sampai Q12 (Claude, 2026-11-17)

Status aktif rilis dan bukti per pekerjaan dicatat di [Eksekusi rilis pilot Cassy](CassyPilotReleaseExecution.md#hambatan-dan-urutan-pilot). Item vendor pada Fase 0 menunggu konfirmasi Director. Demo split-screen, harga a la carte, Kredivo, dan landing 3D berada di luar gerbang pilot QRIS pada kandidat ini.

## Ringkasan Eksekutif

Blocker utama bukan kode, melainkan Business Review Midtrans akun `G357841497`. Urutan kerja: luruskan pengajuan Midtrans, kirim landing v1 yang memenuhi item review, stabilkan QRIS Lane 1 dan Lane 2, lalu pilot 1 sampai 3 gerai. Demo split-screen dan model harga a la carte berjalan paralel tanpa memblokir pengajuan. Landing 3D isometrik masuk v2.

## Keputusan Terkunci

| No | Keputusan | Catatan |
|---|---|---|
| Q1 | Prioritas: Midtrans approval, pilot, lalu landing 3D | Semua cabang lain bergantung pada pembayaran live |
| Q2 | URL resmi Midtrans: subdomain `abbdullaziz.online` (usulan `cassy.abbdullaziz.online`) | Wajib tampil "Cassy oleh AzureDevID", NIB, KBLI `62019`/`63122`, alamat, kontak. Fallback: domain brand bila ditolak |
| Q3 | Landing v1 di `CassyClient/apps/web`, route group `(marketing)` | Reuse tokens, legal, CI |
| Q4 | Payment flow: demo sandbox interaktif + ringkasan statis di halaman yang sama | Ringkasan statis dipakai untuk pengajuan |
| Q5 | QRIS statis: konfirmasi kasir manual, nomor referensi wajib, antrean "belum terverifikasi", rekonsiliasi tutup shift | Tanpa nominal unik |
| Q6 | Lane 1 tetap Core API QRIS | Tambah log error, status `payment_setup_failed`, regenerasi QR, polling status fallback |
| Q7 | Demo split-screen penuh (tamu, kasir, dapur), 2D dulu | Tidak memblokir pengajuan; event offline adalah simulasi, copy wajib jujur |
| Q8 | Demo di stack terpisah `pos.abbdullaziz.online` | Key sandbox, reset seed harian, rate limit per IP |
| Q9 | State hybrid: order/bayar asli via backend demo + realtime, event simulasi via `useReducer` state machine | Tanpa dependency baru; Zustand saat v2 3D |
| Q10 | Harga full a la carte | Migrasi breaking, perlu approval rencana migrasi |
| Q11 | Base Rp 99.000/bulan: kasir POS 1 perangkat, QR order meja, QRIS dinamis BYOK, QRIS statis, 1 printer, struk digital, laporan harian | Harga modul masih asumsi |
| Q12 | Keranjang demo berujung signup trial 14 hari asli dengan modul terpilih | Hardware: form minat. White-label: form kualifikasi + jadwal meeting |

## Fase 0: Tugas Director (Minggu 1)

- [ ] Kirim form koreksi Midtrans: ganti URL `geaniproduction.com/fotoflow` ke subdomain Cassy, unggah foto selfie, lampirkan URL payment flow.
- [ ] Balas email Wawa (Kredivo) 5 poin: URL, metode bayar (Core API langsung di web), alur transaksi, URL utama, CMS (Next.js custom, tanpa plugin).
- [ ] Siapkan DNS `cassy.abbdullaziz.online` di Cloudflare.
- [ ] Siapkan data NIB, alamat, dan kontak bisnis untuk footer.

## Fase 1: Landing v1 untuk Review Midtrans (Minggu 1 sampai 2)

Repo: `CassyClient`.

- `apps/web/src/app/(marketing)/`: `/` (pindahkan root page), `/harga`, `/alur-pembayaran`, `/kontak`.
- `/legal`: lengkapi S&K, kebijakan privasi (UU PDP), kebijakan refund.
- Footer identitas entitas di semua halaman marketing.
- `/alur-pembayaran`: langkah bernomor, screenshot asli alur sandbox, diagram tamu ke Cassy ke Midtrans ke webhook ke struk, penjelasan per kanal (QRIS dinamis, GoPay, ShopeePay, VA).
- SSR/static, metadata, JSON-LD, sitemap.
- Verifikasi: build, lint, E2E Playwright, Lighthouse, screenshot desktop dan mobile.

## Fase 2: Stabilitas QRIS (Minggu 2 sampai 3)

Repo: `CassyBackend`, `CassyClient`.

- Lane 1 (`internal/service/governance_service.go` `CreatePlatformSubscriptionInvoice`): jangan telan `chargeErr`; log terstruktur; status `payment_setup_failed`; endpoint regenerasi QR saat expired atau gagal; polling `GET /status` sebagai fallback webhook.
- Lane 2: audit alur yang sama di jalur tenant (`payment_initiate.go`, `midtrans_handler.go`).
- QRIS statis: field nomor referensi wajib, antrean "belum terverifikasi" di laporan shift, layar rekonsiliasi owner saat tutup shift.
- Test integrasi untuk setiap cabang: sukses, charge gagal, QR expired, webhook hilang, webhook ganda (idempotensi).

## Fase 3: Demo Split-Screen 2D (Minggu 3 sampai 5)

Repo: `CassyClient`, `Docker`.

- Stack demo: cron reset seed harian, rate limit per IP di `Docker/Nginx/NginxDemo.conf`, pastikan `MIDTRANS_IS_PRODUCTION=false`.
- Route `/demo`: tiga panel (tamu, kasir, dapur) memakai komponen asli; panel kasir dan dapur subscribe realtime.
- Director state machine (`useReducer`): scene QR order, internet putus (simulasi), multi-station print vs KDS, blind close shift, PIN lock.
- Keranjang fitur realtime; output Smart-Fit ke signup trial.
- Banner "Mode demo, tidak ada uang sungguhan" di setiap layar bayar.

## Fase 4: Model Harga A La Carte (Minggu 3 sampai 5, butuh approval)

Repo: `CassyBackend`.

- Desain migrasi: katalog modul, `store_entitlements`, perhitungan invoice di server (integer Rupiah), mapping plan lama ke base + modul.
- **Gate**: rencana migrasi ditunjukkan ke Director sebelum dieksekusi (migrasi breaking).
- Riset harga modul vs kompetitor sebelum angka final.
- Preset: Kedai Kopi, Resto Dine-in, Cloud Kitchen.

## Fase 5: Pilot (Setelah Midtrans Approve)

- 1 sampai 3 gerai, onboarding founder-led.
- Masking token `/r/*`, `/receipts/*`, dan `/bagian/*` sudah ada di konfigurasi Nginx Demo/Prod. Route `/r/*` terverifikasi pada access log container demo dengan token fixture. Ulangi smoke pada digest VPS pilot.
- Metrik: sukses bayar QRIS, waktu order ke dapur, selisih kas shift.

## Ditunda ke v2

- Landing isometrik 3D (R3F, GSAP, Zustand, aset Blender), kamera antar-scene.
- Snap/Payment Link untuk smart checkout multi-metode (VA, kartu, Kredivo).
- Dropship hardware.

## Belum Diputuskan

- Klien iOS tanpa bridge dan desktop native Windows/macOS. Rekomendasi: tolak untuk saat ini; pakai PWA installable + Android. Bertentangan dengan anti-bloat stack di `AGENTS.md`. Perlu sesi grilling terpisah.
- Audit UI/UX PWA dan Android, review brand, dan security review lapangan 1 sampai 10: jalankan setelah Fase 1, dengan bukti screenshot.
- Tuning backend dan cloud untuk konsumsi frontend.

## Bukti dan Verifikasi

Setiap fase ditutup dengan output build/test nyata dan screenshot (web via Playwright, Android via emulator). Klaim tanpa output dianggap belum selesai.

## Bukti terkini untuk Fase 2

Pada 3 Desember 2026, replay status provider bertanda tangan pada dua lane dengan satu merchant sandbox sudah terbukti. Pengiriman callback HTTPS dari provider, settlement, dan refund masih terbuka. Gunakan [checklist validasi sandbox](MidtransSandboxValidation.md) sebagai sumber status. Status historis Business Review belum diverifikasi ulang.
