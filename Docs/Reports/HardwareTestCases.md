# Hardware Test Cases: Cassy Release One

Contract for the physical hardware pass (PrdOpsAndPwaClose.md section 6). Every gate below passes in simulation in CI (`escpos-sink`, Toxiproxy, emulator, fake Midtrans). These cases repeat the same flows on real devices before the pilot. Record each run in the result columns; a case fails on any deviation from "Expected".

**Status per gate:** passes in simulation, not yet run on physical hardware.

## Test bench

| Item | Minimum | Note |
|---|---|---|
| Android tablet | Android 14+, 10 inch, landscape | POS app `com.azuredevid.cassy` from the release build |
| Android phone | Android 12+ | Portrait layout and KDS on a phone |
| LAN receipt printer | ESC/POS, 80 mm, port 9100, RJ11 drawer port | Static IP on the cafe LAN |
| Bluetooth receipt printer | ESC/POS, 58 mm, SPP | Paired in Android settings first |
| Label printer | TSPL, 50 x 30 mm, port 9100 | Behind the print agent |
| Cash drawer | RJ11 to the LAN printer | |
| TV or monitor + browser | 1920 x 1080 | Queue display `/antrean` |
| Router | One public IP for all devices (NAT) | Same topology as a cafe |
| Print agent host | Any always-on machine on the LAN | `cmd/print-agent` with the store's label printer token |
| Guest phones | 2 Android + 1 iPhone | Real QR scans |

## Cases

| ID | Gate | Steps | Expected | Result | Date / tester |
|---|---|---|---|---|---|
| HW-01 | OPS-01 | Open a shift on the tablet with an opening float, record cash in and cash out | Drawer opens on the shift start kick; X-report shows the float and both movements | | |
| HW-02 | OPS-02 | Counter order, pay cash with change | Receipt prints on the LAN printer within 2 s of payment; drawer opens; totals match the screen to the rupiah | | |
| HW-03 | OPS-02 | Counter order, pay QRIS (sandbox) from a real phone wallet | QR shows on the tablet; payment confirms without manual refresh; receipt prints | | |
| HW-04 | OPS-03 | Open a tab on a table, send two rounds, move the table, close the tab | Each round's kitchen ticket prints once; nothing reprints on move or close | | |
| HW-05 | OPS-04 | Close a tab split equally in 2, pay both in cash | Two receipts, each with "PESANAN MEJA (DIBAGI RATA)", all items and "BAGIAN n DARI 2" | | |
| HW-06 | OPS-04 | Close a tab split by item between 2 guests, pay both | Each receipt lists only that guest's items | | |
| HW-07 | OPS-05 | Void an item above the cashier limit with the manager PIN | Cashier PIN alone is refused; manager PIN voids; audit log shows the actor | | |
| HW-08 | OPS-06 | Send 10 orders while the KDS tablet is on the same LAN | Each ticket appears on the KDS in under 2 s; bump and recall work | | |
| HW-09 | OPS-07 | Open `/antrean` with a display token on the TV | Queue number appears when preparing, moves to ready within 3 s of bump, disappears when served | | |
| HW-10 | OPS-08 | X-report mid shift, close the shift with a blind count, print Z | X and Z print readably on 80 mm and 58 mm; discrepancy shows when the count is off | | |
| HW-11 | OPS-09 | Unplug the router WAN, sell 3 cash orders, plug it back | Banner shows offline mode; slips print "TUNAI OFFLINE - ANGKA RESMI MENYUSUL"; orders sync once when back; X-report counts each once | | |
| HW-12 | OPS-11 | Set copies 2 and a footer on the server printer settings | Every receipt prints twice with the footer | | |
| HW-13 | OPS-12 | Pay by EDC with a reference number | Receipt shows the method and reference; no drawer kick | | |
| HW-14 | Bluetooth | Repeat HW-02 on the Bluetooth printer | Same bytes as LAN; prints within 4 s; clear error if the printer is off | | |
| HW-15 | Printer contention | Two tablets print to the same LAN printer at the same moment | Both receipts print, none twice (connect retry, S4) | | |
| HW-16 | Cup labels | Order 3 iced drinks for table 4 with a note | 3 labels `1/3..3/3` with table, note, name and time via the print agent | | |
| HW-17 | PWA-01..03 | Three guests scan the table QR on real phones and pay QRIS in sandbox | Menu loads on all three; each pays; tracker turns paid; `/r/<code>` opens | | |
| HW-18 | PWA-05 | Guest calls the waiter | The POS shows the call within 2 s; a second call is held by the cooldown | | |
| HW-19 | PWA-08 | 20 guest phones on the cafe Wi-Fi open the menu within one minute | No "Menu belum bisa dimuat"; no 429 in the Nginx log | | |
| HW-20 | Power | Pull the tablet's power and the printer's power mid shift, restore | Session survives; pending prints show a clear error, not a silent loss | | |
