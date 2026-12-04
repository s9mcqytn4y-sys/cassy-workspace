# Cassy UI/UX Design System & Dual Execution Handoff Spec (v4 - Stitch Advanced + Assets + Feature Flags)

Dokumen ini adalah jembatan resmi (Single Source of Truth) dari **UI/UX Design Studio Session** ke **Conversation Eksekusi Frontend (`CassyClient/apps/web`)** dan **Conversation Eksekusi Backend (`CassyBackend`)**.

---

## 1. Sumber Desain Utama: Google Stitch Advanced (`projects/13375593037028476163`)

- **Stitch Project URL (Public):** https://stitch.withgoogle.com/projects/13375593037028476163
- **Stitch Semantic Design System Asset:** `assets/f99967f5efda4331b4dc662cd5217ec5` ([DESIGN.md](file:///C:/Projects/CassyWorkspace/CassyClient/apps/web/.stitch/DESIGN.md) & [tokens.json](file:///C:/Projects/CassyWorkspace/CassyClient/packages/design-tokens/tokens.json))
- **Registry & Local HTML/PNG Exports ([SITE.md](file:///C:/Projects/CassyWorkspace/CassyClient/apps/web/.stitch/SITE.md)):**
  1. `12710629482895828514`: `DESIGN.md` Foundation
  2. `471c70c528014ebd8e02abf90bb969c0`: **00B - Mobile Landing (`/`, `390x844` zero-scroll + `min-h-[48px]`)**
  3. `440ad7899cec4a61a413c4c3287d6689`: **01R - Mobile Catalog Revised (Edited v4: White-on-Pandan `Favorit` badge, Kunyit promo badge, capsule scroll fade, floating Toast+Bell)**
  4. `d2e90398dd6d4478b7761b65b8d4104f`: **02 - Bottom Sheets Suite (Edited v4: `48x48` menu thumbnails di `CartSheet` & pairing, segmented Split `Bayar Penuh | Bagi Rata | Per Item`, summary lega)**
  5. `efd1e1d33e3947aba5ae85d10357ed34`: **03 - Checkout Payment, Split Bill & Receipt (Edited v4: tombol `Unduh QR`, Multi-Payment `QRIS | VA | Kasir`, `Batalkan Pesanan`, `PaymentPaidSection` stepper rapi + anti-spam email cooldown 60s)**
  6. `a24a2f747bef4f6599aae8e043869984`: **04 - Tablet Suite, `/antrean`, `/legal` & `/legal/mitra` (`min-h-[48px]`, nol hash SHA-256) & Edge States**
  7. `a64f6a499bed41afbe1f79e3a099426f`: **05 - Light Editorial Email Receipt v2, Cancel/Expired/Refund SLA Journey, Toast+Bell Suite & Owner/POS Feature Flags**
  *(Catatan: `f6ba9c40502b4220b70958f67050624a` adalah draft awal `01-Catalog-Initial` yang sudah digantikan `01R`.)*

### Aset Ilustrasi Transparan & Apple Motion
- **Folder Aset Transparan:** `CassyClient/apps/web/public/brand/states/` (`state-404.svg`, `state-503.svg`, `state-offline.svg`, `state-expired.svg`, `state-refund.svg`) — background 100% transparan, palet Pandan/Kunyit/Tinta, dan `@media (prefers-reduced-motion: reduce)` compliant.
- **Apple HIG Micro-Interactions (`globals.css`):** `--ease-spring: cubic-bezier(0.22, 1, 0.36, 1)`, `--ease-tactile: cubic-bezier(0.32, 0.72, 0, 1)`, `active:scale-[0.97]`, `dialog:modal { overscroll-behavior: contain; }`.

---

## 2. Prompt Block Siap-Pakai: FRONTEND EXECUTION (`CassyClient/apps/web`)

```text
Kita masuk ke fase eksekusi Frontend Guest PWA (CassyClient/apps/web) berdasarkan audit 10-poin UI/UX v4, Google Stitch Advanced (https://stitch.withgoogle.com/projects/13375593037028476163), dan /ponytail-review.

1. Baca konteks wajib:
   - C:\Projects\CassyWorkspace\Docs\UiUxHandoffSpec.md (v4)
   - C:\Projects\CassyWorkspace\Docs\PwaUiUxDissection.md
   - C:\Projects\CassyWorkspace\CassyClient\apps\web\.stitch\DESIGN.md
   - C:\Projects\CassyWorkspace\CassyClient\apps\web\.stitch\SITE.md

2. Aktifkan skill wajib:
   /ponytail, /ponytail-review, /antislop (Mode 1 DURING), /modern-web-guidance, /design-taste-frontend, dan /code-refactoring-refactor-clean.

3. Eksekusi perbaikan surgical di C:\Projects\CassyWorkspace\CassyClient\apps\web\:
   (a) Menu & Badges (MenuItems.tsx, CategoryNav.tsx, StoreHeader.tsx):
       - Fix kontras badge 'Favorit' dari text-brand-ink (hitam) ke text-brand-fg (putih murni di atas bg-brand #1F5F52); tambah varian Kunyit (#E9A23B + text-ink) untuk promo/baru.
       - Tambah scroll-padding-inline: 1.25rem dan subtle bone fade edge di CategoryNav.tsx; fix H1 truncation pada StoreHeader.tsx (390px).
   (b) Cart Drawer v2 (CartSheet.tsx):
       - Sisipkan thumbnail menu 48x48px (rounded-xl) pada setiap item di keranjang dan seksi 'Cocok dipesan bersama'.
       - Tambahkan segmented control: Bayar Penuh | Bagi Rata (equal) | Per Item (by_item, kontrak OpenApi.yaml sudah mendukung strategy: by_item), serta pastikan ringkasan harga tidak terpotong di atas tombol Bayar.
   (c) Payment, Split Bill, Unduh QR & Cancel/Expired/Refund (PaymentView.tsx, SplitView.tsx, SharePayView.tsx, PaymentSettledSections.tsx):
       - Tambah tombol 'Unduh QR' (export QR PNG/SVG) di PaymentView & SharePayView.
       - Siapkan UI 'Batalkan Pesanan' (unpaid only + modal konfirmasi dengan alasan, gated by feature flag guest_self_cancel_enabled) dan multi-payment selector (QRIS / VA / Kasir, gated by guest_split_multi_payment_enabled).
       - Perbaiki layout PaymentPaidSection: align stepper 4-tahap mobile agar tidak menumpuk, rapikan baris Estimasi + tombol Bunyi Bel, dan tambahkan anti-spam kirim email (validasi typo domain .con -> .com, badge 'Terkirim ke ...', disabled cooldown 60 detik, indikator maks 3x/pesanan).
       - Perjelas state Expired (15m + tombol 1-tap Pesan Lagi) dan Refunded/Cancelled (SLA Midtrans 1-3 hari kerja vs Kasir).
   (d) Toast + Bell, Ilustrasi Transparan & Apple Micro-Interactions (Toast.tsx, StateIllustration.tsx, globals.css, Sheet.tsx):
       - Upgrade Toast.tsx dengan varian semantik (success/ready, info, warning, error), ikon, dismiss button, dan sinkronisasi Web Audio bell chime.
       - Gunakan aset SVG transparan baru di public/brand/states/ (state-404.svg, state-503.svg, state-offline.svg, state-expired.svg, state-refund.svg) pada StateIllustration.tsx.
       - Tambah Apple-style spring curves (--ease-spring, --ease-tactile, prefers-reduced-motion) dan dialog overscroll-behavior: contain + closedby="any" + aria-labelledby di Sheet.tsx & globals.css.
   (e) Legal, SEO/GEO & sw.js (LegalView.tsx, page.tsx, robots.ts, sitemap.ts, public/llms*.txt, public/sw.js):
       - Hapus UI kotak SHA-256 hash legal & tombol salin hash di LegalView.tsx + key legalIntegrityLabel/copyHash di messages.id.ts & messages.en.ts (pertahankan copiedToast).
       - Jaga min-h-[48px] & py-5 gap-4 pada page.tsx (US-GUEST-01), perbarui metadata SEO/GEO + llms.txt + cache /brand/states/ di sw.js (bump CACHE_NAME).

4. Invarian & Verifikasi:
   - Nol emoji, nol em dash, nol kalkulasi harga otoritatif di client (int64 server quote truth), nol bg-[#...] hardcode di luar tokens.json.
   - Jalankan: pnpm typecheck && pnpm test:unit && pnpm build.
   - Rebuild demo container (DockerComposeDemo.yml build web && up -d --no-deps web), jalankan regresi Playwright 390x844 & 1280x800, dan tutup dengan format /ponytail-review.
```

---

## 3. Prompt Block Siap-Pakai: BACKEND EXECUTION (`CassyBackend`)

```text
Kita masuk ke fase eksekusi Backend (CassyBackend - Go 1.27 + PostgreSQL 18 RLS) untuk mendukung peningkatan UI/UX Guest PWA v4 dan Feature Flags Owner/POS.

1. Baca konteks wajib:
   - C:\Projects\CassyWorkspace\Docs\BackendUiUxProposals.md (khususnya B-01 s/d B-05 dan P-05 s/d P-08)
   - C:\Projects\CassyWorkspace\CassyBackend\docs\Api\OpenApi.yaml
   - Aturan Diagram-First di C:\Projects\CassyWorkspace\AGENTS.md (update Docs/Diagrams/ terlebih dahulu jika ada perubahan skema/state).

2. Eksekusi 4 paket backend surgical (pertahankan RLS cassy_app NOBYPASSRLS & integer rupiah int64):
   (a) P-05 Guest Self-Cancel (Unpaid Only):
       - Tambah endpoint POST /api/v1/public/guest/orders/{id}/cancel (guest cookie + X-CSRF-Protection: 1, optional reason).
       - Tolak 409 jika order sudah paid/settled/partially_paid; jika unpaid/pending, ubah status ke cancelled, batalkan split-shares unpaid, bebaskan kuota UNPAID_ORDER_LIMIT, dan emit WS event order.cancelled.
   (b) P-06 Split Share Multi-Payment:
       - Perluas POST /api/v1/public/split-shares/{token}/payments agar mendukung method: "qris" | "va" | "cashier" (+ bank untuk VA), dikontrol flag guest_split_multi_payment_enabled.
   (c) P-07 Email Receipt Template v2 (Light Editorial & Anti-Spam Deliverability):
       - Re-design template email struk di email_outbox / receipt_delivery: ganti tema gelap menjadi Light Editorial Card (#F7F5F0 outer, #FFFFFF card, #1F5F52 CTA 'Lihat Struk & Unduh PDF' + 'Cek Status Pesanan').
       - HAPUS raw store_slug ('central-cafe') dari header email; tampilkan nama outlet resmi + nomor meja + tabel item rapi (tabular-nums) + footer 'Ditenagai Cassy oleh AzureDevID - Patuh UU PDP No. 27/2022'.
       - Pastikan multipart text/plain + text/html seimbang, preheader bersih, dan validasi konfigurasi SPF/DKIM/DMARC/Reply-To agar tidak masuk Gmail Spam.
   (d) P-08 Owner/POS Feature Flags Per-Store + Cleanup B-01..B-05:
       - Tambah store feature flags (guest_self_cancel_enabled, guest_split_equal_enabled, guest_split_by_item_enabled, guest_split_multi_payment_enabled, guest_bell_sound_enabled, cart_pairing_enabled, guest_email_receipt_enabled) yang bisa diatur Owner/POS dan diekspos aman pada GET /api/v1/public/tables/{token}.
       - Rapikan B-01 (/api/v1/health app name 'Cassy POS Backend') dan B-03 (GUEST_SPLIT_ENABLED di DockerComposeDemo.yml).

3. Pre-Push Quality Gate Wajib:
   - Update OpenApi.yaml agar sinkron 100% dengan handler baru.
   - Jalankan: gofmt -l . (wajib 0 file), go vet ./..., dan go test -race ./... hingga lulus penuh.
   - Tutup laporan dengan format /ponytail-review.
```


---

## 4. Sumber Desain & Prompt Block: ANDROID POS FRONTEND (`CassyClient/apps/android`)

- **Stitch Project URL (Public):** https://stitch.withgoogle.com/projects/12425184884442557609 (`projects/12425184884442557609`)
- **Design System Asset:** `assets/444b1d1db6644b67b4fea8e973a26c6e` ([apps/android/.stitch/DESIGN.md](file:///C:/Projects/CassyWorkspace/CassyClient/apps/android/.stitch/DESIGN.md) & [apps/android/.stitch/SITE.md](file:///C:/Projects/CassyWorkspace/CassyClient/apps/android/.stitch/SITE.md))
- **Audit Screenshot Aktual:** `CassyClient/apps/android/screenshots/ui-v2.5.0/` (84 file: 41 Mobile + 41 Tablet dari CI run `45196871625`).

```text
Kita masuk ke fase eksekusi Frontend Android POS (CassyClient/apps/android - Kotlin + Jetpack Compose Material 3 Adaptive) berdasarkan 4-Fase Stitch Project (https://stitch.withgoogle.com/projects/12425184884442557609) dan audit 84 screenshot aktual ui-v2.5.0.

1. Baca konteks wajib:
   - C:\Projects\CassyWorkspace\CassyClient\apps\android\AGENTS.md
   - C:\Projects\CassyWorkspace\CassyClient\apps\android\.stitch\DESIGN.md
   - C:\Projects\CassyWorkspace\CassyClient\apps\android\.stitch\SITE.md
   - C:\Projects\CassyWorkspace\CassyClient\apps\android\docs\UiSpecPosTablet.md

2. Aktifkan skill wajib:
   /material-3, /android-ux, /jetpack-compose-performance, /antislop-ui, /ponytail, dan /ponytail-review.

3. Eksekusi perbaikan surgical di C:\Projects\CassyWorkspace\CassyClient\apps\android\app\src\main\:
   (a) Adaptive NavigationSuiteScaffold & Top Connection Strip:
       - Terapkan Material 3 NavigationSuiteScaffold (NavigationBar bawah di Mobile Compact < 600dp + sticky Cart Bar -> ModalBottomSheet; 88dp NavigationRail + Catalog GridCells.Adaptive(168.dp, max 200.dp) + 420dp Order Panel di Tablet >= 840dp).
       - Pindahkan error/offline status dari floating bottom snackbar (yang menutupi Cash Payment / QRIS / Split bill pada ui-v2.5.0) ke non-blocking 40dp Top Connection Status Strip.
   (b) Konsistensi Copy Bahasa Indonesia & Tipografi Tabular:
       - Audit res/values/strings.xml & res/values-en/strings.xml agar tidak tercampur Inggris-Indonesia pada locale default ID; ganti format 'IDR 32.000' ke 'Rp 32.000' (fontFeatureSettings = "tnum"); perbaiki truncation 'SHIFT #SHIFT-' pada ShiftStatusBanner.
   (c) KDS Mobile Tabbed & StoreSettings Tab 'Fitur Tamu':
       - Pada KdsScreen: tampilkan 3 kolom pada Tablet Expanded dan M3 Segmented Tabs (Antre | Diproses | Siap) pada Mobile Compact.
       - Pada StoreSettings tab 'Store Features / Fitur Tamu': sinkronkan 7 switch feature flags Guest PWA v4 (guest_self_cancel_enabled, guest_split_equal_enabled, guest_split_by_item_enabled, guest_split_multi_payment_enabled, guest_bell_sound_enabled, cart_pairing_enabled, guest_email_receipt_enabled).
   (d) Invarian Wajib:
       - Single :app module, Koin DI, shared Ktor HttpClient, DataStore + Tink (no Retrofit/Hilt/Room), target sentuh >= 48dp (bayar 64dp, keypad 72dp), warna 100% dari CassyTheme/tokens.json, nol emoji, nol em dash, nol kalkulasi pajak/total di device.

4. Quality Gate Wajib:
   - Jalankan ./gradlew testDevDebugUnitTest bundleDevDebug --no-daemon --max-workers=2 hingga lulus.
   - Tutup laporan dengan format /ponytail-review.
```

## Bukti review demo 2 Desember 2026

Landing Chromium mobile 390×844 memiliki footer pada 2038 px, sementara headline dan CTA hero terlihat dalam viewport. Bukti ini menguatkan mismatch dengan target zero-scroll. Tetapkan kontrak layout sebelum mengubah UI atau assertion. APK Android dev/debug tersedia, tetapi capture baru tanpa ADB masih menunggu sesi UI dengan build terverifikasi. Lihat [hasil review dan bukti](MidtransSandboxValidation.md#review-ui-2-desember-2026).
