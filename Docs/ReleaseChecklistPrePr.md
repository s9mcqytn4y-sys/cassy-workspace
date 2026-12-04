# Pre-PR & Release Security / QA Checklist (Cassy by AzureDevID)

Checklist wajib sebelum membuka Pull Request (Tier 1) dan sebelum tagging release pilot/produksi (Tier 2).

Gunakan [status kandidat pilot](CassyPilotReleaseExecution.md#hambatan-dan-urutan-pilot) untuk melihat bukti yang sudah ada dan pemeriksaan yang masih terbuka. Kotak di Tier 1 dan Tier 2 dipakai ulang untuk setiap kandidat rilis.

---

## Tier 1: Pre-PR Gate (Wajib Lulus Lokal & CI `< 10 Menit`)

Jalankan satu perintah terpadu di root workspace:
```powershell
powershell -ExecutionPolicy Bypass -File C:\Projects\CassyWorkspace\Scripts\Invoke-PrePrGate.ps1
```

### 1. Kebersihan Kode, Diagram & Rahasia (Lintas Repo)
- [ ] Perubahan arsitektur, skema DB, atau state machine sudah memperbarui `.mmd` + `.svg` di `Docs/Diagrams/` (standar ISO/IEC 5807).
- [ ] Nol emoji, nol em dash (`U+2014`), nol token dummy ber-entropy tinggi yang memicu `gitleaks`.
- [ ] Nol file `.env`, key Midtrans, JWT, atau isi `SecurityRecovery/` / `MerchantPaymentGateway/` masuk ke git diff.

### 2. CassyBackend (Go 1.27 + PG18 RLS)
- [ ] `gofmt -l .` menghasilkan 0 file.
- [ ] `go vet ./...` dan `govulncheck ./...` lulus tanpa error/CVE.
- [ ] `go test -race -count=1 ./...` lulus 100% (termasuk `TestSecurityNegativeRejectsBeforeService` dan `TestMidtransWebhookAmountTamperSignatureRejected`).
- [ ] PG18 RLS integration test (`verify_schema_constraints.sql` + `security_rls_idor_integration_test.go`) lulus dengan `cassy_app` (`NOBYPASSRLS`) dan `0` test skipped.
- [ ] Negative security suite lulus: price tampering ditolak, Midtrans SHA-512 invalid signature ditolak, `outside_operating_hours` fail-closed.

### 3. CassyClient (Web PWA + Android POS + iOS Bridge)
- [ ] `pnpm run tokens:verify` dan `pnpm run typecheck` lulus.
- [ ] `pnpm audit --prod --audit-level=high` lulus (0 High/Critical CVE).
- [ ] `pnpm --filter @azuredevid/cassy-web test:unit` lulus (`>= 15` unit specs, pyramid seimbang).
- [ ] `pnpm --filter @azuredevid/cassy-web test:e2e` (Chromium, WebKit, Axe WCAG 2.2 AA, CSP/no-secret check) lulus.
- [ ] Android: `./gradlew testDevDebugUnitTest lintDevDebug bundleDevDebug` lulus (termasuk JVM cashier flow & Tink/BYOK security tests, tanpa emulator).
- [ ] Android release: `./gradlew bundleProdRelease` (R8 minify) lulus di CI.
- [ ] iOS bridge unit test lulus.

Showcase screenshot Android dijalankan manual bila butuh bukti visual. Gate Android memakai build, lint, unit test, dan `Emulator vs Docker Test Stack` sesuai branch protection.

### 4. Docker Infrastructure
- [ ] Semua file Compose (`Dev`, `Demo`, `Prod`, `DemoVps`, `VpsGateway`) lulus `docker compose ... config -q`.
- [ ] `sh -n Postgres/InitCassyRoles.sh` dan `promtool test rules Monitoring/alert-rules.test.yml` lulus.
- [ ] `NginxDemo.conf` dan `NginxProd.conf` memiliki header lengkap (`Content-Security-Policy`, `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Strict-Transport-Security`).
- [ ] `trivy config --severity CRITICAL,HIGH` lulus tanpa temuan Critical/High.

---

## Tier 2: Pre-Release / Pilot Gate (Nightly & Manual `workflow_dispatch`)

- [ ] k6 `MenuLoadTest.js` lulus SLO (`100 VU` peak / `250 VU` spike, `p95 < 200ms`, `0` HTTP 429, `0%` error).
- [ ] k6 `OrderStressTest.js` lulus SLO (`p95 < 500ms`, `< 0.5%` error, 20x idempotency storm = tepat 1 order).
- [ ] Toxiproxy chaos check (`Docker/Scripts/Invoke-ChaosBenchmark.ps1`) lulus tanpa korup ledger.
- [x] R2 GPG encrypted backup & restore drill (`InvokeRestoreDrill.sh`) menghasilkan `RESULT PASS` untuk demo lokal pada 4 Desember 2026 WIB: backup sumber nyata, restore 59 detik, 87 migrasi, pemeriksaan RLS. Jadwal backup, RPO dan lingkungan produksi belum diverifikasi.
- [ ] Persetujuan eksplisit Director sebelum merge ke `main` dan deploy image immutable digest GHCR.

### Gate webhook Midtrans untuk pilot

- [x] Validasi minimum yang disetujui untuk satu merchant sandbox. Dua transaksi menghasilkan status provider bertanda tangan yang diterima oleh endpoint Lane 1 dan Lane 2.
- [x] Teruskan signature secret pada Compose produksi. Validasi konfigurasi dan mode akun platform saat API mulai. Pemetaan dan penolakan key sandbox diuji lokal.
- [x] Dokumentasikan [prosedur rotasi merchant platform](CassyPilotReleaseExecution.md#operasional-dan-rotasi-midtrans) untuk invoice terbuka.
- [ ] Buktikan worker tetap memakai merchant pemilik invoice platform setelah rotasi key pada environment yang sama. Jalankan dry run prosedur rotasi dan catat hasil retry charge serta GET Status.
- [ ] Sebelum menerima pembayaran produksi, validasi merchant platform dan gerai yang terpisah, delivery HTTPS, settlement, refund dan rekonsiliasi dengan status serta ledger yang konsisten.
- [ ] Jalankan CI pada SHA yang memuat perubahan lokal dan catat SHA/digest build yang menjalani smoke test.
- Status 3 Desember 2026 WIB. Validasi satu merchant lulus. Bukti dan batas uji tercatat pada [checklist validasi sandbox](MidtransSandboxValidation.md).


### Pembaruan eksekusi pilot 4 Desember 2026 WIB

- [x] Dua merchant sandbox ditutup sebagai kebutuhan pilot atas keputusan Director. Satu akun tetap digunakan. Bukti isolasi dua akun provider tidak diklaim.
- [x] Callback HTTPS dan settlement QRIS sandbox langsung provider terbukti pada API SHA `9a679a5`; lihat [bukti sandbox](MidtransSandboxValidation.md#bukti-provider-satu-akun-sandbox-4-desember-2026-wib).
- [ ] Refund sukses provider: permintaan ditolak 414 karena saldo merchant tidak cukup. Ledger tidak berubah menjadi refunded.
- [x] Snapshot historis invoice platform dan penolakan verifier yang sudah dirotasi lulus tes integrasi dan CI PR backend #193. Dry run rotasi dua akun provider tidak dijalankan dalam cakupan satu akun.
- [ ] Perangkat Android fisik, printer dan satu shift gerai nyata tetap manual tanpa ADB lokal. Screenshot emulator CI merupakan bukti terpisah.
- [ ] Kapasitas menu 100/250 VU satu IP belum lulus. Default pilot 50 tamu satu NAT tidak menghapus batas ini.

Pemeriksaan scheduler R2: service cron WSL aktif. `/etc/cron.d/mycaffe-backup` dan `/etc/cron.d/mycaffe-backup-demo` memuat jadwal backup setiap jam pada menit 15 dan restore drill bulanan. Konfigurasi masih menyebut database legacy `mycaffe_demo` dan path deployment lama, sedangkan sumber demo aktif `cassy_demo` berada di Docker Desktop. Jadwal memang sudah pernah disiapkan, tetapi keberhasilan backup otomatis terkini dan RPO belum terbukti. Drill sukses di atas memakai target demo aktif melalui override proses, tanpa mengubah file rahasia.


### Gate teknis kandidat final

Backend main `4690f38`, Docker main `7f1ff30`, Client main `6b9ea2f`: CI PR dan main lulus. Storm kini wajib tepat 1 order baru, 9 replay, 10 throttle dan satu replay pulih setelah 601 detik. Semua hasil dan batas lapangan/provider/produksi dirangkum di [status gate pilot](PilotGateStatus.md). APK dev/debug tersedia untuk uji manual, tanpa ADB lokal. Kasus dua merchant sandbox ditutup sebagai keputusan cakupan satu akun.
