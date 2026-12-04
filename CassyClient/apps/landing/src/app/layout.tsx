import type { Metadata } from "next";
import type { CSSProperties } from "react";
import tokens from "../../../../packages/design-tokens/tokens.json";
import "./globals.css";

const base = process.env.NEXT_PUBLIC_LANDING_URL;
export const metadata: Metadata = {
  ...(base ? { metadataBase: new URL(base) } : {}),
  title: "Cassy | Kasir dan dapur dalam satu alur",
  description: "POS inti gratis untuk usaha makanan dan minuman. Cassy sedang menyiapkan pilot satu gerai, dengan layanan cloud sebagai pilihan berbayar.",
  robots: { index: process.env.LANDING_INDEXABLE === "true", follow: process.env.LANDING_INDEXABLE === "true" },
  ...(base ? { alternates: { canonical: base } } : {})
};

export default function Layout({ children }: { children: React.ReactNode }) {
  const theme = tokens.themes.cassyLight;
  const style = {
    "--canvas": theme.bgCanvas, "--surface": theme.bgSurface, "--muted": theme.bgMuted,
    "--ink": theme.textPrimary, "--subink": theme.textSecondary, "--pandan": theme.brandPrimary,
    "--on-pandan": theme.brandOnPrimary, "--kunyit": theme.brandAccent,
    "--border": theme.borderStrong, "--focus": theme.focusRing
  } as CSSProperties;
  return <html lang="id"><body style={style}>
    <a className="skip" href="#isi">Langsung ke isi</a>{children}
  </body></html>;
}
