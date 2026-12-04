# Bedah Komponen, User Stories, dan Bukti Aktual UI/UX Guest PWA (`CassyClient/apps/web`)

Dokumen ini membedah secara menyeluruh kondisi aktual **Cassy Guest PWA (`CassyClient/apps/web`)** yang berjalan live di `https://pos.abbdullaziz.online` (`https://api.abbdullaziz.online` / gateway lokal `http://127.0.0.1:8088`), lengkap dengan indeks **96 tangkapan layar aktual** pada 4 viewport (`MobilePortrait 390x844`, `MobileLandscape 844x390`, `TabletPortrait 800x1280`, `TabletLandscape 1280x800`), audit standar web modern (`modern-web-guidance`), psikologi pemasaran (`marketing-psychology` + `marketing-ideas`), serta pemetaan ke **Google Stitch** dan **Figma**.

---

## 1. Indeks Tangkapan Layar Aktual (`CassyClient/apps/web/screenshots/`)

Seluruh folder lama telah dihapus dan digantikan oleh **6 folder sistematis x 4 viewport**:

| Folder | Layar / State yang Ditangkap (x 4 Viewport: `MobilePortrait`, `MobileLandscape`, `TabletPortrait`, `TabletLandscape`) | Komponen Utama yang Dibedah |
|---|---|---|
| `01-Entry-And-Legal/` | `01_HomeQrInstruction`, `02_LegalGuestOrderTerms`, `03_LegalGuestPrivacyNotice`, `04_LegalPartnerDpa`, `05_LegalPartnerTos` | `page.tsx` (`/`), `LegalView.tsx` (`/legal`, `/legal/mitra`), `SiteFooter.tsx`, `CassyLogo.tsx`, `SkipLink.tsx` |
| `02-Order-Catalog/` | `01_StoreClosedBanner`, `02_StoreClosedScheduleExpanded` (MobilePortrait), `03_ProductOptionsViewOnly`, `04_MenuCatalogOpen`, `05_ProductOptionsInteractive`, `06_ProductOptionsSelected` | `OrderApp.tsx`, `StoreHeader.tsx`, `StoreClosedBanner.tsx`, `CategoryNav.tsx`, `MenuItems.tsx` (`ProductCard`, `ProductRow`), `ProductImage.tsx`, `ProductOptionsSheet.tsx` |
| `03-Cart-And-CallWaiter/` | `01_CallWaiterModal`, `02_GuestOrdersSheet`, `03_FloatingCartBar`, `04_CartSheetServerQuote`, `05_ActiveOrderMonitorBanner` | `CallWaiter.tsx`, `GuestOrdersSheet.tsx`, `CartSheet.tsx`, `ActiveOrderMonitorBanner.tsx`, `Sheet.tsx`, `Toast.tsx` (`Notices`) |
| `04-Payment-And-Split/` | `01_PaymentQrisWaiting`, `02_PaymentSwitcherSheet`, `03_PaymentVaBankTransfer`, `04_PaymentSettledPaid`, `05_SplitSharePayGuest` | `PaymentView.tsx`, `PaymentMethodPicker.tsx`, `PaymentSwitcherSheet.tsx`, `PaymentSettledSections.tsx`, `QrCodeSvg.tsx`, `SplitView.tsx`, `SharePayView.tsx` (`/bagian/[token]`) |
| `05-Queue-And-Receipt/` | `01_QueueDisplayPairingGate`, `02_DigitalReceiptPaid`, `03_QueueDisplayLiveBoard` | `QueueDisplay.tsx` (`/antrean`), `ReceiptView.tsx` (`/receipts/[token]`, `/r/[code]`) |
| `06-Edge-And-Offline/` | `01_TableNotFound404`, `02_ReceiptNotFound404`, `03_MaintenanceMode503` | `Shell.tsx` (`DataStateBox`), `StateIllustration.tsx`, `error.tsx`, `not-found.tsx`, `PwaUpdateBanner.tsx` |

---

## 2. Bedah Detail Komponen, Tab, Popup, dan State per Layar

### A. Halaman Beranda & Instruksi QR (`/`, `src/app/page.tsx`)
- **User Story:** Tamu atau calon pemilik gerai membuka root domain `https://pos.abbdullaziz.online/`.
- **Komponen Aktual:**
  - `Header (banner)`: Wordmark `Cassy.` + navigasi pill `Untuk Tamu: Privasi` (`/legal`) dan `Untuk Mitra Gerai` (`/legal/mitra`) dengan target sentuh `min-h-[48px]` (WCAG 2.2 AA / Android 48dp baseline).
  - `Hero`: Badge `Harga Dihitung Server` & `Patuh UU PDP No. 27/2022`, H1 `Pesan dan bayar dari meja, terhubung ke kasir gerai.`, dan 3 kartu langkah (`1. Pindai QR Meja`, `2. Harga Resmi Server`, `3. Struk Digital & PDF`).
  - `SiteFooter`: `Ditenagai Cassy.`, tautan `/legal`, dan tombol toggle bahasa `English` / `Bahasa Indonesia`.
- **Audit Viewport `MobilePortrait 390x844` (`US-GUEST-01`):**
  - Layout root landing di `src/app/page.tsx` dipadatkan dari `py-6 gap-5` menjadi `py-5 gap-4` untuk mencapai **zero-scroll fit** di atas lipatan (`390x844`) sehingga `SiteFooter` tampil utuh tanpa scrollbar vertikal yang tidak perlu.
  - Kedua CTA header (`/legal` & `/legal/mitra`) memakai `min-h-[48px]` dengan semantic tokens (`bg-surface`, `border-subtle`, `bg-brand`, `text-brand-fg`) dari `tokens.json`.
  - Baseline screenshot `01-Entry-And-Legal/01_HomeQrInstruction_MobilePortrait.png` perlu di-capture ulang setelah rebuild container `cassy-demo-web-1` (`DockerComposeDemo.yml`).
- **Evaluasi & Peningkatan UI/UX (Marketing & Sales Lens):**
  - Tambahkan tombol **Demo Langsung Meja A1** atau pratinjau interaktif untuk pemilik kafe yang mengecek `pos.abbdullaziz.online` dari laptop/HP tanpa harus memindai stiker fisik.

### B. Halaman Pemesanan Meja (`/order/[token]`, `src/features/order/OrderApp.tsx`)
- **User Story:** Tamu memindai QR meja (`qr_senopati_m01_7f8a9b2c3d4e5f6a7b8c9d01`), melihat menu `Cassy Roastery Senopati` (`Meja A1 Indoor`), memilih varian/modifier, memanggil pelayan, dan memantau pesanan aktif.
- **Bedah Sub-Komponen & State Aktual:**
  1. **`StoreHeader.tsx`**:
     - Menampilkan monogram/logo gerai, H1 nama gerai (`Cassy Roastery Senopati`), badge meja (`Meja A1 Indoor`), subtitle CMS, dan announcement strip (`Buka setiap hari 07.00 - 22.00 WIB. Pesan via QR tanpa antre.`).
     - Slot kanan: tombol `Panggil pelayan` (hanya muncul bila `call_waiter_enabled && ordering_open`) dan tombol `Pesanan (N)` (membuka `GuestOrdersSheet`).
     - **Temuan Visual Bug Aktual pada `390px` (`04_MenuCatalogOpen_MobilePortrait.png`)**: Judul H1 `Cassy Roastery Senopati` terpotong menjadi `Cassy Roaster...` dan subtitle terpotong menjadi `Kopi specialty...` karena `truncate` (`text-overflow: ellipsis`) berbenturan dengan badge `Meja A1 Indoor` dalam satu baris sempit. Melanggar aturan `modern-web-guidance` (`form-factor-adaptation`: *"DO NOT truncate headings with text-overflow: ellipsis"*). **Solusi Redesign (di Stitch `01R` & Figma):** Pindahkan badge `Meja A1 Indoor` ke baris utility atas bersama monogram & `ID | EN`, biarkan H1 `Cassy Roastery Senopati` wrap penuh (`text-wrap: balance`), dan tampilkan subtitle 2 baris utuh (`line-clamp-2`).
  2. **`StoreClosedBanner.tsx`**:
     - Muncul ketika `table.ordering_open === false` (`closed_reason: "store_closed" | "paused" | "table_inactive"`).
     - Memiliki tombol accordion `Lihat jam operasional` yang menampilkan jadwal `Senin` sampai `Minggu`.
     - Saat aktif, katalog beralih ke **View-Only Mode** (tombol `+` disembunyikan, `ProductOptionsSheet` menampilkan `Pemesanan sedang ditutup.`).
  3. **`ActiveOrderMonitorBanner.tsx`**:
     - Muncul di bawah `StoreHeader` saat tamu memiliki pesanan aktif di `localStorage` tetapi kembali melihat katalog. Menampilkan nomor pesanan, nominal, countdown, dan tombol `Lanjutkan bayar` / `Perbarui QR`.
  4. **`CategoryNav.tsx`**:
     - Sticky top pill bar (`Signature & Kopi`, `Non-Kopi & Teh`, `Pastry & Kue`, `Makanan & Camilan`).
     - **Temuan Friksi UX Aktual:** Pada viewport `649px` / `MobilePortrait`, pil kategori ke-4 (`Makanan & Camilan`) sedikit terpotong di tepi kanan karena kurangnya `scroll-padding-inline` dan indikator fade horizontal.
  5. **`MenuItems.tsx` (`ProductCard` & `ProductRow`)**:
     - Otomatis memakai grid 2-kolom (`md:grid-cols-3`) jika seksi memiliki foto produk (`ProductCard`), atau daftar baris (`ProductRow` dengan `divide-y`) jika tanpa foto.
     - Produk tanpa modifier memiliki tombol 1-tap `Tambah <Nama>` (`48x48px` bulat); produk dengan varian/modifier menampilkan label `Ada pilihan` dan membuka `ProductOptionsSheet`.
  6. **`ProductOptionsSheet.tsx` (412 LOC - Native `<dialog>` via `Sheet.tsx`)**:
     - Menampilkan foto produk, deskripsi, pilihan varian (radio), grup modifier (`Wajib` radio vs `Pilih maksimal N` checkbox seperti `Milk`, `Sweetness`, `Ice Level`, `Extra Shot & Beans`), input catatan khusus, stepper kuantitas, dan tombol `Masukkan keranjang`.
  7. **`CallWaiter.tsx` (Native `<dialog>`)**:
     - Memuat template dari `GET /api/v1/public/guest/service-request-templates` dan riwayat permintaan aktif dari `GET /api/v1/public/guest/service-requests` beserta `cooldown_seconds`.
  8. **`GuestOrdersSheet.tsx` (Native `<dialog>`)**:
     - Menampilkan daftar pesanan sesi tamu (`GET /api/v1/public/guest/orders`) dengan status dan navigasi cepat ke pesanan aktif atau struk.
  9. **`FloatingCartBar` & `CartSheet.tsx`**:
     - Bar bawah sticky dengan animasi `animejs` (`scale: [0.97, 1]`) saat item bertambah, menampilkan jumlah item dan total resmi dari `POST /api/v1/public/stores/{slug}/orders/quote`.
     - Di dalam `CartSheet`: daftar item + modifier, stepper kuantitas, rincian kuotasi server (`Subtotal`, `Layanan`, `Pajak PB1`, `Total`), input `Nama pemesan`, pemilih metode bayar (`PaymentMethodPicker`), opsi `Bagi tagihan` (jika `split_enabled`), dan CTA `Bayar Rp ...`.

### C. Pembayaran & Bagi Tagihan (`PaymentView.tsx`, `SplitView.tsx`, `/bagian/[token]`)
- **Bedah Sub-Komponen & State Aktual:**
  1. **`PaymentView.tsx` (Phase: `awaiting`)**:
     - Untuk **QRIS**: merender SVG QR (`QrCodeSvg.tsx`), nominal `tabular-nums`, countdown kedaluwarsa, tombol `Unduh QR`, `Ganti cara bayar` (membuka `PaymentSwitcherSheet.tsx`), dan `Cek status`.
     - Untuk **Transfer Bank (VA)**: menampilkan nama bank (`BCA`, `Mandiri`, `BRI`, `BNI`, `Permata`), nomor VA (`data-testid="va-number"`), dan tombol `Salin nomor VA`.
  2. **`PaymentSettledSections.tsx` (Phase: `paid` / `cancelled` / `expired`)**:
     - Menampilkan progres pesanan real-time via WebSocket `/ws` (`confirmed` -> `preparing` -> `ready` / `served`), lonceng notifikasi audio (`bell.ts`), pengiriman struk email/WhatsApp (`POST /api/v1/public/guest/orders/{id}/receipt/send`), dan tautan ke `/receipts/[token]`.
  3. **`SplitView.tsx` & `SharePayView.tsx` (`/bagian/[token]`)**:
     - Membagi tagihan rata (`POST /api/v1/public/guest/orders/{id}/splits`) menjadi tautan per orang (`/bagian/[token]`) yang masing-masing dibayar via QRIS (`POST /api/v1/public/split-shares/{token}/payments`).

### D. Layar Antrean (`/antrean`, `QueueDisplay.tsx`) & Struk Digital (`/receipts/[token]`, `/r/[code]`, `ReceiptView.tsx`)
- **`QueueDisplay.tsx`**:
  - **State 1 (Pairing Gate)**: Form input `Kode layar` (`Authorization: Display <token>`) dan tombol `Tampilkan antrean`.
  - **State 2 (Live Board)**: Layar penuh 2-kolom (`Sedang Disiapkan` vs `Siap Diambil`) yang tersambung ke `GET /api/v1/public/queue` dan WebSocket `/ws` (`POST /api/v1/public/queue/ws-ticket`).
- **`ReceiptView.tsx`**:
  - Mendukung token panjang (`/receipts/[token]`) dan shortlink (`/r/[code]`), menampilkan rincian item, pajak, servis, status bayar, tombol `Unduh PDF` (`/pdf`), dan footer `Ditenagai Cassy`.

### E. Halaman Legal (`/legal` & `/legal/mitra`, `LegalView.tsx`)
- Menampilkan dokumen hukum dari `GET /api/v1/public/legal?locale=...`, tab pemilih dokumen, tombol `ID | EN` (khusus `/legal`), tombol `Cetak / PDF`, dan kotak verifikasi integritas **SHA-256** (`JetBrains Mono`) dengan tombol `Salin hash`.

---

## 3. Audit Standar Web Modern (`modern-web-guidance`) & Psikologi Pemasaran

### A. Temuan `modern-web-guidance` untuk Implementasi Frontend Berikutnya
1. **`prevent-page-scroll-under-modal-dialog` & `dialog` (`Sheet.tsx` & `globals.css`)**:
   - `Sheet.tsx` sudah menggunakan elemen native `<dialog>` dan `dialog.showModal()`.
   - **Perbaikan Wajib di `globals.css`**: Tambahkan `dialog:modal { overscroll-behavior: contain; }` dan `dialog::backdrop { overflow: hidden; overscroll-behavior: contain; }` agar gestur scroll jari di atas backdrop atau di akhir sheet tidak menggeser halaman katalog di belakangnya.
   - **Perbaikan Aksesibilitas & Light Dismiss di `Sheet.tsx`**: Gunakan `aria-labelledby` yang menunjuk ke `<h2 id={headingId}>` (bukan `aria-label` duplikat), dan tambahkan `closedby="any"` beserta fallback `pointerdown` + `pointerup` di luar `getBoundingClientRect()` untuk Safari iOS.
2. **`form-factor-adaptation` (`CategoryNav.tsx` & `StoreHeader.tsx`)**:
   - Tambahkan `scroll-padding-inline: 1.25rem` pada container horizontal `CategoryNav` dan `text-wrap: balance` pada `h1, h2, h3` serta `text-wrap: pretty` pada deskripsi menu.

### B. Strategi Marketing Psychology & Sales Conversion (PLFS & MFS Tertinggi)
1. **Reduction of Choice Overload (Hick's Law)**: Badge kontekstual tunggal (`Favorit` / `Terlaris` dalam warna Kunyit `#E9A23B`) pada maksimal 1-2 item per kategori untuk mempercepat keputusan pesan tamu di bawah 25 detik.
2. **Smart Cross-Sell Pairing di `CartSheet` (Average Order Value +15-22%)**: Menampilkan 1-2 item pendamping dari kategori pelengkap (misalnya *Pastry* saat keranjang hanya berisi *Kopi*) tepat di atas rincian kuotasi server dengan tombol 1-tap `+ Tambah`.
3. **Zero-Friction B2B Viral Loop di `ReceiptView`**: Setiap tamu yang mengunduh atau membagikan struk digital melihat kartu halus *"Ditenagai Cassy oleh AzureDevID - Kasir, meja QR, dan dapur dalam satu harga jujur (0% komisi)"* yang mengarah ke `/legal/mitra`.
