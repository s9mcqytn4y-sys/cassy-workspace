# Roadmap evolusi Cassy

Tanggal riset: 4 Desember 2026, Asia/Jakarta. Keputusan pengguna: POS inti gratis, cloud berbayar, satu Git monorepo, tetap Cassy dengan pembaruan identitas. Ini rencana engineering dan produk; hasil implementasi dicatat terpisah di CassyEvolutionStatus.md. Bukti pilot lama tidak otomatis berlaku pada kandidat monorepo.

## Rekomendasi dan urutan

Untuk kerja harian, mulai dari [daftar kerja Cassy SaaS](CassyDevelopmentTasks.md). Audit 11 Desember 2026 menempatkan penyiapan kandidat dan uji satu shift sebagai urutan terdekat. Tabel di bawah tetap menjadi arah pengembangan jangka panjang.

Pertahankan satu modular monolith Go, satu PostgreSQL dengan RLS, native Compose/SwiftUI dan shared core KMP kecil. Owner mengatur izin, POS mengoordinasikan outlet, station menjalankan peran. UI tidak dipindahkan seluruhnya ke satu framework lintas OS. Ktor digunakan untuk klien, bukan untuk mengganti backend Go.

| Tahap | Pekerjaan | Syarat selesai |
|---|---|---|
| 0. Baseline | Impor riwayat tiga repo, rekam SHA sumber, diagram target, daftar debt dan bukti | Tidak ada sumber/rahasia/worktree hilang; scanner riwayat dan tree bersih |
| 1. Fondasi yang dapat diuji lokal | KMP search dan timeout Ktor dipakai Android, POS/KDS adaptif, landing terpisah, Next 16, CI root | JVM, Android lint/build/R8, Web unit/type/build, native Apple CI lulus pada satu SHA |
| 2. Kontrak perangkat | Matriks izin Owner/manager/kasir/station, enrollment, revoke, device identity, signed cached policy, entitlement core/cloud | Tes negatif lintas tenant/outlet/role; single-use replay/expiry/revoke; kasir tidak dapat menjadi Owner |
| 3. LAN nyata | NSD/mDNS, peer authentication, outbox/journal, replay cursor, dedup, fencing, reconnect | Dua perangkat nyata, jaringan putus, process death, urutan event dan konflik dibuktikan; tidak ada dua settlement untuk satu bill |
| 4. Owner native dan iOS | Owner app tipis Compose/SwiftUI + KMP; XCFramework di aplikasi iOS, Keychain, Bonjour, printer platform | Build macOS/Xcode, perangkat Apple, izin jaringan dan siklus background/foreground; tidak mengklaim Swift Package sebagai aplikasi App Store lengkap |
| 5. Satu shift | Satu gerai, kasir Android, satu KDS, satu shift, printer LAN | Setup, pesanan, cash/sandbox cashless, struk, split, void/return, buka/tutup shift dan intervensi staf tercatat |
| 6. Monetisasi dan rilis | Ukur biaya cloud, uji paket, kebijakan privasi, store review, production payment sesi terpisah | Core tetap dapat beroperasi sesuai kebijakan offline saat cloud berakhir; restore/RPO nyata; billing platform disetujui |

Tahap ini mengikuti bukti, bukan janji tanggal. Perangkat gerai, saldo refund sandbox, transaksi produksi dan koneksi akun pihak ketiga dapat menjadi ketergantungan eksternal. Jangan menutupnya dengan fixture.

## Struktur satu Git

Folder CassyBackend, CassyClient, dan Docker dipertahankan supaya kontrak path dan alat yang ada tidak diubah sekaligus. Git hanya di root integrasi. pnpm tetap terbatas pada CassyClient; Gradle mencakup :app dan :shared. Tidak perlu Turborepo, Kubernetes, microservice baru, atau service mesh untuk ukuran pilot.

```
CassyWorkspace/
  AGENTS.md
  .github/workflows/       # workflow aktif pada root Git
  Docs/Research/           # keputusan, sumber dan status implementasi
  Docs/Diagrams/           # Mermaid dan SVG sebelum perubahan arsitektur
  CassyBackend/            # Go API, worker dan migrasi
  CassyClient/
    apps/android/         # Compose + Koin + Android hardware adapters
    apps/ios/             # SwiftUI + Keychain + Apple adapters
    apps/web/             # Guest QR PWA
    apps/landing/         # marketing Next 16, tanpa state pembayaran
    packages/shared/      # KMP logic yang benar-benar dibagikan
    packages/design-tokens/
  Docker/                 # Compose, gateway, backup, monitoring
```

Impor memakai git subtree tanpa squash. Repo/worktree lama tidak dipindahkan atau dihapus karena ada worktree eksperimen yang masih merujuk metadata Git lama. Cutover memerlukan pemindahan workflow, pemeriksaan referensi, backup refs, dan CI satu SHA; mengimpor folder saja belum menyelesaikan migrasi delivery.

Kandidat toolchain fondasi: Kotlin/KMP 2.3.21, AGP 8.13.2, Gradle 8.14.3, JDK 17, KSP 2.3.10. Kombinasi dipilih dari matriks kompatibilitas dan dukungan R8 Kotlin 2.3. Shared Android memakai plugin resmi com.android.kotlin.multiplatform.library, terpisah dari application plugin. Xcode 26.0 mengikuti matriks Kotlin ini; naikkan KMP/Xcode bersama setelah CI terbukti. [Matriks Kotlin](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html), [AGP 8.13.2](https://developer.android.com/build/releases/agp-8-13-0-release-notes), [plugin Android KMP](https://developer.android.com/kotlin/multiplatform/plugin), [KSP](https://github.com/google/ksp/releases/tag/2.3.10).

## Tanggung jawab dan outlet kecil

| Tindakan | Owner App | POS utama | Station |
|---|---|---|---|
| Outlet, kebijakan, role | Membuat dan mengotorisasi | Membaca kebijakan yang sah | Mematuhi role |
| Registrasi perangkat | Menyetujui atau mendelegasikan | Memindai/meneruskan pairing lokal | Mengajukan dan membuktikan identitas |
| KDS/Queue/CFD | Mengatur kemampuan dan penempatan | Mendistribusikan konfigurasi sah | Menjalankan peran terbatas |
| Transaksi/pembayaran | Monitoring | Mengoperasikan dan merekonsiliasi | Tidak mendapat hak kasir secara implisit |
| Offline LAN | Monitoring setelah reconnect | Koordinasi lokal dan journal tahan process death | Cache dan outbox sesuai izin |
| Screen sharing | Meminta sesi | Menyetujui sesi melalui izin OS | Stream hanya sesi yang disetujui |

Mode default cukup satu kasir, satu dapur, satu shift; tidak mewajibkan server tambahan. UI tidak menampilkan pengaturan multi-outlet atau station lanjutan sebagai syarat memulai. Owner tidak harus online sepanjang shift setelah konfigurasi diotorisasi. Owner App baru menjadi scope roadmap, menggantikan batas lama yang menundanya.

## Pairing, discovery, sinkronisasi dan pemulihan

1. Owner membuat outlet dan kebijakan perangkat di backend. Identitas perangkat memakai keypair tersimpan di Keystore/Keychain, bukan PIN kasir sebagai identitas transport.
2. POS terdaftar di outlet. Station memilih Pair Device, menampilkan/memindai challenge QR dengan nonce, expiry, outlet, role yang diminta dan fingerprint publik. Jangan menaruh bearer jangka panjang di QR, nama service, TXT record, URL log, atau screenshot.
3. NSD/Bonjour menemukan alamat LAN. Discovery tidak membuktikan identitas atau hak akses. Handshake terenkripsi memvalidasi fingerprint/challenge dan kebijakan outlet. Service type yang direkomendasikan _cassy-pos._tcp harus didaftarkan konsisten pada adapter OS; existing discovery server bukan bukti protokol station sudah selesai.
4. Backend memvalidasi izin dan menyimpan relasi perangkat. Pairing baru saat offline hanya boleh memakai grant Owner yang telah disiapkan, single-use, berlingkup role/outlet, dibatasi umur dan jumlah pemakaian. Jika grant tidak ada atau tidak dapat diverifikasi, tampilkan butuh otorisasi.
5. Event envelope memiliki event_id, aggregate_id/version, tenant/outlet/device, schema_version dan server/local sequence. Deduplikasi berdasarkan event_id/idempotency key, bukan waktu layar. Tidak menjanjikan exactly-once transport; target efek bisnis tepat sekali lewat transaksi dan idempotency.
6. WS memakai tiket berumur pendek, heartbeat, reconnect dengan exponential backoff + jitter dan resume cursor. Setelah gap/version conflict, muat snapshot otoritatif lalu replay. Batasi antrean dan putuskan slow consumer; jangan menahan transaksi DB selama menunggu socket. Ktor OkHttp Android dan Darwin iOS mendukung WebSockets; adapter TLS/engine mengikuti OS. [Ktor engines](https://ktor.io/docs/client-engines.html), [Ktor WebSockets](https://ktor.io/docs/client-websockets.html).
7. Outbox dan domain mutation disimpan atomik, ACK baru setelah persist, pending terlihat oleh staf, status pembayaran selalu hasil backend/provider. POST pembayaran tidak diberi retry generik; rekonsiliasi dengan idempotency key.
8. Jika POS mati, pulihkan dari journal/cache dan snapshot cloud. Dua node yang mengalami partition tidak dapat memilih pemimpin baru dengan aman hanya lewat heartbeat. Promosi otomatis memerlukan lease/fencing cloud atau quorum memadai. Tanpa itu, masuk mode terbatas; jangan menyelesaikan bill bersama di dua node. Usulan jual tunai mandiri memerlukan kontrak journal/provisional terpisah sebelum diaktifkan.

KMP menerima interface repository/adapters lewat DI, tidak memindahkan Keystore/Keychain, NSD/Bonjour, printer, lifecycle, atau semua ViewModel ke commonMain sekaligus. StateFlow read-only, intent masuk ke reducer/use case, efek sekali jalan terpisah dari state. Android tetap memakai viewModelScope; iOS memakai MainActor untuk UI dan lifecycle eksplisit untuk collector. Tidak ada GlobalScope.

Batas implementasi offline saat audit: penjualan tunai memakai estimasi snapshot katalog untuk produk/varian default, masuk antrean Room, lalu backend menghitung ulang dan mencatat price_delta. Struk menandai angka resmi menyusul. Payload ini tidak membawa pilihan varian lain; pilihan tersebut harus ditolak saat offline, bukan diam-diam diubah menjadi default. Tab/meja dan cashless tetap membutuhkan koneksi. Pola ini belum merupakan transaksi multi-station LAN yang sepenuhnya mandiri; kontrak harga/otorisasi terdelegasi dan rekonsiliasi perlu ditentukan sebelum memperluas kemampuan offline.

Android target API 37 membawa aturan izin jaringan lokal baru; kandidat saat ini target 36, jadi jangan mengaku izin Android 17 sudah diuji. iOS memerlukan NSLocalNetworkUsageDescription dan deklarasi NSBonjourServices saat adapter Bonjour benar-benar dipasang. iOS tidak dijanjikan menjadi coordinator selalu hidup di background. [Android local network](https://developer.android.com/privacy-and-security/local-network-permission), [Apple TN3179](https://developer.apple.com/documentation/technotes/tn3179-understanding-local-network-privacy).

Screen sharing ditunda sesudah alur transaksi stabil: permintaan Owner, persetujuan lokal per sesi, indikator terlihat, tombol stop, TTL, audit actor dan redaksi PIN/data sensitif. Android mengikuti MediaProjection/foreground service; iOS mengikuti ReplayKit dan review Apple. Tidak ada pengambilalihan layar diam-diam. [Android MediaProjection](https://developer.android.com/media/grow/media-projection), [Apple review 2.5.14](https://developer.apple.com/app-store/review/guidelines/).

## Web, subdomain, SEO dan GEO

Next 16.5.0 dan Tailwind 4.3.5 dipin untuk fondasi. Landing mengisolasi Three.js 0.187.0, GSAP 3.15.1 dan Zustand 5.1.0 dari Guest PWA. Versi dikonfirmasi registry saat riset dan tetap harus diverifikasi lockfile/build. GSAP/Three diimpor saat diperlukan; konten utama SSR tetap terbaca tanpa JS, reduced motion dihormati, WebGL memiliki fallback dan resource disposal. Zustand memakai store per instance/request untuk menghindari kebocoran state SSR. [Next 16 migration](https://nextjs.org/docs/app/guides/upgrading/version-16), [Zustand Next](https://zustand.docs.pmnd.rs/learn/guides/nextjs), [GSAP context](https://gsap.com/docs/v3/GSAP/gsap.context/), [Three cleanup](https://threejs.org/manual/en/cleanup.html).

| Host usulan pada domain yang kepemilikannya terverifikasi | Fungsi | Kebijakan |
|---|---|---|
| apex/www | Landing publik | Canonical tunggal, redirect www/apex, sitemap konten nyata |
| order | Guest QR meja | noindex untuk token/meja/struk/split, tanpa library visual marketing |
| api | API cloud dan WS | Exact origin allowlist, TLS, cookies host-only HttpOnly/Secure bila relevan |
| assets | Media publik terkurasi | Cache immutable berdasarkan nama/hash; backup tetap private bucket |
| status | Status layanan | Hanya bila ada pemantauan yang benar-benar berjalan |
| docs | Panduan operasional | Tambahkan saat konten siap, bukan landing kosong |

Domain contoh di BuildConfig bukan bukti kepemilikan. Tidak ada perubahan DNS produksi dalam fondasi. Untuk pengembangan gunakan localhost:3000 (Guest), localhost:3001 (landing), backend host dan Compose data saja. Pisahkan service worker Guest dari landing dan jangan cache endpoint pembayaran/token sebagai konten publik. Guest dapat memakai proxy /api same-origin; hindari memperluas domain cookie ke seluruh subdomain. HSTS includeSubDomains hanya setelah seluruh host siap HTTPS.

Ekstraksi route marketing lama perlu redirect 301 yang mempertahankan slug/canonical setelah domain baru siap. Jangan menghapus legal/account deletion sebelum link Play/App Store diperbarui. Landing pengembangan default noindex. SEO/GEO: judul/heading semantik, bahasa Indonesia yang jelas, data terstruktur sesuai fakta, panduan kasus nyata, tanggal pembaruan yang benar. Tidak ada testimoni, rating, sertifikasi, jumlah outlet atau angka efisiensi palsu. File llms.txt tidak menjadi syarat atau jaminan tampil pada fitur AI pencarian. [Google AI features](https://developers.google.com/search/docs/appearance/ai-features).

## Identitas, ikon dan UI/UX

Nama Cassy dan AzureDevID tetap. Token Pandan, Kunyit, Putih Tulang dan Tinta tetap sumber tunggal. Owner diberi karakter pengelolaan lewat simbol kendali/otorisasi yang sederhana; POS lewat bentuk transaksi/struk. Keduanya harus tetap satu keluarga bentuk C. Jangan membedakan aplikasi hanya dengan warna. Nama launcher perlu eksplisit Cassy POS dan Cassy Owner; identifier Owner tetap com.azuredevid.cassy.manager sampai keputusan migrasi ID yang terpisah, karena mengganti ID membuat aplikasi baru di store.

Deliverable desain: master SVG, Android adaptive foreground/background/monochrome dengan safe zone, iOS opaque icon tanpa rounded-corner buatan, favicon dan web manifest. Audit 24/48px, grayscale, light/dark, contrast dan adaptive crop. Asset Owner merupakan konsep sampai aplikasi Owner ada; jangan mengganti ikon POS live tanpa bukti visual. UI memakai Material Symbols Android, SF Symbols Apple, dan Lucide web sesuai semantik OS.

Landing memakai tipografi editorial hangat dan ruang baca tenang. POS memprioritaskan scan cepat, pencarian penuh lebar, kategori horizontal, harga integer yang terbaca, target sentuh 48dp dan aksi bayar yang konsisten. X adalah laporan sementara, Z mengikuti alur tutup shift yang sudah ada; jangan menambah tombol laporan palsu. Kartu tanpa foto menampilkan fallback netral, bukan foto menu fiktif. Empty/loading/error adalah state yang sah dan tidak dihapus hanya karena disebut placeholder.

KDS menunjukkan nomor antrean, meja/ronde, umur dengan teks dan warna, item/varian/catatan dan aksi status yang benar. Ponsel memakai tab status, tablet cukup lebar memakai tiga kolom. Jangan memotong nama item/catatan penting agar tampak ringkas. Urutan FIFO dan stale-status 409 dipertahankan; perubahan status optimistis harus bisa pulih.

## Model bisnis: POS gratis dan cloud berbayar

Gratis mencakup core operasional yang diotorisasi: POS, KDS, CFD/Queue/Menu Display ketika modulnya tersedia, shift, receipt dan ekspor dasar. Tidak membatasi keamanan, audit minimum atau akses data sendiri demi upsell. Biaya hardware, jaringan dan provider pembayaran tetap terpisah. Gratis bukan open source secara otomatis; lisensi software perlu diputuskan terpisah.

Cloud dibayar per outlet dengan batas penggunaan transparan, bukan per layar dapur. Kandidat nilai: backup terkelola dan restore teruji, sinkronisasi lintas lokasi, monitoring armada, analitik historis, dan relay sesi screen sharing yang disetujui. Sinkronisasi LAN serta pairing lokal aman tidak membutuhkan langganan aktif setelah grant sah tersimpan. Bootstrap cloud gratis tetap memerlukan account/device policy, kuota dan pengendalian abuse.

Rekomendasi CTO: API operasional minimum untuk otorisasi, kuotasi dan rekonsiliasi tetap termasuk core gratis, karena backend masih otoritas transaksi dan kredensial BYOK tidak boleh dipindahkan ke client. Cloud berbayar berarti layanan terkelola tambahan, bukan semua panggilan jaringan otomatis ditagih. Ini usulan entitlement yang harus diuji sebelum billing berubah. Anggaran SaaS harus menghitung subsidi pengguna gratis dan abuse control; aplikasi gratis tidak membuat biaya backend menjadi nol. Jangan menambah server lokal wajib bagi gerai dua station hanya untuk menghindari persoalan biaya tersebut.

Belum ada harga final. Ukur COGS: porsi VPS/DB, R2 GB-month dan operasi, compute, bandwidth relay, observability, email, support menit x biaya tenaga kerja, payment biaya SaaS, pajak/FX dan cadangan incident. Harga minimum internal = COGS per outlet / (1 - target margin); willingness-to-pay dan biaya migrasi merchant tetap perlu wawancara. Free-tier vendor adalah alokasi akun, bukan jatah gratis untuk setiap outlet.

Contoh input biaya R2 Standard saat riset: USD0,015/GB-month, USD4,50/juta operasi A dan USD0,36/juta operasi B, egress langsung R2 gratis. Ini bukan total biaya cloud Cassy; perhatikan pembulatan, free tier akun, request proxy, restore compute dan support. [Cloudflare R2 pricing](https://developers.cloudflare.com/r2/pricing/).

Loyverse sudah menawarkan core POS, KDS dan Customer Display gratis dengan add-on berbayar. Jadi diferensiasi harus berupa reliabilitas operasional, BYOK lokal Indonesia, kualitas setup/perangkat dan data shift yang berguna. Jangan menyatakan kompetitor berbayar semua atau membandingkan harga USD tanpa konteks hardware/processing. [Loyverse pricing](https://loyverse.com/pricing), [Toast pricing](https://pos.toasttab.com/pricing).

Saat cloud berakhir, keamanan dan kewajiban data tetap berlaku, POS core yang sah tidak tiba-tiba terkunci. Buat grace/read-only untuk fitur cloud saja, ekspor data, dan batas retensi sesuai kontrak. Audit seluruh entitlement lama sebelum mengubah flag live. Pembayaran SaaS digital dan pembayaran makanan fisik memiliki aturan store berbeda; validasi alur pembelian terhadap Google Play/Apple sebelum rilis, jangan mengasumsikan B2B selalu bebas billing store. [Google payments policy](https://support.google.com/googleplay/android-developer/answer/9858738), [Apple business/payment review](https://developer.apple.com/app-store/review/guidelines/).

## Toyota Production System, standar dan algoritma

Adaptasi berikut adalah rekomendasi produk, bukan klaim implementasi atau sertifikasi. TPS menekankan jidoka dan Just-in-Time; Cassy dapat menerjemahkannya menjadi deteksi masalah, alur tarik dan perbaikan berdasarkan kejadian nyata. [Toyota TPS](https://global.toyota/en/company/plant-tours/production-system/).

| Prinsip/algoritma | Bentuk fitur | Guardrail dan data yang dibutuhkan |
|---|---|---|
| Jidoka/andon | Tiket tertahan, printer gagal, pembayaran tidak pasti ditandai dengan alasan dan aksi pemulihan | Jangan otomatis menyatakan paid; catat actor, reason dan recovery |
| Kanban/WIP | Jumlah tiket per station, aging dan kemampuan menahan rilis batch | Batas WIP awal saran manual, jangan menolak order otomatis tanpa kebijakan Owner |
| FIFO + aging | Urutan masuk stabil; tiket lama mudah terlihat | Prioritas alergi/ulang perlu alasan/audit; jangan diam-diam mengubah urutan |
| Standard work/poka-yoke | Tombol tahap berikut valid, konfirmasi void/refund, checklist buka/tutup | Izin dan validasi backend tetap menentukan, bukan UI saja |
| Kaizen | Catat tindakan manual berulang dan waktu gangguan per shift | Pengukuran operasional, bukan pengawasan individu tanpa tujuan/izin |
| Estimasi persiapan | EWMA atau quantile durasi per station/jenis menu | Sampel minimum, interval ketidakpastian, pengecualian outage; jangan tampilkan ETA presisi palsu |
| Bottleneck | WIP/throughput dan lead time; Little's Law hanya pada interval relatif stabil | Bedakan durasi antre vs persiapan, hindari inferensi pada data sedikit |
| Stock/FEFO | Saran konsumsi lot paling cepat kedaluwarsa | Membutuhkan lot/expiry dan konversi resep nyata; tidak bisa diturunkan dari angka stockQuantity saja |
| Demand baseline | Moving average musiman dan stockout-adjusted count | Mulai sederhana, backtest holdout, jangan mengklaim AI prediktif sebelum data cukup |

ISO yang relevan: ISO 22000:2018 beserta amendemen relevan untuk sistem manajemen keamanan pangan; ISO 22002-2:2025 untuk prerequisite catering bersama bagian umum 22002-100; ISO 9001:2026 untuk manajemen mutu; ISO/IEC 27001:2022 untuk ISMS. ISO 22483 mengarah ke hotel, sehingga bukan label generik restoran. Cassy dapat mendukung SOP kebersihan, lot/traceability, incident/corrective action, akses dan audit; fitur tersebut tidak membuat software/outlet tersertifikasi. Isi standar berlisensi perlu dibeli saat audit klausul formal. [ISO 22002-2](https://www.iso.org/standard/22002-2), [ISO 9001 terbaru](https://www.iso.org/quality-management/iso-9001-2026), [ISO standards](https://www.iso.org/popular-standards.html).

BI dimulai dari definisi data yang dapat direkonsiliasi: fact order/line, payment attempt dan confirmed settlement, refund berhasil, shift/cash movement; dimensi tenant/outlet, station, channel, waktu lokal dan produk snapshot. Revenue tidak memasukkan pending/failed payment, refund gagal tidak mengurangi settled secara palsu, split tidak menghitung ulang nilai order. Gunakan integer rupiah; agregasi event didedup dan late-arriving correction dilacak. Dashboard pertama: net settled sales, payment pending aging, selisih kas, lead time KDS, void/refund beralasan dan intervensi staf per 100 order. Jangan menampilkan angka dummy untuk mengisi kartu dashboard.

## Privasi dan kebijakan rilis

Draft kebijakan harus memisahkan Cassy sebagai pengendali data akun/langganan dan peran gerai/Cassy pada data pelanggan sesuai kontrak nyata. Inventaris: akun staf, device binding, order/pembayaran, audit, diagnostic, receipt kontak opsional, media dan rekaman screen sharing jika kelak ada. Minimum collection, tujuan spesifik, dasar pemrosesan yang sah, daftar processor/subprocessor dan lokasi/transfer data harus sesuai konfigurasi sebenarnya. [UU PDP 27/2022](https://peraturan.bpk.go.id/Download/224884/UU_Nomor_27_Tahun_2022.pdf).

Jangan mengisi alamat legal, kontak privasi, retention finansial, wilayah penyimpanan atau janji penghapusan segera dengan asumsi. Lengkapi fakta tersebut dari dokumen legal yang sah sebelum publish. Tetapkan retention per kelas, legal hold, ekspor/penghapusan dengan verifikasi identitas dan prosedur insiden. Jangan merekam PIN/token atau isi layar tanpa persetujuan. Sinkronkan privacy policy, Data Safety Play dan App Privacy Apple dengan SDK/telemetry yang benar-benar dikirim, bukan daftar fitur rencana.

## Kualitas lokal, CI dan debt

Inner loop: Postgres/Redis dari Docker, API/Next dari host; jangan membangun image demo untuk setiap edit UI. Host 8 GB: satu Gradle worker, heap terbatas, tanpa emulator lokal. Local ADB tetap dilarang; emulator CI boleh. Android device UI tests baru tidak ditulis berdasarkan asumsi layar; perangkat manual dan test instrumen CI yang sudah ada dipakai sesuai cakupan.

Gate wajib satu SHA: gitleaks tree/riwayat, format/vet/security Go, PostgreSQL18/RLS/migrations/integration, Redis admission concurrency, tokens, Web unit/type/build/accessibility/E2E, KMP common/JVM dan native Apple, Android JVM/lint/R8, Compose/Nginx/monitoring, live lifecycle chaos/ledger, emulator vs Docker. Kandidat merekam root SHA dan component tree hashes; jangan membangun backend dari main repo lain yang mutable.

Debt lama harus diverifikasi sebelum dibuka ulang: D1 Playwright version pin dan S2 gitleaks sudah ada di workflow sumber, sehingga ledger yang mengatakan belum ada adalah usang. S1 masking token path perlu audit nginx aktual sebelum log diekspor; A1/A2 UI Owner dan pairing masih pekerjaan nyata; A4 physical/visual regression tidak otomatis tertutup oleh build; A5 pemisahan Owner bertahap, jangan menghapus pengaturan sah sebelum pengganti tersedia.

Gate lapangan tetap: Menu 100/250 VU satu IP masih throttled; profil pilot 50 tamu dipertahankan. Scheduler backup demo lokal telah diperbaiki dan dibuktikan lewat pemicu cron 20:15 WIB serta restore hasilnya; RPO/SLA produksi dan observasi beberapa hari tetap belum terbukti. Refund sandbox berhasil menunggu saldo akun. Printer/Android fisik dan satu shift belum dijalankan. Produksi tetap sesi terpisah. Lihat PilotGateStatus.md dan CassyDesktopBackupRunbook.md untuk batas bukti.

Modern Web Guidance resmi sudah dipasang dan panduan motion/accessibility dibaca. Context7 dan Cloudflare docs yang tersedia dipakai, tidak dipasang server duplikat. Figma telah terhubung dan identitas akun diverifikasi pada sesi ini; belum ada file desain yang diubah. Update skill/MCP mengikuti kebutuhan dan versi terpin; jangan mengubah OAuth berlangganan menjadi API berbayar atau menambahkan agent otonom pada CI.
