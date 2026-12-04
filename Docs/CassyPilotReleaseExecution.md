# Eksekusi rilis pilot Cassy

Status gate terkini dan SHA kandidat dirangkum di [PilotGateStatus.md](PilotGateStatus.md). Bagian bertanggal sebelumnya di bawah tetap disimpan sebagai riwayat bukti.

3 Desember 2026 WIB. Cakupan kerja meliputi backend, Docker demo, landing, QR meja, dan Cassy POS Android. Cassy Manager, DUNS, beta Play, dan akun developer di luar lingkup.

| Urutan | Pekerjaan | Bukti penerimaan |
|---|---|---|
| 1 | Verifikasi log CI dan perbaiki cacat yang dapat dilokalisasi | Penyebab, perubahan, dan hasil pemeriksaan tercatat per repositori |
| 2 | Perbaiki landing mobile, validasi QR meja, dan cek operasi F&B | Landing 390×844 tanpa scroll dalam konfigurasi standar, QR terbaca dan membuka menu aktif, skenario dari meja ke struk dan tutup shift mempunyai status verifikasi |
| 3 | Verifikasi backend dan rebuild Docker demo dari source terkini | Migrasi, API, PWA, dan endpoint health lulus. Image dan layanan demo dapat ditelusuri |
| 4 | Perbaiki regresi UI Android dan periksa persyaratan Play | Unit test, lint, AAB produksi, audit Play, dan bukti layar tanpa ADB dengan hasil eksplisit |
| 5 | Review akhir dan perbarui checklist | Bukti dipisahkan per target dan hambatan rilis tersisa tercatat |

## Hambatan dan urutan pilot

| Prioritas | Status | Syarat penutupan |
|---|---|---|
| P0. Kandidat yang dapat dirilis | Terbuka. Bukti lokal dan check GitHub merujuk ke SHA berbeda. Branch client lokal juga belum membawa workflow Live E2E yang terlihat di `main` | Sinkronkan kandidat dengan `main` melalui PR, jalankan semua required checks dan catat SHA serta digest yang sama saat smoke test |
| P0. QRIS dan BYOK produksi | Replay dua jalur dengan satu merchant sandbox selesai. Bukti callback HTTPS asli, secret API/verifier terpisah, status settlement/expiry/refund, replay terlambat, dan pemisahan merchant masih terbuka | Gunakan checklist sandbox, catat status provider dan ledger di environment uji, lalu verifikasi merchant produksi siap. SOP rotasi invoice sudah ditulis, tetapi worker belum mengikat invoice platform ke merchant lama pada rotasi dalam environment yang sama |
| P0. Kapasitas menu saat ramai | Web Live E2E `main` gagal saat memanggil skrip tanpa `LOAD_MODE`. Default historis menjalankan profil kapasitas 100/250 VU pada langkah PWA-08 untuk 50 tamu. Checkout lokal memakai default `cafe`, yang lulus pada host idle. Nightly Docker yang hijau melewati k6 | Jalankan kembali required check setelah Docker dan client merujuk SHA yang memuat perbaikan. Profil kapasitas menu `pilot` dipicu eksplisit dan memakai ambang yang sama. Ukur cache hit, 429, dan beban upstream sebelum menyesuaikan throttle |
| P0. Pemulihan dan konsistensi operasi | Belum ada bukti kandidat untuk order stress 20× idempotency, gangguan Toxiproxy, dan restore R2 terenkripsi | Jalankan di stack uji terisolasi. Verifikasi satu order per idempotency key, ledger tetap konsisten setelah reconnect, dan catat RPO/RTO aktual serta `RESULT PASS` untuk restore |
| P0. Uji satu shift F&B nyata | QR, menu, dan kuotasi live sudah terbukti. Alur order sampai KDS/struk, printer perangkat, offline cash, refund, dan rekonsiliasi tutup shift belum dibuktikan di lapangan | Jalankan satu shift pilot dengan kasus di [HardwareTestCases](Reports/HardwareTestCases.md) dan [kasus Android](../DemoDebug/Screenshots/Android/AndroidAuditTestCases.md). Cocokkan harga server, tiket dapur, metode bayar, dan kas tanpa order atau pembayaran ganda |
| P1. Onboarding dan kuota paket | Backend memiliki tes penegakan kuota dan pairing satu kali. Alur masuk ke POS, batas paket, dan upgrade dari perangkat belum terbukti pada gerai pilot | Uji pemilik gerai menyiapkan toko, memasangkan kasir, mencapai batas paket, dan melanjutkan setelah perubahan paket. Pastikan pesan `PLAN_LIMIT_REACHED` memberi langkah yang bisa diikuti operator |
| P1. Distribusi Google Play | AAB lokal lolos validasi dan alignment 16 KB. Signing, endpoint `api.cassy.id`, App Access, deklarasi data, dan bukti perangkat masih terbuka | Siapkan API DNS/TLS, uji pairing reviewer, verifikasi kebijakan privasi dan alur penghapusan akun, tanda tangani bundle, dan jalankan kasus visual pada build kandidat. DUNS, beta dan akun developer di luar cakupan |
| P1. Ketergantungan vendor | Persetujuan Business Review Midtrans, data footer, dan kebutuhan tindak lanjut Kredivo belum terkonfirmasi pada dokumen historis | Director konfirmasi status Business Review dan identitas bisnis. Kredivo di luar syarat pilot QRIS selama kanal itu tidak diaktifkan |

### Status CI lintas repo

- **Client Android.** Screenshot showcase dipindah ke `workflow_dispatch` pada checkout. Branch protection `main` mewajibkan `Build, Lint & Unit Tests (JDK 17)` dan `Emulator vs Docker Test Stack`, sedangkan showcase bukan required check. Run showcase `main` lulus dalam sekitar enam menit. Run branch sebelumnya gagal pada assertion Compose. PR Dependabot #147 gagal sebelum emulator karena CameraX `1.7.0` meminta AGP minimal `8.9.1` sedangkan proyek memakai `8.7.3`. Pisahkan bump CameraX dari grup dan migrasikan toolchain lewat perubahan tersendiri. [Showcase lulus](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/46907990383) · [Showcase gagal](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/46220131539) · [PR #147](https://github.com/s9mcqytn4y-sys/cassy-client/pull/147).
- **Client Web.** PR Dependabot #148 gagal mencari executable browser karena image Playwright mengikuti pin terpisah dari dependency. Checkout sekarang memilih tag image dari versi paket yang benar-benar terpasang melalui lockfile. Kegagalan NAT pada Live E2E terpisah. [PR #148](https://github.com/s9mcqytn4y-sys/cassy-client/pull/148) · [Web Live E2E `main`](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/46491301047).
- **Backend.** Branch fitur lulus pada `b90ad42`. PR Dependabot #192 masih gagal pada gitleaks rule `jwt` atas fixture lama di `security_negative_test.go`, sedangkan integrasi PostgreSQL lulus. Tinjau sinkronisasi perbaikan fixture dan pengecualian sempit yang sudah ada sebelum menjalankan ulang PR ini. [PR #192](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/192).
- **Docker.** Kegagalan setup karena tag action Trivy `0.30.0` tidak dapat di-resolve sudah diperbaiki oleh pin SHA pada commit `480843d`. Nightly `main` hanya memberi bukti Trivy untuk run tersebut karena benchmark k6 dipicu manual. [Branch Docker](https://github.com/s9mcqytn4y-sys/cassy-docker/actions/runs/46490770308) · [Nightly Docker](https://github.com/s9mcqytn4y-sys/cassy-docker/actions/runs/46919898840).
- **Lokal.** `gofmt`, `go vet`, `govulncheck`, verifikasi token, typecheck, 19 unit test Web, serta audit dependency Web lulus. Lima konfigurasi Compose lulus validasi struktur memakai fixture CI dengan `--no-env-resolution`. Syntax init PostgreSQL dan tes aturan Prometheus lulus.
- **Perbaikan tes Web.** Tes ilustrasi mengacu ke aset yang dipakai sekarang, tes antrean memeriksa panel nomor terbaru dan daftar siap secara terpisah, dan Axe pada keranjang menunggu opacity dialog mencapai `1`. Rerun Playwright pada image demo terisolasi mencatat 131 lulus, 0 gagal, dan 9 dilewati karena kondisi capture, Live API, dan keyboard khusus Chromium. Tes antrean dan kontras masing-masing lulus pada tiga pengulangan per browser tanpa retry. `actionlint` lulus untuk dua workflow yang berubah, dan tag image Playwright `1.65.0` serta `1.65.1` ditemukan di registry.
- **Bukti historis.** OPS-04, uji NAT 50 VU, Lighthouse, dan restore lokal pernah lulus di simulasi. Bukti itu tetap berlaku untuk build dan profil tersebut. Uji fisik dan restore pada VPS kandidat masih terbuka. [Plan operasi F&B dan PWA](PRD/PrdOpsAndPwaClose.md).

### Fokus produk

- Pilotkan satu gerai dine-in dengan alur QR meja, POS, dapur, struk, dan tutup shift. Catat waktu setup gerai, persentase pembayaran berhasil, waktu order ke dapur, selisih shift, dan jumlah intervensi staf. Bukti ini dipakai untuk memutuskan perluasan gerai.
- Jadikan BYOK mudah dipahami saat onboarding. Pisahkan status `kredensial tersimpan`, `kredensial berhasil divalidasi`, dan `notifikasi pembayaran terverifikasi`. Saat transaksi pending, tampilkan siapa yang perlu bertindak dan status terakhir setelah rekonsiliasi agar kasir punya langkah yang jelas.
- Prioritaskan alur tengah jam sibuk. Uji promo/menu berubah, QR meja yang lupa ditutup, pembayaran pending saat kasir berganti, printer offline, dan order masuk ulang setelah internet pulih. Ringkasan dashboard baru, demo split-screen, paket modular, serta 3D bisa menunggu data pilot.

## Operasional dan rotasi Midtrans

Pertahankan konfigurasi merchant lama sampai invoice platform terbuka selesai. Saat rotasi, hentikan penerbitan invoice baru, cocokkan invoice yang masih pending dengan hasil GET Status dari akun awal, lalu aktifkan merchant baru setelah daftar pending untuk akun lama kosong. Jika ada invoice lama yang masih perlu ditangani, eskalasikan ke operasional dengan identitas akun awal. Invoice platform saat ini menyimpan environment. Penegakan otomatis merchant historis untuk invoice platform masih terbuka.

## Pilot dine-in di development

- [x] Simpan kredensial BYOK, uji koneksi API, dan catat penerimaan callback sebagai tiga bukti berbeda. Migrasi 086 menambah dua timestamp tanpa mengisi ulang bukti konfigurasi lama. Mengganti Server Key membatalkan bukti koneksi dan callback. Mengganti Signature Secret Key membatalkan bukti callback. Uji koneksi hanya membuktikan autentikasi Server Key pada Core API. Callback diuji terhadap transaksi BYOK dengan merchant dan environment yang sesuai, kemudian tersimpan bersama pemrosesan pembayaran.
- [x] Kasir melihat waktu terakhir cek status pesanan, kegagalan pembaruan, dan tindakan untuk pending, gagal, atau QR kedaluwarsa. Tombol `Cek status` membaca status Cassy. Jika pelanggan sudah terdebit, kasir menunggu konfirmasi atau eskalasi sebelum meminta pembayaran ulang.
- [x] Jalankan [MeasureDineInPilot.py](../Docker/Test/MeasureDineInPilot.py) pada `DockerComposeTest.yml` dengan fixture `e2e-kasir`, image lokal, dan stub Midtrans. Pengukuran dimulai sebelum login fixture, mencakup setup BYOK serta pembukaan shift, lalu membuat pesanan dari meja QR. Run ini tidak mengukur pemasangan APK, latihan operator, atau waktu jaringan merchant nyata.
- [x] Buktikan ketahanan lokal. Pada 20 pengiriman checkout melalui HTTP, hasilnya satu order baru, sembilan replay, dan sepuluh respons 429 sesuai batas sesi. Toxiproxy menyuntikkan latensi dan reset koneksi. `expected_cash` pada shift uji tetap Rp100.000 sebelum dan sesudah gangguan. Dump fixture terenkripsi GPG dipulihkan dalam 13,52 detik, checksum hasil dekripsi cocok, 86 migrasi terbaca, dan RLS masih membatasi `cassy_app` ke tenant aktif. Drill ini memakai berkas lokal. Upload, retensi, dan restore R2 tetap memerlukan bukti lingkungan tersebut.
- [x] Lulus profil menu untuk 50 tamu di satu NAT pada host lokal tanpa build atau suite paralel. Katalog dan CMS merespons 1.000 kali, nol error dan nol 429, dengan p95 20,17 ms. Pada run yang bersamaan dengan build dan tes, p95 mencapai 1,14 detik dengan volume sama. Catat kondisi host saat membandingkan hasil.
- [x] Lulus profil kuotasi 100/250 VU pada host lokal tanpa build atau suite paralel. p95 6,44 ms dengan nol error dari 6.560 request kuotasi. Checkout tetap menghasilkan satu order baru, sembilan replay, dan sepuluh respons throttle dari 20 request satu sesi.
- [ ] Lulus profil kapasitas penuh menu `pilot`. Run lokal tanpa build paralel mencatat 7.495 respons 429 dari 9.716 request pada satu IP. Rata-rata 95,9 request/detik melampaui `menu_limit` sebesar 20 request/detik per IP dengan burst sementara. Pertahankan throttle saat ini sampai kapasitas per gerai dan distribusi sumber traffic diuji.
- [x] Verifikasi kandidat lokal setelah migrasi 086. Backend mencatat 22 paket tes lulus dengan race detector dan 4 paket tanpa tes. Rerun terfokus menguji ulang BYOK, guest order, pairing/kuota, KDS, dan tutup shift. Android `testDevDebugUnitTest`, `assembleDevDebug`, dan `lintDevDebug` lulus dengan 217 tes JVM, nol gagal dan nol dilewati.
- [ ] Buktikan hasil pada perangkat dan jam sibuk satu gerai. Jalankan kasus `AND-15` sampai `AND-18` tanpa ADB, lampirkan screenshot dan kasus cetak di [folder bukti Android](../DemoDebug/Screenshots/Android/AndroidAuditTestCases.md). Catat intervensi operator nyata per jenis tindakan.

| Ukuran | Simulasi lokal | Cara membuktikan di gerai |
|---|---|---|
| Setup sampai pesanan pertama | 3,844 detik, dari login fixture sampai pesanan pertama diterima | Mulai dari pemasangan dan pairing POS, catat waktu pertama QR meja menghasilkan order yang diterima |
| Pesanan sampai terlihat di dapur | 1,047 / 2,078 / 0,359 detik | Catat waktu penerimaan order dan kemunculan tiket pada KDS, lalu hitung median dan p95 dari sampel shift |
| Pembayaran berhasil | 3/3, dua tunai dan satu QRIS stub | Gunakan transaksi terminal sebagai denominator dan catat pending yang belum selesai di waktu tutup shift secara terpisah |
| Intervensi staf | Satu cek status terjadwal pada skenario QRIS, tanpa operator fisik | Catat cek manual, percobaan pembayaran ulang, handoff ke supervisor, dan intervensi printer/offline |
| Selisih kas tutup shift | Rp0. Modal Rp100.000 + penjualan tunai Rp73.920 = kas tercatat dan terhitung Rp173.920 | Cocokkan kas fisik dengan modal, penjualan tunai, dan gerakan laci. Tulis alasan serta approval jika ada selisih |

Prioritas paket untuk validasi lapangan adalah POS, QR meja, KDS, pembayaran, struk, dan tutup shift. Simulasi mendukung irisan tersebut sebagai kandidat paket dasar. Paket harga, demo split-screen, dan feature flag tambahan menunggu bukti permintaan gerai. Dahulukan fitur baru yang mengurangi intervensi staf berulang dan bisa diuji dengan metric shift yang sama.

### Mengulang simulasi lokal

Jalankan dari root workspace dengan nama proyek Compose yang masih kosong. Stack test memublikasikan port di loopback dan memakai database fixture.

```powershell
docker build -f CassyBackend/deploy/docker/Dockerfile -t cassy-api:local-byok-pilot CassyBackend
$env:CASSY_API_IMAGE = 'cassy-api:local-byok-pilot'
$env:CASSY_BACKEND_DIR = (Resolve-Path CassyBackend).Path
docker compose -p cassy-byok-pilot -f Docker/Core/DockerComposeTest.yml up -d --wait
python Docker/Test/MeasureDineInPilot.py
```

## Data Safety dan akses reviewer Play

- Draf deklarasi mencakup alamat email dan ID akun staf, nama pelanggan jika dicatat, riwayat pembelian termasuk transaksi tunai offline saat tersinkron, dan foto katalog opsional yang dikirim untuk unggah. Tinjau klasifikasi pengiriman data ke perangkat printer yang dipilih gerai.
- Kamera pairing dan pencarian lokal diperiksa secara statis. Pengiriman ke kalender dan ekspor dokumen dipicu pengguna.
- Siapkan gerai review terisolasi dengan pairing yang dapat diulang, kredensial reviewer, dan langkah untuk mencapai POS setelah login. Simpan kredensial hanya di kanal App Access.
- Konfirmasikan kebijakan privasi publik menyebut Cassy atau AzureDevID dan telusuri apakah build memberi jalan membuat akun. Jika tersedia, verifikasi permintaan penghapusan dari aplikasi dan URL publik beserta aturan retensi.
- Pisahkan QRIS untuk pesanan barang fisik dari penjualan langganan SaaS. Rilis POS tidak memiliki layar pembelian langganan Lane 1. Jika fitur itu ditambahkan ke Android, evaluasi kebijakan Google Play Payments dan deklarasi fitur keuangan sebelum implementasi. Lihat [kebijakan Payments](https://support.google.com/googleplay/android-developer/answer/9858738) dan [panduan App Access](https://support.google.com/googleplay/android-developer/answer/15748846).

## Ketentuan operasi pilot

1. Buka shift demo dan konfirmasi jam operasional sebelum menguji pembayaran tamu. QR tetap harus membuka katalog saat toko tutup dengan alasan penutupan yang jelas.
2. Buat pesanan dengan harga dari server. Bandingkan keranjang, nominal saat bayar, tiket KDS, dan struk. Jalankan status pending dan terminal dengan fixture sebelum memakai provider.
3. Putus dan sambungkan kembali jaringan dari perangkat uji. Pastikan order tunai offline tersinkron sekali, KDS pulih, dan struk dapat dicetak ulang tanpa membuat pembayaran kedua.
4. Cocokkan total shift dengan metode bayar sebelum penutupan. Catat selisih, status pembayaran belum selesai, dan tindakan kasir.

## Bukti eksekusi 3 Desember 2026 WIB

- Dua run GitHub Actions terakhir pada branch backend `feat/qa-security-ci-gates` lulus di `b90ad42`. Akar kegagalan sebelumnya adalah fixture struk WhatsApp yang mengosongkan `store_feature_flags.updated_by` dan aksi audit sesi meja/POS yang belum diizinkan constraint. Commit yang sudah ada mengisi metadata fixture dan menambahkan tindakan audit melalui migrasi 083. [Run gagal](https://github.com/s9mcqytn4y-sys/cassy-backend/actions/runs/46490690447) dan [run lulus](https://github.com/s9mcqytn4y-sys/cassy-backend/actions/runs/46492068701).
- QR M-01 didekode dengan ZXing dan tujuan HTTPS cocok dengan URL demo. Resolver lokal dan publik mengembalikan HTTP 200 untuk M-01 setelah rebuild backend dan restart Nginx. Pemesanan ditutup sesuai jadwal dengan status `outside_operating_hours`.
- API Docker demo memakai image `566b4a9db263` dan healthy. Sebelum rebuild, versi aktif memakai kolom `service_requests.resolved_at` yang tidak ada. Checkout terbaru memakai `done_at`. Tunnel kembali healthy setelah restart.
- Chromium dan WebKit di domain publik sama-sama melaporkan ukuran dokumen landing 390×844, pergantian ID/EN berjalan, QR membuka M-01, dan manifest menyertakan ikon 192 serta 512 piksel. Lihat [landing](../DemoDebug/Screenshots/Pwa/ReleaseCandidate20261203/LandingMobile.png) dan [katalog M-01](../DemoDebug/Screenshots/Pwa/ReleaseCandidate20261203/QrMejaM01.png).
- Web Docker demo aktif pada image `3e4881d324e6`. Pemeriksaan image tidak menemukan file `.env*` di `/app`. Sepuluh tes Playwright lulus pada Chromium dan WebKit, termasuk nama aksesibel menu, tombol Kembali pada dialog, dan checkout 320 px. Setelah restart Nginx, landing, katalog M-01, dan readiness API publik merespons HTTP 200. Axe Chromium pada landing dan katalog publik melaporkan nol temuan untuk set aturan WCAG yang dijalankan, termasuk pemeriksaan label yang sebelumnya gagal pada delapan elemen katalog.
- Pemetaan signature secret pada Compose produksi dan mode sandbox pada override Demo VPS lulus dengan nilai fixture. Pengujian startup menolak platform yang masih memakai mode atau key sandbox di konfigurasi produksi.
- APK staging `1.0.0-staging` dengan target API 36 selesai dibangun. Verifikasi signature APK v2, ZIP alignment 16 KB, dan pemeriksaan delapan library native 64-bit lulus. Upload key produksi belum tersedia dan endpoint `api.cassy.id` belum bisa diverifikasi dari host.
- APK dev/debug dan staging/debug dibangun dari checkout terbaru. JVM Android melaporkan 217 tes, nol gagal, dan nol dilewati. Perangkat belum menjalankan kasus screenshot baru. [Kasus uji Android](../DemoDebug/Screenshots/Android/AndroidAuditTestCases.md).
- Pengujian ulang backend penuh menjalankan 85 migrasi dan fixture. Paket handler mencapai batas waktu standar 10 menit. Pada log timeout, subtest refund aktif selama satu detik. Rerun yang lebih terfokus dipakai untuk membedakan masalah fungsi dari batas waktu paket.
- Rerun PostgreSQL 18 terisolasi dengan race detector lulus untuk governance, QR ordering, siklus shift, dan void/refund/stok. Fixture refund EDC diperbaiki agar memiliki shift sendiri dan membersihkannya setelah tes. Aturan pembayaran yang mewajibkan shift aktif tetap berlaku. Tes rekonsiliasi dan refund gateway juga lulus pada run terfokus sebelumnya.
- Pemeriksaan ulang ketika gerai buka mengonfirmasi QR M-01 mengaktifkan pemesanan. PWA mendapat kuotasi server HTTP 200 sebesar Rp23.100 untuk pilihan uji. Pengujian berhenti di keranjang dan tidak mengirim pesanan atau pembayaran. Lihat [bukti kuotasi](../DemoDebug/Screenshots/Pwa/ReleaseCandidate20261203/QrMejaM01Kuotasi.png).
- AAB produksi dibangun dengan R8 dan resource shrinking. Bundletool memvalidasi struktur, target API 36, dan `PAGE_ALIGNMENT_16K`. Seluruh delapan library native 64-bit memiliki alignment ELF 16 KB. Bundle masih unsigned dan DNS `api.cassy.id` belum resolve dari host. [AAB produksi](../CassyClient/apps/android/app/build/outputs/bundle/prodRelease/app-prod-release.aab).
- Paket handler backend lengkap lulus dengan race detector pada PostgreSQL 18 terisolasi setelah perbaikan fixture EDC. Durasi paket 77,022 detik pada run ulang.
- Suite backend lengkap selesai setelah 85 migrasi. Seluruh 26 paket tercatat, dengan 22 paket tes lulus dan 4 paket tanpa tes. `lintProdRelease` Android selesai dengan 0 error dan 128 warning. Review lanjutan mencakup deklarasi transfer data perangkat Android 12+ dan cakupan CA edge yang dikonfigurasi. Kode saat ini masih memvalidasi rantai sertifikat melalui trust manager sistem atau trust manager CA edge.
- Screenshot Android baru masih memerlukan perangkat uji yang aktif. Inventaris desktop belum menemukan sesi Android. Kedua emulator yang terpasang dikonfigurasi untuk RAM 2.048 MiB, sedangkan host memiliki sekitar 1.667 MiB RAM tersedia saat pemeriksaan.


## Pembaruan gate pilot 4 Desember 2026 WIB

Bagian ini memperbarui status historis di atas. Hasil fixture dan provider dipisahkan.

| Gate | Bukti terbaru dan batas |
|---|---|
| Satu akun Midtrans sandbox | Director menutup kebutuhan merchant sandbox kedua. Satu akun digunakan pada kedua lane; bukan bukti isolasi dua akun provider. |
| Callback dan settlement provider | QRIS Rp39.270 dibuat melalui POS, dibayar simulator resmi, GET Status `settlement`, webhook HTTPS HTTP 200, Cassy `paid`. API immutable SHA `9a679a5`. [Rincian](MidtransSandboxValidation.md#bukti-provider-satu-akun-sandbox-4-desember-2026-wib). |
| Refund provider | Permintaan direct refund ditolak kode 414 karena saldo merchant sandbox tidak cukup. Ledger tetap paid dan refunded_amount 0. Gate keberhasilan refund masih terbuka. |
| Kredensial invoice historis | Snapshot terenkripsi per invoice pada migrasi 087; charge/retry/status/webhook memakai gateway asli. Tes rotasi dan CI PR backend #193 lulus. Invoice lama tanpa snapshot gagal tertutup. Rotasi dua akun provider tidak dijalankan. |
| Restore R2 | Backup nyata demo `hourly/backup_cassy_demo_20261203_174016Z.dump.gpg` berhasil diunggah, diunduh, didekripsi, dan direstore. Upgrade 85 ke 87 migrasi; 2 store, 15 order, 11 payment, 3 audit; durasi 59 detik. Role cassy_app NOBYPASSRLS, RLS orders/payments aktif dan tenant kosong tidak melihat order. Sumber demo lokal, bukan produksi. Jadwal backup/RPO belum diverifikasi. |
| Backend | PR #193 merged ke `9a679a5`; PR #194 perbaikan rounds null merged ke `4917f270b5bdd20f38c1d00bc94cebdcfd8ba38e`. Suite penuh lokal PostgreSQL 18: 650 test/subtest lulus tanpa skip. Regresi tab kosong dan CI PR #194 lulus. |
| Docker | PR #20 merged ke `e0470abe59a4fee3c7994c23bd9a3d964ac65854`. Throttle tetap aktif, menu default cafe50; replay setelah 601 detik membuktikan jendela order 10 menit. Bukti ringkasan k6 wajib ada dan berisi metrics agar job lulus. |
| Android CI | Build/lint/unit kandidat `f910cd3` dan emulator terhadap backend `38ef08b` lulus. Bukti akhir setelah perubahan layout tetap mengikuti SHA final PR #117. Screenshot emulator bukan bukti perangkat fisik. |
| Kapasitas | Run fixture sebelumnya: menu cafe50 p95 40,006 ms, 1000 request, 0 HTTP 429/error; quote 100/250 p95 319,009 ms, 0 error. Ini bukti profil tersebut. Profil menu 100/250 VU satu IP tetap belum lulus. |
| Lapangan dan produksi | Satu shift nyata, printer fisik, Android manual tanpa ADB, transaksi produksi dan refund produksi tetap terbuka. |

Paket dasar yang diuji mencakup POS, QR meja, KDS, order/pembayaran cash dan cashless, struk/Bill/split-bill, pencatatan transaksi, void/return, serta buka-tutup shift. Harga, demo split-screen/screen-sharing dan fitur tambahan mengikuti data intervensi operator satu shift nyata. Gunakan [lembar penerimaan shift](PilotShiftAcceptance.md).

Rekomendasi pilot pertama: satu gerai dine-in, maksimal 50 tamu aktif pada satu NAT untuk profil yang sudah terukur, satu tablet POS, satu layar KDS terpisah, printer ESC/POS jaringan port 9100, serta koneksi internet dengan jalur cadangan. Pilih perangkat yang sudah tersedia dan jalankan preflight kompatibilitas printer sebelum menentukan tanggal shift. Ini rekomendasi konfigurasi, bukan bukti perangkat sudah tersedia atau lolos uji.

Pemeriksaan scheduler R2: service cron WSL aktif. `/etc/cron.d/mycaffe-backup` dan `/etc/cron.d/mycaffe-backup-demo` memuat jadwal backup setiap jam pada menit 15 dan restore drill bulanan. Konfigurasi masih menyebut database legacy `mycaffe_demo` dan path deployment lama, sedangkan sumber demo aktif `cassy_demo` berada di Docker Desktop. Jadwal memang sudah pernah disiapkan, tetapi keberhasilan backup otomatis terkini dan RPO belum terbukti. Drill sukses di atas memakai target demo aktif melalui override proses, tanpa mengubah file rahasia.
