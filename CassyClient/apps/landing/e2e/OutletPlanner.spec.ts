import { expect, test } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";

for (const width of [320, 390, 768, 1440]) {
  test(`landing reflows and passes axe at ${width}px`, async ({ page }) => {
    await page.setViewportSize({ width, height: 900 });
    await page.goto("/");
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
    const result = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa", "wcag21aa"]).analyze();
    expect(result.violations).toEqual([]);
  });
}

test("keyboard planner selection stays local to its visitor", async ({ page, browser }) => {
  await page.goto("/");
  const extra = page.getByRole("checkbox", { name: "Layar pelanggan" });
  await extra.focus();
  await page.keyboard.press("Space");
  await expect(extra).toBeChecked();
  await expect(page.getByRole("status")).toContainText("Rencana: 3 station");
  const other = await browser.newContext();
  try {
    const second = await other.newPage();
    await second.goto("http://127.0.0.1:3001");
    await expect(second.getByRole("status")).toContainText("Rencana: 2 station");
    await expect(second.getByRole("checkbox", { name: "Layar pelanggan" })).not.toBeChecked();
  } finally { await other.close(); }
});

test("WebGL failure keeps the guide and selection usable", async ({ page }) => {
  await page.addInitScript(() => {
    const original = HTMLCanvasElement.prototype.getContext;
    HTMLCanvasElement.prototype.getContext = function (this: HTMLCanvasElement, type: string, ...args: unknown[]) {
      if (type.startsWith("webgl") || type === "experimental-webgl") return null;
      return Reflect.apply(original, this, [type, ...args]);
    } as typeof original;
  });
  await page.goto("/");
  await expect(page.locator("canvas")).toHaveCount(0);
  await page.getByRole("button", { name: "Lihat hubungan kasir dan dapur" }).click();
  await expect(page.locator("figcaption")).toContainText("Gambar 3D tidak tersedia");
  await page.getByRole("checkbox", { name: "Layar menu" }).check();
  await expect(page.getByRole("status").filter({ hasText: "Rencana:" })).toContainText("3 station");
});

test("essential copy remains available without JavaScript", async ({ browser }) => {
  const context = await browser.newContext({ javaScriptEnabled: false });
  try {
    const page = await context.newPage();
    await page.goto("http://127.0.0.1:3001");
    await expect(page.getByRole("heading", { level: 1 })).toContainText("Kasir tetap fokus");
    await expect(page.getByRole("heading", { name: "POS inti gratis. Cloud sesuai kebutuhan." })).toBeVisible();
    await expect(page.getByRole("link", { name: "Rencanakan perangkat gerai" })).toHaveAttribute("href", "#alur");
  } finally { await context.close(); }
});
