# Daftar kerja Cassy SaaS

Diperiksa 13 Desember 2026, WIB. Target terdekat adalah satu shift pada satu gerai dine-in dengan satu kasir, satu dapur, dan satu shift. POS inti gratis. Layanan cloud berbayar menyusul setelah ada data pemakaian.

## Mulai dari sini

- [x] **Susun dan cocokkan kandidat lokal.** Commit `ce92969` mengikat kode, APK dan image API melalui `Candidate.json`. Fixture satu shift di stack lokal lulus. Bukti ada di [checklist satu shift](../PilotShiftAcceptance.md).
- [x] **Periksa kandidat di GitHub dan layar Android.** Seluruh 12 pemeriksaan wajib PR lulus. Dari emulator `ce92969`, 89 PNG sudah diperiksa. POS dan KDS lolos pemeriksaan ukuran portrait dan landscape. [PR #4](https://github.com/s9mcqytn4y-sys/cassy-workspace/pull/4)
- [x] **Audit referensi desain POS dan KDS.** Cocokkan empat screenshot kandidat dengan komposisi referensi. Verifikasi token, susun perubahan per layar, dan siapkan cara mengukur alur kasir serta pemulihan KDS. [Audit desain](CassyPosKdsDesignReview.md)
- [ ] **Terima koreksi checkout dan layout tablet pada kandidat berikutnya.** Cocokkan metode, nominal, dan ID setelah respons hilang. Pastikan modal transaksi memakai batas lebar serta tombol tetap terlihat pada jendela pendek. Catat gate di [checklist satu shift](../PilotShiftAcceptance.md).
- [ ] **Jalankan satu shift sandbox.** Pakai Android POS, KDS, dan printer LAN. Uji QR meja, pembayaran tunai dan sandbox, pemisahan tagihan, struk, void atau return, serta tutup shift. Putus dan pulihkan koneksi di tengah skenario. Selesai saat ledger dan struk cocok, pesanan dan pembayaran tidak ganda, serta waktu intervensi staf tercatat. Gunakan [checklist satu shift](../PilotShiftAcceptance.md).

## Sudah ada buktinya

- [x] PR #3 digabung ke `main` pada `2f1d7f4`. GitHub menunjukkan 15 check lulus pada SHA itu. Run screenshot terbaru yang ditemukan lulus pada `c44a03c`. [PR #3](https://github.com/s9mcqytn4y-sys/cassy-workspace/pull/3) · [Run screenshot](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/47459977822)
- [x] Perubahan lokal menutup sesi perangkat yang dicabut dan membatasi transaksi tunai offline dengan izin dari server. Bukti tersimpan mencatat 240 tes Android dan build debug lulus. Paket uji Go lulus di 22 paket. Simulasi respons hilang setelah commit menghasilkan satu pesanan, satu pembayaran, dan satu mutasi kas.

## Kelompok perubahan untuk ditinjau

| Kelompok | Mulai dari | Bukti yang perlu cocok dengan kandidat |
| --- | --- | --- |
| Izin perangkat | Migrasi `000088`, layanan autentikasi, pemeriksaan profil Android, dan catatan pairing | Cabut satu perangkat dan pastikan sesi perangkat kedua tetap berjalan. |
| Pesanan offline | `PosOfflineSale.kt`, `OfflineSyncCoordinator.kt`, probe Android, dan `offline_sync_integration_test.go` | Izin habis sebelum transaksi baru. Retry setelah respons hilang memakai ID yang sama dan hanya tercatat sekali. |
| Tampilan POS/KDS | Kartu katalog, rail, layout kasir, layar KDS, dan `CassyUiShowcaseTest.kt` | Pencarian, katalog kosong, status jaringan, dan tiket dapur terlihat benar pada kedua orientasi. |
| Dokumen pilot | Diagram alur offline, status pengembangan, dan checklist satu shift | Setiap klaim menunjukkan asal bukti. Hasil sandbox dan gerai dicatat sesuai lingkungannya. |

File navigasi, sesi dan terjemahan menyentuh lebih dari satu kelompok. Tinjau bagian yang saling bergantung sebelum menyusun kandidat.

## Setelah kandidat siap

1. **Siapkan lingkungan gerai.** Catat alamat API sandbox yang dapat dijangkau dari tablet, model printer, versi Android, dan kode outlet uji. Selesai saat POS dan KDS terhubung pada jaringan gerai serta satu cetakan uji keluar.
2. **Jalankan satu shift dari awal sampai tutup.** Uji order dari QR meja sampai struk, putus-sambung LAN, dan pencabutan satu dari dua perangkat. Selesai saat laporan kas cocok, tiket dapur muncul sekali, transaksi tertunda dapat ditelusuri, dan intervensi staf tercatat.
3. **Pilih perbaikan pengalaman pengguna dari hasil shift.** Urutkan hambatan menurut frekuensi dan waktu yang terbuang. Mulai dari satu alur, lalu ukur ulang pada ponsel dan tablet. Selesai saat kasir dapat mengulang alur dengan lebih sedikit intervensi dan bukti ada di checklist.

Di POS portrait, ukur berapa langkah dari mencari menu sampai membuka pembayaran saat katalog panjang. Di KDS, ukur waktu dari koneksi pulih sampai tiket tampil dan periksa apakah operator perlu menyegarkan layar. Gunakan hasil ini untuk memilih satu perbaikan setelah shift.

| Tugas | Selesai saat |
| --- | --- |
| Verifikasi backup terjadwal | Bukti menunjukkan umur backup sepanjang periode pengamatan yang disepakati dan satu restore bisa digunakan. Catat waktu pemulihan dan berapa banyak data yang bisa hilang. |
| Perluas pairing dan pemulihan LAN | Owner bisa memberi dan mencabut izin perangkat sesuai outlet dan peran. Dua perangkat fisik membuktikan urutan event pulih setelah putus koneksi. Jika koordinator mati, hanya satu perangkat boleh melanjutkan pekerjaan bersama. |
| Susun Owner App | Mulai dari Ringkasan, Perangkat dan Akses, Shift dan Transaksi, lalu Tim. Android memakai Compose, iOS/iPadOS memakai SwiftUI, dan KMP berbagi model serta aturan yang teruji. Uji dengan owner yang mencari selisih kas dan mencabut perangkat. |
| Putuskan paket cloud | Gunakan hasil shift dan biaya layanan untuk memilih fitur cloud dan harga. POS inti tetap gratis. Screen sharing dan fitur tambahan menunggu bukti kebutuhan. |
| Siapkan rilis publik | Verifikasi kebijakan privasi, domain, dan paket rilis. Jadwalkan transaksi, refund, serta validasi merchant produksi secara terpisah. Satu merchant sandbox adalah cakupan pengujian yang disetujui. |

Profil pilot tetap 50 tamu. Uji 100/250 pengguna virtual dari satu IP adalah uji kapasitas tersendiri. ADB boleh di emulator GitHub Actions. Perangkat fisik diuji manual.

## Cara memperbarui tugas

Mulai judul dengan kata kerja. Tulis satu hasil per tugas dan satu kalimat yang menjelaskan kapan tugas selesai. Jika terhambat, tulis penyebabnya dan apa yang masih bisa dikerjakan. Tandai selesai setelah ada bukti dan cantumkan lokasi buktinya.

## Audit desain dan kualitas sebelum pilot

| Urutan | Tugas | Selesai saat |
| --- | --- | --- |
| 1 | Rapikan keadaan kosong, memuat, dan gagal | Katalog Android dan PWA membedakan data kosong dari masalah koneksi. Ilustrasi SVG dan VectorDrawable mendukung pesan yang dapat dibaca. Kerangka loading mengikuti susunan kartu. Gerakan menghormati preferensi pengurangan animasi. |
| 2 | Uji susunan ponsel dan tablet | Ponsel menyimpan akses cepat ke keranjang. Tablet membatasi lebar form, panel status, dan notifikasi. Uji fokus, ukuran sentuh, orientasi, keyboard, dan perubahan katalog nyata. |
| 3 | Tinjau navigasi, form, dan media | Uji masuk, kembali, putar layar, akses kedaluwarsa, validasi form, unggah dan unduh file, serta pesan sukses atau gagal. Periksa metadata dan ikon pada varian yang akan dipakai pilot. |
| 4 | Uji transaksi dan penyimpanan | Uji peran staf, akses lintas outlet, rollback transaksi, cookie dan sesi, cache yang dipisah per outlet, pemulihan setelah jaringan putus, dan backup yang bisa dipulihkan. Pakai data dummy hanya di lingkungan uji. |

Gunakan SCAMPER untuk membandingkan perubahan spesifik. Gabungkan pola status yang sama, kecilkan komponen yang terlalu lebar, dan buang dekorasi yang mengganggu tindakan. Pisahkan tampilan, keputusan bisnis, dan penyimpanan. Gunakan ulang komponen yang memiliki tanggung jawab sama. Validasi izin pada server di setiap batas akses, termasuk saat klien sedang menyinkronkan data.
