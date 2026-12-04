# Shift Wrap 2026-12-04

**Ringkasan:** Backend [#193](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/193) masuk `main` pukul 00:54 WIB. Quality Gates pada commit merge lulus, dan dokumentasi repo mencatat satu restore demo dari R2. Rekomendasi: pakai bukti ini untuk review pilot, bukan sign-off produksi. Prioritas Director tetap meninjau auto-merge backend [#192](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/192), karena dua check Go masih gagal.

**Cakupan:** Shift 3 Desember 19:00 sampai 4 Desember 03:00 WIB. Snapshot diambil setelah shift, sekitar 12:38 WIB. Semua perubahan memory di bawah ini hanya usulan.

## Fakta shift dan perkembangan setelahnya

- **Dalam shift:** [Quality Gates backend `main`](https://github.com/s9mcqytn4y-sys/cassy-backend/actions/runs/47167661966) lulus pada commit merge #193, termasuk job Go dan PostgreSQL/RLS. [Android UI Screenshots & Instrumentation di client `main`](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/47183737737) dan [Docker Infrastructure CI pada branch pilot](https://github.com/s9mcqytn4y-sys/cassy-docker/actions/runs/47168662064) tercatat sukses. Pencarian PR merged pada jendela shift tidak menemukan merge client atau Docker.
- **Restore demo:** `CassyBackend/docs/Setup/BackupAndRestore.md` pada commit `55daef8` mencatat restore R2 `RESULT PASS` dalam 59 detik, dengan 87 migrasi setelah upgrade hasil restore. Dokumen mencatat `cassy_app` tidak punya `BYPASSRLS` dan tidak dapat membaca order tanpa konteks tenant. Drill tidak diulang pada run ini. Jadwal backup, retensi, RPO berulang, dan restore VPS belum dibuktikan oleh drill tersebut.
- **Setelah shift:** Fix detail tagihan kosong dan limit percobaan tamu masuk lewat backend [#194](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/194) dan [#195](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/195). Fixture dan assertion pilot masuk lewat Docker [#20](https://github.com/s9mcqytn4y-sys/cassy-docker/pull/20) dan [#21](https://github.com/s9mcqytn4y-sys/cassy-docker/pull/21); verifikasi client masuk lewat [#117](https://github.com/s9mcqytn4y-sys/cassy-client/pull/117) dan [#151](https://github.com/s9mcqytn4y-sys/cassy-client/pull/151). Check [Pilot Lifecycle #151](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/47254376523/job/144778268999) lulus di CI, bukan uji gerai fisik.
- **Masih terbuka saat snapshot:** Backend #192 masih mengaktifkan auto-merge dan dua check Go gagal. Client [#147](https://github.com/s9mcqytn4y-sys/cassy-client/pull/147) gagal di Android Build/Lint/Unit dan Emulator vs Docker; [#148](https://github.com/s9mcqytn4y-sys/cassy-client/pull/148) gagal di Web E2E dan Web Live E2E. Penyebab belum diverifikasi dari log.
- **Kanban `cassy`:** Tidak ada kartu aktif, blocked, atau review; diagnostics kosong. Satu-satunya kartu yang tercantum, `t_53f2a4a8`, selesai 1 Desember 01:19 WIB, di luar shift.

## Usulan untuk `CassyBackend/memory/Status.md`

| Area | Status usulan | Bukti dan batas |
|---|---|---|
| Recovery dan QA pilot | Satu restore demo R2 terdokumentasi; pilot CI lulus pada check yang ditinjau | Backend #193 dan CI `main`; siklus pilot lintas repo diverifikasi client #151 setelah shift. Tidak mengubah readiness produksi atau status uji perangkat fisik. |
| FL1 W5 | Merged | Client [#145](https://github.com/s9mcqytn4y-sys/cassy-client/pull/145) sudah merged sejak 26 November WIB. Koreksi status lama `W5 belum`; tidak mengubah status rilis Play. |

## Usulan untuk `CassyBackend/memory/Todo.md`

- [ ] **P1, `qa-sec`:** Triase check Go backend #192; catat langkah gagal dan tautan log. Rekomendasi untuk Director: nonaktifkan auto-merge PR ini sampai penyebab dan required checks ditinjau. Pengaturan tidak diubah pada run ini.
- [ ] **P2, `qa-sec`:** Pisahkan triase client #147 (Android) dari #148 (Web). Jangan tutup temuan berdasarkan CI dari PR lain atau `main`.
- [x] FL1 W5 motion tokens dan micro-interaction: client #145 merged. Tandai implementasinya selesai; pertahankan checklist komponen bila masih butuh bukti review tersendiri.
- [x] Trial baca-saja: penolakan order QR tamu sudah merged di backend [#185](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/185). Pisahkan dari API perangkat yang belum diverifikasi pada run ini.
- [ ] Pertahankan uji hardware fisik, Play/D-U-N-S, Data Safety, dan drill RTO VPS sebagai item terbuka. Bukti demo dan CI tidak menggantikannya.

## Kartu usulan overnight

1. `qa-sec`, `repo:backend`, `risk:none`: triase read-only backend #192. Selesai jika langkah gagal, tautan job, dan rekomendasi untuk Director tercatat.
2. `qa-sec`, `repo:client`, `risk:none`: triase read-only client #147 dan #148. Selesai jika tiap PR punya tautan job dan temuan terpisah.

Tidak ada kartu yang dibuat, diberi label, atau dijalankan. Kerja overnight hanya boleh jalan setelah Director memberi label `overnight-ok`. `Status.md` dan `Todo.md` tidak diubah.
