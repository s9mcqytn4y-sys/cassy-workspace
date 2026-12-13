# Audit desain Android Cassy POS dan KDS

13 Desember 2026 WIB. Acuan audit adalah APK dan screenshot emulator dari kandidat `ce9296924e6e3155c6b20c0407422b2243cf7dc9`. Kedua gambar pengguna adalah referensi komposisi. Nama kasir, menu, harga, warna status, dan aksi pada gambar adalah contoh visual. Perilaku produksi tetap mengikuti katalog, izin, serta data server.

## Temuan per layar

| Layar | Terlihat pada kandidat atau kode | Adaptasi yang perlu diuji |
| --- | --- | --- |
| Kasir ponsel | Kartu shift mengambil dua baris aksi sebelum katalog. Pencarian muncul setelah kategori. Area bawah menampilkan ringkasan keranjang, tombol buka keranjang, dan tiga pintasan. | Letakkan pencarian dekat judul kasir. Coba ringkasan shift satu baris dengan detail yang memuat Laporan X, kas masuk/keluar, dan tutup shift. Ukur jalur keranjang dan pintasan pembayaran sebelum memindahkan atau menggabungkan aksi. |
| Kasir tablet | Rail 88 dp dan panel pesanan 420 dp dialokasikan mulai lebar 840 dp. Dengan pembagi 2 dp, katalog dapat sisa 330 dp tepat di ambang. Tinggi jendela belum ikut menentukan cabang POS. | Gunakan ukuran jendela plus batas minimum isi panel. Pertahankan rail dan panel pesanan berdampingan ketika pencarian, dua kartu, dan kuantitas dapat dipakai. Uji 839/840/841 dp, jendela pendek, dan layar terbagi. |
| Katalog | Kartu teks menampilkan nama, stasiun, harga, dan stok. Tiga produk pada screenshot memakai fixture dengan URL foto kosong. Grid sempit memakai dua kolom. | Uji nama panjang dan font besar sebelum memilih satu kolom atau grid. Pertahankan kartu teks untuk produk tanpa foto. Foto asli katalog boleh memakai rasio tetap dan ruang muat stabil. Uji URL gagal, produk habis, hasil pencarian kosong, dan outlet tanpa katalog. |
| Meja, keranjang, pembayaran | Pada tablet, pemilihan meja dan order berada di panel kanan. Pembayaran, kirim dapur, buka laci, serta tagihan berbagi area yang sama. | Tampilkan meja atau jenis order dekat judul. Tempatkan aksi pembayaran dalam kelompok yang konsisten dan aksi pendukung lewat lokasi yang mudah diprediksi. Pastikan total dan tombol tetap terlihat ketika keyboard, rotasi, atau modal kecil aktif. Cek kuotasi gagal, nominal berubah, serta QRIS menunggu konfirmasi. |
| Tagihan dan split bill | Keduanya sudah tersedia di panel tablet dan memakai konteks order. | Pertahankan konteks meja, total, dan bagian yang sudah dibayar ketika kembali. Uji jumlah bagian per item dan pesan validasi dengan nominal resmi. |
| Shift dan laporan X/Z | Aksi X-report dan tutup shift terlihat menonjol sebelum pencarian. Nomor shift teknis terlihat di header. | X tetap tersedia selama shift. Z mengikuti alur penutupan yang sah. Letakkan ID teknis di detail. Pastikan kas yang diharapkan, aksi kas, dan konfirmasi tutup shift tetap terbaca sesuai hak staf. |
| KDS ponsel | Judul menyebut stasiun yang juga ditandai di pemilih stasiun. Tab status dan jumlah tiket membatasi satu daftar yang terlihat pada satu waktu. | Pakai satu penanda stasiun terpilih. Pertahankan tab dengan jumlah tiket. Uji daftar per status atau grup terlipat dari referensi hanya jika staf sering berpindah tab atau melewatkan tiket siap. |
| KDS tablet | Tiga kolom memuat nomor order, meja, durasi, modifier, catatan, dan satu aksi utama per tiket. Status kolom sudah mempunyai hitungan. | Pertahankan kolom di ruang yang cukup. Dahulukan nomor, jumlah item, dan catatan. Uji tiket dengan beberapa item, catatan panjang, kecerahan rendah, serta jarak baca dapur. |
| Koneksi, printer, dan izin | KDS memiliki banner koneksi. POS menampilkan printer terkonfigurasi. Screenshot terang memperlihatkan ikon status sistem putih di latar pucat. | Pisahkan status koneksi, akses, dan cetak. Pakai status printer siap hanya ketika ada verifikasi yang mendukungnya. Periksa warna ikon sistem dan inset pada perangkat terang, gelap, serta saat tema berubah. |

Screenshot yang ditinjau meliputi `mobile/PosLandscape/PosMain.png`, `tablet/PosLandscape/PosMain.png`, dan `KdsDisplay/LateTicketWarning.png` pada kedua ukuran. [Run screenshot kandidat](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/48790660696)

## Koreksi tablet pada iterasi ini

- Modal bersama menerapkan batas lebar 460, 540, atau 660 dp sesuai tujuan. Margin horizontal tetap ada saat jendela sempit. QRIS menggunakan ukuran sempit dan badan formulir tetap dapat digulir.
- Kasir memakai rail, katalog, dan panel pesanan mulai 840 dp saat tinggi ruang kerja sekurangnya 480 dp. Panel pesanan memakai 360–420 dp. Ruang tambahan dipakai katalog. Jumlah kolom menyesuaikan lebar minimum kartu 144 atau 184 dp sesuai ruang katalog.
- Verifikasi penerimaan pada ukuran sekitar ambang, split-screen, layar pendek, font besar, dan keyboard aktif. Cek keranjang, metode pembayaran, dan fokus tetap bisa dijangkau. [Panduan kelas ukuran jendela Android](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes) · [Grid Compose](https://developer.android.com/develop/ui/compose/lists)

## SCAMPER

| Langkah | Keputusan desain |
| --- | --- |
| Substitute | Ganti kartu shift besar di ponsel dengan ringkasan yang dapat dibuka. Gunakan permukaan tonal dan satu gaya garis batas. |
| Combine | Satukan jumlah item dan total terverifikasi dalam akses keranjang yang berlabel. Pertahankan pemisahan tindakan bayar dan kirim dapur. |
| Adapt | Ambil susunan rail, katalog, dan pesanan dari referensi tablet. Gunakan navigasi berlabel hanya untuk tujuan yang tersedia bagi peran itu. |
| Modify | Perbesar kejelasan hierarki nomor tiket, modifier, catatan, dan aksi berikutnya dengan ukuran teks serta jarak. |
| Put to another use | Gunakan ulang pola status kosong, memuat, gagal, dan tersambung kembali dengan pesan dan tindakan yang sesuai konteks tiap layar. |
| Eliminate | Singkirkan elemen visual berulang ketika tahap berikutnya diterapkan, seperti statistik KDS yang mengulang hitungan kolom dan foto yang mengurangi ruang instruksi dapur. |
| Reverse / Rearrange | Posisikan pencarian sebelum filter pada alur kasir. Tempatkan catatan khusus sebelum tindakan tiket. |

## Token, ikon, dan media

- Gunakan `CassyClient/packages/design-tokens/tokens.json` sebagai sumber. Pandan untuk aksi utama, Putih Tulang untuk kanvas, Tinta untuk teks, dan Kunyit untuk penekanan terpilih. Verifikasi token kandidat lulus untuk tema terang, gelap, dan hasil generate lintas platform. Tinta di atas Kunyit mencapai 7,62:1. Putih murni di atas Kunyit mencapai 2,17:1, sehingga label QRIS memakai teks gelap.
- Pertahankan satu keluarga ikon bulat yang sudah dipakai Compose. Ikon mandiri mempunyai deskripsi tindakan, ikon dekoratif di samping label memakai `null`. Target sentuh minimum 48 dp. Uji bahasa Indonesia, Inggris, TalkBack, dan font besar. Aset launcher Cassy tetap diuji dalam adaptive icon, versi monokrom, dan tema gelap.
- Gunakan gambar katalog milik outlet. Siapkan kartu teks ketika gambar kosong atau gagal. Pertahankan ilustrasi katalog kosong pada kondisi yang sesuai dan teks yang menjelaskan langkah selanjutnya. Tiket dapur mengutamakan teks. Durasi menunjukkan usia tiket. Persentase kematangan membutuhkan data tersendiri.

## State dan batas Kotlin Multiplatform

- **POS.** Petakan memuat awal, katalog siap, hasil pencarian kosong, outlet tanpa katalog, data cache, dan kegagalan muat ke tampilan yang berbeda. Keranjang dapat langsung merespons perubahan item lokal. Selama kuotasi diproses, tampilkan keadaan menunggu dan ikat konfirmasi bayar pada kuotasi yang sesuai isi keranjang. Tunai offline mengikuti izin yang masih berlaku dan antrean yang persisten. QRIS hanya menyatakan lunas setelah konfirmasi yang sah.
- **KDS.** Pertahankan `QUEUED → PREPARING → READY → SERVED`, serta pengembalian `READY → PREPARING`. `SERVED` dan `CANCELLED` keluar dari papan aktif. Tampilkan pending per tiket sampai server menerima aksi. Saat versi status bertabrakan, segarkan data dan tampilkan status server. Setelah koneksi pulih, pertahankan tiket yang sedang dilihat bila masih ada, muat ulang papan, dan periksa ID unik. Bedakan daftar kosong yang berhasil dimuat dari data lama dan kegagalan muat.
- **Android.** Pisahkan komposisi stateless untuk layar dan komponennya dari ViewModel, repository, dan navigasi. Gunakan alur data searah (`StateFlow`, intent, efek UI) dengan koleksi sesuai lifecycle. Simpan pilihan ringan seperti tab atau query melalui state yang dapat dipulihkan. Sumber penyimpanan untuk transaksi dan antrean tetap berada di layer data.
- **KMP.** Modul `CassyClient/packages/shared` sudah berisi pencarian katalog dan kontrak transport. Tambahkan aturan murni atau model bersama jika dua platform memiliki kontrak identik yang bisa diuji. Compose, SwiftUI, navigasi, akses jaringan lokal, penyimpanan kunci, dan printer berada pada batas platform. Audit ini menjaga kontrak transaksi, izin, dan state machine yang sudah ada. [Android UI layer](https://developer.android.com/topic/architecture/ui-layer) · [Android adaptive layout](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes) · [KMP platform APIs](https://kotlinlang.org/docs/multiplatform/multiplatform-connect-to-apis.html)

## Urutan pilot

1. Jalankan pengukuran dasar dengan APK dan API dari SHA yang sama. Ikuti protokol pada [checklist satu shift](../PilotShiftAcceptance.md).
2. Urutkan masalah menurut kejadian dan waktu staf yang hilang. Dahulukan masalah tiket hilang, aksi ganda, atau status menyesatkan bila terjadi.
3. Pilih satu perubahan. Ukur ulang skenario yang sama, lalu jalankan verifikasi ponsel dan tablet sebelum membuat kandidat berikutnya.

Sumber kandidat diperiksa terhadap checkout yang bersih. Working tree pengembangan memiliki perubahan POS dan KDS dari iterasi sebelumnya. Pencarian awal pada fungsi privat, properti privat, dan impor layar terkait belum menunjukkan kandidat penghapusan baru yang jelas. Bagian koreksi tablet mencatat perubahan yang dipilih. Pemeriksaan visual berikutnya memakai artefak dari SHA yang memuat koreksi tersebut.
