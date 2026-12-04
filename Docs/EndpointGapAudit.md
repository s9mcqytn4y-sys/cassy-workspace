# Audit Endpoint OpenAPI vs Klien

Dibuat 2026-11-20 dari `CassyBackend/docs/Api/OpenApi.yaml` terhadap `apps/web/src` dan
`apps/android/app/src/main` (file `*.generated.*` tidak dihitung). Pencocokan memakai pola path
statis, jadi path yang dirakit dinamis bisa terhitung tidak dipakai; cek ulang saat fase dikerjakan.

## Ringkasan Eksekutif

- 239 operasi di OpenAPI, 88 dipanggil klien, 151 belum.
- Rekomendasi: tutup dulu kelompok 2 (sisa operasional kasir, terutama approval, pelanggan, dan
  sesi meja) karena dipakai harian. Kelompok 3 dikerjakan per domain di A3 setelah riset kebutuhan
  owner ([BackofficeOwnerRequirements.md](BackofficeOwnerRequirements.md)). Kelompok 0 tidak perlu klien.

| Kelompok | Jumlah operasi |
|---|---|
| Server, admin internal, atau agen cetak (memang tidak dipanggil klien) | 14 |
| Web PWA publik (patch atau tambah) | 8 |
| Android POS (patch sisa A1) | 32 |
| Android backoffice (tambah di A3) | 97 |

## Server, admin internal, atau agen cetak (memang tidak dipanggil klien)

| Metode | Path | Tag |
|---|---|---|
| POST | `/api/v1/payments/midtrans/webhook` | Payments |
| POST | `/api/v1/payments/midtrans/webhook/{store_slug}` | Payments |
| GET | `/api/v1/platform/midtrans-readiness` | Platform Superadmin |
| GET | `/api/v1/platform/onboarding` | Platform Superadmin |
| POST | `/api/v1/platform/onboarding/{id}/provision` | Platform Superadmin |
| POST | `/api/v1/platform/onboarding/{id}/review` | Platform Superadmin |
| GET | `/api/v1/platform/overview` | Platform Superadmin |
| POST | `/api/v1/platform/tenants/{store_id}/clearance/{id}/execute` | Platform Superadmin |
| POST | `/api/v1/platform/tenants/{store_id}/kyb-review` | Platform Superadmin |
| POST | `/api/v1/print-agent/jobs/claim` | Printing |
| POST | `/api/v1/print-agent/jobs/{id}/ack` | Printing |
| GET | `/api/v1/print-agent/printer` | Printing |
| GET | `/health/live` | Health |
| GET | `/health/ready` | Health |

## Web PWA publik (patch atau tambah)

| Metode | Path | Tag |
|---|---|---|
| GET | `/api/v1/public/guest/session` | Guest |
| POST | `/api/v1/public/onboarding/apply` | SaaS Governance |
| POST | `/api/v1/public/onboarding/{id}/resend-otp` | SaaS Governance |
| POST | `/api/v1/public/onboarding/{id}/verify-otp` | SaaS Governance |
| GET | `/api/v1/public/plans` | SaaS Governance |
| GET | `/api/v1/public/receipts/short/{code}/pdf` | Receipts |
| GET | `/api/v1/public/receipts/{token}/pdf` | Receipts |
| POST | `/api/v1/public/split-shares/{token}/payments` | Guest |

## Android POS (patch sisa A1)

| Metode | Path | Tag |
|---|---|---|
| POST | `/api/v1/approvals/{id}/approve` | Approvals |
| POST | `/api/v1/approvals/{id}/reject` | Approvals |
| POST | `/api/v1/auth/staff/pin/change` | Auth |
| POST | `/api/v1/auth/staff/pin/forgot` | Auth |
| POST | `/api/v1/auth/staff/pin/forgot-sms` | Auth |
| POST | `/api/v1/auth/staff/pin/reset-sms` | Auth |
| POST | `/api/v1/auth/staff/pin/setup` | Auth |
| GET | `/api/v1/pos/business-customers` | Orders |
| POST | `/api/v1/pos/customers/lookup` | Orders |
| POST | `/api/v1/pos/customers/verify` | Customers |
| POST | `/api/v1/pos/customers/verify/{id}/confirm` | Customers |
| PATCH | `/api/v1/pos/drawers/{drawer_id}` | POS Shifts |
| POST | `/api/v1/pos/orders/{id}/discount` | Orders |
| POST | `/api/v1/pos/orders/{id}/payments/{payment_id}/refund` | POS Operational |
| GET | `/api/v1/pos/orders/{id}/receipt` | Receipts |
| POST | `/api/v1/pos/orders/{id}/receipt-link` | Receipts |
| POST | `/api/v1/pos/orders/{id}/receipt/send` | Receipts |
| POST | `/api/v1/pos/orders/{id}/reprint` | Printing |
| POST | `/api/v1/pos/orders/{id}/void` | POS Operational |
| POST | `/api/v1/pos/products/{id}/stock-override` | POS Operational |
| GET | `/api/v1/pos/sales-channels` | Orders |
| POST | `/api/v1/pos/shifts/{shift_id}/force-close` | POS Shifts |
| POST | `/api/v1/pos/table-sessions/{id}/close` | Tables |
| POST | `/api/v1/pos/table-sessions/{id}/extend` | Tables |
| POST | `/api/v1/pos/table-sessions/{id}/merge` | Tables |
| POST | `/api/v1/pos/table-sessions/{id}/move` | Tables |
| POST | `/api/v1/pos/table-sessions/{id}/split` | Tables |
| PATCH | `/api/v1/pos/tables/{id}` | Tables |
| POST | `/api/v1/pos/tables/{id}/archive` | Tables |
| POST | `/api/v1/pos/tables/{id}/rotate-qr` | Tables |
| POST | `/api/v1/pos/tables/{id}/sessions` | Tables |
| POST | `/api/v1/pos/tabs/{id}/reopen` | POS Tabs |

## Android backoffice (tambah di A3)

| Metode | Path | Tag |
|---|---|---|
| GET | `/api/v1/catalog/modifier-groups` | Catalog |
| POST | `/api/v1/catalog/modifier-groups` | Catalog |
| DELETE | `/api/v1/catalog/modifier-groups/{id}` | Catalog |
| GET | `/api/v1/catalog/modifier-groups/{id}` | Catalog |
| PATCH | `/api/v1/catalog/modifier-groups/{id}` | Catalog |
| POST | `/api/v1/catalog/modifier-groups/{id}/options` | Catalog |
| DELETE | `/api/v1/catalog/modifier-groups/{id}/options/{option_id}` | Catalog |
| PATCH | `/api/v1/catalog/modifier-groups/{id}/options/{option_id}` | Catalog |
| POST | `/api/v1/catalog/modifier-options/{id}/child-groups` | Catalog |
| DELETE | `/api/v1/catalog/modifier-options/{id}/child-groups/{group_id}` | Catalog |
| PUT | `/api/v1/catalog/products/{id}/bundle-slots` | Catalog |
| POST | `/api/v1/catalog/products/{id}/modifier-groups` | Catalog |
| DELETE | `/api/v1/catalog/products/{id}/modifier-groups/{group_id}` | Catalog |
| GET | `/api/v1/catalog/promotions` | Catalog |
| POST | `/api/v1/catalog/promotions` | Catalog |
| PATCH | `/api/v1/catalog/promotions/{id}` | Catalog |
| GET | `/api/v1/catalog/sales-channels` | Catalog |
| POST | `/api/v1/catalog/sales-channels` | Catalog |
| PATCH | `/api/v1/catalog/sales-channels/{id}` | Catalog |
| PUT | `/api/v1/catalog/sales-channels/{id}/prices` | Catalog |
| GET | `/api/v1/catalog/stamp-program` | Catalog |
| PUT | `/api/v1/catalog/stamp-program` | Catalog |
| GET | `/api/v1/inventory/ingredients` | Catalog |
| POST | `/api/v1/inventory/ingredients` | Catalog |
| PATCH | `/api/v1/inventory/ingredients/{id}` | Catalog |
| GET | `/api/v1/inventory/payables` | Catalog |
| POST | `/api/v1/inventory/payables/{id}/payments` | Catalog |
| PUT | `/api/v1/inventory/products/{id}/unit-cost` | Catalog |
| GET | `/api/v1/inventory/purchase-orders` | Catalog |
| POST | `/api/v1/inventory/purchase-orders` | Catalog |
| GET | `/api/v1/inventory/purchase-orders/{id}` | Catalog |
| PATCH | `/api/v1/inventory/purchase-orders/{id}` | Catalog |
| POST | `/api/v1/inventory/purchase-orders/{id}/receipts` | Catalog |
| POST | `/api/v1/inventory/purchase-orders/{id}/{action}` | Catalog |
| POST | `/api/v1/inventory/purchases` | Catalog |
| GET | `/api/v1/inventory/receipts` | Catalog |
| GET | `/api/v1/inventory/recipes/{kind}/{id}` | Catalog |
| PUT | `/api/v1/inventory/recipes/{kind}/{id}` | Catalog |
| GET | `/api/v1/inventory/stock-items` | Catalog |
| GET | `/api/v1/inventory/stock-sessions` | Catalog |
| POST | `/api/v1/inventory/stock-sessions` | Catalog |
| POST | `/api/v1/inventory/stock-sessions/{id}/approve` | Catalog |
| POST | `/api/v1/inventory/stock-sessions/{id}/reject` | Catalog |
| GET | `/api/v1/inventory/suppliers` | Catalog |
| POST | `/api/v1/inventory/suppliers` | Catalog |
| PATCH | `/api/v1/inventory/suppliers/{id}` | Catalog |
| GET | `/api/v1/invoices` | Invoices |
| POST | `/api/v1/invoices` | Invoices |
| GET | `/api/v1/invoices/customers` | Invoices |
| POST | `/api/v1/invoices/customers` | Invoices |
| PATCH | `/api/v1/invoices/customers/{id}` | Invoices |
| GET | `/api/v1/invoices/uninvoiced-orders` | Invoices |
| GET | `/api/v1/invoices/{id}` | Invoices |
| POST | `/api/v1/invoices/{id}/payments` | Invoices |
| GET | `/api/v1/invoices/{id}/pdf` | Invoices |
| GET | `/api/v1/pos/outlet-cash` | POS Shifts |
| POST | `/api/v1/pos/outlet-cash/movements` | POS Shifts |
| GET | `/api/v1/reports/channels` | Reports |
| GET | `/api/v1/reports/gross-profit` | Reports |
| GET | `/api/v1/reports/sales` | Reports |
| GET | `/api/v1/reports/summary` | Reports |
| POST | `/api/v1/staff/{id}/badge` | Staff |
| POST | `/api/v1/staff/{id}/badge/revoke` | Staff |
| POST | `/api/v1/staff/{id}/phone` | Staff |
| POST | `/api/v1/staff/{id}/pin-reset` | Staff |
| POST | `/api/v1/staff/{id}/temporary-pin` | Staff |
| POST | `/api/v1/store/clearance` | SaaS Governance |
| POST | `/api/v1/store/clearance/{id}/cancel` | SaaS Governance |
| GET | `/api/v1/store/devices` | Devices |
| POST | `/api/v1/store/devices` | Devices |
| PATCH | `/api/v1/store/devices/{id}` | Devices |
| POST | `/api/v1/store/devices/{id}/revoke` | Devices |
| GET | `/api/v1/store/features` | Staff |
| PUT | `/api/v1/store/features/{key}` | Staff |
| GET | `/api/v1/store/kyb` | SaaS Governance |
| PUT | `/api/v1/store/kyb` | SaaS Governance |
| GET | `/api/v1/store/legal/acceptances` | SaaS Governance |
| POST | `/api/v1/store/legal/{id}/accept` | SaaS Governance |
| GET | `/api/v1/store/network/mikrotik` | SaaS Governance |
| PUT | `/api/v1/store/network/mikrotik` | SaaS Governance |
| POST | `/api/v1/store/network/mikrotik/generate-rsc` | SaaS Governance |
| GET | `/api/v1/store/network/nodes` | SaaS Governance |
| PUT | `/api/v1/store/network/nodes` | SaaS Governance |
| POST | `/api/v1/store/network/simulate` | SaaS Governance |
| GET | `/api/v1/store/notifications` | SaaS Governance |
| PUT | `/api/v1/store/notifications` | SaaS Governance |
| GET | `/api/v1/store/offline-submissions` | Devices |
| POST | `/api/v1/store/offline-submissions/{id}/resolve` | Devices |
| POST | `/api/v1/store/printers/{id}/rotate-token` | Printing |
| GET | `/api/v1/store/service-request-templates` | Staff |
| POST | `/api/v1/store/service-request-templates` | Staff |
| PATCH | `/api/v1/store/service-request-templates/{id}` | Staff |
| POST | `/api/v1/store/service-requests/{id}/acknowledge` | Staff |
| POST | `/api/v1/store/service-requests/{id}/done` | Staff |
| GET | `/api/v1/store/subscription/invoices` | SaaS Governance |
| POST | `/api/v1/store/subscription/invoices` | SaaS Governance |
| POST | `/api/v1/store/subscription/invoices/{id}/sync` | SaaS Governance |
