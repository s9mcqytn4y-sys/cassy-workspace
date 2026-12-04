# Cassy monorepo integrasi

Backend modular monolith, client Android/iOS KMP, Guest PWA, landing, dan infrastruktur Cassy. Area integrasi ini mempertahankan sejarah source repository dan tidak mengganti demo stabil sebelum seluruh gate lulus.
# Cassy Workspace

Cassy oleh AzureDevID: POS dan station native, Guest QR PWA, serta modular monolith Go. Model produk yang disetujui: POS inti gratis, cloud berbayar. Fondasi ini masih kandidat integrasi, bukan pernyataan semua fitur roadmap atau gate produksi telah lulus.

- [Keputusan](Docs/Research/CassyEvolutionDecisions.md), [roadmap arsitektur dan bisnis](Docs/Research/CassyEvolutionRoadmap.md), [24 fundamental](Docs/Research/CassyFundamentalsRoadmap.md).
- [Konsep identitas](Docs/Research/CassyBrandRefresh.md), [draft privasi internal](Docs/Research/CassyPrivacyPolicyDraft.md), [baseline pilot sebelumnya](Docs/PilotGateStatus.md).
- CassyBackend: API, worker, migrasi dan harga otoritatif. CassyClient: Compose/SwiftUI, KMP, Guest PWA dan landing. Docker: Compose, gateway, monitoring dan backup.
- `.github/workflows` root menjalankan pemeriksaan aktif dari satu SHA. Workflow dalam folder komponen adalah sumber historis, tidak dijalankan GitHub dari lokasi tersebut.

Riwayat ketiga repository diimpor tanpa squash. Repositori/worktree lama dipertahankan untuk menjaga eksperimen dan pilot yang sedang berjalan. Jangan memindahkan atau menghapus metadata Git lama sebelum cutover diverifikasi.

Pengembangan Web dari CassyClient:

```sh
pnpm install --frozen-lockfile
pnpm dev
pnpm dev:landing
```

Guest memakai port 3000, landing 3001. Tiga library visual hanya menjadi dependency landing. Route marketing lama tetap tersedia sampai redirect/domain/legal cutover tervalidasi.

Pengujian Android/KMP dari CassyClient/apps/android:

```powershell
./gradlew.bat :shared:jvmTest testDevDebugUnitTest lintDevDebug --no-daemon --max-workers=1
```

Build framework Apple memerlukan macOS/Xcode; lihat [shared core](CassyClient/packages/shared/README.md). ADB lokal tidak digunakan; perangkat Android/printer fisik dan satu shift tetap penerimaan manual. Rahasia, build, APK, dump dan recovery material tidak masuk Git.
