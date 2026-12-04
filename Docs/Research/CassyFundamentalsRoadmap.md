# Checklist fundamental Cassy berbasis bukti

Tanggal 4 Desember 2026. Checklist ini menilai bukti pada produk/repository, bukan mengasumsikan kompetensi pribadi pengguna. Status "ada" berarti terdapat implementasi yang dapat ditinjau; bukan penguasaan konsep atau semua skenario sudah lulus. Hasil pengujian kandidat dicatat di CassyEvolutionStatus.md.

| No | Fundamental | Bukti yang tersedia | Latihan/pembuktian berikut | Tahap |
|---|---|---|---|---|
| 1 | Null safety, data class, sealed interface | CatalogProduct, PosUiState, PosUiEffect | Jelaskan nullable quote dan cegah state pembayaran tidak valid | 1 |
| 2 | Coroutine, suspend, Flow/StateFlow | PosViewModel, KdsViewModel, repository Ktor | Cancellation saat reconnect/refresh; collector tidak menggandakan request | 1/3 |
| 3 | Lifecycle/process death | SavedStateHandle PosViewModel, Room/cache | Matikan proses saat submit/ACK/pembayaran; pulihkan tanpa order ganda | 3 |
| 4 | Compose, state hoisting, navigation | PosLandscapeScreen, PosCatalogGrid, KdsScreen | Manual mobile/tablet, keyboard, font besar, rotasi; tidak pakai ADB lokal | 1/5 |
| 5 | SOLID/SoC | Lapisan ui/domain/data Android, handler/service/repository Go | Tinjau batas tanggung jawab saat menambah device policy | 2 |
| 6 | MVVM/repository/use case | PosViewModel dan domain repository | Extract use case setelah pola nyata muncul, bukan abstraksi spekulatif | 1/2 |
| 7 | DI/modularization | Koin; fondasi :app dan :shared | Android adapter DI dan native Apple consumption terbukti build | 1/4 |
| 8 | Error/state machine | KdsTicketStatus, payment state, diagram StationLifecycle target | Error/retry/revoke/stale version tanpa transisi ilegal | 2/3 |
| 9 | SQL/ACID/indexing | Backend migrasi, constraint dan integration test | EXPLAIN query KDS/outbox dengan fixture realistis dan tenant isolation | 2/3 |
| 10 | Room/migrations/DataStore | CassyDatabase, cache/offline queue, ServerSettings repository | Upgrade data lama dan interrupted migration; jangan cache secret di Room | 3 |
| 11 | Offline/outbox/idempotency | OfflineSyncCoordinator/Worker dan backend outbox | Putus setelah server commit sebelum ACK; replay tetap satu efek | 3 |
| 12 | Consistency/conflict | KDS stale-status409, server quote dan idempotency | Dua node partition, split concurrent, restore/rejoin tanpa rollback settlement | 3 |
| 13 | HTTP/REST/WS/TLS | CassyHttpClientFactory dan backend WS ticket | Validasi origin/cert/expiry, bukan sekadar socket tersambung | 2/3 |
| 14 | NSD/mDNS/LAN | AndroidNsdLocalServerDiscovery ada untuk discovery server | Pair station nyata dan Bonjour Apple; discovery tidak sama dengan authorization | 3/4 |
| 15 | Retry/timeout/backoff/heartbeat | Timeout Ktor, reconnect KDS | Jitter/cap, cancellation, unsafe POST tanpa retry generik | 1/3 |
| 16 | Ordering/reconnect/sync | WS + polling fallback yang sudah ada | Gap cursor, duplicate/out-of-order, bounded queue dan snapshot catch-up | 3 |
| 17 | Authentication/authorization | SessionManager, backend middleware | Login sah tetapi role tidak boleh pair/ubah kebijakan harus ditolak | 2 |
| 18 | RBAC/tenant/outlet | Backend RLS/IDOR integration suite | Station tak bisa lintas outlet atau meningkatkan role | 2 |
| 19 | Pairing/key storage | Keystore/Tink, Keychain, pairing ADR/API | Single-use TTL, nonce replay, revoke dan prepared offline grant | 2/4 |
| 20 | Audit/payment/privacy | Midtrans handler, ledger, audit, legal endpoints | Log redaction, consent screen sharing, retention dan refund provider nyata | 2/6 |
| 21 | Unit/integration/fixtures | Suite Android, Go DB dan Web pada kandidat pilot lama | Jalankan ulang pada SHA monorepo; bedakan fixture dari provider | 1 |
| 22 | UI/hardware testing | CI screenshot/emulator dan checklist manual tersedia | Android/iOS fisik, printer9100, lost paper/power, satu shift | 4/5 |
| 23 | Gradle/CI/GitHub Actions | Workflow asal tiga repo dan root migrasi | Root checks tidak melewati perubahan shared/backend; satu SHA dan artifact provenance | 1 |
| 24 | Observability/crash/pilot | Docker Monitoring, pilot metrics/checklist | Alert backup age, queue lag, sync failures; verifikasi privacy SDK sebelum crash reporting | 3/5 |

Urutan belajar: 1-8 melalui alur pencarian katalog dan state KDS; 9-16 melalui satu order yang harus bertahan saat proses/koneksi putus; 17-20 melalui pairing lintas role dengan tes negatif; 21-24 melalui kandidat yang dibangun dari satu SHA sampai satu shift. Setiap latihan harus menghasilkan diff, hasil tes dan penjelasan kegagalan yang dicegah. Jangan menandai 24/24 hanya karena daftar kode ada.
