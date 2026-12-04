# Plan Desktop POS (Cassy Kasir untuk PC Windows)

Status: DRAFT v1, menunggu approval Director. Tanggal: 2026-12-01. Owner desain: profile `architect`. Prasyarat: Android POS lulus E2E dan sudah ada rilis Play di track closed.

## 0. Ringkasan Eksekutif dan Rekomendasi

Rekomendasi: **jangan bangun Desktop POS sekarang.** Bangun dalam dua tahap:

1. **D0 (sekarang, tanpa kode baru):** gerai yang memakai PC dilayani dengan tablet atau terminal Android all-in-one plus `print-agent` yang sudah ada untuk printer LAN. Catat setiap gerai yang menolak karena wajib PC Windows.
2. **D1 (setelah syarat masuk terpenuhi):** Desktop POS dibangun dengan **Compose Multiplatform Desktop** di atas modul KMP yang diekstrak dari Android POS (skill `kotlin-multiplatform`). Satu basis kode Kotlin untuk Android dan Windows, offline queue memakai Room KMP, printer lewat adapter per platform.

Alasan: kasir Cassy saat ini hanya ada di Android (Kotlin Compose). PWA web adalah aplikasi tamu, bukan kasir. Semua opsi desktop berbasis web (Electron, Tauri, PWA terpasang) berarti menulis ulang UI kasir dan logika keranjang di TypeScript, lalu merawat dua implementasi. Itu melanggar prinsip anti-bloat dan AHA. Compose Desktop memakai ulang kode yang sudah teruji, dan stack-nya (Kotlin, Koin, Ktor, Room) sudah ada di daftar stack resmi.

Sanggahan untuk dicatat: belum ada data permintaan Desktop POS. Membangun target platform kedua sebelum Android POS dirilis memperlambat rilis yang sedang mengejar Play Store.

## 1. Opsi yang Dibandingkan

| Opsi | Reuse kode kasir | Offline | Hardware (printer USB, laci kas, layar pelanggan) | Biaya rawat | Verdict |
|---|---|---|---|---|---|
| A. Terminal Android all-in-one + `print-agent` | 100% (aplikasi yang sama) | Ada (Room) | Printer bawaan terminal, LAN via `print-agent` | Nol tambahan | **D0 sekarang** |
| B. Compose Multiplatform Desktop (KMP) | Tinggi setelah ekstraksi `shared/*` | Room KMP | Adapter JVM: raw print via Windows spooler, serial, LAN 9100, laci via pulsa ESC/POS | Satu basis Kotlin | **D1** |
| C. Electron atau Tauri membungkus UI kasir web baru | 0% (UI kasir web belum ada) | Harus dibangun (IndexedDB) | Butuh native bridge atau `print-agent` | Dua implementasi kasir | Tolak |
| D. PWA kasir terpasang di Chrome/Edge | 0% | Terbatas | Hanya lewat `print-agent` LAN | Dua implementasi kasir | Tolak |
| E. Menjalankan APK di Windows | Windows Subsystem for Android sudah dihentikan Microsoft | | | | Tidak tersedia |

## 2. Syarat Masuk D1

Semua harus benar sebelum kartu D1 pertama dibuat:

1. Android POS lulus E2E di tablet nyata (pairing, order, bayar, void, shift, struk) dan ada rilis Play di track closed.
2. Minimal 3 gerai pilot atau calon pelanggan menyatakan wajib PC Windows (dicatat oleh `growth` atau `pm`).
3. ADR KMP disetujui Director, dan diagram arsitektur di `Docs/Diagrams/` diperbarui lebih dulu (aturan diagram-first).
4. Versi Kotlin, Compose Multiplatform, Ktor, Koin, Room sudah dipin dari halaman rilis resmi.

## 3. Arsitektur Target D1

```mermaid
flowchart LR
    subgraph Shared["shared (commonMain)"]
        CORE[core: domain, uang Long, use case]
        DATA[data: Ktor client, Room KMP offline queue]
        UI[ui: layar Compose kasir]
    end
    AND[apps/android] --> CORE & DATA & UI
    DESK[apps/desktop JVM] --> CORE & DATA & UI
    DESK --> HW[Adapter hardware: printer spooler/serial/LAN, laci kas, layar pelanggan]
    DATA -->|HTTPS + WebSocket| API[(CassyBackend Go)]
    HW -.->|opsional| PA[print-agent LAN]
```

- **Sumber kebenaran tetap backend.** Desktop menyimpan cache katalog dan antrean order offline saja; total selalu dari kuotasi server.
- **Pairing perangkat** sama dengan Android: QR atau kode pairing, token perangkat disimpan di penyimpanan aman OS (Windows Credential Manager atau DPAPI), bukan file biasa.
- **Paket dan batas perangkat** mengikuti gate backend yang ada (`PLAN_LIMIT`); tidak ada logika lisensi di klien.
- **Printer:** prioritas (1) printer LAN 9100 langsung, (2) printer USB lewat Windows spooler mode RAW, (3) serial. Laci kas dibuka lewat pulsa ESC/POS ke printer.
- **Layar pelanggan:** jendela Compose kedua di monitor kedua.

## 4. Fase D1

| Fase | Isi | Profile | Bukti selesai |
|---|---|---|---|
| D1.0 | ADR KMP + diagram, pin versi | `architect` | ADR disetujui, `.mmd` dan `.svg` diperbarui |
| D1.1 | Ekstrak `shared/core` dari `apps/android` | `client` | Unit test Android tetap hijau, `commonTest` baru hijau |
| D1.2 | Ekstrak `shared/data` (Ktor, Room KMP) | `client` | Offline queue lulus test di Android |
| D1.3 | `apps/desktop` minimal: login pairing, katalog, keranjang, bayar tunai, cetak LAN | `client` | Demo jalan di PC Windows, screenshot |
| D1.4 | Printer USB spooler, laci kas, layar pelanggan | `client` | Uji di printer thermal nyata |
| D1.5 | Packaging MSI bertanda tangan, kanal update | `release` | MSI terpasang di PC bersih tanpa peringatan SmartScreen |
| D1.6 | Pilot 1 gerai, 1 hari operasional penuh | `qa-sec`, `pm` | Laporan pilot |

## 5. Keputusan Terbuka untuk Director

1. Sertifikat code signing untuk MSI (OV atau EV, biaya tahunan) dan siapa pemegangnya.
2. Mekanisme update: unduh manual dari web, atau updater otomatis.
3. Apakah Desktop POS termasuk semua paket atau hanya paket tertentu.

## 6. Risiko

| Risiko | Mitigasi |
|---|---|
| Ekstraksi KMP merusak Android POS yang sudah rilis | Strangler per modul, Android tetap aplikasi utama, gate `cassy-client-gate` di setiap kartu |
| Variasi driver printer USB di Windows | Prioritaskan printer LAN; daftar printer yang didukung |
| Dua platform menambah beban QA | Logika di `commonTest`, UI dibagi; QA desktop hanya alur kasir inti |
| Permintaan ternyata kecil | Syarat masuk D1 butir 2 menahan investasi sampai ada bukti |
