# Shift Wrap 2026-12-01 (draft, proposal only)

Dijalankan 13:26 WIB, bukan 02:45. Sumber: Status.md, Todo.md, `hermes kanban list`, `gh pr list`, `gh run list` hari ini. Memory files tidak diedit.

## Fakta shift
- Kanban board cassy: 1 kartu, t_53f2a4a8 (qa-sec, smoke test gofmt, done). Tidak ada kartu blocked atau review.
- cassy-backend: CI main gagal (push 2026-11-30 19:04Z, bump docker/build-push-action #164) dan CI branch chore/dependabot-automerge (#192) gagal. PR terbuka: #188..#192 (Dependabot + #192).
- cassy-client: PR terbuka #147..#150, #128 (Dependabot). CI gagal di #147 (Android POS CI, Live E2E) dan #148 (Web CI).
- cassy-docker: run gagal terakhir pada branch feat/qa-security-ci-gates (2026-11-29), 9-10 detik. Tidak dicek apakah branch masih aktif.
- Penyebab kegagalan CI belum dibaca (log tidak dibuka run ini).
- Status.md terakhir diubah 2026-11-25; fakta repo setelahnya tidak tercermin.

## Usulan perubahan Status.md (tambah baris)
| Area | Status | Catatan |
|---|---|---|
| CI dan Dependabot (2026-11-30) | In Progress, CI merah | Backend #192 (grup Dependabot + auto-merge patch/minor) gagal CI; main gagal pada merge #164. Client #147/#148 gagal. Penyebab belum diselidiki |

## Usulan perubahan Todo.md (tambah)
- [ ] Engineering: selidiki CI merah `main` cassy-backend (run 46491271199) sebelum auto-merge Dependabot diaktifkan.
- [ ] Engineering: triase PR Dependabot client #147/#148/#149 (Gradle 9 wrapper dan Compose group berisiko breaking).
- [ ] Engineering: putuskan nasib branch docker feat/qa-security-ci-gates (CI gagal 10 detik, kemungkinan config).
- [ ] Review ulang: auto-merge Dependabot vs aturan CI tanpa agen dan gate PR (butuh keputusan Director).

## Kartu usulan kerja overnight
Hanya jalan bila Director memberi label `overnight-ok`. Belum ada kartu berlabel.
1. qa-sec/backend: baca log run 46491271199, laporkan akar masalah (read-only).
2. qa-sec/client: baca log gagal #147/#148, laporkan (read-only).
3. qa-sec: periksa log CI branch docker feat/qa-security-ci-gates (read-only).
