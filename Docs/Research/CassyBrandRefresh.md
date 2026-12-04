# Arah pembaruan identitas Cassy

Tetap Cassy oleh AzureDevID. Konsep ikon ada di CassyClient/packages/design-tokens/brand/CassyPosIconConcept.svg dan CassyOwnerIconConcept.svg. Ini konsep vector untuk penilaian, belum dipasang sebagai launcher atau diajukan ke store. Palet mengikuti tokens.json; ikon tidak memakai teks kecil agar bentuk tetap terbaca saat diperkecil.

Keluarga bentuk memakai C terbuka sebagai penanda Cassy. POS memakai bentuk struk untuk pekerjaan transaksi; Owner memakai dua pengatur kebijakan untuk tanggung jawab pengelolaan. Perbedaannya berupa bentuk dan warna, sehingga pengguna tidak harus mengandalkan warna saja. Hindari mahkota sebagai simbol Owner karena dapat memberi kesan hak istimewa yang tidak menjelaskan tugas.

Pertimbangan komunikasi visual: tanda harus terbaca pada layar di bawah cahaya gerai, dikenali di launcher yang padat, dan tidak menambah beban visual pada POS/KDS. Identitas produk ditempatkan secukupnya; nama menu, nomor antrean dan status tindakan lebih dominan daripada dekorasi brand selama transaksi. Tidak mengklaim gelar atau penelitian lapangan yang belum dilakukan.

| Area | Spesifikasi awal | Bukti penerimaan |
|---|---|---|
| Ikon launcher | Satu keluarga C, POS/Owner berbeda glyph; master vector opaque, tanpa rounded corner untuk iOS | Review 24/48/96px, grayscale, light/dark dan native OS crop |
| Android adaptive | Ekspor foreground/background/monochrome terpisah dari master, safe zone diuji pada beberapa mask | Screenshot launcher perangkat nyata; konsep SVG bukan bukti adaptive icon siap |
| iOS | Opaque 1024px master, ekspor sesuai asset catalog dan panduan OS yang ditargetkan | Build dan review pada Apple device; jangan membakar rounded mask |
| UI icons | Material Symbols Android, SF Symbols Apple, Lucide web; nama aksesibel untuk aksi | TalkBack/VoiceOver/keyboard dan target sentuh |
| POS header | Status aktif, kasir, identitas shift, kas perkiraan; aksi Laporan X, Mutasi Kas dan Tutup Shift | Tidak terpotong saat font besar; kalender merupakan aksi sekunder |
| Search/catalog | Lebar panel, kata lintas nama/varian/SKU, hasil per kategori; foto netral jika tidak tersedia | Tidak mengubah harga/order/availability; tanpa foto menu fiktif |
| KDS | Nomor dan umur terpisah, status dengan kata dan warna, item/catatan terbaca; tab saat sempit | Aksi berikut valid, pending mencegah double tap, stale conflict bisa pulih |
| Landing | Tipografi hangat, heading jelas, ruang baca, CTA yang bekerja, klaim sesuai bukti | SSR, keyboard, 320px reflow, axe, reduced motion dan WebGL fallback |

Konsep harus dievaluasi bersama pemilik dan staf pada satu shift. Jangan mengganti ikon live hanya karena konsep sudah ada. Identifier Owner com.azuredevid.cassy.manager dipertahankan sampai keputusan app identity/migrasi terpisah. Desain ini dapat diteruskan ke Figma setelah file tujuan dan hak aksesnya terverifikasi; akun Figma sudah terhubung pada sesi ini, belum ada file desain yang diubah.
