# Penerimaan satu shift pilot Cassy

Status 12 Desember 2026 WIB. Kandidat `ce9296924e6e3155c6b20c0407422b2243cf7dc9` lulus 12 pemeriksaan wajib di GitHub. Penerimaan masih menunggu gerai, perangkat fisik, dan satu shift. Provider tetap sandbox. Perangkat fisik diuji manual. ADB dipakai di emulator CI. [PR #4](https://github.com/s9mcqytn4y-sys/cassy-workspace/pull/4)

Koreksi checkout dan layout tablet 13 Desember 2026 memakai snapshot di atas sebagai basis. Status hijau PR #4 berlaku untuk SHA tersebut. Sebelum memakai kandidat berikutnya di gerai, cocokkan ulang SHA, checksum APK, image API, hasil gate, dan konfigurasi endpoint sandbox.

## Persiapan

- Satu gerai dine-in dengan kasir, penanggung jawab shift, dan operator dapur yang bisa mendampingi pengujian.
- Tablet POS Android 14+ sekitar 10 inci, perangkat KDS terpisah, printer ESC/POS LAN 80 mm, serta router NAT gerai. Periksa kompatibilitas unit yang tersedia sebelum membeli perangkat.
- Ponsel Android dan iPhone untuk pemindaian QR meja. Laci kas dipakai bila printer dan unitnya mendukung koneksi tersebut.
- Catat SHA kandidat lintas repo, digest image, identitas APK, versi Android, ukuran layar, koneksi, dan model printer.
- Shift pertama mencakup observasi operasional staf dan uji Cassy pada tenant sandbox terpisah. Transaksi pelanggan tetap mengikuti prosedur operasional gerai yang berlaku; pelanggan nyata tidak diarahkan membayar QR sandbox. Sesi transaksi produksi Cassy dijadwalkan terpisah.

## Matriks pelaksanaan

Gunakan langkah rinci pada [kasus hardware](Reports/HardwareTestCases.md) dan [kasus Android](../DemoDebug/Screenshots/Android/AndroidAuditTestCases.md). Setiap baris memerlukan hasil aktual dan bukti. Kolom kosong berarti belum dijalankan.

| Alur | Kasus rujukan | Pemeriksaan penerimaan | Hasil aktual / bukti |
|---|---|---|---|
| Pairing dan sesi kasir | AND-04 | Sesi terikat gerai yang benar; sesi berakhir meminta login kembali | |
| Cabut akses perangkat | Fixture dua perangkat pada outlet sandbox | Masuk sebagai kasir yang sama di dua perangkat. Cabut satu perangkat saat keduanya terhubung. Perangkat yang dicabut berhenti menerima pembaruan realtime dan meminta pairing ulang, sedangkan perangkat kedua tetap dapat melanjutkan shift. Ulangi pada perangkat baru setelah putus jaringan. Setelah reconnect, pastikan izin lama ditolak, pesanan lokal yang tertunda tetap tersimpan, dan pesanan tersebut tidak terkirim memakai binding yang dicabut. Catat waktu hingga akses berhenti. | |
| Buka shift dan laci | HW-01 | Modal, cash in/out, dan X-report cocok | |
| Order POS tunai | HW-02 | Harga server, kembalian, struk, dan laci konsisten | |
| QR meja sampai dapur | AND-14, HW-08, HW-17 | Meja benar, order muncul sekali, tiket KDS dan status tamu konsisten | |
| QRIS sandbox dan pending | HW-03, AND-15..18 | Pending tidak ditampilkan lunas; callback dan hasil rekonsiliasi sesuai backend. Pada layar landscape pendek, scroll modal sampai seluruh QR terlihat, uji keterbacaan dengan pembaca QR biasa, lalu pastikan tombol cek status dan tutup dapat dijangkau. Pelunasan sandbox dilakukan lewat simulator resmi Midtrans, tanpa pembayaran melalui bank/dompet nyata | |
| Pemulihan checkout POS | Putus jaringan setelah commit order, lalu setelah commit pembayaran. Ulang setelah menutup dan membuka aplikasi | Banner mengarahkan kasir untuk melanjutkan transaksi yang sama. Satu order serta satu settlement. Tidak ada pembukaan laci atau cetak otomatis dari pemulihan. Untuk EDC, referensi slip tetap EDC dan kas tunai tidak berubah. | |
| Bill dan ronde tambahan | HW-04 | Item baru terkirim sekali; pindah meja dan penutupan tidak mencetak tiket dapur ulang | |
| Split rata | HW-05 | Jumlah seluruh bagian tepat sama dengan total server, struk berlabel bagian | |
| Split per item | HW-06 | Tidak ada item terbayar dua kali; struk hanya memuat alokasi pembayar terkait | |
| Void / return / refund | HW-07 dan gate backend refund | Approval, alasan, audit, dampak stok, dan pencatatan pengembalian konsisten | |
| Cashless EDC manual | HW-13 | Referensi tercatat pada struk dan ledger; laci tidak terbuka karena EDC | |
| Cash offline dan reconnect | HW-11, AND-05 | Angka offline diberi penjelasan. Putuskan jaringan setelah ada shift dan katalog. Pulihkan jaringan dan catat waktu antrean habis. Cocokkan ID transaksi dan nominal di ledger. Pembayaran digital, refund, dan tutup shift menunggu koneksi sesuai kebijakan. Bila menguji izin yang sudah kedaluwarsa, pastikan transaksi offline baru ditolak dan antrean lama tetap tersimpan. | |
| Printer dan gangguan daya | HW-14, HW-15, HW-20 bila perangkat tersedia | Gagal cetak terlihat dan dapat ditindaklanjuti; cetak ulang tidak menggandakan pembayaran | |
| Tutup shift | HW-10 | Blind count, X/Z, metode bayar, dan pencatatan transaksi dapat direkonsiliasi | |

## Catatan per kejadian

### Pengukuran UX dan pemulihan LAN

Isi saat shift sandbox memakai APK dan API `ce92969`. Sebelum mulai, catat slot waktu WIB, perangkat POS dan KDS, printer, dan hasil akses API sandbox dari Wi-Fi gerai. Lakukan satu cetak uji. Pakai kode uji untuk mencocokkan bukti tanpa mencatat data pelanggan.

| Pengukuran | Cara mengulang | Bukti yang disimpan |
|---|---|---|
| Cari menu sampai buka pembayaran di Android POS ponsel | Mulai dari layar kasir dengan shift aktif, keranjang kosong, katalog terisi, dan keyboard tertutup. Jalankan skenario satu item serta skenario varian dengan meja. Hitung ketukan, pemilihan, perubahan layar oleh staf yang membutuhkan aksi, dan satu input teks sebagai satu langkah per aksi. Hitung aksi kembali sebagai langkah dan tandai alasannya. Berhenti saat modal metode bayar tujuan tampil dan siap digunakan. Jalankan tiga kali per skenario jika waktu memungkinkan, dengan kondisi awal yang sama. | Catat urutan aksi, jumlah langkah, waktu, metode, dan jumlah aksi kembali. Tulis hasil mentah tiap percobaan. Pelunasan diuji terpisah pada baris pembayaran. |
| Tiket dapur setelah LAN pulih | Putus koneksi KDS uji saat perangkat pembuat order sandbox masih bisa menjangkau API. Buat satu order yang sudah diterima server selama KDS terputus. Pulihkan koneksi KDS. Gunakan satu rekaman atau satu jam referensi untuk menandai waktu LAN terverifikasi pulih dan waktu tiket benar-benar terlihat pada stasiun yang tepat. Catat waktu tersambung realtime bila tersedia. Tunggu hingga 30 detik sebelum bantuan manual dan catat setiap refresh. | Catat ID order/tiket, selisih waktu pulih hingga tampil, jumlah kemunculan, dan tindakan manual. Jika tiket hanya muncul setelah refresh, catat waktu dan langkahnya sebagai hasil terpisah. |

Gunakan satu baris per percobaan. Masukkan urutan tindakan POS atau waktu LAN pulih dan tiket tampil pada kolom pertama yang sesuai.

| Skenario / percobaan | Urutan aksi POS atau waktu pulih → tampil | Langkah / durasi | Intervensi | ID uji / bukti |
|---|---|---|---|---|
| | | | | |

Kedua pengukuran masih terbuka. Setelah shift, pilih satu perubahan yang paling mengurangi intervensi berulang, dengan prioritas pada integritas tiket dan pembayaran. Ulangi skenario yang sama setelah perubahan. [Audit desain POS dan KDS](Research/CassyPosKdsDesignReview.md)

Catat waktu WIB, referensi order, peran operator, tindakan, hasil, metode bayar, jumlah rupiah, durasi tunggu, dan intervensi yang diperlukan. Jangan merekam PIN, token, key, atau data pribadi pelanggan yang tidak dibutuhkan.

Kelompokkan intervensi menjadi cek status pembayaran, input ulang, handoff supervisor, pemulihan printer, pemulihan koneksi, pencarian menu/meja, koreksi order, dan rekonsiliasi. Hitung frekuensi serta total waktu per jenis tindakan setelah shift.

## Bukti pendukung sebelum uji gerai

### Kandidat awal `a67fcf2`

- Layanan API bertag `pilot-a67fcf2` sehat di stack uji loopback. Label revisi image cocok dengan kandidat awal. ID image `sha256:9ba16b54d8a195ada37cbf227a2c50c4a0aa021218f7c7c2a9766b3491c6c317`.
- APK dev/debug `CassyPilot-a67fcf2.apk` terverifikasi dengan signature v2 dan ZIP alignment 16 KB. SHA-256 `e7543eeae261bf8efac9dfa10602c60724961d4889bac02a30ea0af140042686`. APK dan manifest `Candidate.json` ada di `DemoDebug/Builds/Pilota67fcf2` pada root workspace. Seluruh 240 tes unit Android, `assembleDevDebug`, dan `lintDevDebug` lulus.
- Fixture satu shift menghasilkan tiga pesanan dan tiga pembayaran terkonfirmasi. Modal Rp100.000, penjualan tunai Rp73.920, kas terhitung dan kas yang diharapkan Rp173.920, selisih Rp0. Pembayaran QR memakai simulator dalam stack uji. Bukti tersimpan di `DemoDebug/Builds/Pilota67fcf2/Lifecycle.json` pada root workspace.
- PWA lolos pemeriksaan copy, tes unit, typecheck, dan build dengan API kandidat. Empat belas tes kualitas Chromium lulus, termasuk aksesibilitas, lebar 320 px, keyboard, sitemap, dan ikon. Sembilan skenario integrasi PWA lulus melawan stack lokal, termasuk keranjang setelah reload, reset koneksi, kuotasi berubah, produk habis, cetak label virtual, dan QRIS hingga struk. PWA dan Android memakai ilustrasi katalog kosong baru. Kerangka loading PWA menghormati preferensi pengurangan gerakan.
- Tes QRIS browser awal menerima HTTP 401 setelah simulasi shift mengubah merchant fixture. Tes yang sama lulus setelah stack fixture dibuat ulang dari image kandidat. Gunakan stack fixture tersendiri untuk simulasi shift dan tes QRIS browser. Lihat `WebPaymentPrint.log` dan `WebPaymentFresh.log` di folder bukti kandidat.
- Tes Go lulus pada 22 paket. Tes integrasi Go yang membutuhkan koneksi database langsung dilewati pada eksekusi ini. Bukti API dengan database nyata berasal dari stack fixture dan skenario web di atas.
- Untuk uji fisik, siapkan alamat API sandbox yang bisa diakses perangkat lewat jaringan gerai, dua perangkat bila menguji pencabutan, printer LAN, dan penanggung jawab shift. Stack uji saat ini memakai port loopback. Hasil menu 100/250 VU, reliabilitas backup terjadwal, dan pembayaran produksi tetap diperiksa terpisah.
- Screenshot emulator `a67fcf2` lulus. Bukti POS dan KDS adalah 1080 × 2400 portrait dan 2560 × 1600 landscape. Pemeriksaan keamanan Go menemukan empat advisory dengan versi Go 1.27.4 dan `x/net` 0.62.0. [Run screenshot](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48787005318) · [Pemeriksaan Go](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48787016991/job/149989893337)

### Pembaruan keamanan `b76a7f1`

- API memakai Go 1.27.5. Image WhatsApp bridge memakai Go 1.26.12. Keduanya memakai `golang.org/x/net` v0.64.0. Pemindaian keamanan lokal pada API dan WhatsApp bridge lulus. [Rilis Go](https://go.dev/doc/devel/release#go1.27.5)
- Build ulang Android lulus dengan kode aplikasi yang identik. APK `CassyPilot-b76a7f1.apk` memiliki SHA-256 `e7543eeae261bf8efac9dfa10602c60724961d4889bac02a30ea0af140042686`, signature v2, dan ZIP alignment 16 KB.
- Pemeriksaan keamanan Go dan screenshot lulus. Simulasi shift lokal juga lulus dengan kas terhitung Rp173.920 dan selisih Rp0. Stack printer virtual sempat memakai cache Go 1.27.4. Setelah image diperbarui ke Go 1.27.5, simulasi selesai. [Run screenshot](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48788792308)
- Pemeriksaan Android terhadap stack gagal di tes KDS. Tes membuat ViewModel langsung dan melewati navigasi yang biasanya membuka koneksi realtime. [Log emulator Android](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48788799855/job/149996129944)

### Kandidat `ce92969`

- Setup tes KDS membuka koneksi realtime saat membuat ViewModel. Batas waktu, target p95, dan pemeriksaan duplikasi tetap diuji.
- Seluruh 12 pemeriksaan wajib GitHub lulus. Checkout sementara GitHub untuk tes PR punya pohon file yang identik dengan `ce92969`. Workflow screenshot lulus langsung pada SHA kandidat. [Pemeriksaan PR #4](https://github.com/s9mcqytn4y-sys/cassy-workspace/pull/4/checks) · [Run screenshot kandidat](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48790660696)
- Unduh dan periksa 89 PNG dari emulator CI. POS dan KDS portrait terverifikasi pada 1080 × 2400. Keduanya juga terverifikasi pada 2560 × 1600 landscape. File asli ada di `DemoDebug/Builds/Pilotce92969/AndroidCI`. Daftar ukuran dan checksum ada di `ScreenshotEvidence.json`. [Artefak screenshot](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48790660696/artifacts/16525617572)
- KDS pada emulator CI mencatat p95 385 ms dari 20 sampel. Setelah koneksi dipulihkan, soket terhubung dalam 155 ms dan tiket terlihat 70 ms kemudian. Uji menu 50 tamu dari satu IP mencatat p95 13,89 ms dan nol HTTP 429. [Tes Android dan KDS](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48790668214) · [Tes menu dan shift](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48790668152/job/150003221898)
- Bukti lokal di `DemoDebug/Builds/Pilotce92969` mencakup `Candidate.json`, APK dengan signature v2 dan ZIP alignment 16 KB, serta simulasi shift. Tiga transaksi terkonfirmasi dengan kas terhitung Rp173.920 dan selisih Rp0. API lokal dari image `cassy-api:pilot-ce92969` kembali sehat setelah stack fixture dibuat ulang.
- Uji berikutnya menunggu jadwal gerai, Android POS dan KDS, printer LAN, serta alamat API sandbox yang dapat dijangkau dari Wi-Fi gerai. API fixture pada komputer ini memakai loopback. Catat cetakan pertama, pemulihan saat LAN putus, pesanan ganda jika ada, dan selisih saat tutup shift.

Pada 6 Desember 2026, `TestOfflineSyncIntegration/LostSyncResponseDoesNotDuplicateCash` memutus koneksi HTTP loopback setelah handler menyimpan transaksi di PostgreSQL 18. Pengiriman ulang dengan `client_order_id` dan payload yang sama mengembalikan pesanan dan nomor resmi yang sama. Pemeriksaan database menemukan tepat satu pesanan, satu pembayaran, dan satu mutasi kas pada shift asal. Kasus integrasi perangkat dan realtime juga lulus pada database fixture yang sama.

Baris penerimaan lapangan tetap menunggu perangkat dan printer fisik. Jalankan skenario reconnect dengan APK kandidat dan catat hasilnya di matriks.

## Keputusan setelah shift

- Tidak ada order/pembayaran ganda, ketidaksesuaian nominal, transaksi hilang, atau kebocoran lintas gerai yang belum diselesaikan.
- Selisih kas nol atau memiliki alasan dan persetujuan yang dapat ditelusuri. Pending cashless dicatat terpisah dari pembayaran terminal.
- Kasus wajib tanpa bukti tetap terbuka. Perangkat yang belum tersedia dicatat sebagai keterbatasan cakupan.
- Pilih perbaikan UX berikutnya berdasarkan intervensi berulang yang paling banyak menghabiskan waktu staf.
- Harga, demo split-screen/screen-sharing, dan feature flag tambahan ditentukan setelah data shift ditinjau. Pembayaran produksi membutuhkan sesi validasi tersendiri.

## APK untuk pemeriksaan manual

Build lokal 6 Desember 2026 dari working tree berbasis `2f1d7f4` mencakup pencabutan akses, batas izin offline, dan percobaan ulang sinkronisasi. Ambil `CassyClient/apps/android/app/build/outputs/apk/dev/debug/app-dev-debug.apk` dari monorepo. SHA-256 `140e8859689f5dd58d72d117f3a492b2f4984601229a39f566af944621ae56eb`. Signature v2 dan ZIP alignment 16 KB terverifikasi. Skenario pencabutan memerlukan backend kandidat dengan migrasi `000088` pada outlet sandbox terpisah.

[APK dev/debug kandidat 37f0948](../DemoDebug/Builds/CassyPilot37f0948.apk), package `com.azuredevid.cassy.dev`, versi `1.0.0-dev`. Signature v2 dan ZIP alignment 16 KB terverifikasi. [Checksum dan provenance](../DemoDebug/Builds/CassyPilot37f0948.json). Belum dipasang atau diuji pada perangkat fisik. APK ini untuk uji pilot, bukan artefak rilis Google Play.
