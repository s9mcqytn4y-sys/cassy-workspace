# Daftar kerja Cassy SaaS

Diperiksa 11 Desember 2026, WIB. Target terdekat adalah satu shift pada satu gerai dine-in dengan satu kasir, satu dapur, dan satu shift. POS inti gratis. Layanan cloud berbayar menyusul setelah ada data pemakaian.

## Mulai dari sini

- [ ] **Periksa perubahan lokal dan susun kandidat pilot.** Kelompokkan perubahan menjadi tampilan POS/KDS, izin perangkat, pemulihan pesanan offline, dan dokumen. Tinjau setiap kelompok terhadap `main` berbasis `2f1d7f4`. Selesai saat setiap kelompok punya daftar file, hasil tes, dan status siap diajukan. Lanjutkan ke PR dan pemeriksaan GitHub setelah izin publikasi berlaku.
- [ ] **Cocokkan kode, APK, dan API.** Gunakan satu SHA kandidat setelah perubahan disimpan ke Git. Selesai saat pemeriksaan wajib lulus pada SHA itu, APK dan image API bisa ditelusuri ke sumber yang sama, serta screenshot menunjukkan ukuran portrait dan landscape yang benar.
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
