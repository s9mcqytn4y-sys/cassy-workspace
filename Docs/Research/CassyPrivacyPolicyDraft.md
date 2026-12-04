# Draft kebijakan privasi Cassy untuk review

Status internal, 4 Desember 2026. Dokumen ini memetakan kebijakan yang dibutuhkan model POS gratis/cloud berbayar. Belum siap dipublikasikan sebagai kebijakan final: identitas/kontak pengendali, processor, retensi dan wilayah pemrosesan harus diverifikasi dari operasi dan dokumen legal yang sebenarnya. Tidak ada klaim sertifikasi atau kepatuhan menyeluruh hanya karena draft tersedia.

## Ruang lingkup dan peran

Cassy oleh AzureDevID membantu operasional gerai makanan/minuman. Kebijakan final perlu membedakan data akun dan langganan Cassy dari data transaksi/pelanggan yang dikelola gerai. Peran pengendali dan prosesor ditentukan menurut tujuan pemrosesan dan kontrak, tidak disamakan untuk semua data. Aplikasi Owner, POS/station, Guest QR dan situs publik memiliki fungsi serta data yang berbeda.

## Data dan tujuan yang harus dijelaskan

| Kelas data | Tujuan | Batas pemrosesan yang perlu dipenuhi |
|---|---|---|
| Akun Owner/staf dan hak akses | Login, otorisasi, pemulihan dan audit | Hak role/outlet, minimisasi identitas dan proses perubahan akses |
| Device ID, public key dan konfigurasi station | Binding, pairing, revoke dan pemulihan perangkat | Kunci privat di penyimpanan aman OS; jangan menjadi fingerprint untuk iklan |
| Order, item, shift, mutasi kas, pembayaran/refund | Menjalankan layanan dan pencatatan gerai | Total otoritatif server; journal dan audit tidak dicampur analitik iklan |
| Kontak penerima struk jika diberikan | Mengirim struk melalui kanal yang dipilih | Tidak otomatis menjadi persetujuan marketing atau kewajiban setiap pesanan |
| Diagnostic, koneksi dan error | Keamanan, ketersediaan dan perbaikan | Redaksi token/PIN, akses terbatas, batas retensi dan processor nyata |
| Backup cloud jika digunakan | Pemulihan data yang disepakati | Enkripsi, akses, rotasi, restore audit dan penerapan ulang penghapusan setelah restore |
| Screen sharing bila fitur diluncurkan | Bantuan atas permintaan dan persetujuan sesi | Indikator, tombol stop, batas waktu; kebijakan recording tersendiri sebelum penyimpanan video |

Dasar pemrosesan harus ditentukan per tujuan sesuai fakta, termasuk pelaksanaan layanan, kewajiban hukum dan persetujuan bila memang diperlukan. Jangan menggunakan satu checkbox persetujuan umum untuk membenarkan semua pemrosesan. Pemrosesan opsional harus dapat dibedakan dari data yang diperlukan untuk transaksi.

## Pembayaran dan penyedia layanan

Pembayaran makanan/minuman memakai merchant gerai sendiri melalui model BYOK. Langganan cloud Cassy adalah alur merchant platform yang terpisah. Kebijakan final perlu menjelaskan pembagian data dengan Midtrans dan penyedia kanal yang benar-benar aktif, termasuk biaya/ketentuan provider pada dokumen komersial yang sesuai. Jangan menyatakan tidak ada data pembayaran yang diproses hanya karena Cassy tidak menyimpan PAN kartu.

Daftar subprosesor harus berasal dari layanan yang terpasang: hosting/database, object storage, email/kanal struk, monitoring/crash reporting bila aktif. Tambahkan negara/lokasi dan mekanisme transfer lintas batas setelah diverifikasi. Cloudflare endpoint atau pilihan region default tidak dengan sendirinya membuktikan data hanya berada di Indonesia.

## Hak, retensi dan penghapusan

Tetapkan kanal terverifikasi untuk permintaan akses, koreksi, ekspor dan penghapusan; jelaskan cara memverifikasi pemohon dan peran gerai/Cassy dalam menindaklanjuti. Retensi harus dibedakan antara akun, transaksi finansial, audit keamanan, diagnostic, backup dan media. Kewajiban hukum/legal hold dapat membatasi penghapusan tertentu; jangan menjanjikan semua jejak langsung hilang termasuk backup immutable.

Data pada perangkat outlet juga perlu lifecycle: sign out tidak otomatis menghapus journal yang belum tersinkron; decommission harus mencabut binding dan membersihkan data setelah kewajiban pemulihan diselesaikan. Langganan cloud berakhir memerlukan penjelasan masa akses, ekspor dan retensi yang telah disetujui, bukan pemblokiran POS inti secara mendadak.

## Izin OS dan keamanan

Jelaskan izin kamera untuk QR, jaringan lokal untuk discovery/pairing, notifikasi bila digunakan, serta izin layar saat sesi bantuan. Permintaan izin harus terjadi dalam konteks tindakan pengguna. Keamanan minimal meliputi otorisasi tenant/outlet, penyimpanan secret aman, transport terenkripsi, pengendalian akses dan audit. Pernyataan final harus sesuai hasil pengujian; jangan menjamin tidak pernah terjadi insiden.

## Fakta yang wajib dilengkapi sebelum publish

1. Nama/alamat entitas pengendali dan kontak privasi yang telah disahkan; jangan menyalin rahasia atau data pribadi Vault ke repository.
2. Inventaris SDK/telemetry aktual, termasuk traffic ML Kit/Google Play services bila relevan, dan daftar processor yang aktif.
3. Tujuan/dasar pemrosesan per kelas, retensi/backup rotation, legal hold, prosedur hak dan penghapusan.
4. Lokasi penyimpanan/pemrosesan dan penilaian transfer data berdasarkan layanan yang benar-benar digunakan.
5. Prosedur insiden, penanggung jawab, komunikasi dan batas waktu yang telah ditinjau menurut hukum yang berlaku.
6. Keselarasan URL policy dan account deletion dengan Google Play Data Safety, Apple App Privacy dan aplikasi yang dirilis.

Rujukan utama: [UU 27/2022 tentang Pelindungan Data Pribadi](https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf), [Google Play User Data](https://support.google.com/googleplay/android-developer/answer/10144311), [Apple privacy review](https://developer.apple.com/app-store/review/guidelines/#privacy). Review hukum dan validasi runtime diperlukan sebelum kebijakan dipublikasikan.
