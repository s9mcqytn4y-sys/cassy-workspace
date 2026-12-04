# Keputusan evolusi Cassy

Keputusan Director: POS inti gratis, layanan cloud berbayar; satu Git monorepo; nama Cassy dipertahankan dan identitas visual diperbarui. Aturan baru iOS memakai KMP menggantikan larangan KMP lama. UI OS tetap native: Compose Android dan SwiftUI iOS, dengan shared core bertahap.

Diagram target di Docs/Diagrams/CassyMonorepoTarget, CassyStationAuthority dan CassyStationLifecycle mendahului kode. Diagram ini memuat target; semua alur LAN, failover, Owner dan screen sharing belum boleh diklaim telah diimplementasikan hanya karena ada diagram.

Model: Owner-controlled, POS-coordinated, Station-executed. Backend Go tetap otoritas cloud, uang integer rupiah, RLS, BYOK dan idempotency dipertahankan. Discovery bukan autentikasi. Owner tidak perlu selalu online untuk operasi yang sudah diotorisasi. Perangkat kasir tidak dapat meningkatkan role menjadi Owner.

Outlet kecil: satu kasir, satu dapur, satu shift. Konfigurasi ini menjadi mode default yang sederhana. Menambah station tidak mewajibkan mengganti model outlet.

Dua node yang terputus jaringan tidak dapat menjamin promosi otomatis yang aman sekaligus selalu tersedia. Handoff koordinator memerlukan fencing melalui cloud atau quorum yang cukup. Tanpa itu, hanya operasi lokal terbatas yang diizinkan, tanpa menyelesaikan bill bersama dari dua koordinator. Data provisional offline tidak dinyatakan sebagai settlement provider.

Konsolidasi dimulai di worktree integrasi terpisah. Riwayat ketiga repo diimpor tanpa squash, sumber asli dan demo tetap tersedia sampai CI monorepo lulus. Rahasia, node_modules, build, dump, recovery material dan APK tidak diimpor ke Git. Tidak ada archive repo lama atau DNS produksi sebelum cutover tervalidasi.

Versi dipilih dari matriks kompatibilitas dan build nyata, bukan seluruh dependency terbaru sekaligus. Next 16 dan Tailwind 4 dipisahkan menjadi landing dan Guest PWA. Three.js, GSAP dan Zustand hanya masuk landing; PWA tidak menanggung bundle visual marketing.

Kebijakan gratis belum otomatis mengubah harga live atau menjanjikan layanan cloud tanpa biaya. Matriks entitlement akan memisahkan core operasional dari backup terkelola, monitoring lintas outlet, analitik dan relay screen sharing. Mekanisme keamanan perangkat dan izin tetap berlaku pada paket gratis.
