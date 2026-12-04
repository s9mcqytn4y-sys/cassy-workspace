# PRD Android Operasional Cassy

Status: Draft v0.1 (2026-11-18), menunggu keputusan Director pada bagian "Keputusan Terbuka".
Lingkup: aplikasi native Android `com.azuredevid.cassy` (`CassyClient/apps/android`) untuk operasional gerai F&B.

## 1. Ringkasan Eksekutif dan Rekomendasi

Rekomendasi: jadikan Android satu-satunya permukaan operasional (kasir, dapur, antrean, backoffice ringan), web tetap untuk landing, QR order tamu, dan layanan publik. Backend sudah jauh di depan klien: sekitar 130 path OpenAPI belum dipanggil PWA maupun Android, termasuk inventory, invoice, laporan, approval, KDS, meja/tab, pelanggan, promo, dan permintaan layanan sisi staf. Prioritas pertama bukan fitur baru, melainkan menutup celah itu berdasarkan `devices.role` (`pos`, `kds`, `backoffice`) dan feature flag per toko. Layar antrean tamu adalah halaman web dengan display token (K4).

Urutan yang disarankan:

1. **A0 Fondasi (1 sprint)**: targetSdk 36, edge-to-edge, strings ID/EN, perapihan utang P0.
2. **A1 Kasir lengkap (2 sprint)**: meja dan open bill, split bill, permintaan layanan, approval void/diskon, cetak.
3. **A2 Dapur dan antrean (1 sprint)**: mode KDS di Android, halaman antrean web `apps/web` dengan display token, dan kelola display token di backoffice Android.
4. **A3 Backoffice tablet (2 sprint)**: stok, laporan harian, staf dan PIN, promo, fitur toko.
5. **A4 Rilis Play Store (1 sprint)**: ASO, internal testing, staged rollout.

Pushback: jangan pecah ke multi-modul Gradle sekarang. Satu `:app` dengan paket fitur yang ketat sudah cukup sampai waktu build atau jumlah engineer menjadi masalah nyata.

## 2. Prinsip dan Batasan

- Web hanya untuk landing page, layanan web, dan QR order. Operasional dan manajemen berjalan di native.
- Uang selalu integer rupiah (`Long`). Klien tidak menghitung total otoritatif; total datang dari kuotasi server.
- Server key Midtrans tidak pernah masuk APK. Android memanggil backend Cassy, backend memanggil Midtrans dengan kredensial BYOK terenkripsi milik gerai.
- Isolasi tenant ditegakkan di server (RLS). Klien tidak pernah memilih `store_id` sendiri; identitas datang dari sesi perangkat yang dipasangkan.
- Stack: Kotlin, Compose, Koin, Ktor, DataStore + Tink. Room untuk cache katalog dan antrean offline (K1, diputuskan). Tanpa Hilt, Retrofit, Paging 3.

## 3. Kondisi Saat Ini

| Area | Sudah ada |
|------|-----------|
| Rute | `StorePairing`, `ServerConfig`, `PosCashier`, `StoreSettings`, `CatalogManagement` |
| Kasir | `PosLandscapeScreen`, kuotasi server, pembayaran tunai dan digital, shift (buka, tutup, kas masuk/keluar, X-report) |
| Pengaturan | Tab Midtrans BYOK, Printer, Brand CMS, Mode Layanan |
| Perangkat keras | ESC/POS port 9100, discovery printer LAN, routing tiket KDS, struk shift |
| Jaringan | Ktor, NSD discovery server lokal, health monitor, klien realtime |
| Offline | Room (`CassyDatabase`, cache katalog, antrean order offline, `OfflineSyncCoordinator`) |
| SDK | compileSdk/targetSdk 35, minSdk 26, versi 1.0.0 |
| Google Play services | Tidak ada dependensi GMS |

## 4. Celah Fitur Server vs Klien

Hasil pemindaian `OpenApi.yaml` terhadap kode `apps/web/src` dan `apps/android/app/src/main`. Path yang tidak dirujuk kedua klien, dikelompokkan dan dipetakan ke peran perangkat:

| Domain server | Peran pemakai | Fase |
|---------------|---------------|------|
| `tables`, `table-sessions`, `tabs` (open bill) | pos | A1 |
| `service-requests` sisi staf (ack, selesai) | pos, kds | A1 |
| `approvals` (void, diskon, refund) | pos, backoffice | A1 |
| `store/printers`, `print-agent` konfigurasi | pos | A1 |
| `kds` | kds | A2 |
| `public/queue` (halaman web TV), `display-tokens` (kelola di backoffice) | web, backoffice | A2 |
| `offline-submissions` | pos | A0 (selaraskan dengan antrean offline) |
| `inventory` | backoffice | A3 |
| `reports` | backoffice | A3 |
| `outlet-cash` | backoffice | A3 |
| `staff` PIN flows | backoffice, pos | A3 |
| `features` (flag toko) | backoffice | A3 |
| `store/devices` (role, rename) | backoffice | A3 |
| `customers`, `stamp-program`, `promotions` | pos, backoffice | A3 |
| `modifier-groups`, `sales-channels` | backoffice | A3 |
| `invoices`, `subscription invoices`, `clearance` | backoffice (owner) | A3 |
| `onboarding`, `legal` acceptance, `kyb` | owner, sekali jalan | A3 |
| `network/mikrotik` (profil, `generate-rsc`) | backoffice (owner) | A3 |
| `platform` | admin AzureDevID | Bukan Android, tetap internal |
| Webhook pembayaran, `print-agent` server-ke-server | server | Memang tidak dipanggil klien |

Catatan: angka 130 adalah hitungan heuristik (string path statis). Validasi per path dilakukan saat fase dikerjakan.

## 5. Peran Perangkat dan Persona

| Peran (`devices.role`) | Persona | Layar utama | Orientasi |
|------------------------|---------|-------------|-----------|
| `pos` | Kasir, pelayan | Kasir split-screen | Landscape |
| `kds` | Barista, koki | Papan tiket | Landscape |
| `queue_display` | Tidak dipakai di rilis satu (K4) | Diganti halaman web display token | - |
| `backoffice` | Owner, supervisor | Dashboard dan manajemen | Landscape, portrait diizinkan |

Aturan: satu perangkat satu peran. Peran ditetapkan owner di backoffice (`POST/PATCH /store/devices`, default `pos`, audit `DEVICE_ROLE_CHANGED`). Perangkat hanya membaca peran saat memuat katalog; saat ini belum ada event realtime, jadi perubahan berlaku pada muat ulang berikutnya. Aplikasi lalu pindah graf navigasi tanpa logout.

Penahan pindah peran (diputuskan 2026-11-18): perangkat `pos` yang masih punya shift terbuka atau order offline belum tersinkron tidak pindah peran. Perangkat tetap di graf `pos`, menampilkan banner "Peran perangkat diubah owner. Tutup shift dan sinkronkan order untuk beralih.", lalu beralih otomatis setelah keduanya bersih. Penahan ada di perangkat karena server tidak tahu shift per perangkat (shift terikat ke laci kas, bukan ke perangkat) dan tidak melihat antrean yang belum terkirim. Perangkat hilang atau rusak tetap ditangani dengan cabut perangkat.

## 6. Routing dan Arsitektur Informasi

```
Start
 ├─ ServerConfig (jika server belum diset)
 ├─ StorePairing (jika perangkat belum dipasangkan)
 └─ RoleGate (baca devices.role + feature flags)
     ├─ pos
     │   ├─ PosCashier (default)
     │   │   ├─ sheet: Meja / Open Bill        [flag open_bill]
     │   │   ├─ sheet: Split Bill              [flag split_bill]
     │   │   ├─ sheet: Pembayaran
     │   │   ├─ panel: Permintaan Layanan      [flag call_waiter]
     │   │   └─ modal: Approval PIN supervisor
     │   ├─ Shift (buka, tutup, kas, X-report)
     │   └─ StoreSettings (terkunci PIN)
     ├─ kds
     │   └─ KdsBoard                           [flag kds]
     └─ backoffice
         ├─ Dashboard Hari Ini
         ├─ CatalogManagement
         ├─ Inventory                          [flag stock]
         ├─ Laporan
         ├─ Staf dan PIN
         ├─ Perangkat
         ├─ Jaringan (MikroTik)            [owner]
         ├─ Fitur Toko
         ├─ Layar Antrean (display token)  [flag queue_display]
         └─ StoreSettings
```

Navigasi memakai Navigation Compose dengan rute bertipe (`CassyRoute` sealed). Satu `NavHost` per peran agar back stack tidak bocor antar peran.

## 7. Wireframe

Kanvas acuan: tablet 10 inci landscape, 1280 x 800 dp. Satuan dalam dp.

### 7.1 Kasir (pos)

```
┌────────────────────────────────────────────────────────────────────────────┐
│ Cassy  Shift: Rina 08:00   Meja 4 v   [Layanan 2]   Online   Struk  Menu   │ 56
├──────────┬──────────────────────────────────────────┬──────────────────────┤
│ Kategori │ Cari menu...                             │ Pesanan Meja 4       │
│          ├──────────┬──────────┬──────────┬─────────┤                      │
│ Kopi     │ Americano│ Latte    │ Kopi Susu│ Mocha   │ 2x Kopi Susu  46.000 │
│ Non Kopi │ 23.000   │ 28.000   │ 23.000   │ 30.000  │    - less sugar      │
│ Makanan  ├──────────┼──────────┼──────────┼─────────┤ 1x Croissant  25.000 │
│ Snack    │ ...      │ ...      │ ...      │ ...     │                      │
│          │          │          │          │         │──────────────────────│
│ 160dp    │ kartu 140x120, gap 12                    │ Subtotal      71.000 │
│ rel kiri │                                          │ Pajak (server)  7.810│
│          │                                          │ Total         78.810 │
│          │                                          │ [Simpan Bill] [BAYAR]│
└──────────┴──────────────────────────────────────────┴──────────────────────┘
             zona jempol kanan: BAYAR 64dp tinggi, lebar penuh panel 360dp
```

- Panel pesanan tetap di kanan (tangan dominan kasir umum). Opsi "tukar sisi" untuk kidal di pengaturan perangkat.
- Total selalu dari kuotasi server. Saat kuotasi berjalan, angka diberi skeleton, tombol BAYAR nonaktif.

### 7.2 Pembayaran (sheet kanan, 480dp)

```
┌──────────────────────────────┐
│ Bayar  Rp 78.810             │
│ [Tunai] [QRIS] [VA] [E-Wallet]│  segmented, 56dp
│──────────────────────────────│
│ Tunai diterima               │
│ [ 80.000 ] [100.000] [Pas]   │  chip nominal cepat
│ ┌───┬───┬───┐                │
│ │ 7 │ 8 │ 9 │  keypad 72dp    │
│ │ 4 │ 5 │ 6 │                │
│ │ 1 │ 2 │ 3 │                │
│ │000│ 0 │ < │                │
│ └───┴───┴───┘                │
│ Kembalian  Rp 1.190          │
│ [ Selesaikan Pembayaran ]    │  64dp
└──────────────────────────────┘
```

Metode digital tampil hanya jika BYOK terverifikasi dan metode aktif di toko.

### 7.3 Permintaan Layanan (panel pos)

```
┌ Permintaan Layanan ───────────── 2 ┐
│ Meja 7  Minta bill     2 mnt  [Ambil] [Selesai] │
│ Meja 3  Air putih      5 mnt  Diambil Budi [Selesai] │
└─────────────────────────────────────┘
```

Badge di top bar, bunyi pendek satu kali per permintaan baru, getar jika perangkat mendukung.

### 7.4 KDS (kds)

```
┌──────────────────────────────────────────────────────────────────────────┐
│ Dapur  Bar  | Baru 4  Proses 3  Siap 2              08:42   Online       │
├────────────────┬────────────────┬────────────────┬───────────────────────┤
│ #A012 Meja 4   │ #A013 Takeaway │ #A014 Meja 2   │ #A015 Meja 9          │
│ 03:12          │ 01:40          │ 00:35          │ 00:10                 │
│ 2 Kopi Susu    │ 1 Latte        │ 1 Mocha        │ 3 Americano           │
│  less sugar    │  oat milk      │                │                       │
│ 1 Croissant    │                │                │                       │
│ [   SIAP   ]   │ [  MULAI  ]    │ [  MULAI  ]    │ [  MULAI  ]           │
└────────────────┴────────────────┴────────────────┴───────────────────────┘
```

Warna umur tiket: normal, kuning lewat 5 menit, merah lewat 10 menit (ambang diatur per toko). Seluruh kartu adalah target sentuh; tombol 64dp.

### 7.5 Layar Antrean (web, display token)

```
┌──────────────────────────────────────────────────────────────┐
│ [Logo gerai]                                                 │
│        SEDANG DISIAPKAN              SIAP DIAMBIL            │
│        A013  A014  A015              A010  A011  A012        │
│                                                              │
│                 Terima kasih sudah menunggu                  │
└──────────────────────────────────────────────────────────────┘
```

Halaman `apps/web` dibuka di browser TV atau Android TV box. Owner membuat display token di backoffice Android; token hanya tampil sekali dan bisa dicabut. Data dari `GET /api/v1/public/queue` dan WebSocket kanal `queue` (tiket dari `POST /api/v1/public/queue/ws-ticket`), dengan fallback polling. Yang tampil hanya nomor antrean dan status. Layar memakai Screen Wake Lock API bila tersedia, tanpa input.

### 7.6 Backoffice Dashboard (backoffice)

```
┌──────────┬───────────────────────────────────────────────────────────────┐
│ Hari Ini │ Penjualan Rp 4.250.000   Transaksi 132   Rata-rata Rp 32.197 │
│ Katalog  ├───────────────────────────────┬───────────────────────────────┤
│ Stok     │ Menu terlaris                 │ Perlu tindakan                │
│ Laporan  │ 1. Kopi Susu  48              │ - 3 bahan di bawah minimum    │
│ Staf     │ 2. Latte      31              │ - 1 approval void menunggu    │
│ Perangkat│ 3. Croissant  22              │ - Shift Rina belum ditutup    │
│ Fitur    │                               │                               │
│ Setelan  │                               │                               │
└──────────┴───────────────────────────────┴───────────────────────────────┘
```

NavigationRail 80dp di kiri. Semua angka dari endpoint `reports`, tanpa agregasi di klien.

## 8. Ergonomi Tablet

- Target sentuh minimal 48dp, aksi uang dan aksi utama 64dp. Jarak antar target minimal 8dp.
- Aksi selesai (BAYAR, SIAP) di sepertiga bawah kanan. Aksi destruktif (void, hapus) tidak bersebelahan dengan aksi utama dan butuh konfirmasi.
- Tidak ada gestur tersembunyi sebagai satu-satunya jalan. Swipe boleh sebagai pintasan, tombol tetap ada.
- Respons sentuh maksimal 100 ms (ripple dan state pressed). Operasi jaringan menampilkan progres setelah 300 ms.
- Teks minimal 16sp untuk konten, angka total 28sp atau lebih, kontras WCAG 2.2 AA dari `tokens.json`.
- Sarung tangan dan tangan basah: hindari target di tepi layar 16dp terluar.
- `WindowSizeClass`: Expanded untuk tablet; Medium untuk tablet 8 inci portrait dengan panel pesanan sebagai bottom sheet.

## 9. Offline-first

- Sumber kebenaran tetap server. Offline hanya untuk menjaga kasir tetap bisa menerima pesanan tunai saat koneksi putus.
- Yang di-cache: katalog, modifier, harga, pengaturan toko, flag fitur. Kuotasi offline memakai aturan pajak dan servis terakhir dari server, lalu ditandai "perlu verifikasi" dan dikonfirmasi ulang saat sinkron.
- Antrean keluar (outbox) dengan idempotency key per order (UUID dibuat di perangkat), dikirim ke `offline-submissions`. Server menolak duplikat dengan key yang sama.
- Digital payment tidak tersedia saat offline. UI menyembunyikan metode itu dengan alasan yang jelas.
- Satu coordinator sinkron per proses (bukan per ViewModel), dipicu oleh WorkManager dengan constraint jaringan dan oleh event online dari health monitor.
- Konflik: server menang. Klien menampilkan perbedaan total ke kasir bila kuotasi akhir berbeda.

## 10. Jaringan

- Ktor client tunggal, timeout eksplisit (connect 5 s, request 15 s), retry dengan backoff hanya untuk GET dan request ber-idempotency key.
- Server lokal ditemukan lewat NSD. Fallback ke URL yang dikonfigurasi manual.
- Realtime: satu koneksi WebSocket per perangkat, reconnect dengan backoff dan jitter, resinkron state lewat REST setelah reconnect.
- TLS wajib untuk server publik. Network security config melarang cleartext kecuali alamat LAN privat untuk printer port 9100.
- Semua error jaringan dipetakan ke `DomainException` dengan pesan dari strings ID/EN.

## 11. Modularisasi

- Tetap satu modul `:app`. Paket per fitur: `ui/<fitur>`, `domain/<fitur>`, `data/<fitur>`, dengan aturan dependensi satu arah (ui ke domain, data ke domain).
- Pemicu pecah modul (salah satu terpenuhi): build inkremental di atas 60 detik, lebih dari 3 engineer Android aktif, atau varian aplikasi terpisah (misal APK khusus KDS).
- Jika pecah: `:core:designsystem`, `:core:network`, `:feature:pos`, `:feature:kds`, `:feature:backoffice`. Tidak sebelum pemicu terpenuhi.

## 12. Google Play Services dan API Android

- Tetap GMS-optional. Banyak perangkat POS (misal tablet tanpa sertifikasi Play) tidak membawa GMS. Fitur inti tidak boleh bergantung pada GMS.
- Boleh dipakai jika tersedia, dengan fallback:
  - Play In-App Updates untuk pembaruan fleksibel di luar jam sibuk.
  - Play Integrity API untuk menandai perangkat saat pairing (sinyal, bukan pemblokir).
- Kebijakan Play: rilis baru wajib menargetkan API level terbaru sesuai tenggat tahunan Play. Naikkan targetSdk ke 36 sebelum rilis pertama (utang P0).
- Android 15+ memaksa edge-to-edge. Semua layar memakai `WindowInsets` agar top bar dan tombol bawah tidak tertutup.
- Izin minimum: `INTERNET`, `ACCESS_NETWORK_STATE`, `CHANGE_WIFI_MULTICAST_STATE` (NSD). Tanpa izin lokasi dan tanpa izin penyimpanan.
- Backup: kecualikan DataStore sesi dan kunci Tink dari Auto Backup.

## 13. BYOK Best Practices

- Server key Midtrans gerai hanya dimasukkan sekali di layar Midtrans BYOK, dikirim ke backend lewat TLS, lalu tidak pernah disimpan atau ditampilkan lagi di perangkat. Layar hanya menampilkan status "terverifikasi" dan 4 karakter terakhir dari backend.
- Tidak ada log yang memuat key, token, atau payload pembayaran mentah.
- Metode digital otomatis dinonaktifkan di UI bila status BYOK tidak terverifikasi (sudah ada di `StoreSettingsViewModel`).
- Rotasi key: alur ganti key yang memverifikasi key baru sebelum menggantikan key lama.
- Komisi platform 0% pada Lane 2 ditampilkan di layar BYOK sebagai fakta, tanpa klaim pemasaran.

## 14. Branding

- Satu sumber warna: `packages/design-tokens/tokens.json`. Theme Compose dibangkitkan dari file itu (Pandan `#1F5F52`, Kunyit `#E9A23B`, Putih Tulang `#F7F5F0`, Tinta `#17211E`), bukan diketik ulang.
- Brand gerai (logo, nama) hanya muncul di struk, layar antrean, dan header. Warna aksi tetap palet Cassy agar kontras terjaga.
- Ikon aplikasi adaptive dan monochrome (themed icon).

## 15. Strategi ASO

- Nama: "Cassy POS: Kasir Kafe dan Resto" (maks 30 karakter, cek ulang saat input).
- Deskripsi singkat (80 karakter) fokus hasil: kasir, dapur, dan QR order dalam satu sistem untuk kafe.
- Kata kunci utama: aplikasi kasir, kasir kafe, POS resto, QRIS kasir, kitchen display. Validasi volume sebelum dikunci.
- Screenshot tablet landscape: kasir, pembayaran QRIS, KDS, layar antrean, dashboard owner. Teks overlay berbasis hasil, tanpa superlatif.
- Kategori: Business. Rating konten: semua umur.
- Rilis bertahap: internal testing, closed testing dengan gerai pilot, lalu production staged rollout 10%, 50%, 100%.
- Halaman listing ID dan EN. Metadata detail tetap di `apps/android/docs/GooglePlayAsoMetadata.md`.

## 16. Register Utang Teknis

| ID | Prioritas | Utang | Sumber |
|----|-----------|-------|--------|
| TD-01 | Selesai | Room disahkan, aturan AGENTS.md dan Docs diperbarui (2026-11-18) | Keputusan K1 |
| TD-02 | P0 | targetSdk 35, perlu 36 untuk rilis Play | `build.gradle.kts` |
| TD-03 | Selesai | String ViewModel pindah ke `strings.xml` ID/EN lewat `UiText` (2026-11-18) | 5 ViewModel |
| TD-04 | P1 | `enqueueCashOrder` tanpa pemanggil | Review Android |
| TD-05 | P1 | Sinkron offline bisa tumpang tindih per `PosViewModel` | Review Android |
| TD-06 | P1 | `runCatching` menelan `CancellationException` | Review Android |
| TD-07 | P2 | `ToneGenerator` di `CassySoundPlayer` tidak pernah dilepas | Review Android |
| TD-08 | P2 | Hex hardcoded di `PaymentView.tsx` (web) | Review web |
| TD-09 | P2 | String "mycaffe" sebagai input sha256 di seed | Review backend |
| TD-10 | P3 | Race `redispool.Pool.Close` (hanya di test) | Review backend |
| TD-11 | P1 | Sekitar 130 endpoint server belum dipakai klien | Bagian 4 |

## 17. Roadmap

| Fase | Isi | Kriteria selesai |
|------|-----|------------------|
| A0 Fondasi | TD-02, TD-03 (selesai), TD-05, TD-06, edge-to-edge, RoleGate | Unit test hijau, layar lolos inset di API 35 dan 36, bukti screenshot |
| A1 Kasir lengkap | Meja dan open bill, split bill, permintaan layanan staf, approval PIN, printer dari server | Alur pesan sampai bayar di meja lewat e2e instrumentasi |
| A2 Dapur dan antrean | RoleGate dari `GET /api/v1/device/catalog` (`device_role`) dengan penahan pindah peran (bagian 5), KdsBoard, halaman antrean web, kelola display token, pindah peran | Tiket dari pos muncul di kds dalam 2 detik pada LAN |
| A3 Backoffice | Dashboard, stok, laporan, staf, perangkat, fitur toko, promo, jaringan MikroTik | Owner bisa operasikan toko tanpa web admin |
| A4 Rilis Play | ASO, listing ID/EN, closed testing pilot, staged rollout | Lolos review Play, crash-free sesi 99,5% di pilot |

Setiap fase ditutup dengan bukti screenshot dari agen (Director tidak menguji manual).

## 18. Keputusan Terbuka

| ID | Pertanyaan | Rekomendasi |
|----|------------|-------------|
| K1 | Room tetap atau kembali ke DataStore + file JSON? | Diputuskan 2026-11-18: Room tetap, hanya untuk cache katalog dan antrean offline. Sesi dan kunci tetap di DataStore + Tink. |
| K2 | Peran perangkat ditetapkan dari backoffice atau dipilih di perangkat saat pairing? | Diputuskan (Q5 2026-11-17, sudah di backend): owner menetapkan dari backoffice, perangkat hanya membaca. |
| K3 | Kasir offline boleh menerima pesanan tanpa batas waktu? | Diputuskan 2026-11-18: 12 jam atau 200 order sejak sinkron terakhir (ADR-005 OF7, migrasi 070), bisa diatur per toko. Android wajib menegakkan batas ini di perangkat (A0). |
| K4 | Layar antrean di tablet terpisah atau di TV via browser? | Diputuskan 2026-11-18: halaman web dengan display token (W7, backend sudah ada). Alasan: layar publik tanpa penjaga tidak boleh memegang kredensial perangkat staf, dan TV murah cukup dengan browser. Peran `queue_display` tetap di skema, tidak dipakai di rilis satu. |
| K5 | Backoffice di Android saja atau tetap ada web admin? | Diganti 2026-11-23 (`Docs/PRD/PrdOpsAndPwaClose.md` K-03): backoffice owner menjadi app native terpisah `com.azuredevid.cassy.manager`, bukan peran `backoffice` di app POS. Sisa keputusan lama (tanpa web admin) tetap berlaku. Keputusan asli 2026-11-18: Android saja. `apps/web` tidak punya halaman admin dan tidak akan dibuat; owner memakai peran `backoffice` di tablet atau ponsel (portrait). Admin platform AzureDevID tetap alat internal terpisah. |
| K6 | Integrasi `network/mikrotik` masuk Android? | Diputuskan 2026-11-18: masuk A3 sebagai layar Jaringan di backoffice, khusus owner. Form profil (VLAN CIDR, subnet Winbox, port SFTP) memakai validasi server (422 untuk subnet tumpang tindih atau port 21). Hasil `generate-rsc` disimpan lewat Storage Access Framework (`ACTION_CREATE_DOCUMENT`, tanpa izin penyimpanan) dan menampilkan SHA-256 agar teknisi bisa memverifikasi file. Skrip tidak memuat kredensial. |
