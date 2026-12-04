# Penerimaan satu shift pilot Cassy

Status 4 Desember 2026 WIB: menunggu gerai, perangkat fisik, dan pelaksanaan shift. Provider tetap sandbox. Perangkat lokal diuji manual tanpa ADB. Emulator CI memberi bukti tambahan yang terpisah dari gerai nyata.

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
| Buka shift dan laci | HW-01 | Modal, cash in/out, dan X-report cocok | |
| Order POS tunai | HW-02 | Harga server, kembalian, struk, dan laci konsisten | |
| QR meja sampai dapur | AND-14, HW-08, HW-17 | Meja benar, order muncul sekali, tiket KDS dan status tamu konsisten | |
| QRIS sandbox dan pending | HW-03, AND-15..18 | Pending tidak ditampilkan lunas; callback dan hasil rekonsiliasi sesuai backend. Pada layar landscape pendek, scroll modal sampai seluruh QR terlihat, uji keterbacaan dengan pembaca QR biasa, lalu pastikan tombol cek status dan tutup dapat dijangkau. Pelunasan sandbox dilakukan lewat simulator resmi Midtrans, tanpa pembayaran melalui bank/dompet nyata | |
| Bill dan ronde tambahan | HW-04 | Item baru terkirim sekali; pindah meja dan penutupan tidak mencetak tiket dapur ulang | |
| Split rata | HW-05 | Jumlah seluruh bagian tepat sama dengan total server, struk berlabel bagian | |
| Split per item | HW-06 | Tidak ada item terbayar dua kali; struk hanya memuat alokasi pembayar terkait | |
| Void / return / refund | HW-07 dan gate backend refund | Approval, alasan, audit, dampak stok, dan pencatatan pengembalian konsisten | |
| Cashless EDC manual | HW-13 | Referensi tercatat pada struk dan ledger; laci tidak terbuka karena EDC | |
| Cash offline dan reconnect | HW-11, AND-05 | Angka offline diberi penjelasan; sinkron sekali; pembayaran digital, refund, dan tutup shift menunggu koneksi sesuai kebijakan | |
| Printer dan gangguan daya | HW-14, HW-15, HW-20 bila perangkat tersedia | Gagal cetak terlihat dan dapat ditindaklanjuti; cetak ulang tidak menggandakan pembayaran | |
| Tutup shift | HW-10 | Blind count, X/Z, metode bayar, dan pencatatan transaksi dapat direkonsiliasi | |

## Catatan per kejadian

Catat waktu WIB, referensi order, peran operator, tindakan, hasil, metode bayar, jumlah rupiah, durasi tunggu, dan intervensi yang diperlukan. Jangan merekam PIN, token, key, atau data pribadi pelanggan yang tidak dibutuhkan.

Kelompokkan intervensi menjadi cek status pembayaran, input ulang, handoff supervisor, pemulihan printer, pemulihan koneksi, pencarian menu/meja, koreksi order, dan rekonsiliasi. Hitung frekuensi serta total waktu per jenis tindakan setelah shift.

## Keputusan setelah shift

- Tidak ada order/pembayaran ganda, ketidaksesuaian nominal, transaksi hilang, atau kebocoran lintas gerai yang belum diselesaikan.
- Selisih kas nol atau memiliki alasan dan persetujuan yang dapat ditelusuri. Pending cashless dicatat terpisah dari pembayaran terminal.
- Kasus wajib tanpa bukti tetap terbuka. Perangkat yang belum tersedia dicatat sebagai keterbatasan cakupan.
- Pilih perbaikan UX berikutnya berdasarkan intervensi berulang yang paling banyak menghabiskan waktu staf.
- Harga, demo split-screen/screen-sharing, dan feature flag tambahan ditentukan setelah data shift ditinjau. Pembayaran produksi membutuhkan sesi validasi tersendiri.

## APK untuk pemeriksaan manual

[APK dev/debug kandidat 37f0948](../DemoDebug/Builds/CassyPilot37f0948.apk), package `com.azuredevid.cassy.dev`, versi `1.0.0-dev`. Signature v2 dan ZIP alignment 16 KB terverifikasi. [Checksum dan provenance](../DemoDebug/Builds/CassyPilot37f0948.json). Belum dipasang atau diuji pada perangkat fisik. APK ini untuk uji pilot, bukan artefak rilis Google Play.
