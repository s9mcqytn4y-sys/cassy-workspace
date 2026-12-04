# Validasi sandbox webhook Midtrans

Pembaruan 3 Desember 2026 WIB. Validasi sandbox satu merchant untuk dua alur Cassy lulus. Dua transaksi QRIS memakai Server Key sandbox yang sama. Status bertanda tangan dari Midtrans diuji ulang melalui masing-masing endpoint Cassy pada database terisolasi. Pengiriman webhook langsung belum diuji.

## Kesiapan environment

| Pemeriksaan | Hasil |
|---|---|
| Demo lokal | Web, API, Nginx, tunnel, PostgreSQL, dan Redis healthy. Nginx tersedia di loopback 8088. GET halaman utama, health/live, dan health/ready masing-masing HTTP 200. |
| Mode gateway | Flag proses MIDTRANS_IS_PRODUCTION dan PLATFORM_MIDTRANS_IS_PRODUCTION keduanya false. Ini hanya bukti mode default/platform. Mode, merchant, dan kredensial efektif tiap konfigurasi BYOK belum diverifikasi. |
| Identitas build | Container demo tidak memiliki label revision OCI yang bisa dipakai untuk mengikat hasil UI ke SHA. Baseline source Backend b90ad42 dan Client 7e88135. Bukti live di bawah berasal dari demo yang berjalan. |
| Sandbox khusus | Belum ada bukti dua identitas sandbox yang terpisah, secret tanda tangan terpisah, dan callback HTTPS yang terikat ke lingkungan uji terisolasi. Demo memiliki tunnel aktif dan tidak digunakan untuk membuat transaksi atau mengubah konfigurasi. |
| Android | APK dev/debug sekarang tersedia pada output Gradle. SHA build dan perangkat/emulator dengan aplikasi siap dibuka belum terverifikasi. Tidak ada screenshot Android baru dan tidak ada ADB. |

## Kontrak yang diperiksa

- Dokumentasi [Midtrans Access Keys](https://docs.midtrans.com/docs/access-keys) menyatakan bahwa sejak 28 Oktober 2026 Server Key mengotorisasi API, sedangkan Signature Secret Key memverifikasi notifikasi. Merchant lama dapat memiliki kedua nilai identik hingga ada perubahan key. Artikel [HTTP Notifications](https://docs.midtrans.com/docs/https-notification-webhooks) masih memuat rumus dengan nama ServerKey dan menjelaskan GET Status untuk konfirmasi. Untuk pemisahan key, ikuti Access Keys dan buktikan pada sandbox.
- Baseline Cassy masih mengikat verifier ke Server Key. Jalur tenant mengambil konfigurasi BYOK dan meneruskan ke verifier yang sama. Jalur webhook bersama dapat memakai verifier platform/default. Perbaikan perlu menjaga ikatan identitas merchant, lane, tenant, dan transaksi, dan menyimpan secret verifikasi secara terpisah. Lihat [verifier](../CassyBackend/internal/pkg/midtrans/midtrans.go#L333) dan [jalur tenant](../CassyBackend/internal/service/governance_service.go#L952).
- Tes Go terfokus pada package Midtrans dan handler lulus. Termasuk mapping status, penolakan nominal yang tidak cocok dengan signature, dan simulasi formula tenant. Pada test tenant, service governance tidak dihubungkan. Assertion HTTP hanya memastikan request tidak mendapat 200. Subtest formula memanggil verifier secara langsung. Keduanya tidak membuktikan acceptance, autentikasi tenant, atau settlement end-to-end. Compose Test memakai midtrans-stub, sehingga lulus terhadap stub juga tidak membuktikan delivery provider.
- Usulan implementasi: gunakan Signature Secret Key yang sesuai lane/tenant. Putuskan waktu transisi merchant lama secara eksplisit, dan pakai overlap terbatas hanya untuk rotasi yang terdokumentasi. Bandingkan ID, nominal integer, mata uang dan status dengan catatan server. Gunakan GET Status yang terautentikasi untuk rekonsiliasi. Status callback klien tidak cukup untuk menyatakan lunas.

## Checklist sandbox dan kesiapan rilis

- [x] Cocokkan dokumentasi vendor dengan verifier checkout.
- [x] Verifikasi health demo dan flag nonproduksi yang tersedia.
- [x] Jalankan test fixture lokal dan catat batasnya.
- [x] Verifikasi dua transaksi sandbox dengan satu merchant, satu per jalur Cassy. Catat status provider, hasil verifikasi signature, dan perubahan status saat replay.
- [ ] Buat endpoint HTTPS sandbox terisolasi untuk Lane 1 dan Lane 2. Pastikan TLS 1.2 diterima, route mengarah ke backend uji, dan notifikasi terkait merchant yang benar. Gunakan basis data fixture dan label build/digest.
- [x] Implementasikan dukungan key terpisah untuk kedua lane pada checkout lokal.
- [ ] Buktikan key API dan signature secret terpisah di sandbox. Gunakan merchant lama dengan key identik hanya untuk kasus kompatibilitas tambahan.
- [ ] Gunakan simulator resmi Midtrans pada dua transaksi sandbox terpisah. Untuk setiap lane, verifikasi pending, settlement, dan expiry pada transaksi berbeda, receipt/status hanya setelah settlement, serta respons callback dan hasil GET Status yang konsisten.
- [ ] Verifikasi event ulang dan datang terlambat dengan fixture terisolasi. Pastikan status tidak mundur, ledger dan outbox tidak ganda, dan tenant atau lane lain tidak berubah. Simpan hasil per skenario tanpa payload mentah.
- [ ] Sebelum menerima pembayaran produksi, validasi konfigurasi merchant platform dan gerai yang terpisah, settlement, refund provider, serta pengiriman webhook HTTPS. Catat SHA/digest, waktu WIB, respons HTTP, status provider dan status Cassy tanpa rahasia.

## Review UI 2 Desember 2026

Ini bukti baseline. Hasil kandidat terbaru untuk web, QR meja dan Android dicatat pada [eksekusi rilis pilot](CassyPilotReleaseExecution.md#bukti-eksekusi-3-desember-2026-wib).

| Tampilan | Observasi | Keputusan yang diperlukan |
|---|---|---|
| PWA mobile 390×844 | HTTP 200, lebar dokumen 390 px, tinggi dan batas bawah footer 2038 px. Headline dan kedua CTA hero terlihat dalam viewport. Footer perlu scroll. Tidak ada gambar yang terdeteksi rusak setelah load. Angka 2038 konsisten dengan CI Client. | Handoff dan aturan repo masih mensyaratkan zero-scroll. Tentukan apakah kontrak berlaku untuk seluruh landing atau hanya hero dan CTA. Jangan ubah assertion sebelum keputusan desain tercatat. |
| PWA desktop 1440×900 | HTTP 200, lebar dokumen 1440 px, tinggi 1307 px. Tidak ada gambar yang terdeteksi rusak setelah load. | Bukti ini untuk landing Chromium. Checkout, WebKit, aksesibilitas dan tampilan ikon pada launcher tidak ikut divalidasi. |
| Android tablet | Artefak CI historis tetap menjadi bukti layout shift yang membungkus per huruf. APK lokal tersedia, tetapi tidak ada sesi UI siap dengan identitas build terverifikasi. | Jalankan test case AND-01 dan AND-02 dari UI perangkat/emulator, lalu simpan screenshot baru tanpa ADB. |

Bukti: [landing mobile](../DemoDebug/Screenshots/Pwa/FollowUp20261202/LandingMobile.png), [landing desktop](../DemoDebug/Screenshots/Pwa/FollowUp20261202/LandingDesktop.png), dan [matriks Android](../DemoDebug/Screenshots/Android/AndroidAuditTestCases.md).

## Implementasi lokal tahap pertama

Backend kini membaca MIDTRANS_SIGNATURE_SECRET_KEY untuk verifier default dan PLATFORM_MIDTRANS_SIGNATURE_SECRET_KEY untuk verifier platform. Server Key tetap dipakai oleh klien API. Verifier menggunakan Server Key hanya jika secret belum dikonfigurasi, untuk kompatibilitas merchant lama. Bila secret diisi, verifier tersebut menerima tanda tangan hanya dengan secret yang dikonfigurasi. Verifier tanpa key gagal tertutup.

Migrasi aditif 084 menyediakan penyimpanan encrypted write-only untuk secret BYOK. Kedua variabel verifier bersama tercantum di .env.example Backend dan diteruskan oleh template Compose demo pada checkout lokal. Konfigurasi merchant sandbox dan delivery provider masih terbuka.

Desain lanjutan lintas lane dan proposal field BYOK ada di [desain verifier BYOK](MidtransByokWebhookDesign.md).

## Kemajuan pengikatan tenant

Implementasi lokal sudah mengikat callback BYOK berslug ke tenant yang diverifikasi dan membatasi pemrosesan ke Lane 2. Pemisahan verifier pada route bersama tercatat di bawah. Delivery sandbox kedua lane masih terbuka.

## Snapshot identitas pembayaran

Pada checkout lokal, migrasi 085 dan inisiasi Midtrans menyimpan jenis kredensial (default atau BYOK), ID merchant dan environment dari gateway yang dipilih sebelum panggilan charge. Nilai ini bersifat internal. Data lama tetap null tanpa backfill. Pemulihan pending attempt dengan snapshot yang berbeda dari gateway saat ini ditolak sebelum panggilan jaringan. Replay yang sudah memiliki hasil tetap mengikuti perilaku sebelumnya.

Callback BYOK berslug, callback default untuk pembayaran yang memiliki snapshot, worker rekonsiliasi, dan refund memeriksa snapshot pada checkout lokal.

## Aktivasi verifier BYOK

Verifier BYOK kini dapat memakai ciphertext Signature Secret Key dan mengharuskan snapshot BYOK yang cocok sebelum mutasi. Selesaikan transaksi lama tanpa snapshot atau siapkan jalur rekonsiliasi yang disetujui sebelum mengisi secret aktif.

## Routing callback dan operasi historis

Pada endpoint bersama, server memeriksa tanda tangan terhadap verifier yang tersedia sebelum lookup. Lookup read-only melalui resolver invoice mengidentifikasi lane. Invoice platform wajib lolos verifier platform dan hanya masuk pemroses platform. Pembayaran default wajib lolos verifier default. Kegagalan proses platform tidak jatuh ke Lane 2. Callback BYOK berslug tetap memakai verifier tenant.

Worker pending, dispatch refund, dan worker status refund menyelesaikan gateway per pembayaran. Merchant, environment, serta jenis kredensial harus cocok dengan snapshot. Gateway default untuk transaksi default dipilih langsung meski gerai kini memiliki BYOK. Gateway BYOK wajib tersedia dan cocok. Tanpa snapshot, atau jika gateway historis sudah tidak tersedia, tidak ada panggilan otomatis ke provider dan transaksi memerlukan rekonsiliasi operasional. Snapshot pada invoice platform saat ini hanya menyimpan environment, sehingga rotasi merchant platform dengan invoice terbuka tetap tidak tercakup.

Demo yang sedang berjalan memuat flag sandbox default dan platform. Kedua env signature secret terpisah belum terpasang pada proses itu. Demo tidak dipakai untuk replay berikut.

| Jalur | Order sandbox | GET Status Midtrans | Replay lokal Cassy |
|---|---|---|---|
| Lane 1, invoice platform | `cassy-platform-186e34027fc24266` | `pending → cancel`, signature cocok | HTTP 200 di endpoint bersama, invoice `cancelled` |
| Lane 2, pembayaran BYOK | `cassy-byok-54a90a197fe9415d` | `pending → expire`, signature cocok | HTTP 200 di endpoint berslug, pembayaran `expired` |

Kedua transaksi menggunakan QRIS sandbox Rp10.000 pada 2 Desember 2026 WIB. Replay memakai respons `GET Status` bertanda tangan dan menyiapkan baris uji yang cocok di PostgreSQL 18. Backend diuji dari checkout lokal berbasis `b90ad42` dengan perubahan yang belum di-commit. Uji satu merchant ini mencakup kompatibilitas signature dengan Server Key dan routing dua jalur. Settlement, refund real sandbox, pengiriman HTTPS otomatis, dan isolasi dua merchant belum dibuktikan dengan provider.

Verifikasi lokal 2 Desember 2026 WIB. `Invoke-CassyDev.ps1 test-int` lulus dengan 85 migrasi dan fixture pada PostgreSQL 18 terisolasi. Rerun terfokus lulus untuk callback platform dan BYOK dengan signature secret yang berbeda dari Server Key, penolakan signature lintas jalur, rekonsiliasi pending, dan konfirmasi refund. Pemetaan kedua variabel verifier di Compose demo lulus dengan nilai fixture. Pengujian lokal tidak mengirim transaksi ke Midtrans.


## Bukti provider satu akun sandbox, 4 Desember 2026 WIB

Director menutup kebutuhan dua merchant sandbox terpisah untuk pilot ini. Satu akun Midtrans dipakai untuk Lane 1 dan Lane 2. Ini keputusan cakupan pilot; isolasi dua akun provider dan transaksi produksi tidak dinyatakan telah diuji.

Demo menjalankan API immutable dari SHA `9a679a599ed04c04346beb592df0715cf36a9d91`, migrasi 087. Kredensial BYOK gerai yang sebelumnya kosong diaktifkan dengan akun sandbox yang sudah tersedia, lalu API probe berhasil. Secret tidak disalin ke dokumen atau diubah di file konfigurasi.

- Order sandbox `3a87d556-ad97-4343-8128-ab196abe7656`, payment/provider order `6537bc45-0487-489a-8b20-06d3811e14e2`.
- Nominal kuotasi backend Rp39.270. Pembayaran dibuat melalui endpoint POS Cassy, lalu dibayar memakai simulator QRIS resmi Midtrans.
- Provider GET Status mengembalikan `settlement`; Cassy mengembalikan `payment_status = paid`.
- Log API mencatat delivery provider ke endpoint webhook tenant pada 08:10:38 dan 08:13:14 WIB dengan HTTP 200. `webhook_verified_at` tersimpan. Tidak ada replay callback manual pada skenario ini.
- Direct refund melalui Cassy ditolak provider: `414 Sorry, your refund request was declined due to merchant insufficient funds.` Cassy mengembalikan HTTP 409 `GATEWAY_REFUND_DENIED`; baris gateway refund berstatus `failed`, pembayaran tetap `paid`, dan `refunded_amount = 0`.
- Shift uji di laci terpisah ditutup dengan `expected_cash = counted_cash = 0`, `variance = 0`. Shift pengguna tidak ditutup. Pembayaran sandbox tetap disimpan sebagai bukti, tanpa refund tunai pengganti.

Callback HTTPS dan settlement sandbox satu akun terbukti. Keberhasilan refund provider masih terblokir saldo merchant sandbox. Kode 414 sesuai [referensi resmi Midtrans](https://docs.midtrans.com/reference/code-4xx). Perlu memperbaiki kondisi akun sandbox sebelum mengulang refund pada transaksi yang sama. Produksi tetap dijadwalkan terpisah.

Snapshot terenkripsi kredensial invoice platform kini diterapkan pada migrasi 087 dan memakai key asli invoice untuk charge, retry, GET Status, serta verifikasi webhook. Tes integrasi rotasi lulus pada CI backend PR #193. Invoice lama tanpa snapshot gagal tertutup dan perlu rekonsiliasi manual. Rotasi dua akun provider nyata tidak termasuk cakupan satu akun sandbox.
