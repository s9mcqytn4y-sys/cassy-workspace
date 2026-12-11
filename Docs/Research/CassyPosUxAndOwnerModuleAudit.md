# Audit UI POS dan outline Owner App

5 Desember 2026, Asia/Jakarta. Referensi visual pengguna memandu susunan rail, shift, katalog dan ringkasan checkout. Contoh nama, harga, foto, status jaringan dan bahasa campuran pada gambar tidak menjadi data aplikasi.

## Checklist eksekusi

- [x] Petakan layar dan rute Android, komponen Main POS, serta pemakaian seed pada E2E PWA dan Android.
- [x] Perbarui kartu katalog POS pada layout panel dan ponsel. Foto outlet tampil bila URL tersedia. Produk tanpa URL langsung menampilkan informasi menu dalam kartu ringkas. Status habis tampil sekali dengan teks yang tetap terbaca, sementara aksi tambah dinonaktifkan.
- [x] Tampilkan aksi hapus pencarian ketika hasil kosong. Empty state kategori tanpa pencarian tidak memberi instruksi untuk mengubah kata kunci.
- [x] Pisahkan indikator loading, error, dan kondisi kosong KDS. Tab ponsel menjadi heading status tunggal, sementara kolom tablet tetap mempunyai heading.
- [x] Susun outline POS, Owner Android/iOS/iPadOS, aturan UDF, dan bukti penerimaan per kelompok layar.
- [x] Verifikasi lokal pada working tree. 232 unit test Android lulus, 3 shared JVM test berstatus up-to-date, lint debug dan assembleDevDebug berhasil. Tes katalog mencakup fallback jaringan dan propagasi kesalahan lain.
- [ ] Tinjau hasil perubahan katalog pada screenshot CI dan perangkat manual, termasuk font besar, keyboard dan jendela sempit.
- [ ] Implementasi penyegaran seluruh layar dan kontrol di luar perubahan katalog ini.
- [x] Tangani penolakan profil di Android. Kunci navigasi, hentikan realtime lokal, bersihkan kredensial sebelum pairing ulang, dan batasi pengiriman antrean pada outlet aktif.
- [x] Verifikasi perubahan pencabutan lokal dengan 235 unit test Android, lint debug, dan build APK dev/debug. Skenario UI pada emulator dan perangkat fisik masih terbuka.
- [x] Kaitkan sesi login staf yang menyertakan kredensial perangkat ke outlet dan perangkat. Uji integrasi PostgreSQL membuktikan pencabutan memblokir akses HTTP, refresh, tiket realtime terbit, dan koneksi WebSocket aktif. Sesi kasir pada perangkat kedua dan sesi tanpa ikatan tetap berfungsi.
- [x] Verifikasi tahap pencabutan secara lokal. Suite Go dengan PostgreSQL dan Redis terisolasi lulus. Android lulus 236 unit test, `lintDevDebug` dan `assembleDevDebug`. Uji refresh memeriksa DataStore setelah sesi kedaluwarsa dan setelah perangkat dicabut. APK dev/debug dari working tree pada basis `2f1d7f4` memiliki signature v2 dan ZIP alignment 16 KB terverifikasi. Lanjutkan penerimaan perangkat dengan [checklist satu shift](../PilotShiftAcceptance.md).
- [x] Terapkan `expires_at` dari login perangkat untuk penjualan tunai offline dan verifikasi PIN admin lokal. Cache harga harus berasal dari outlet aktif. Tes JVM membuktikan transaksi baru ditolak tepat saat izin berakhir dan antrean yang sudah ada tetap dapat disinkronkan.
- [x] Teruskan hasil probe berurutan ke POS dan coba kembali antrean pada probe online jika POS aktif. Tes JVM mencakup dua kegagalan health, recovery, dan percobaan ulang dengan ID pesanan yang sama.
- [x] Verifikasi build lokal tahap offline pada 6 Desember 2026. Seluruh 240 unit test Android lulus tanpa skip. `assembleDevDebug` dan `lintDevDebug` lulus. Checksum APK tercatat pada [checklist satu shift](../PilotShiftAcceptance.md).
- [x] Buktikan retry setelah respons sinkronisasi hilang sesudah commit. Integrasi HTTP loopback dan PostgreSQL 18 mengembalikan nomor pesanan yang sama. Database mencatat satu pesanan, satu pembayaran, dan satu mutasi kas pada shift asal. Suite Go dengan PostgreSQL dan Redis terisolasi lulus pada 22 paket.
- [ ] Buktikan saat perangkat fisik kehilangan dan mendapatkan kembali koneksi LAN. Uji pencabutan selama putus cloud, cetak fisik, dan penerimaan satu shift gerai. Pairing offline dan pemulihan koordinator station tetap pada roadmap.

## Outline POS

| Kelompok | Cakupan audit | Arah penyegaran dan bukti yang dibutuhkan |
|---|---|---|
| Masuk dan persiapan | Startup, pairing outlet, PIN, pengaturan server, peran perangkat | Pisahkan belum terdaftar, koneksi gagal, dan akses dicabut. Jalur kembali dan peringatan harus bisa diakses dengan keyboard/reader. |
| Main POS | Header shift, pencarian, kategori, media, kartu produk, varian, rail dan cart | Shift dan pembayaran berada pada posisi konsisten. Nama, harga, dan ketersediaan terbaca tanpa foto. Cart mendukung koreksi kuantitas dan mempertahankan konteks saat panel berubah. |
| Meja dan bill | Daftar meja, order terbuka, pindah/gabung, struk, split | Filter dan navigasi balik memulihkan konteks. Tampilkan jumlah yang sudah dibayar dan sisa dari server. Uji konflik perubahan bill dari dua perangkat. |
| Checkout | Tunai, QRIS, EDC, void, return, refund | Satu aksi utama per tahap. Bedakan menunggu konfirmasi, berhasil, gagal, dan tidak pasti. Sediakan rekonsiliasi saat respons hilang. |
| Shift dan kas | Buka, X, mutasi, hitung fisik, tutup, Z | Angka ekspektasi hanya untuk izin yang sah. X tetap pembacaan. Z muncul sesudah penutupan disahkan. Form validasi kontribusi dan fokus kesalahan. |
| KDS dan Queue | Station selector, kartu Kanban, aksi status, TV Queue | Pertahankan tab status untuk layar sempit, kolom untuk layar lebar, serta prioritas umur dengan kata dan warna. Queue membaca status server. |
| Katalog dan pengaturan | Katalog admin, CMS, pembayaran, printer, fitur, display | Pisahkan izin edit dari akses baca. Form mempertahankan draft saat validasi gagal. Toggle menampilkan saat perubahan dikirim. Pindahkan fungsi owner secara bertahap setelah penggantinya tersedia. |

Android memakai satu app operasional dengan rute bertipe, layar per fitur dan komponen desain bersama. Kelompokkan fitur di dalam modul yang ada. Pisahkan modul Gradle bila batas dependensi, build atau ownership sudah nyata. iOS/iPadOS POS saat ini punya Swift Package register dan split sebagai fondasi. Matriks di atas adalah cakupan parity yang direncanakan, bukan daftar layar iOS yang sudah tersedia.

## Aturan state dan komponen

UI membaca state immutable dari ViewModel atau state holder. Intent masuk melalui aksi bernama dan hasil asinkron kembali sebagai state. Pemilihan fokus, sheet, tab dan filter lokal boleh tersimpan melalui mekanisme UI OS. Keranjang yang dipulihkan harus diperiksa kembali terhadap outlet/session, referensi produk dan kuotasi backend. Pesan satu kali tidak menggantikan status persisten.

POS sudah mengubah draf keranjang langsung dan meminta kuotasi setelahnya. KDS sudah menandai pending per tiket, menahan tap berulang, dan memuat ulang bila versi server konflik. Perpindahan kolom KDS saat ini mengikuti konfirmasi server. Untuk memperluas perilaku optimistis, buktikan terlebih dahulu rollback dan konflik ketika dua perangkat memproses tiket yang sama.

| Interaksi | Perilaku |
|---|---|
| Baca dan refresh | Tunjukkan loading hanya saat belum ada hasil. Jika cache masih dapat dipakai, pertahankan konten dan tunjukkan status refresh atau waktu terakhir. Bedakan kosong, tidak cocok, cache lama, dan kesalahan. |
| Tambah atau ubah kuantitas draf | UI merespons langsung. Kuotasi sebelumnya tidak dapat dipakai untuk membayar keranjang yang sudah berubah. Abaikan respons kuotasi yang datang untuk revisi lama. |
| Pindah status KDS atau toggle yang dapat dibalik | Gunakan perubahan optimistis hanya saat versi awal diketahui dan rollback aman. Tandai pending per entitas, cegah tap ganda, pulihkan snapshot server pada konflik. |
| Pembayaran, refund, void dengan approval, tutup shift, revoke | Tampilkan pending sesudah intent. Hasil akhir berasal dari backend/provider. Retry memakai idempotency yang sama bila aksi mungkin sudah diproses. |
| Komponen | Gunakan token tema dan target sentuh minimal 48 dp Android. Ikon aksi mandiri mempunyai label aksesibel. Foto katalog berasal dari sumber outlet. Pesan persisten berada di ruang layout. Tombol, tab dan toggle mempunyai status fokus, pilihan, disabled dan pending yang terbaca. |

## Seed dan penyimpanan

Sumber bersama untuk E2E adalah development.sql dan E2eLifecycle.sql melalui DockerComposeTest.yml. Android LiveStack memakai outlet fixture yang sama dengan stack web. Showcase Compose memakai data visual lokal untuk screenshot. APK operasional membaca data outlet terikat. Jangan menyalin fixture showcase ke Room, memasang produk contoh otomatis, atau memakai gambar referensi sebagai substitusi foto menu outlet.

| Data | Kondisi dan verifikasi berikut |
|---|---|
| Katalog | KtorCatalogRepository memakai snapshot Room sesuai storeSlug. Fallback katalog staf dibatasi pada gangguan koneksi. Kesalahan respons tetap terlihat. Penggantian snapshot berjalan dalam transaksi. Cache kosong tanpa kategori atau produk belum dapat dibedakan dari cache yang belum pernah diisi. UDF berikutnya membutuhkan metadata freshness dan identitas server yang eksplisit, khususnya jika dua server memakai slug yang sama. |
| Koneksi dan kredensial | Pisahkan konfigurasi koneksi dari identitas perangkat/staf. Audit Keystore/Tink Android dan Keychain Apple pada logout, device switch, revoke dan process death. |
| Order belum terkirim | Room menyimpan antrean. Worker berhenti sebelum membaca antrean bila outlet aktif kosong dan memeriksa ulang outlet sebelum tiap batch. Uji perangkat nyata masih perlu mencakup logout, ganti outlet, dan crash sesudah server commit sebelum ACK. |
| Harga offline | Snapshot dipakai untuk estimasi cash pada pilihan yang memang dapat disinkronkan. Nilai akhir mengikuti server. Periksa umur snapshot, scope outlet dan proses konfirmasi selisih. |

## Outline Cassy Owner

Hipotesis kebutuhan dari riset produk sejenis, untuk dikonfirmasi dalam satu shift. Loyverse memisahkan hak laporan, tindakan kas, dan pengelolaan outlet. Toast membahas pemantauan biaya tenaga kerja, biaya bahan, dan laporan lintas gerai. Produk Cassy perlu menguji waktu yang dihabiskan untuk mencari selisih, menangani void/return, dan memulihkan perangkat sebelum menambah modul.

| Modul | Pertanyaan yang dijawab | Cakupan |
|---|---|---|
| Ringkasan outlet | Apa yang memerlukan tindakan hari ini? | MVP. Shift aktif, kas selisih, antrean gagal, pembayaran belum terkonfirmasi dan perangkat terakhir terlihat. |
| Perangkat dan akses | Siapa boleh melakukan apa dan perangkat mana aktif? | MVP. Daftar outlet/station, pairing, nama perangkat, pencabutan dengan alasan, status sinkronisasi kebijakan, audit. |
| Shift dan transaksi | Dari mana selisih muncul? | MVP. X/Z, mutasi kas, order/refund/void, approval yang tercatat dan ekspor. |
| Tim | Bagaimana wewenang manajer dibatasi? | MVP. Role dan cakupan outlet, perubahan akses, ownership dan audit. |
| Katalog dan stok | Apa yang habis atau margin turun? | Setelah pilot. Kelola menu lintas outlet dan perubahan availability. FEFO/resep/harga pokok mengikuti kualitas data. |
| Layanan cloud | Apakah backup bisa dipulihkan dan outlet bisa dipantau? | Setelah pilot. Backup terkelola, pemantauan lintas outlet, tren dan ekspor. Harga menunggu data biaya dan pemakaian. |

Ponsel Android memakai Compose dan navigasi ringkas untuk Ringkasan, Outlet, dan Aktivitas. iPhone memakai SwiftUI TabView dan NavigationStack. Tablet Android dan iPad dapat memakai rail/sidebar dan list-detail ketika ruang cukup. KMP membagikan kontrak API, model domain dan logika yang teruji. UI, izin OS dan secure storage tetap ditangani per platform. Pertahankan identitas com.azuredevid.cassy.manager. Web Guest dan landing tetap punya tugasnya saat ini.

Pada observasi pilot, minta owner mencari penyebab selisih kas, memberi izin kepada manajer untuk satu outlet, serta mencabut perangkat yang hilang. Catat waktu sampai menemukan bukti, jumlah perpindahan layar, bantuan staf yang dibutuhkan, dan apakah owner dapat menjelaskan status akhir. Jadikan keluhan yang berulang dan durasi penyelesaiannya dasar prioritas Owner setelah pilot.

Sumber: [Loyverse shift dan laporan kas](https://help.loyverse.com/help/shift-management-loyverse-pos), [Loyverse hak akses](https://help.loyverse.com/help/how-manage-access-rights-employees), [Loyverse pengelolaan banyak outlet](https://help.loyverse.com/help/how-create-and-manage-multiple), [Toast biaya dan pembukuan restoran](https://pos.toasttab.com/blog/on-the-line/restaurant-accounting-guide), [Panduan arsitektur Android](https://developer.android.com/topic/architecture/recommendations).

## Gate perangkat sebelum LAN

Gunakan diagram CassyStationAuthority dan CassyStationLifecycle yang sudah ada sebagai baseline. Rute di cmd/api/routes.go menjaga endpoint revoke dengan device.manage. Service menandai revoked_at dan mencabut PIN verifier dalam transaksi tenant yang sama dengan audit. Tes integrasi yang tersedia mencakup owner/kasir dan penolakan perangkat yang dicabut. Tiket WebSocket staf diterbitkan berdasarkan sesi staf, sehingga hubungan antara perangkat yang dicabut dan koneksi aktif perlu diverifikasi secara eksplisit. Kontrak berikut adalah kriteria penerimaan.

Hasil implementasi klien: HTTP 401 berkode DEVICE_INVALID dari endpoint profil atau katalog perangkat mengunci layar. Gangguan koneksi, kegagalan server, dan penolakan generik dari proxy tidak menghapus binding. Operator dapat membuka pairing ulang setelah pembersihan kredensial berhasil. Sesi realtime lokal mengikuti navigasi utama, termasuk pada KDS. Transaksi pending tetap ada di Room.

1. Owner berwenang dalam outlet miliknya. Kasir/station tidak dapat mendaftarkan atau mencabut akses. Delegasi manager hanya lewat izin eksplisit dengan scope outlet.
2. Revoke harus idempotent, auditable, dan menghentikan akses online sesuai jenis kredensial. UI menunggu konfirmasi server dan menunjukkan bila perangkat belum menerima kebijakan terbaru.
3. Pada perangkat terputus, pencabutan segera tidak dapat dijamin. Tentukan batas umur grant offline dan perilaku setelah kedaluwarsa. Pertahankan bukti transaksi lama untuk rekonsiliasi berizin tanpa memberi perangkat hak transaksi baru.
4. Verifikasi akses lintas tenant/outlet ditolak, ulang revoke menghasilkan satu efek, token pairing berakhir atau hanya bisa dipakai sekali, sesi/socket lama tidak terus mengirim perintah, dan reconnect tidak menggandakan settlement.
5. Mulai pekerjaan LAN setelah gate akses. Penerimaan pilot tetap satu kasir, satu KDS, satu printer LAN, dan satu shift. APK c44a03c adalah baseline pilot yang sudah diverifikasi sebelumnya. Perubahan setelahnya memerlukan bukti build dan penerimaan tersendiri.
