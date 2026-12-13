# ADR & SOP: Keamanan Store Pairing QR & Kredensial Perangkat Cassy POS

Dokumen ini mendefinisikan langkah respons insiden (SOP) untuk kebocoran QR pairing atau kredensial perangkat, standar hardening klien Android saat ini, dan arsitektur masa depan (short-lived single-use `pairing_token`).

## 1. Model Kredensial Backend Saat Ini

Backend (`cassy-backend`) memisahkan identitas perangkat POS dan otentikasi kasir:

| Aset | Format Token | Penyimpanan Server | Endpoint Terbit & Cabut |
|---|---|---|---|
| Device Credential | `<store_id>.<device_id>.<secret>` | Hash-only di database (`RegisterDevice`, secret tampil sekali) | `POST /api/v1/store/devices`, `POST /api/v1/store/devices/:id/revoke` |
| Staff Badge | `<store_id>.<badge_id>.<secret>` | Hash-only di database (`IssueBadge`, selalu wajib 6-digit PIN + lockout gagal) | `POST /api/v1/staff/:id/badge`, `POST /api/v1/staff/:id/badge/revoke` |

Pada sisi Android (`apps/android`), `StorePairingViewModel.parseQrPayload` saat ini menerima JSON QR dengan field `store_slug`, `email`, `badge`, dan `device_credential` atau `pairing_token`. Semua kredensial di perangkat disimpan terenkripsi dengan Google Tink + Android Keystore.

## 2. SOP Respons Insiden: Kebocoran QR Pairing

Jalankan langkah berurutan ini bila QR pairing kasir/perangkat difoto, tersebar ke luar gerai, atau tablet hilang:

1. **Identifikasi objek yang bocor:** pastikan apakah QR berisi `device_credential`, `badge`, atau keduanya.
2. **Cabut Device Credential segera:** panggil `POST /api/v1/store/devices/:id/revoke`. Efek backend:
   - Semua request dari perangkat itu langsung ditolak dengan HTTP `401 DEVICE_INVALID`.
   - Verifier PIN offline serta akses `/api/v1/device/catalog` dibatalkan seketika.
3. **Cabut Staff Badge bila QR staf ikut bocor:** panggil `POST /api/v1/staff/:id/badge/revoke`. Meski login badge tetap membutuhkan PIN 6 digit dengan proteksi lockout, pencabutan memutus token lama secara permanen.
4. **Terbitkan kredensial pengganti hanya di outlet fisik:** gunakan `POST /api/v1/store/devices` untuk tablet pengganti dan pairing ulang secara langsung, lalu pastikan tablet yang tidak dikenali keluar dari sesi (`StorePairing` locked state).
5. **Audit log akses:** periksa log otentikasi tenant untuk percobaan login dari IP atau jam operasional di luar kebiasaan gerai.

## 3. Hardening Klien Android (Baseline Saat Ini)

- **Scan ulang bersih:** membuka pemindai kamera, membuka dialog USB Scanner, atau menghapus QR pada `StorePairingViewModel` membersihkan error validasi form sebelumnya agar operator tidak terkecoh oleh error lama.
- **Region of Interest (ROI) pemindai:** `CameraQrScannerView` memfilter hasil ML Kit melalui `isInsideCenterRoi` hanya pada kotak bidik tengah agar QR acak di pinggir meja tidak ikut terbaca.
- **Validasi URL Server ketat:** `ServerConfigViewModel` memvalidasi skema `http`/`https`, host non-kosong, dan rentang port `1..65535`, serta menampilkan peringatan cleartext (`showCleartextWarning`) untuk HTTP non-loopback agar kredensial tidak dikirim lewat jaringan terbuka tanpa HTTPS.
- **Copy aman untuk kasir:** UI tidak menampilkan jargon teknis (`JSON`, `payload`, `HID`) di layar kasir.

## 4. ADR: Short-Lived Single-Use `pairing_token`

Status: backend Implemented & Tested (`cassy-backend` PR #148, migrasi `000066`). UI generator QR Owner dan sambungan Android masih Planned.

### Konteks & Masalah
Membungkus `device_credential` jangka panjang ke dalam QR statis di Owner Dashboard membuat risiko kebocoran foto QR tetap berlaku hingga owner melakukan revoke manual.

### Keputusan Arsitektur (Backend + Owner Dashboard + `apps/android`)
1. **Owner Dashboard:** belum memiliki UI pembuat QR pairing gerai (tercatat di `docs/TechDebt.md` A1). Ketika dibangun, QR tidak boleh menanamkan secret perangkat permanen.
2. **Penerbitan token (`cassy-backend`):**
   - `POST /api/v1/pos/devices/pairing-token` (staf dengan izin `device.manage`, body `{name, prefix}`) menerbitkan `pairing_token` single-use ber-TTL 5 menit. Respons `201`: `{pairing_token, store_slug, expires_at}` dengan `Cache-Control: no-store`.
   - Format token sama dengan kredensial perangkat: `<store_id>.<token_id>.<secret>`. Server hanya menyimpan hash SHA-256 secret, `expires_at`, `consumed_at`, dan `device_id`. Batas TTL 5 menit juga dikunci oleh constraint database.
   - Nama dan prefix perangkat ditentukan owner saat token terbit; kuota perangkat paket langganan dan keunikan prefix dicek saat terbit dan diulang saat penukaran.
   - QR di Owner Dashboard hanya memuat `store_slug`, `pairing_token`, dan opsional `api_base_url`.
3. **Penukaran token (`cassy-backend`):**
   - `POST /api/v1/pos/devices/pair` (publik, body `{pairing_token}`; token tidak pernah dikirim lewat URL) mengunci baris token, membuat perangkat, dan mengisi `consumed_at` dalam satu transaksi. Respons `201` berisi `Device` dengan `credential` yang tampil sekali.
   - Token rusak, tidak dikenal, kedaluwarsa, sudah dipakai, atau toko/penerbitnya nonaktif ditolak seragam dengan `401 PAIRING_TOKEN_INVALID`. Dua penukaran bersamaan atas token yang sama hanya menghasilkan satu perangkat.
   - `402 PLAN_LIMIT_REACHED` bila kuota perangkat paket penuh; `409 CONFLICT` bila prefix sudah dipakai.
   - Penerbitan dan penukaran tercatat di `audit_logs` (`DEVICE_PAIRING_TOKEN_ISSUED`, `DEVICE_PAIRED`) tanpa menyimpan secret.
4. **Klien Android:** `StorePairingViewModel.parseQrPayload` sudah menerima field `pairing_token`. PR implementasi berikutnya memanggil `POST /api/v1/pos/devices/pair` sebelum login staf, menyimpan `credential` hasil penukaran lewat Tink, lalu membuang `pairing_token`. Pesan untuk kasir saat `401 PAIRING_TOKEN_INVALID`: minta QR baru ke owner.
# Respons Android terhadap penolakan binding

Android memeriksa profil pada saat aplikasi aktif dan setelah realtime tersambung. Respons HTTP 401 berkode DEVICE_INVALID dari endpoint perangkat membuat layar operasional terkunci. Penghapusan sesi, kredensial perangkat, cookie, dan PIN verifier lokal harus berhasil sebelum operator dapat membuka pairing ulang. Koneksi realtime POS/KDS mengikuti scope sesi pada navigasi utama. Penyimpanan antrean Room terpisah dari penghapusan binding.

Gangguan transport atau HTTP 503 mempertahankan binding. Refresh staf yang menerima HTTP 401 berkode `DEVICE_INVALID` menghapus sesi, binding dan PIN verifier lokal. Kedaluwarsa sesi biasa mempertahankan binding agar kasir dapat masuk ulang.

Migrasi `000088` menambahkan relasi opsional dari `auth_sessions` ke perangkat pada outlet yang sama. Login dengan kredensial perangkat mengunci baris perangkat sampai sesi tersimpan. Pencabutan menandai perangkat dan sesi terkait dalam satu transaksi tenant. Akses HTTP dan penukaran tiket realtime berikutnya menolak sesi tersebut. Koneksi WebSocket aktif ditutup saat pemeriksaan sesi berikutnya, dengan interval bawaan 30 detik. Sesi lama dan login tanpa kredensial perangkat tetap mengikuti aturan otorisasi serta kedaluwarsa sesi sebelumnya. Uji integrasi PostgreSQL mencakup HTTP, refresh, redeem tiket, WebSocket aktif, serta akses kasir yang sama dari perangkat lain.

Backend menerbitkan verifier perangkat dengan TTL 72 jam. Android menyimpan `expires_at` bersama verifier lokal di DataStore terenkripsi. Verifier lama tanpa timestamp, timestamp tidak sah, sesi tanpa binding, dan sesi yang wajib mengganti PIN tidak memberikan izin offline. Perubahan PIN menghapus izin lokal sampai staf masuk ulang secara online. Batas lokal mengikuti jam perangkat.

Izin diperiksa sebelum mencatat penjualan tunai offline dan saat PIN Owner/Manager dipakai untuk membuka pengaturan server. Penjualan tetap membutuhkan shift aktif dan snapshot katalog dari outlet yang sedang dipakai. Kedaluwarsa menghentikan penjualan offline baru dan mempertahankan pesanan yang sudah tercatat. Sinkronisasi memakai keputusan server berdasarkan kredensial perangkat serta data yang berlaku saat pesanan dibuat.

Selama POS aktif, probe online mencoba kembali antrean yang tersisa. Kesalahan transport mempertahankan `PENDING` dan pengenal order yang sama. Pencabutan dari cloud diketahui saat koneksi pulih. Grant pairing offline dan pengalihan koordinator dari POS ke station cadangan masih membutuhkan protokol dan bukti di perangkat.
