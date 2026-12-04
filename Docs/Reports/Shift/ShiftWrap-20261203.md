# Shift Wrap 2026-12-03

**Ringkasan:** Prioritaskan triase backend PR [#192](https://github.com/s9mcqytn4y-sys/cassy-backend/pull/192). PR masih terbuka, auto-merge GitHub sudah aktif, dan dua check Go gagal. Koreksi wrap sebelumnya: workflow Quality Gates di `main` sudah mencatat run sukses yang lebih baru. Jangan anggap hasil `main` menutup kegagalan PR.

**Cakupan:** Shift 2 Desember 19:00 sampai 3 Desember 03:00 WIB, diperiksa setelah shift sekitar 07:10 WIB. Ini draft; `CassyBackend/memory/Status.md` dan `CassyBackend/memory/Todo.md` tidak diubah.

## Fakta terverifikasi

- **GitHub Actions dalam shift:** Android UI Screenshots & Instrumentation di `cassy-client/main` berstatus sukses ([46907990383](https://github.com/s9mcqytn4y-sys/cassy-client/actions/runs/46907990383)); Tier 2 Nightly di `cassy-docker/main` berstatus sukses ([46919898840](https://github.com/s9mcqytn4y-sys/cassy-docker/actions/runs/46919898840)). Tidak ada run backend yang tercatat mulai dalam shift. Pencarian PR merged pada jendela itu kosong di ketiga repo.
- **Backend:** Run Quality Gates `main` yang gagal ([46491271199](https://github.com/s9mcqytn4y-sys/cassy-backend/actions/runs/46491271199)) diikuti run workflow yang sama yang sukses ([46493019081](https://github.com/s9mcqytn4y-sys/cassy-backend/actions/runs/46493019081)). Di #192, check `Go Lint, Vet, Security, Test, and Build` gagal, check PostgreSQL/RLS lulus, dan job `auto-merge` berstatus skipped. Status job itu berbeda dari pengaturan auto-merge pada PR, yang aktif.
- **Client:** PR [#147](https://github.com/s9mcqytn4y-sys/cassy-client/pull/147) masih gagal pada Android Build/Lint/Unit dan Emulator vs Docker; PR [#148](https://github.com/s9mcqytn4y-sys/cassy-client/pull/148) masih gagal pada Web E2E dan Web Live E2E. Penyebab kegagalan PR belum diverifikasi dari log.
- **Kanban `cassy`:** Satu kartu tercatat, `t_53f2a4a8`, selesai 1 Desember 01:19 WIB, di luar shift. Tidak ada kartu aktif, blocked, atau review; diagnostics kosong.

## Usulan untuk `Status.md`

Tambahkan baris berikut tanpa mengganti status produk, kesiapan hardware, atau readiness rilis:

| Area | Status | Catatan |
|---|---|---|
| CI lintas repo (2026-12-03) | Workflow tertentu di `main` sukses; beberapa PR masih gagal | Quality Gates backend pulih pada run 46493019081. Client Android Instrumentation dan Docker Tier 2 sukses pada shift ini. Backend #192 dan client #147/#148 masih perlu triase. |

## Usulan untuk `Todo.md`

- [ ] P1 `qa-sec`: triase check Go di backend #192; catat job, langkah gagal, dan bukti log. Ganti rujukan triase `main` lama dengan #192. Rekomendasi untuk Director: nonaktifkan auto-merge #192 sampai penyebab dan required checks ditinjau. Tidak ada perubahan pengaturan pada run ini.
- [ ] P2 `qa-sec`: triase client #147 (Android) dan #148 (Web) terpisah; jangan tutup item berdasarkan hasil workflow `main` yang berbeda.
- Pertahankan checklist hardware fisik, Play/D-U-N-S, dan Data Safety. Tidak ada bukti baru pada run ini untuk menandainya selesai.

## Kartu usulan overnight

1. `qa-sec`, `repo:backend`, `risk:none`: inspeksi read-only check gagal #192. Selesai jika ada tautan job, langkah gagal, dan rekomendasi untuk Director.
2. `qa-sec`, `repo:client`, `risk:none`: inspeksi read-only check gagal #147 dan #148. Selesai jika tiap PR punya tautan job dan temuan terpisah.

Keduanya hanya usulan. Tidak ada kartu yang dibuat atau dijalankan; kerja overnight hanya boleh jalan setelah Director memberi label `overnight-ok`.
