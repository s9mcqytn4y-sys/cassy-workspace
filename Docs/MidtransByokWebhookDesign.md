# Desain verifier webhook Midtrans BYOK

2 Desember 2026 WIB. Desain disetujui. Implementasi default/platform pada checkout lokal dicatat di [validasi sandbox](MidtransSandboxValidation.md#implementasi-lokal-tahap-pertama). Gate sandbox masih terbuka.

## Temuan yang mengubah urutan

Callback default dan callback berslug memakai pemroses yang sama. Pemroses mencoba invoice platform terlebih dahulu, kemudian pembayaran gerai. Hasil verifikasi tenant berupa boolean, sedangkan payment service menyelesaikan tenant transaksi secara terpisah dari order ID. Dengan struktur ini, identitas verifier tidak ikut diteruskan sebagai prasyarat transaksi. Ini temuan review kode, tanpa uji eksploit atau klaim insiden. Lihat `CassyBackend/internal/handler/midtrans_handler.go:159`, `:220`, `:275`, dan `CassyBackend/internal/service/governance_service.go:953`.

Tutup ketidakjelasan kepemilikan callback bersamaan dengan penyimpanan secret. Penyimpanan secret terpisah saja tidak memperbaiki pemilihan lane.

## Kontrak yang diusulkan

| Sumber callback | Verifier dan syarat | Pemroses yang boleh jalan |
|---|---|---|
| Route bersama, invoice platform | Identifikasi keluarga transaksi dengan aturan identifier yang sudah diverifikasi atau lookup read-only yang sangat sempit. Verifikasi dengan konfigurasi platform. | Invoice platform saja. |
| Route bersama, pembayaran gerai dengan merchant default | Verifikasi dengan konfigurasi default. Saat pemrosesan, cocokkan transaksi dengan merchant default dan environment yang dipakai saat inisiasi. | Pembayaran gerai untuk transaksi default saja. |
| Route berslug BYOK | Resolusi slug ke tenant. Verifikasi dengan kredensial tenant. Teruskan identitas tenant yang terverifikasi. Di transaksi RLS yang sama dengan perubahan status, cocokkan provider order, tenant, jenis kredensial, dan environment dengan record pembayaran. | Pembayaran gerai untuk tenant yang sama saja. |

Pertahankan URL callback. Pilih pemroses sekali. Kegagalan verifikasi, ketidakcocokan identitas, atau hasil lookup ambigu tidak memicu verifier atau pemroses lain. Jangan mengandalkan field merchant dari body sebagai satu-satunya bukti. Untuk settlement, cocokkan ID transaksi, nominal integer dan mata uang dengan record server. Gunakan GET Status yang terautentikasi untuk rekonsiliasi. Periksa field identitas yang benar-benar dikembalikan oleh sandbox sebelum menjadikannya wajib.

Periksa apakah kolom historis sudah cukup untuk membedakan pembayaran default dari BYOK dan mengikat merchant saat inisiasi. Jika belum, tambahkan snapshot identitas nonrahasia bagi transaksi baru. Untuk transaksi lama yang ambigu, pakai pemulihan atau rekonsiliasi yang eksplisit. Jangan menebak merchant dari konfigurasi tenant saat ini.

## Penyimpanan dan API pengaturan gerai

- Tambahkan kolom nullable `signature_secret_key_ciphertext` pada `store_payment_credentials` lewat migrasi aditif baru. Nilai disegel dengan SecretBox dan AAD khusus jenis secret serta tenant, terpisah dari Server Key. Jangan menyalin Server Key lama ke kolom baru.
- Kontrak usulan untuk endpoint konfigurasi BYOK: field input opsional `signature_secret_key` yang hanya dapat ditulis. Field yang dihilangkan mempertahankan ciphertext. Nilai kosong eksplisit ditolak agar form tidak menghapus key tanpa sengaja. Response, log, audit payload, dan klien tidak mendapatkan nilai atau ciphertext.
- Gunakan fallback Server Key hanya untuk konfigurasi warisan tanpa ciphertext. Secret eksplisit yang gagal didekripsi harus gagal tertutup. Jangan mengaktifkan fallback silang setelah secret terpisah dikonfigurasi. Rotasi dengan dua secret dan batas waktu memerlukan desain terpisah bila dibutuhkan.
- Cek pergantian merchant atau environment bersama order masih pending. Sampai ada dukungan rekonsiliasi untuk kredensial sebelumnya, jangan memakai secret merchant baru untuk mengautentikasi callback transaksi lama.

## Implementasi dan verifikasi

1. Amankan kontrak lintas repo. Setujui field input baru dan respons saat callback tidak sesuai lane, tenant atau merchant. Perbarui Mermaid ERD, sequence dan trust boundary, lalu render ulang SVG sebelum perubahan kode atau skema.
2. Terapkan migrasi aditif dan plumbing SecretBox. Verifikasi migrasi fresh install, upgrade, rollback fixture, enkripsi/dekripsi, update tanpa field, dan tidak adanya nilai di response/log. Pertahankan RLS dan role non-owner.
3. Pisahkan pemrosesan callback dan tambahkan pengecekan identitas sebelum mutasi. Uji receipt sah, penolakan ketidakcocokan lane/tenant, deduplikasi, urutan event, amount, dan tidak adanya perubahan ledger pada penolakan dengan fixture lokal terisolasi.
4. Teruskan konfigurasi secret ke stack uji. Jalankan dua merchant sandbox dengan key terpisah dan callback HTTPS. Catat bukti pending, settlement, expiry dan GET Status. Tutup [gate pilot](ReleaseChecklistPrePr.md#gate-webhook-midtrans-untuk-pilot) hanya setelah kedua lane terbukti.

## Status implementasi lokal

- Diagram resmi ERD, trust boundary, dan payment sequence sudah mengikuti desain target dan sudah dirender melalui Mermaid API. Penanda di sumber menunjukkan bahwa diagram ini adalah target.
- Migrasi aditif 084 dan penyimpanan field hanya-tulis sudah dibuat. Penghilangan field mempertahankan secret untuk merchant/environment yang sama. Mengganti merchant atau environment ketika masih ada ciphertext memerlukan secret pengganti. Account clearance menghapus ciphertext.
- Status pengikatan callback dan aktivasi verifier tersedia di bawah. Gate pilot dan sandbox belum lulus. Konfigurasi merchant aktif belum diubah.

## Evaluasi diagram dan dokumentasi

- Sepuluh sumber Mermaid memiliki pasangan SVG yang dapat diparse sebagai XML. Tiga diagram BYOK dirender ulang melalui Mermaid API dengan respons HTTP 200. Tujuh pasangan lain tidak diubah karena tidak memodelkan penyimpanan secret atau pemilihan verifier secara langsung.
- Pemeriksaan 35 Markdown di Docs tidak menemukan target tautan relatif literal yang hilang untuk jenis file dokumentasi yang diperiksa. Ini pemeriksaan struktural, bukan pengesahan isi setiap dokumen.
- OpenAPI dan checklist sandbox mendokumentasikan penyimpanan secret, routing callback, dan bukti delivery sandbox yang masih diperlukan.
- Verifikasi lokal: go test ./... dan git diff --check lulus. PostgreSQL 18 terisolasi menguji migrasi 084 naik/turun serta SQL UPSERT aktual untuk simpan, pertahankan nilai saat field dihilangkan, tolak perubahan merchant/environment tanpa pengganti, dan terima pengganti. Fixture SQL tidak menjalankan seluruh migrasi historis atau RLS end-to-end.

## Pengikatan tenant callback

Callback berslug sekarang meneruskan UUID tenant yang dikembalikan verifier, melewati pemroses invoice platform, dan menolak ketidakcocokan tenant sebelum rekonsiliasi maupun transaksi mutasi. Transaksi RLS tetap memeriksa payment dan order yang dikunci. Migrasi aditif 085 menambah snapshot jenis kredensial, merchant, dan environment pada percobaan pembayaran Midtrans baru ketika identitas gateway tersedia.

## Snapshot identitas pembayaran

Pada checkout lokal, migrasi 085 dan inisiasi Midtrans menyimpan jenis kredensial (default atau BYOK), ID merchant dan environment dari gateway yang dipilih sebelum panggilan charge. Nilai ini bersifat internal. Data lama tetap null tanpa backfill. Pemulihan pending attempt dengan snapshot yang berbeda dari gateway saat ini ditolak sebelum panggilan jaringan. Replay yang sudah memiliki hasil tetap mengikuti perilaku sebelumnya.

Callback BYOK berslug, callback default untuk pembayaran yang memiliki snapshot, worker rekonsiliasi, dan refund memeriksa snapshot pada checkout lokal.

## Aktivasi verifier BYOK

Callback berslug kini memilih secret BYOK yang tersimpan dan mencocokkan tenant, jenis kredensial, merchant, dan environment sebelum mutasi. Pembayaran BYOK dengan snapshot ditolak pada callback bersama. Transaksi lama tanpa snapshot hanya diterima pada jalur Server Key legacy jika tenant belum menyimpan secret eksplisit. Rekonsiliasi transaksi lama sebelum memasang secret baru. Pemilihan verifier endpoint bersama tercatat pada status di bawah.

## Routing callback dan operasi historis

Pada endpoint bersama, server memeriksa tanda tangan terhadap verifier yang tersedia sebelum lookup. Lookup read-only melalui resolver invoice mengidentifikasi lane. Invoice platform wajib lolos verifier platform dan hanya masuk pemroses platform. Pembayaran default wajib lolos verifier default. Kegagalan proses platform tidak jatuh ke Lane 2. Callback BYOK berslug tetap memakai verifier tenant.

Worker pending, dispatch refund, dan worker status refund menyelesaikan gateway per pembayaran. Merchant, environment, serta jenis kredensial harus cocok dengan snapshot. Gateway default untuk transaksi default dipilih langsung meski gerai kini memiliki BYOK. Gateway BYOK wajib tersedia dan cocok. Tanpa snapshot, atau jika gateway historis sudah tidak tersedia, tidak ada panggilan otomatis ke provider dan transaksi memerlukan rekonsiliasi operasional. Snapshot pada invoice platform saat ini hanya menyimpan environment, sehingga rotasi merchant platform dengan invoice terbuka tetap tidak tercakup.

Template Compose demo sudah meneruskan kedua variabel signature secret pada checkout lokal. Validasi minimum satu merchant lulus melalui replay status bertanda tangan dari dua transaksi sandbox. Pengiriman webhook HTTPS, konfigurasi dua merchant, settlement, dan refund provider tetap perlu dibuktikan sebelum menerima pembayaran produksi. Lihat [bukti validasi](MidtransSandboxValidation.md#routing-callback-dan-operasi-historis).
