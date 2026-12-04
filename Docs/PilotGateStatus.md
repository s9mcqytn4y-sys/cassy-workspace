# Status gate pilot Cassy

Paket kandidat: POS, QR meja, KDS, order/pembayaran, struk/Bill/split-bill, pencatatan transaksi, void/return, cash/cashless, serta buka-tutup shift. Harga, demo split-screen/screen-sharing dan feature flag tambahan mengikuti data satu shift gerai nyata.

## Keputusan cakupan

Director menutup kebutuhan merchant sandbox kedua. Pilot memakai satu akun Midtrans. Ini keputusan cakupan, bukan bukti dua akun provider terisolasi. Pemisahan Lane 1 dan Lane 2 tetap berlaku. Produksi dijadwalkan terpisah. Perangkat lokal tetap manual tanpa ADB; emulator CI diizinkan.

## Kandidat yang sudah merged

| Repo | Main | Source yang diuji pada lock final | PR |
|---|---|---|---|
| Backend | `4690f38cb0b74782847fe2197fa87a4248ccde50` | `49a63cdad33c4acf7e0088a3f6c366d217d9abf4` | [#193](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/193), [#194](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/194), [#195](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/195) |
| Docker | `7f1ff302568bb2de410ff858ecc8b9b70de759d5` | `9c488a8bfca497f9f2099161351d9c665603766e` | [#20](https://github.com/s9mcqytn4y-sys/cassy-docker/pull/20), [#21](https://github.com/s9mcqytn4y-sys/cassy-docker/pull/21) |
| Client | `6b9ea2fff17229d36135aa8c7e66b61edd282a2d` | `d308bc9ce24df253bd4e4fe1cca87da2a7247326` | [#117](https://github.com/s9mcqytn4y-sys/cassy-client/pull/117), [#151](https://github.com/s9mcqytn4y-sys/cassy-client/pull/151) |

Source backend/Docker tetap reachable sebagai parent commit di main. CI seluruh PR lulus sebelum merge. CI backend dan Docker pada main lulus. CI commit merge client juga lulus: [Web dan lifecycle](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/47256561831) serta [Android Live E2E](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/47256561734).

## Perbaikan dan bukti

- Invoice platform menyimpan snapshot kredensial terenkripsi per invoice pada migrasi 087. Charge/retry/GET Status dan webhook memakai gateway asli. Tes rotasi lulus; invoice lama tanpa snapshot gagal tertutup untuk rekonsiliasi manual. Rotasi dua akun provider nyata tidak dijalankan dalam cakupan satu akun sandbox.
- Tab kosong mengirim `rounds: []` sehingga POS dapat membaca tab dan melanjutkan ronde/split-bill. Regresi integrasi dan 14 Android Live E2E lulus.
- Admission guest kini atomik di memori dan Redis. Race check-then-record yang sempat meloloskan 11 request dari batas nominal 10 diperbaiki. Tes 40 request mewajibkan tepat 10 diterima pada memori, fallback Redis tidak tersedia, serta dua instance berbagi Redis 8 nyata. CI backend penuh mencatat 654 test/subtest lulus, nol gagal/skip.
- Artefak commit main final: [run 47256561831](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/47256561831). Menu cafe50: p95 14,067 ms, nol HTTP 429. Quote 100/250 VU: p95 2,408 ms, nol error. Storm 20 request: satu order baru, sembilan replay, sepuluh HTTP 429; satu replay pulih setelah cooldown 601 detik. Tepat satu order tersimpan dan ledger tidak berubah saat chaos.
- Shift fixture: tiga pembayaran terkonfirmasi, modal Rp100.000 + tunai Rp73.920 = Rp173.920, variance Rp0. Ukuran ini tidak mencakup setup perangkat atau intervensi operator nyata. [Provenance dan metrics](../DemoDebug/PilotEvidence/20261204/MainCandidate/Provenance.json).
- Web setelah perbaikan wait animasi: 157 tes lulus, tiga skip bersyarat, tanpa flaky pada commit main 6b9ea2f. Skip mencakup dua tes backend demo historis opsional dan keyboard khusus Chromium pada mobile Safari. Live Web terhadap Docker berjalan terpisah. Kode aplikasi tidak berubah pada lock final.
- Android lokal: 229 unit test, nol gagal/error/skip; lintDevDebug lulus. [Screenshot emulator](../DemoDebug/Screenshots/Android/PilotCi20261204/Evidence.json) source 86db82a memiliki kode Android identik ke main final. QR ponsel sudah diperiksa utuh. Capture QR tablet masih loading dan tidak dipakai sebagai bukti selesai dirender. Perangkat fisik belum diuji.
- [APK dev/debug](../DemoDebug/Builds/CassyPilot37f0948.apk), package `com.azuredevid.cassy.dev`, versi `1.0.0-dev`, signature v2 dan ZIP alignment 16 KB terverifikasi. [Checksum/provenance](../DemoDebug/Builds/CassyPilot37f0948.json). Git diff memastikan kode Android sama dengan main final. Belum dipasang pada perangkat fisik.
- Callback HTTPS dan settlement QRIS Rp39.270 langsung dari Midtrans sandbox lulus pada API source 9a679a5. Cassy mencatat paid. [Bukti provider](MidtransSandboxValidation.md#bukti-provider-satu-akun-sandbox-4-desember-2026-wib).
- Restore R2 memakai backup demo nyata lulus dalam 59 detik, upgrade 85 ke 87 migrasi, 2 store/15 order/11 payment/3 audit. Role cassy_app NOBYPASSRLS, RLS orders/payments aktif, dan tenant kosong tidak melihat order. [Bukti restore](../CassyBackend/docs/Setup/BackupAndRestore.md). Ini restore demo lokal, bukan produksi.

## Demo yang aktif

| Komponen | Image immutable | Revision |
|---|---|---|
| API | `ghcr.io/s9mcqytn4y-sys/cassy-api@sha256:612de7a9562b8cee2750459bff57460af28ab833323c52faecea3f9eb6246dfa` | `4690f38cb0b74782847fe2197fa87a4248ccde50` |
| Web | `ghcr.io/s9mcqytn4y-sys/cassy-web@sha256:d8950d24033be384cae08546c1cec0cdd89489e9a9e2e8561da1e678c0526468` | `e1b4b00d8009fce70fa5155a4f415b5f6f0b91f7` |

Kode Web/Android pada merge client terakhir identik ke e1b4b00; perubahan lanjut hanya lock test. Kedua container healthy. Health kedua domain publik, landing, manifest dan katalog HTTP 200 setelah deploy. Pembayaran sandbox tetap paid dengan refunded_amount 0. Pemeriksaan file env pada /app image API/Web tidak menemukan berkas rahasia.

## Gate yang tetap terbuka

| Gate | Alasan dan langkah berikut |
|---|---|
| Refund sukses provider | Direct refund ditolak 414 karena saldo merchant sandbox tidak cukup. Cassy mencatat gateway refund failed, pembayaran tetap paid dan refunded_amount 0. Kondisi akun sandbox perlu diperbaiki sebelum mengulang refund. Tidak ada refund tunai pengganti. [Kode provider](https://docs.midtrans.com/reference/code-4xx). |
| Menu 100/250 VU satu IP | Profil tersebut masih menghasilkan 429. Pilot memakai profil 50 tamu yang sudah diukur sambil mengumpulkan distribusi trafik gerai nyata. Limiter dan threshold tidak dilonggarkan. |
| RPO produksi dan reliabilitas backup berkelanjutan | Gate konfigurasi/scheduler demo lokal sudah diperbaiki pada evolusi monorepo: satu cron hourly memicu backup cassy_demo pada Docker Desktop, upload R2 sukses 4 Desember 2026 pukul 20:15:17 WIB, dan restore hasil backup terjadwal lulus 35 detik. Credential tidak ditulis ulang. Ini belum SLA produksi atau pengamatan beberapa hari. [Runbook dan batas bukti](Research/CassyDesktopBackupRunbook.md). |
| Perangkat dan shift nyata | Screenshot emulator dan printer virtual tidak menggantikan perangkat/printer fisik. Jalankan [penerimaan satu shift](PilotShiftAcceptance.md) manual tanpa ADB lokal. Pindai nyata dan scroll landscape pendek belum dibuktikan pada perangkat fisik. |
| Produksi | Transaksi, settlement, refund, pemisahan merchant dan rotasi historis produksi tetap sesi terpisah sesuai arahan Director. |

## Pelaksanaan lapangan

Gunakan satu gerai dine-in, profil maksimal 50 tamu aktif pada satu NAT, tablet POS, KDS terpisah, printer ESC/POS LAN 80 mm dan koneksi cadangan yang tersedia, setelah preflight kompatibilitas. Shift pertama mengamati staf dan menjalankan uji Cassy di tenant sandbox terpisah; transaksi pelanggan tetap mengikuti prosedur gerai yang berlaku. Pelanggan nyata tidak diarahkan membayar QR sandbox.

Catat setup sampai order pertama, order ke KDS, keberhasilan pembayaran terminal, pending saat tutup shift, selisih kas dan frekuensi/durasi intervensi. Gunakan data satu shift nyata untuk keputusan harga, demo sharing dan fitur tambahan. Gerai, perangkat aktual dan tanggal lapangan belum ditetapkan.

Seluruh repo lokal sudah di main dan working tree bersih. Branch perbaikan lokal milik eksekusi ini serta container PostgreSQL/Redis khusus pengujian sudah dibersihkan. Branch awal pengguna dipertahankan. Log API/Web pada jendela tiga menit setelah deploy mencatat nol error yang diperiksa. Tiga belas aset JS/CSS halaman publik merespons HTTP 200.
