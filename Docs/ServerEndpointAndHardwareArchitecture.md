# Server Endpoint, Store Pairing, Local Persistence & Gerai Hardware Architecture (SaaS & ISO 27001 / 2026 Standard)

Dokumen ini merupakan referensi arsitektur untuk konfigurasi Server Endpoint, Store Pairing, Isolasi Data Lokal (DataStore, Tink AEAD, Room), Topologi Jaringan MikroTik, serta Spesifikasi Perangkat Keras dan Kelistrikan pada **Cassy POS** (`com.azuredevid.cassy`) dan **Cassy Manager** (`com.azuredevid.cassy.manager`).

---

## 1. Pemisahan SCAMPER & Zero Public Back-Office Attack Surface

1. **Cassy POS (`com.azuredevid.cassy`)**:
   - Fokus 100% pada operasional kasir cepat, KDS dapur/bar, manajemen meja real-time, pencetakan ESC/POS (LAN Port 9100 & Bluetooth SPP RFCOMM), dan antrean transaksi offline (`OfflineOrderDao`).
2. **Cassy Manager (`com.azuredevid.cassy.manager`)**:
   - Aplikasi native Android & iOS/iPadOS dengan tema `cassyManagerExecutive` untuk pemilik/manajer gerai.
   - Mengisolasi seluruh administrasi back-office (Audit Shift X/Z, konfigurasi BYOK Midtrans Lane 2, pembuatan **1-Scan Provisioning QR**, manajemen staf/RBAC, serta CMS katalog) tanpa mengekspos web portal admin publik.

---

## 2. Kebijakan Server Endpoint & Zero-Config Cloud Default

### Mengapa Cloud HTTPS Tidak Meminta Input End-User?
Pada aplikasi SaaS F&B modern, meminta staf kasir mengetik URL server secara manual meningkatkan risiko *human error* (salah ketik domain/protokol) dan *endpoint hijacking* (orang iseng mengarahkan tablet POS ke server penyerang untuk mencuri PIN dan token perangkat).

### Matriks Mode Endpoint Cassy POS
| Mode | Target URL | Akses pada Build `prod` | Mekanisme Keamanan |
|---|---|---|---|
| **Cloud HTTPS (Default)** | `BuildConfig.BASE_API_URL` (`https://api.abbdullaziz.online`) | Aktif otomatis sejak instalasi (Zero-Config). | TLS 1.3 System Trust Store + Tink Encrypted JWT/Cookie + Single-Flight Refresh. |
| **Local Store LAN (Edge)** | `https://pos-lokal.cassy.local` atau IP RFC1918 TLS | Terkunci di balik **PIN Owner/IT** atau **1-Scan Provisioning QR** dari Cassy Manager. | Composite `X509TrustManager` (System Root CA + Pinned Edge CA PEM dari QR) + Isolasi VLAN MikroTik. |
| **Local Emulator** | `http://10.0.2.2:8080` | **Dihapus total** dari UI build `prod`. Hanya aktif pada flavor `dev` / `debug`. | Khusus pengujian pengembangan lokal. |

---

## 3. Mitigasi Efek Domino, Split-Brain & Cache Poisoning

Perpindahan server secara sembarangan oleh pengguna dapat memicu efek domino fatal:
1. **Kehilangan Transaksi Offline (Orphaned Offline Queue)**:
   - Jika kasir mengganti server saat masih ada pesanan offline di `offline_pending_orders` (`syncStatus = 'PENDING_SYNC'`), pesanan tersebut akan dikirim ke server atau tenant yang salah.
   - **Solusi**: `ServerConfigViewModel.save()` memeriksa `pendingOfflineCount`. Jika `pendingOfflineCount > 0`, perpindahan server **ditolak keras** (`ERR_PENDING_OFFLINE_ORDERS`).
   - Selain itu, `.fallbackToDestructiveMigration()` pada `CassyDatabase` telah dihapus agar pembaruan skema aplikasi tidak pernah menghapus antrean transaksi offline.
2. **Kebocoran Sesi & Katalog Lintas Lingkungan (Cache Poisoning)**:
   - Jika endpoint diubah tanpa membersihkan sesi dan cache, JWT dari server lama akan ditolak (`401 Unauthorized`) atau menu dari gerai uji coba tetap tampil di layar kasir produksi.
   - **Solusi**: Saat perpindahan endpoint disetujui (dan antrean offline = 0), `onEnvironmentChanged` secara atomik menjalankan `sessionManager.clearSession(preserveDeviceBinding = false)` dan `catalogCacheDao.clearAll()`.

---

## 4. Topologi Jaringan Gerai (MikroTik RouterOS) & Perangkat Keras

### A. Standar Konfigurasi MikroTik Gerai
1. **Isolasi VLAN Wajib**:
   - `VLAN 10 (POS-INTERNAL)`: Jaringan khusus Tablet Cassy POS, KDS, Printer Thermal LAN (TCP 9100), dan POS Standalone Edge Server. Menggunakan SSID Wi-Fi 5GHz terdedikasi (WPA2/WPA3-Enterprise atau PSK terpisah).
   - `VLAN 20 (GUEST-WIFI)`: Jaringan publik untuk pengunjung yang mengakses Guest PWA. Wajib mengaktifkan *AP Client Isolation* dan aturan Firewall `drop forward in-interface=VLAN20 out-interface=VLAN10` agar tamu tidak dapat mengirim paket mentah ke port `9100` printer atau memindai Edge Server.
2. **DHCP Static Lease & Local DNS**:
   - Seluruh Printer LAN (`9100`) dan Edge Server wajib diikat menggunakan static DHCP lease berdasarkan MAC Address.
   - Tambahkan static DNS entry `pos-lokal.cassy.local` pada MikroTik DNS menuju IP statis Edge Server.
3. **Dual-WAN Failover**:
   - Port WAN 1 terhubung ke ISP Fiber utama, Port WAN 2 terhubung ke modem 4G/5G failover dengan *recursive routing check ping*.

### B. Spesifikasi Perangkat Keras & Periferal
| Perangkat | Spesifikasi Minimum & Standar Operasional |
|---|---|
| **Terminal Cassy POS / KDS** | Tablet Android 10+ (Target API 35+), CPU Octa-Core 2.0GHz+, RAM min 4GB (rekomendasi 6-8GB), Wi-Fi Dual-Band 5GHz (menghindari interferensi frekuensi 2.4GHz dengan Bluetooth Classic SPP), Bluetooth 5.0+, CameraX AF untuk QR, USB-C OTG / USB 3.1 untuk HID Scanner. |
| **POS Standalone Edge Server** | Mini PC Industrial / Fanless (Intel N100 / Core i3 atau ARM64 setara), RAM 8-16GB, NVMe SSD 256GB+ (endurance tinggi untuk PostgreSQL 18 WAL), Dual Gigabit LAN RJ45, menjalankan CassyBackend Go + PostgreSQL 18 RLS (`cassy_app` `NOBYPASSRLS`) + Local CA. |
| **Printer Thermal & Laci Uang (RJ11)** | Printer ESC/POS 58mm atau 80mm melalui **LAN TCP Port 9100** atau **Bluetooth Classic SPP RFCOMM** (`00001101-0000-1000-8000-00805F9B34FB`). Port **RJ11 (24V Solenoid)** terhubung ke laci uang, dipicu oleh pulsa `ESC p 0 25 250` (`0x1B 0x70 0x00 0x19 0xFA`) melalui `UnifiedEscPosPrinter` hanya jika `cashDrawerEnabled = true` dan event shift/pembayaran tunai teraudit. |
| **Kelistrikan & Proteksi Daya** | Router MikroTik, ONT Fiber, dan Edge Server wajib terhubung ke **UPS (600VA-1000VA)** dengan Automatic Voltage Regulation (AVR) untuk mencegah korupsi database akibat *brownout* atau mati listrik mendadak. Adaptor printer thermal 24V/2.5A dipasang pada jalur bebas beban motor berat (blender/mesin espresso) agar tegangan *kick pulse* RJ11 selalu stabil. |

---

## 5. Pencegahan ANR, Memory Leak & Observabilitas

1. **Zero Main-Thread Blocking I/O**:
   - Seluruh socket TCP Port `9100` (`PrinterPort9100Manager`), socket RFCOMM Bluetooth (`AndroidBluetoothEscPosManager`), dan probe kesehatan server (`ServerConfigViewModel.testConnection`) dieksekusi di `Dispatchers.IO` dengan batas waktu ketat (`withTimeout(4_500L)` untuk HTTP probe, `3_500L` untuk socket printer).
2. **Bluetooth Socket & CameraX Lifecycle Hygiene**:
   - `BluetoothSocket.close()` selalu dipanggil di blok `finally` setelah stream ESC/POS di-*flush*, mencegah kebocoran file descriptor Bluetooth pada tablet yang beroperasi 16 jam sehari.
3. **Structured Error & Audit Trail**:
   - Setiap kegagalan koneksi, penolakan perpindahan server karena antrean offline, dan kegagalan pemicu laci uang RJ11 dikembalikan sebagai domain state / `UiText` terstruktur tanpa mengekspos stacktrace mentah ke layar kasir.
