# PRD Ops and PWA Close: Cassy Release One (Pre-A3)

**Versi:** 2.7.0-draft
**Tanggal:** 23 November 2026
**Status:** DRAFT, menunggu keputusan Director pada bagian 9
**Menggantikan:** prioritas eksekusi di `PrdPreA3ReleaseOne.md` bagian 6B. Dokumen lain tetap berlaku untuk detail teknis.

---

## 1. Ringkasan Eksekutif dan Rekomendasi

Cassy sudah punya backend yang lebih lengkap dari kliennya (sekitar 130 path server belum dipakai klien). Masalahnya bukan fitur kurang, tetapi **lifecycle operasional harian belum pernah terbukti utuh dari buka shift sampai Z-report** di satu rangkaian test otomatis, dan tidak ada perangkat fisik untuk membuktikannya.

Rekomendasi:
1. **Bekukan fitur baru** sampai Ops Close Gate (bagian 4) dan PWA Close Gate (bagian 5) hijau. A3 (Cassy Manager) tidak dibuka sebelumnya.
2. **Ganti perangkat fisik dengan simulator yang bisa dibuktikan di CI**: printer ESC/POS virtual (TCP 9100 yang merekam byte dan merender struk ke PNG), emulator Android di GitHub Actions yang menembak stack Docker sungguhan, dan Playwright untuk PWA. Bukti = artefak CI, bukan klaim.
3. **Role `manager` dan penegakan feature flag di server** masuk sebelum A3, karena ini yang memungkinkan delegasi akses owner ke Cassy POS tanpa membuka aplikasi Manager.
4. **Modularisasi bertahap, bukan rewrite**: backend per bounded context, Android tetap `:app` sampai kode bersama dengan Cassy Manager benar-benar ada (lihat K-03).

## 2. Lingkup

| Masuk | Tidak masuk (sampai gate hijau) |
|---|---|
| Lifecycle harian kasir, meja, KDS, antrean, X/Z, offline | Cassy Manager A3 (BI, FAT, supply chain, white-label CMS UI) |
| Guest PWA: pesan, bayar, split, panggil pelayan, tracker, struk | Pricing, enforcement paket baru, landing page |
| Role `manager`, flag server-side, approval PIN | Integrasi ojol API, payroll, ritel multi-satuan (lihat K-01) |
| Docker lokal + Nginx + cloudflared sebagai lingkungan uji tunggal | Migrasi VPS produksi |
| Test harness hardware virtual | Sertifikasi hardware nyata (menunggu perangkat) |

## 3. Riset Kompetitor (fokus fitur, 23 Nov 2026)

| Pemain | Yang relevan untuk ops close | Celah yang bisa Cassy isi |
|---|---|---|
| ESB (enterprise F&B ID, 30.000+ resto) | POS + ESB Kitchen (KDS) + Core ERP central kitchen, denah meja, gabung meja, split bill | Berat dan sales-led; Cassy menang di onboarding mandiri dan QR tamu tanpa install |
| majoo | KDS dan self order hanya di paket Prime; KDS wajib order lewat kasir majoo | Cassy: KDS + QR + antrean TV sejak paket awal, tamu bisa pesan langsung |
| Moka (GoTo) | Meja, resep potong stok otomatis, multi-outlet; catatan publik soal delay sinkron offline | Sinkron offline idempoten dengan batas 12 jam/200 order sudah ada di Cassy, perlu dibuktikan |
| Toast (benchmark global) | Offline mode: tetap terima order dan kirim ke KDS saat internet putus, tetapi tidak bisa tutup cek atau rekonsiliasi kas | Standar yang layak ditiru: definisikan eksplisit apa yang boleh dan tidak boleh offline |
| Qasir, Pawoon | Segmen kecil, tiket dapur cetak, aplikasi waiter | Tidak ada pembeda baru |

Kesimpulan riset: fitur inti Cassy sudah setara atau di atas pemain lokal di kelas harganya. Pembeda yang belum terbukti adalah **keandalan offline dan KDS di LAN**. Itu yang harus dibuktikan, bukan ditambah fitur.

Sumber: [esb.id POS](https://esb.id/en/solusi/produk/pos), [ESB KDS](https://www.esb.id/en/inspirasi/apa-itu-kitchen-display-system), [majoo KDS](https://majoo.id/majoo-kds), [majoo Prime F&B](https://majoo.id/prime/fnb), [Review Moka (HashMicro, bias kompetitor)](https://www.hashmicro.com/id/blog/review-aplikasi-moka-pos/), [Toast Offline Mode](https://support.toasttab.com/en/article/Offline-Mode-Using-Toast-During-a-ISP-Outage).

## 4. Ops Close Gate (Cassy POS Android + Backend)

Gate dianggap hijau hanya bila setiap baris punya bukti otomatis di CI.

| ID | Alur | Bukti wajib |
|---|---|---|
| OPS-01 | Buka shift, kas awal, kas masuk/keluar | Instrumented test emulator + screenshot |
| OPS-02 | Order counter tunai dan QRIS (Midtrans sandbox) | Instrumented test + struk PNG dari printer virtual |
| OPS-03 | Meja: buka tab, tambah ronde, pindah/gabung meja, tutup tab | Instrumented test, tiket dapur tidak tercetak ulang |
| OPS-04 | Split rata dan per item, struk per bagian memuat item per orang | Test backend + struk PNG |
| OPS-05 | Void dan refund dengan approval PIN owner/manager | Test backend + WS `approval.decided` di emulator |
| OPS-06 | KDS: tiket muncul, bump, recall, routing per stasiun | Latensi POS ke KDS < 2 detik diukur di CI (p95) |
| OPS-07 | Antrean TV web via display token | Playwright live: nomor antrean muncul di DOM (tanpa screenshot) |
| OPS-08 | X-report tengah shift, tutup shift blind count, Z-report per shift + ringkasan hari | Test live Android + teks struk X/Z di `escpos-sink` |
| OPS-09 | Offline: putus jaringan, order tunai, cetak lokal, sinkron ulang tanpa duplikat | Test emulator dengan toxiproxy atau airplane mode emulator |
| OPS-10 | Role `manager` dan flag server-side (`split_bill` dll) ditegakkan di endpoint | Test integrasi 403 per role/flag |
| OPS-11 | Printer `copies` dan `footer` dari server dipakai | Struk PNG |
| OPS-12 | EDC: tender kartu manual dengan nomor referensi (tanpa integrasi EDC) | Test backend + layar (lihat K-05) |

Aturan offline (mengadopsi pola Toast): boleh terima order tunai, kirim ke KDS lokal, cetak LAN. Tidak boleh tutup shift, refund, atau approval saat offline.

## 5. PWA Close Gate (`apps/web`)

| ID | Alur | Bukti wajib |
|---|---|---|
| PWA-01 | Scan QR meja, katalog, modifier, keranjang tersimpan | Playwright mobile + desktop |
| PWA-02 | Quote server, `QUOTE_CHANGED`, `UNAVAILABLE` | Playwright dengan fixture perubahan harga |
| PWA-03 | Bayar QRIS/VA/e-wallet sandbox, status, struk `/r/[code]` | Playwright terhadap stack Docker |
| PWA-04 | Split per tautan `/bagian/[token]`, salin VA, countdown, white-label badge | Playwright |
| PWA-05 | Panggil pelayan, cooldown, mute per meja | Playwright + event WS di POS |
| PWA-06 | Tracker pesanan dan ETA stasiun | Playwright |
| PWA-07 | Maintenance 503, offline, error state | Playwright dengan Nginx maintenance |
| PWA-08 | Rate limit ramah NAT kafe: GET katalog/CMS 120 req/menit/IP + micro-cache Nginx | Load test k6 50 klien satu IP, 0 x 429 di GET |
| PWA-09 | Lighthouse mobile: Performance >= 85, A11y >= 95, CLS < 0.1 | Artefak Lighthouse CI |
| PWA-10 | i18n ID/EN lengkap, nol string hardcoded | Lint + test |

## 6. Strategi Uji Tanpa Perangkat Fisik

| Perangkat | Pengganti | Lokasi |
|---|---|---|
| Printer ESC/POS LAN | Container `escpos-sink`: TCP 9100, simpan byte, render ke PNG/teks | `Docker/Core` profil `test` |
| Printer Bluetooth | Fake `BluetoothEscPosManager` di test + kontrak byte identik dengan LAN | Unit test Android |
| Tablet kasir/KDS | Emulator Android API 35/36 tablet di GitHub Actions | `android-ci.yml` job baru |
| Jaringan putus | Toxiproxy di depan API | Profil `test` |
| EDC | Tender manual berreferensi | Tidak disimulasikan |
| TV antrean | Playwright viewport 1920x1080 | `web-ci.yml` |

Kontrak uji hardware fisik ditulis sebagai test case ketat (`Docs/Reports/HardwareTestCases.md`) untuk dijalankan saat perangkat ada. Status gate ditulis "lulus simulasi, fisik belum".

## 7. Modularisasi

| Repo | Kondisi | Langkah |
|---|---|---|
| Backend | 105 file datar di `internal/service` | Kelompokkan per bounded context (`order`, `payment`, `table`, `kds`, `shift`, `catalog`, `inventory`, `platform`) bertahap per sentuhan, tanpa ubah kontrak API. Tambah test arsitektur (import boundary) |
| Android | `:app` tunggal, package `ui/*` per fitur | Tetap `:app` sampai A3. Tegakkan batas package dengan Konsist. Ekstrak `:core:*` hanya saat Cassy Manager mulai (lihat K-03) |
| Web | `features/*` | Sudah per fitur, cukup |
| iOS | 2 view (`PosRegisterView`, `SplitSettlementView`) | Lihat K-04 |

## 8. Sprint Plan (1 minggu per sprint, agen eksekusi, Director review PR)

| Sprint | Tanggal | Tujuan | Isi | Exit |
|---|---|---|---|---|
| S0 | 24-28 Nov | Fondasi uji | `escpos-sink`, Toxiproxy, `Core/DockerComposeTest.yml`, job emulator Android terhadap Docker di CI, Playwright terhadap Docker | Selesai 2026-11-23 (branch `chore/s0-live-e2e` di cassy-docker dan cassy-client, CI `Web Live E2E` dan `Android Live E2E` hijau). Render struk ke PNG dipindah ke S2 |
| S1 | 1-5 Des | Server-side truth | Role `manager` (RBAC + seed + migrasi), penegakan flag di endpoint (`split_bill` dll), tender EDC manual, rate-limit NAT + micro-cache | OPS-10, OPS-12, PWA-08 |
| S2 | 8-12 Des | Lifecycle kasir | OPS-01..05, OPS-11, OPS-12; TD-06 di jalur uang | Test live hijau, isi struk di-assert sebagai teks (detail di bagian 10) |
| S3 | 15-19 Des | Dapur, antrean, laporan | OPS-06..08, ukur latensi KDS | p95 < 2 detik di CI. Lulus 2026-11-24: p95 451 ms, client #132 menunggu merge |
| S4 | 22-24 Des, 29-31 Des | Offline + PWA | OPS-09, PWA-01..07, PWA-10 | Semua gate PWA kecuali Lighthouse |
| S5 | 5-9 Jan | Hardening dan close | PWA-09, targetSdk 36 (TD-02), test arsitektur backend, `HardwareTestCases.md`, update diagram | Ops dan PWA Close Gate hijau, buka A3 |

Velocity asumsi: 1 Director (review/merge) + agen. Kapasitas efektif dipotong 30 persen untuk review dan CI flake. Sprint akhir Desember dipotong karena libur.

Risiko utama:
1. Emulator di GitHub Actions lambat dan flaky (sudah pernah CI hang 6 jam). Mitigasi: `timeout-minutes`, retry 1x, matrix kecil.
2. Midtrans sandbox tidak stabil saat CI. Mitigasi: e2e pembayaran pakai stub server di CI, sandbox nyata hanya di smoke harian.
3. Scope creep dari ide A3. Mitigasi: freeze fitur sampai S5.

## 9. Keputusan

| ID | Pertanyaan | Status |
|---|---|---|
| K-01 | Retail masuk Release One? | Diputuskan 2026-11-23: F&B dulu. Retail sederhana (barcode, tanpa meja/KDS) setelah A3 |
| K-02 | iOS ikut gate Release One? | Diputuskan 2026-11-23: tidak. iOS mulai setelah Android ops close, memakai kontrak API yang sudah stabil |
| K-03 | Cassy Manager app terpisah atau peran `backoffice` di app POS? | Diputuskan 2026-11-23: app terpisah `com.azuredevid.cassy.manager`. `PrdAndroidOperasional.md` K5 diganti. Android dipecah ke `:core:*` saat A3 dimulai |
| K-04 | Delegasi manager ke POS: role `manager` saja atau granular per permission? | Diputuskan 2026-11-23: role `manager` = semua hak kasir + force-close shift, kelola laci kas, approve void/refund/diskon, kelola menu, ketersediaan item, meja dan QR, perangkat, baca laporan X/Z dan keuangan. Tetap khusus owner: pengaturan toko (BYOK, flag), kelola staf, invoice B2B, HPP/biaya, refund transfer bank, pengeluaran kas outlet. Permission granular per staf ditunda ke A3 |
| K-05 | EDC: tender manual atau integrasi bank? | Diputuskan 2026-11-23: tender manual dengan nomor referensi, dicatat di ledger |

## 10. Plan S2 (diputuskan lewat grill 2026-11-24)

| ID | Keputusan |
|---|---|
| S2-Q1 | Hybrid: lifecycle lengkap diuji lewat repository Ktor asli dari emulator ke stack Docker; satu smoke UI per alur bayar (tunai, EDC) |
| S2-Q2 | Data uji dari seed khusus backend `db/seeds/E2eLifecycle.sql`: toko `e2e-kasir`, dua laci tanpa shift terbuka, owner/manager/kasir ber-PIN tetap, tiga produk, printer LAN `10.0.2.2:9100` |
| S2-Q3 | Tanpa PNG atau screenshot struk: test meng-assert teks struk dari `escpos-sink` (total server, label metode, item, kembalian); byte mentah jadi artefak CI |
| S2-Q4 | TD-06 hanya di jalur pembayaran, shift, dan cetak struk, plus cek CI yang menolak `runCatching` baru di fungsi `suspend`. TD-05 sudah lunas (Mutex). TD-04 (`enqueueCashOrder` tanpa pemanggil) pindah ke S4 bersama OPS-09 |
| S2-Q5 | Stack test membangun image API dari branch backend bernama sama bila ada, selain itu `cassy-api:main` |
| S2-Q6 | Required check: Android Live E2E, Web Live E2E, unit/lint, backend CI. Android UI Screenshots jadi advisory (manual/nightly). Test live boleh retry 1x |

Urutan kerja: seed backend, stack Docker memuat seed, script CI client membangun API dari branch, test live Android, smoke UI dan TD-06, lalu branch protection.

## 11. Plan S3 (diputuskan lewat grill 2026-11-24)

Temuan kode: backend sudah punya KDS (`/api/v1/kds/tickets`, transisi queued > preparing > ready > served, recall ready > preparing, event `kds.*` lewat outbox relay `LISTEN outbox` + WebSocket), antrean publik (`/public/queue` + display token), X/Z per shift dan ringkasan hari (`/reports/summary`). Android sudah punya `KdsViewModel` realtime, cetak X/Z, layar antrean TV. S3 = bukti live, bukan fitur baru.

| ID | Keputusan |
|---|---|
| S3-Q1 | Latensi diukur dari kirim pesanan sampai tiket ada di state `KdsViewModel` lewat WebSocket, jam monotonic dalam satu proses. 20 pesanan, gagal bila p95 >= 2000 ms, artefak `KdsLatency.json` |
| S3-Q2 | Gate latensi di jaringan bersih, plus satu test putus-sambung: Toxiproxy mati 5 detik, 2 pesanan dibuat lewat API host, keduanya wajib muncul di board dalam 5 detik setelah reconnect tanpa duplikat |
| S3-Q3 | Tablet KDS login sebagai `kitchen.e2e` (seed baru). Pesanan dibuat lewat HTTP dengan token kasir. Diuji: board dapur hanya tiket dapur, bump sampai served, recall sekali, bump tiket bar oleh kitchen ditolak 403 |
| S3-Q4 | Antrean web live (`/antrean#t=<token>`): nomor muncul di disiapkan, pindah ke siap dalam 3 detik setelah bump ready, hilang setelah served, revoke token mengembalikan layar ke form token. Android TV di luar gate |
| S3-Q5 | X/Z dibuktikan dengan delta `/reports/summary` sebelum dan sesudah satu shift (1 tunai + 1 EDC). Kasir tidak menerima `expected_cash` di X, manager menerima. Teks struk X dan Z di-assert dari `escpos-sink` |
| S3-Q6 | Test latensi ada di job live yang sama (required). Retry hanya mengulang kelas yang gagal, `KdsLatency.json` dari semua percobaan diunggah |
| S3-Q7 | Bug produk kecil (< ~50 baris, satu repo) masuk commit terpisah di PR test. Bug besar atau backend: PR fix sendiri, test tetap merah sampai fix merge. Tidak ada `@Ignore` |

Urutan kerja: seed `kitchen.e2e` (PR backend), test live Android KDS + latensi + reconnect, X/Z delta, retry per kelas, test antrean web live, update `Todo.md`/`Status.md`.

## 12. Plan S4 (diputuskan lewat grill 2026-11-24)

Temuan kode: backend offline (ADR-005, `POST /device/offline-orders/sync`, re-price dari snapshot `catalog_version`, `price_delta`, batas OF7) sudah lengkap. Client Android punya `OfflineSyncCoordinator`, tetapi `enqueueCashOrder` tanpa pemanggil (TD-04), jadi kasir tidak bisa jualan saat offline. Cup label TSPL (`printfmt.Labels`, W8) sudah ada di backend lewat print agent. PWA punya ~50 test mock; live baru 2.

| ID | Keputusan |
|---|---|
| S4-Q1 | Total offline = estimasi lokal dari snapshot `/device/catalog` (harga varian, service, tax, pembulatan tunai; tanpa promo), ditandai "OFFLINE - angka resmi menyusul". Server tetap otoritatif (`price_delta`). Test kontrak membandingkan estimasi dengan quote server untuk keranjang yang sama |
| S4-Q2 | Mode offline otomatis: probe health gagal 2x berturut-turut atau pembayaran tunai gagal karena jaringan (order dialihkan ke antrean, idempotency key sama). Banner "Mode offline: hanya tunai"; QRIS dinamis, EDC, tab, split, void, refund, tutup shift dinonaktifkan. Kembali online dan sinkron otomatis |
| S4-Q3 | Cup label: tambah waktu cetak dan nomor meja ke `Labels`, print agent masuk stack test, test live 3 Iced Latte = 3 stiker `1/3..3/3` |
| S4-Q4 | UI/UX hanya layar yang disentuh S4 + pola murah: 7 `collectAsState()` ke `collectAsStateWithLifecycle`, 2 `Dispatchers.IO` di `ui/` di-inject, audit `/ui-consistency` dan `/antislop-ui`. Upgrade Compose BOM/Kotlin dan pecah `PosViewModel` ke S5 |
| S4-Q5 | Test OPS-09 melakukan pairing perangkat sungguhan (token dari manager), revoke di `@After` |
| S4-Q6 | Hapus fallback online di `syncPendingOrders`; order tanpa metadata ditandai `FAILED`, tetap di Room (OF9) |
| S4-Q7 | Matriks gate PWA: mock diterima untuk PWA-04, PWA-07, tampilan PWA-06. Live baru untuk PWA-01, PWA-02 (+ mock baru), PWA-05, PWA-06 |
| S4-Q8 | PWA-03 lewat stub Midtrans di stack test: charge/status palsu, webhook bertanda tangan SHA-512, struk `/r/[code]`. Butuh override base URL Midtrans di backend yang ditolak saat `APP_ENV=production` (perlu approval Director: jalur pembayaran) |
| S4-Q9 | PWA-10 lewat `scripts/CheckHardcodedCopy.mjs` (`pnpm check:copy`) di Web CI, tanpa dependency baru |

Urutan kerja: S4-A offline Android + OPS-09, S4-B cup label, S4-C stub Midtrans + live PWA, S4-D check copy + pola UI, lalu memory.

**Hasil S4 (2026-11-25, semua PR merged, CI hijau):**

| Gate | Status | Bukti |
|---|---|---|
| OPS-09 | Lulus simulasi | `LiveOfflineSaleTest` (emulator + Toxiproxy): jual tunai offline, struk lokal, sinkron sekali, X-report sama dengan estimasi. Temuan produk diperbaiki: nomor offline wajib berprefix perangkat (`device_prefix`, backend #175) |
| Cup label (S4-Q3) | Lulus simulasi | `CupLabelLive.spec.ts`: 3 stiker `1/3..3/3` lewat print agent ke `escpos-sink` |
| PWA-01, 02, 03, 05, 06 | Lulus simulasi | `apps/web/e2e-live/*` terhadap stack Docker + stub Midtrans (webhook SHA-512) |
| PWA-04, PWA-07 | Mock (sesuai S4-Q7) | `e2e/*.spec.ts` |
| PWA-10 | Lulus | `pnpm check:copy` di Web CI |
| PWA-08, PWA-09 | Belum | k6 dan Lighthouse CI menyusul |

S4-D: `collectAsStateWithLifecycle` selesai di client #133; dispatcher di `ui/` sudah lewat parameter konstruktor (tidak ada perubahan). Audit layar S4 (banner offline, tombol nonaktif, toast) tanpa temuan baru. Celah dicatat di `CassyBackend/memory/Todo.md`: notifikasi sistem Android, dapur offline W18.

## 13. Plan S5 (diputuskan lewat grill 2026-11-25)

Temuan audit: targetSdk 36 (TD-02) sudah ada. OPS-04 belum hijau (struk bagian tanpa item per orang). PWA-08 belum pernah dibuktikan dan gagal di desain: Nginx membatasi semua `/api/v1/public/` 30 r/m per IP tanpa micro-cache, dan backend membatasi sesi tamu 10 per IP per 10 menit (QR5), sehingga kafe di belakang satu NAT terkunci mulai tamu ke-11. Handler backend mengimpor `repository/postgres` hanya untuk sentinel error. Deploy sudah memakai digest + rollback otomatis + backup R2 per jam (RPO <= 1 jam), RTO belum didefinisikan.

| ID | Keputusan |
|---|---|
| S5-Q1 | OPS-04: struk split `by_item` mencetak item milik bagian itu; split rata mencetak daftar item lengkap + "Bagian n/N: Rp x". Bukti: test live Android meng-assert teks struk per bagian di `escpos-sink` |
| S5-Q2 | Lingkup S5 = utang prioritas 1..11 (OPS-04, `hardware_config` vs `hardware`, `HardwareTestCases.md`, hapus `CassyNotificationManager` mati, PWA-09, test arsitektur, PWA-08, runbook VPS O1, anggaran sesi tamu test, diagram, fallback `OFF-${idx}`). Upgrade Compose BOM/Kotlin, dapur offline W18, pecah `PosViewModel` pindah ke awal A3 |
| S5-Q3 | PWA-08: Nginx punya location khusus GET katalog/CMS publik 120 r/m + `proxy_cache` 5 detik per URI; layanan Nginx masuk stack test di depan API; job k6 di CI (50 VU satu IP, 60 detik) wajib 0 x 429 di GET itu, hit ratio dicatat |
| S5-Q4 | Limit sesi tamu jadi per IP + token meja (10 per meja per 10 menit) dengan batas luar 120 per IP per 10 menit. Disetujui Director (kontrol keamanan QR5) |
| S5-Q5 | PWA-09: `npx @lhci/cli@<versi tetap>` di job Web Live E2E terhadap stack test, halaman `/order/<meja>` dan `/r/<code>`, median 3 run mobile, ambang Perf >= 85, A11y >= 95, CLS < 0.1 wajib, laporan jadi artefak |
| S5-Q6 | Test arsitektur `internal/archtest` dari `go list -json` tanpa dependency baru: `domain` tanpa impor internal, `repository` hanya `domain`/`pkg`, `service` tanpa `gin`/`handler`, `handler` tanpa `repository`, `pkg/*` tanpa `service`/`handler`/`repository`. 4 handler diperbaiki dulu (sentinel error lewat `service`), aturan ketat tanpa allowlist |
| S5-Q7 | O1: `docs/Setup/VpsBootstrap.md` + `scripts/deploy/BootstrapVps.sh` (`/opt/cassy` = `git clone` `cassy-backend` dan `cassy-docker` pada tag rilis, rahasia hanya di `/etc/cassy/*.env`). RTO <= 2 jam dibuktikan lewat restore drill di stack Docker lokal dengan waktu tercatat. Provisioning VPS Jakarta setelah close gate (keputusan biaya). Tanpa multi-region, Terraform, atau auto-scaling untuk pilot satu VPS |

Urutan kerja: (1) backend: limit sesi tamu per meja, sentinel error ke `service`, `internal/archtest`; (2) Android: struk per bagian, field `hardware`, hapus notifikasi mati, fallback `OFF-${idx}`, test live OPS-04; (3) Docker: Nginx micro-cache + Nginx di stack test + k6; (4) client: Lighthouse CI; (5) docs: `HardwareTestCases.md`, diagram offline/print agent, runbook VPS + restore drill RTO; (6) audit gate penuh, update memory, buka A3.

**Hasil S5 (2026-11-25):** backend #178, #179, docker #15, client #138, #139 merged dengan CI hijau. Audit gate penuh menemukan dua baris tanpa bukti live (OPS-02 QRIS di kasir, OPS-05 `approval.decided` lewat WS) dan satu bug produk: `PosViewModel` tidak pernah membuka WebSocket, jadi tablet yang hanya menjalankan POS tidak menerima `split.cashier_requested`, `catalog.*`, dan `approval.decided` (approval jatuh ke polling). Keduanya ditutup di client #140.

| Gate | Status | Bukti |
|---|---|---|
| OPS-01, OPS-11, OPS-12 | Lulus simulasi | `LiveCashierLifecycleTest`: shift, kas masuk/keluar, tunai dan EDC berreferensi, `copies`/`footer` server di teks struk `escpos-sink` |
| OPS-02 | Lulus simulasi | Tunai di `LiveCashierLifecycleTest`; QRIS di `LiveGateEvidenceTest` (charge ke stub Midtrans, settle lewat webhook SHA-512, struk "QRIS") |
| OPS-03 | Lulus simulasi | `LiveTableTabLifecycleTest`: tab, ronde, pindah/gabung, tiket dapur tidak tercetak ulang |
| OPS-04 | Lulus simulasi | `LiveSplitReceiptTest`: struk per bagian `by_item` berisi item bagian itu, split rata berisi daftar meja + "BAGIAN n DARI N" |
| OPS-05 | Lulus simulasi | Test backend approval + `LiveGateEvidenceTest`: void selesai lewat `approval.decided` saat socket CONNECTED (polling mati) |
| OPS-06 | Lulus simulasi | `LiveKdsTest`: p95 451 ms, reconnect Toxiproxy tanpa duplikat |
| OPS-07 | Lulus simulasi | `QueueDisplayLive.spec.ts` |
| OPS-08 | Lulus simulasi | `LiveShiftReportTest`: delta `/reports/summary`, teks X/Z |
| OPS-09 | Lulus simulasi | `LiveOfflineSaleTest` |
| OPS-10 | Lulus | Test integrasi backend 403 per role/flag |
| PWA-01, 02, 03, 05, 06 | Lulus simulasi | `apps/web/e2e-live/*` |
| PWA-04, PWA-07 | Mock (S4-Q7) | `e2e/*.spec.ts` |
| PWA-08 | Lulus simulasi | k6 50 VU satu IP lewat Nginx test: 0 x 429 dari 1200 GET |
| PWA-09 | Lulus | Lighthouse CI median 3 run: menu Perf 0.96, A11y 1.00, CLS 0; struk Perf 0.98, A11y 1.00, CLS 0.037 |
| PWA-10 | Lulus | `pnpm check:copy` |

Status semua baris: lulus simulasi, fisik belum (`Docs/Reports/HardwareTestCases.md` HW-01..HW-20). Restore drill lokal: dump 3 dtk, PG baru 8 dtk, restore 8 dtk, pull image 13 dtk; anggaran RTO VPS 82 menit (<= 2 jam). Sisa: drill RTO di VPS pilot setelah provisioning, tag rilis sama di backend dan docker. Ops dan PWA Close Gate hijau di simulasi. A3 ditahan Director 2026-11-25; lanjut ke `PrdFrontendUxAndLaunch.md` (FL1).
