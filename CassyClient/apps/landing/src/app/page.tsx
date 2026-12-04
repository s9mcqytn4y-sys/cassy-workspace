import { OutletPlanner } from "../components/OutletPlanner";

export default function Page() {
  return <>
    <header className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 border-b border-line px-6 py-5">
      <a href="/" aria-label="Beranda Cassy" className="flex items-center"><img src="/brand/CassyWordmark.svg" width="124" height="43" alt="Cassy" /></a>
      <nav aria-label="Utama" className="flex flex-wrap gap-6 text-sm font-semibold">
        <a className="inline-flex items-center" href="#alur">Alur gerai</a>
        <a className="inline-flex items-center" href="#paket">Paket</a>
        <a className="inline-flex items-center" href="#pilot">Kesiapan pilot</a>
      </nav>
    </header>
    <main className="mx-auto max-w-6xl px-6 pb-20">
      <section className="grid gap-12 py-16 lg:grid-cols-[1.2fr_1fr] lg:py-24">
        <div>
          <p className="mb-5 text-sm font-semibold tracking-widest text-pandan">CASSY OLEH AZUREDEVID</p>
          <h1 id="isi" tabIndex={-1} className="max-w-2xl text-5xl leading-tight font-semibold tracking-tight sm:text-6xl">Kasir tetap fokus.<br />Dapur tetap bergerak.</h1>
          <p className="mt-7 max-w-xl text-lg leading-relaxed text-subink">Mulai dari satu kasir dan satu dapur. Satukan pesanan, pembayaran, struk, dan tutup shift dalam alur gerai yang mudah diikuti.</p>
          <a href="#alur" className="mt-8 inline-flex items-center rounded-xl bg-pandan px-6 font-semibold text-on-pandan">Rencanakan perangkat gerai</a>
          <p className="mt-4 text-sm text-subink">Tahap pilot. Belum tersedia untuk pendaftaran mandiri.</p>
        </div>
        <aside className="self-center border-l-4 border-pandan bg-surface p-8">
          <h2 className="text-2xl font-semibold">Dari pesanan sampai tutup kas.</h2>
          <p className="mt-4 leading-relaxed text-subink">Kasir mencatat transaksi. Dapur mengikuti tiket pesanan. Laporan shift membantu memeriksa pembayaran dan selisih kas sebelum gerai tutup.</p>
          <p className="mt-6 font-semibold">Pesanan tercatat. Pembayaran terkonfirmasi.</p>
        </aside>
      </section>
      <section id="alur" className="scroll-mt-6 border-t border-line py-12">
        <p className="text-sm font-semibold text-pandan">PERANGKAT SESUAI KEBUTUHAN</p>
        <h2 className="mt-3 text-3xl font-semibold">Gerai kecil tidak perlu setup yang besar.</h2>
        <p className="mt-4 max-w-2xl leading-relaxed text-subink">Pilih layar tambahan untuk melihat kebutuhan penempatannya. Ini panduan perencanaan, bukan pendaftaran atau otorisasi perangkat.</p>
        <OutletPlanner />
      </section>
      <section id="paket" className="grid gap-10 border-t border-line py-12 md:grid-cols-2">
        <div><p className="text-sm font-semibold text-pandan">ARAH PAKET</p><h2 className="mt-3 text-3xl font-semibold">POS inti gratis.<br />Cloud sesuai kebutuhan.</h2></div>
        <div className="space-y-5 leading-relaxed text-subink"><p>Operasional inti diarahkan tetap gratis: kasir, KDS, pembayaran, struk, dan shift. Penerapan paket baru masih dalam pengembangan.</p><p>Layanan cloud terkelola seperti backup, monitoring, dan analitik akan berbayar. Harga dan batas layanan ditetapkan setelah pengukuran satu shift serta biaya layanan.</p><p>Pembayaran pelanggan gerai memakai merchant milik gerai. Komisi platform Cassy 0%; biaya penyedia pembayaran tetap mengikuti ketentuan merchant.</p></div>
      </section>
      <section id="pilot" className="border-t border-line py-12">
        <h2 className="text-3xl font-semibold">Pilot pertama, satu gerai.</h2>
        <p className="mt-5 max-w-3xl leading-relaxed text-subink">Kasir Android, satu dapur, jaringan lokal, dan printer LAN yang lulus pemeriksaan awal. Perangkat fisik, satu shift nyata, serta transaksi produksi belum dinyatakan lulus. iOS dan pairing multi-station mengikuti tahap pengembangan berikutnya.</p>
      </section>
    </main>
    <footer className="border-t border-line px-6 py-8 text-center text-sm text-subink">Cassy oleh AzureDevID. Situs pengembangan untuk persiapan pilot.</footer>
  </>;
}
