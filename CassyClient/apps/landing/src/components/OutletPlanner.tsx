"use client";

import { useEffect, useRef, useState } from "react";
import { createStore } from "zustand/vanilla";
import { useStore } from "zustand";

type Extra = "customer" | "queue" | "menu";
type Plan = { extras: Extra[]; toggle: (extra: Extra) => void };
const labels: Record<Extra, string> = { customer: "Layar pelanggan", queue: "Layar antrean", menu: "Layar menu" };

/** A store per rendered planner prevents state leaking between requests or visitor sessions. */
export function OutletPlanner() {
  const [store] = useState(() => createStore<Plan>()((set) => ({
    extras: [],
    toggle: (extra) => set((state) => ({ extras: state.extras.includes(extra) ? state.extras.filter((v) => v !== extra) : [...state.extras, extra] }))
  })));
  const extras = useStore(store, (s) => s.extras);
  const toggle = useStore(store, (s) => s.toggle);
  const root = useRef<HTMLDivElement>(null);
  const drawing = useRef<HTMLDivElement>(null);
  const dispose = useRef<(() => void) | null>(null);
  const [diagram, setDiagram] = useState<"closed" | "loading" | "open" | "unavailable">("closed");
  const generation = useRef(0);

  useEffect(() => {
    let active = true;
    let cleanup: (() => void) | undefined;
    if (!window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
      void import("gsap").then(({ gsap }) => {
        if (!active) return;
        const context = gsap.context(() => { gsap.from("[data-station]", { opacity: 0, y: 8, stagger: 0.08, duration: 0.35 }); }, root);
        cleanup = () => context.revert();
      }).catch(() => { /* The guide remains visible if animation cannot load. */ });
    }
    return () => { active = false; cleanup?.(); generation.current++; dispose.current?.(); };
  }, []);

  async function showDiagram() {
    if (!drawing.current || diagram === "loading") return;
    const id = ++generation.current;
    dispose.current?.();
    setDiagram("loading");
    try {
      const { drawStations } = await import("../lib/drawStations");
      if (id !== generation.current || !drawing.current) return;
      dispose.current = drawStations(drawing.current);
      setDiagram("open");
    } catch { if (id === generation.current) setDiagram("unavailable"); }
  }

  return <div ref={root} className="mt-8">
    <ol className="grid gap-4 md:grid-cols-2">
      <li data-station className="border border-line bg-surface p-6"><h3 className="font-semibold">01 / Kasir utama</h3><p className="mt-3 text-sm leading-relaxed text-subink">Menerima transaksi, mengelola shift, dan mencetak struk.</p></li>
      <li data-station className="border border-line bg-surface p-6"><h3 className="font-semibold">02 / Dapur</h3><p className="mt-3 text-sm leading-relaxed text-subink">Melihat tiket, mulai menyiapkan, dan menandai pesanan siap.</p></li>
    </ol>
    <fieldset className="mt-6"><legend className="font-semibold">Tambahan opsional dalam roadmap</legend><div className="mt-3 flex flex-wrap gap-6">
      {(Object.keys(labels) as Extra[]).map((extra) => <label key={extra} className="flex min-h-12 cursor-pointer items-center gap-3"><input type="checkbox" className="size-5" checked={extras.includes(extra)} onChange={() => toggle(extra)} />{labels[extra]}</label>)}
    </div></fieldset>
    <p role="status" className="mt-4 text-sm text-subink">Rencana: {2 + extras.length} station. {extras.length ? extras.map((extra) => labels[extra]).join(", ") + " memerlukan otorisasi Owner dan pengujian perangkat sebelum digunakan." : "Mulai tanpa layar tambahan."}</p>
    <button type="button" onClick={() => void showDiagram()} disabled={diagram === "loading"} aria-expanded={diagram === "open"} aria-controls="hubungan-perangkat" className="mt-6 rounded-xl border border-line px-5 font-semibold">{diagram === "loading" ? "Menyiapkan gambar" : "Lihat hubungan kasir dan dapur"}</button>
    <figure id="hubungan-perangkat" className="mt-4">
      <div ref={drawing} aria-hidden="true" className={diagram === "open" ? "h-56 w-full" : "h-0 overflow-hidden"} />
      {diagram === "open" && <figcaption className="text-sm text-subink">Ilustrasi: kasir dan dapur terhubung melalui jaringan gerai. Perangkat baru bergabung setelah disetujui pemilik.</figcaption>}
      {diagram === "unavailable" && <figcaption role="status" className="text-sm text-subink">Gambar 3D tidak tersedia. Kasir dan dapur memerlukan jaringan gerai serta otorisasi perangkat.</figcaption>}
    </figure>
  </div>;
}
