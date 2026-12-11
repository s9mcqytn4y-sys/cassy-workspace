# Status eksekusi evolusi Cassy

Keputusan: POS inti gratis, cloud berbayar, satu Git monorepo, Cassy tetap sebagai nama. Atas instruksi pengguna, repo menjadi publik setelah audit rahasia isi/riwayat: https://github.com/s9mcqytn4y-sys/cassy-workspace. Main mewajibkan PR dan 12 status checks, termasuk admin; force push dan deletion ditolak. Review dan checks kandidat terakhir: https://github.com/s9mcqytn4y-sys/cassy-workspace/pull/1. Dokumen ini membedakan implementasi fondasi dari roadmap; status CI SHA terakhir selalu dibaca dari checks PR.

## Ringkasan 11 Desember 2026

- `main` berada di `2f1d7f4`, hasil merge PR #3. Pemeriksaan GitHub yang dibaca pada SHA tersebut mencatat 15 check lulus. Run screenshot yang ditemukan lulus memakai SHA `c44a03c`. [PR #3](https://github.com/s9mcqytn4y-sys/cassy-workspace/pull/3) · [Run screenshot](https://github.com/s9mcqytn4y-sys/cassy-workspace/actions/runs/47459977822)
- Perubahan setelahnya ada di working tree lokal. Bukti tersimpan mencatat 240 tes Android lulus, `lintDevDebug` dan `assembleDevDebug` berhasil, serta 22 paket Go lulus. Hash APK cocok dengan checklist. Simulasi HTTP lokal membuktikan pesanan, pembayaran, dan mutasi kas masing-masing hanya tercatat sekali saat respons hilang setelah commit.
- Prioritas sekarang adalah menyiapkan satu kandidat dari perubahan lokal dan memakai kandidat itu untuk uji satu shift. LAN fisik, printer, dan hasil shift masih menunggu bukti lapangan. [Daftar kerja](CassyDevelopmentTasks.md) · [Checklist satu shift](../PilotShiftAcceptance.md)

## Yang sudah diimplementasikan dan diperiksa lokal

- Riwayat main backend/client/infra diimpor tanpa squash dan tiga source head tetap ancestor. Provenance awal ada di MonorepoImport.json. Sumber asli dan worktree eksperimen dipertahankan.
- Fondasi KMP :shared benar-benar dipakai untuk search Android dan konfigurasi timeout Ktor. SwiftUI memakai pencarian shared melalui XCFramework. Android tetap Compose/Koin/Keystore/Room, Apple tetap SwiftUI/Keychain dan adapter OS.
- Kandidat Kotlin 2.3.21, AGP 8.13.2, Gradle 8.14.3, KSP 2.3.10 dan Room 2.8.5: 229 unit test Android, 3 shared JVM test, lint debug dan APK dev/debug lulus. Build memerlukan heap 2 GB dan dua prosesor aktif pada host 8 GB; percobaan heap 1 GB gagal saat DEX, bukan dinyatakan lulus.
- APK lokal CassyMonorepoad0b8e5.apk: 50.625.824 byte, SHA256 f0b9b4ab986dbcef751f5640dbb4772e59a84e9dc87f3f8184e45c6018517b86, signature v2 dan alignment 16 KB lulus. Source Android/shared sama dengan kandidat CI 6adc230. APK ini dev/debug, belum dipasang pada perangkat fisik.
- Search POS mendukung kata lintas nama/deskripsi/kategori/varian/SKU, tetap mempertahankan filter kategori dan availability. Header shift memisahkan status/kasir/identitas serta aksi X/mutasi/tutup shift. Foto kosong menggunakan artwork netral; produk prepared tidak lagi ditampilkan seolah stok retail nol.
- Grid katalog menyesuaikan panel, KDS memakai tab status pada layar sempit dan tiga kolom pada panel lebar. Nomor antrean dan umur tidak berebut satu baris. Belum ada klaim hasil manual Android/printer nyata.
- Guest dan landing memakai Next 16.5.0/Tailwind 4.3.5, build produksi keduanya lulus. Landing memiliki 7 tes Chromium lulus: reflow/axe pada empat lebar, keyboard, isolasi state pengunjung, SSR tanpa JS dan WebGL fallback. Library Three.js/GSAP/Zustand hanya dipasang pada landing.
- PWA Chromium lokal: 76 lulus dan 4 skip bersyarat, bukan 80 lulus. Rangkaian CI Chromium/WebKit dijalankan terpisah. Unit, typecheck, copy, token, audit dependency dan actionlint lulus. Marketing copy kini terpisah dari provider bahasa Guest; animasi kecil memakai API browser; kode pembayaran/split dimuat saat diperlukan.
- Root CI memakai checkout yang sama untuk backend, infra dan klien, dengan root SHA dan component tree hashes di Candidate.json. Secret scan riwayat dipusatkan, deployment/publish otomatis belum diaktifkan.
- Backup cron lokal dan restore R2 hasil pemicu cron sudah terbukti, lihat CassyDesktopBackupRunbook.md. Ini menutup masalah path/database/scheduler demo yang diperiksa, bukan gate produksi.
- Konsep ikon POS/Owner tersedia sebagai SVG; belum dipasang menjadi ikon live. Draft privasi masih internal. Modern Web Guidance resmi sudah dipasang; Context7/Cloudflare docs dipakai dan akun Figma terverifikasi, tanpa mengubah file desain Figma.

## Bukti CI yang sudah tersedia dan koreksi selama migrasi

PR #1 digabung pada 5 Desember 2026, 00:36 WIB menjadi main 9703c47aab7d04a95420188f47afaa02cf15030c setelah seluruh 12 checks wajib kandidat ccb23a1 lulus. Candidate.json dari PR merekam synthetic merge checkout e60d225; ketiga component tree hashes sama dengan main hasil merge. Emulator live menyelesaikan 14 tes. Profil menu 50 tamu mencatat p95 10,63 ms dan nol 429; Lighthouse menu 79/97/96, median 96, accessibility 100. Ini pengukuran fixture CI, bukan gerai nyata.

Audit lanjutan menemukan access log development belum menyamarkan token. Map demo/produksi juga dapat menyisakan query atau tiket WebSocket kedua. Ketiga konfigurasi kini menyimpan route tanpa query dan menyamarkan token path request/referer. Tes HTTP melalui Nginx asli mencakup sepuluh request per konfigurasi; fixture gagal sebelum perbaikan dan lulus sesudahnya. Perubahan ini tidak mengubah routing/cache key atau membuktikan seluruh error log dan log aplikasi telah diaudit. Penerapan pada layanan demo/produksi tetap melalui rilis terpisah.

Backup cron kembali berhasil 4 Desember 23:15 WIB. Observasi berikutnya menemukan jeda pemicu dan umur backup melampaui satu jam. Jadwal tetap hourly; reliabilitas RPO satu jam pada host desktop belum ditutup hanya karena upload dan restore berhasil.

Pada SHA 6adc230, build native KMP untuk iosArm64/iosSimulatorArm64/iosX64 dan Swift Package SwiftUI benar-benar lulus di macOS/Xcode. Backend format/vet/security/tests/build, PostgreSQL18/RLS/seed/restore stand-in, Android lint/R8 dan infra juga lulus. Lihat checks PR untuk hasil SHA setelah perbaikan terakhir.

Kegagalan awal SDK Apple berasal dari setup-android v3 yang meminta paket tools yang sudah dihapus; diperbaiki dengan v4 dan paket eksplisit. Emulator CI sempat tidak dapat membuat userdata karena ruang disk tersisa 4,9 GB sedangkan profile meminta 7,3 GB; workflow menyediakan ruang runner dan membatasi partisi AVD, tanpa menurunkan tes. Lighthouse Guest sempat berada di bawah 85 akibat eksekusi JavaScript; optimasi bundle disertakan dan threshold tidak diturunkan. Hasil Lighthouse/emulator pada SHA akhir harus berasal dari run nyata, bukan disimpulkan dari perbaikan kode.

## Yang belum selesai

Pada 5 Desember, PR #2 (access log) digabung pada main 20be488 setelah 12 checks wajib lulus. PR #3 kemudian memperbaiki header KDS ponsel, assertion status pada layout sempit, label pencarian, serta ruang pesan POS di atas konten agar aksi checkout tidak tertutup. PR #3 sudah digabung.

Workflow screenshot sempat hijau walaupun pass berlabel mobile masih landscape. Bukti tersebut tidak diterima sebagai portrait. Harness kini mengunci orientasi melalui window manager, memeriksa ukuran layar sebelum pass, serta memvalidasi dimensi gambar POS/KDS pada akhir run. Hasil akhir harus dibaca dari artifact kandidat, bukan dari nama folder saja.

Audit tunai offline juga menemukan varian non-default dapat dihitung dan disinkronkan sebagai produk default karena payload offline tidak memiliki variant_id. Guard diterapkan pada estimasi dan penjualan: pilihan non-default ditolak sebelum antrean/cetak, dengan pesan Indonesia/Inggris; varian default dan katalog legacy tetap dilayani. Tes regresi gagal pada perilaku lama sebelum guard. Ini tidak menambahkan dukungan semua varian atau menjadikan estimasi lokal sebagai harga otoritatif.

Beberapa job macOS ARM ditolak sebelum build karena runner tidak diperoleh, sesuai annotation GitHub. CI Apple memakai pool standar macos-15-intel, Xcode 26.0 dan target KMP yang sama, dengan timeout 40 menit. Ini perpindahan host build, bukan penghapusan verifikasi arm64 atau penggunaan runner berbayar. [Runner standar GitHub](https://docs.github.com/en/actions/reference/runners/github-hosted-runners), [Xcode pada image Intel](https://github.com/actions/runner-images/blob/main/images/macos/macos-15-Readme.md).

Owner App lengkap, enrollment/authorization station, grant offline, TLS peer identity, WS resume protocol, fencing/failover LAN dan screen sharing masih roadmap. NSD server discovery yang sudah ada bukan bukti seluruh pairing station berjalan. UI iOS yang dapat dikompilasi bukan aplikasi App Store lengkap atau bukti perangkat Apple.

Monorepo integrasi belum menggantikan folder source lama atau image demo publik. Cutover editor/worktree, GHCR permissions, publisher dan DNS/redirect marketing perlu diselesaikan setelah kandidat green. Jangan menghapus linked worktree pengguna atau archive repo lama hanya karena impor selesai.

Nama MyCaffe pada Docker berasal dari engine native WSL lama: delapan container yang sudah stopped, tiga network dan puluhan image historis. Container/network dipindahkan ke nama CassyLegacy dan image diberi alias archive Cassy. Volume serta image content tetap dipertahankan; tidak ada container lama dinyalakan. Enam container demo aktif pada Docker Desktop tetap healthy. Alias DNS/role SQL dan metadata digest historis dapat menyimpan identifier lama untuk kompatibilitas, tanpa dipakai sebagai brand atau nama stack aktif.

Menu 100/250 VU satu IP tetap dibatasi throttle; pilot memakai 50 tamu. Refund provider sandbox berhasil masih menunggu kondisi saldo merchant. Android/printer fisik, migration cache pada perangkat lama, satu shift nyata dan produksi tetap gate terpisah. Tidak ada ADB lokal, transaksi produksi atau penggantian billing live pada pekerjaan ini.

## Dokumen kerja

- CassyEvolutionRoadmap.md: tahapan, ownership, arsitektur, LAN/security, pricing, subdomain, SEO/GEO, TPS/ISO, BI dan infrastruktur.
- CassyFundamentalsRoadmap.md: 24 konsep dipetakan ke bukti dan latihan, bukan klaim pengguna sudah menguasai semuanya.
- CassyBrandRefresh.md dan SVG concepts: arah identitas dan spesifikasi penerimaan visual.
- CassyPrivacyPolicyDraft.md: draft review dengan fakta legal/retensi/processor yang harus dilengkapi sebelum publish.
- PilotGateStatus.md: baseline pilot lama. Keberhasilannya tidak otomatis diwariskan ke semua perubahan baru.
