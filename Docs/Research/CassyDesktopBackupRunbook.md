# Backup demo Docker Desktop melalui WSL

Scope: demo lokal, bukan produksi. Adapter `Docker/Backup/InvokeDesktopBackup.sh` memakai engine Docker Desktop yang eksplisit, memeriksa label Compose cassy-demo dan database cassy_demo sebelum membaca konfigurasi host. Guard yang salah gagal tertutup. Script backend untuk dump terenkripsi dan restore tidak diubah.

Konfigurasi aman yang sudah ada di host tetap dipakai; nilainya tidak disalin ke Git dan file tidak ditulis ulang. Adapter terpasang di `/usr/local/lib/cassy/InvokeDesktopBackup.sh`. Variabel CASSY_WORKSPACE menunjuk checkout integrasi. Jika checkout dipindahkan saat cutover, perbarui path operasional tersebut sesudah memverifikasi source dan guard, bukan dengan menyalin kredensial.

Dua file cron legacy menduplikasi backup/restore. Jadwal backup dan restore kini ada di mycaffe-backup-demo, sementara baris duplikat di mycaffe-backup dinonaktifkan. Jam/frekuensi lama dipertahankan: menit 15 setiap jam, serta restore bulanan tanggal 2 pukul 20:30 menurut timezone WSL yang terverifikasi Asia/Jakarta. Arsip kedua file cron disimpan root-only di `/var/backups/cassy`. Purge lama tetap berada pada satu file dan belum dimigrasikan/dinyatakan lulus; jangan menganggap seluruh operasi legacy telah selesai.

## Bukti 4 Desember 2026

| Pemeriksaan | Hasil |
|---|---|
| Backup manual sebagai user mycaffe tanpa WSL_INTEROP | Sukses, dump/enkripsi dan upload R2; source cassy_demo |
| Cron benar-benar mengeksekusi adapter | Journal cron pukul 20:15:05 WIB, bukan pemanggilan manual |
| Backup hasil cron | Mulai 20:15:06, upload archive/checksum selesai 20:15:17 WIB, 129.664 byte |
| Freshness metric | cassy_backup_last_success_timestamp_seconds = 1796390117 |
| Restore dari backup terjadwal terbaru | RESULT PASS 20:18:28 WIB, 35 detik |
| Schema/data sumber dan hasil restore | 87 migrasi, 2 store, 16 order, 12 payment, 6 audit log; jumlah cocok |
| Role dan tenant | cassy_app NOBYPASSRLS, orders/payments RLS aktif dan tenant kosong tidak melihat order |
| Tes guard adapter | Target project/database salah ditolak sebelum config dibaca; path CLI dengan spasi diterima pada target sah |

Bukti lokal lengkap ada di folder DemoDebug/PilotEvidence/20261204/MonorepoEvolution pada workspace utama. Artefak/log/dump tidak masuk Git. Restore memakai database disposable dan tidak menimpa database demo sumber.

RPO terkonfigurasi satu jam saat Windows, WSL, Docker Desktop dan koneksi R2 aktif. Satu pemicu cron sukses serta satu restore terbaru membuktikan jalur lokal bekerja; ini belum SLA produksi atau bukti reliabilitas beberapa hari. Host mati/sleep, engine berhenti, jaringan gagal atau credential kedaluwarsa tetap dapat memperpanjang recovery gap. Monitor umur backup, kegagalan upload dan hasil restore, bukan hanya keberadaan cron.

## Verifikasi aman

Jalankan guard tests tanpa credential atau Docker nyata:

```sh
bash Docker/Test/DesktopBackupGuardTest.sh
```

Di WSL user layanan yang telah memiliki konfigurasi sah, adapter memerlukan CASSY_WORKSPACE dan backend source yang benar. `backup` menambah objek terenkripsi; `restore-drill` membuat lalu menghapus container disposable. Jangan mengarahkannya ke database produksi. Jangan mencetak environment, config credential atau hasil docker inspect penuh. Pipeline produksi harus memakai host Linux yang selalu aktif, source rilis terpin, konfigurasi terkelola dan target RPO/RTO yang disetujui terpisah.
