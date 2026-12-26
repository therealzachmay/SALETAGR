# SaleTAGr (Android)

Native Kotlin + Jetpack Compose Android rewrite of the `saleTAG-r` Next.js application.

SaleTAGr lets garage sale hosts create 3-day listings, preview and export printable QR-code flyers (PDF), share countdown sale pages, add events to calendars (Google Calendar & `.ics`), and launch turn-by-turn map directions.

## Ported Features

- **Create Listing & Checkout (`/`)**:
  - Toggle between `3-Day Listing ($7.99)` and `Subscription ($35.99/mo)` modes.
  - Enforces valid email, required listing fields, `start < end`, and the **72-hour (3-day) window** from `src/lib/pricing.ts`.
  - Material 3 Date & Time pickers and live event window indicator.
  - **Simulated Checkout Sheet** (Stripe integration is stubbed as a TODO placeholder).
- **Poster Studio (`/success?listing=<id>`)**:
  - Interactive live flyer preview for **MINIMAL**, **BOLD**, and **NEWS** styles with embedded on-device **ZXing QR codes**.
  - Generates real US Letter (`612×792` pt) printable PDFs using Android's `PdfDocument` API.
  - Save PDF via Storage Access Framework (no storage permissions required), Share PDF via `FileProvider`, or Print via `PrintManager`.
- **Public Sale Page (`/s/[slug]`)**:
  - Live ticking countdown (`Ends in Xh Ym Zs`) and automatic `"Sale Ended"` fallback when expired.
  - **Open in Google Maps** (`geo:` / Google Maps intent).
  - **Add to Google Calendar** URL and native `.ics` export/share matching `src/lib/calendar.ts`.
  - Social share chips (`Facebook`, `WhatsApp`, `Nextdoor`, `X`), `Copy Link`, and native Android share sheet.
- **Sales Directory**:
  - Browse created listings locally and jump straight into each sale's public page or Poster Studio.
- **Admin Dashboard (`/admin`)**:
  - KPI cards: `Total Revenue`, `Active Listings`, and `Expiring <24h`.
  - Manage **Listings** (`Expire`, `Extend 3d`, open page, open posters), **Subscriptions**, **Payments**, and **Audit Logs** backed by Room SQLite.
- **Cancel (`/cancel`) & Account (`/account`)**:
  - Ported checkout outcome screens.

## Tech Stack

- Kotlin + Jetpack Compose + Material 3 (Adaptive `NavigationBar` / `NavigationRail`)
- Room (SQLite via KSP) mirroring the original Prisma schema (`User`, `Subscription`, `Listing`, `Poster`, `Payment`, `AuditLog`)
- Navigation Compose with `@Serializable` type-safe routes
- ZXing Core for on-device QR code generation
- Android `PdfDocument` & `PrintManager` for printable US Letter flyers
- Coil 3 for hero banner rendering
- Bundled local Google Fonts (`Anton`, `Oswald`, `Plus Jakarta Sans`)
- Custom adaptive launcher icon

## Stubbed / TODO Items

- **Stripe Checkout & Webhooks**: Payment checkout is simulated locally in `SaleTagrRepository.createListingCheckout` / `createSubscriptionCheckout`. No live charges are made.
- **Remote Admin Basic Auth**: `ADMIN_USERNAME` / `ADMIN_PASSWORD` HTTP Basic Auth from `src/proxy.ts` is omitted; the Admin Dashboard opens in local preview mode.
- **Remote Public Web Links**: QR codes encode `https://saletagr.app/s/<slug>?ref=flyer` (configurable in `Pricing.PUBLIC_BASE_URL`). Replace with your hosted domain when deploying a backend.
- **Subscription Account Management**: Mirrors the original `/account` page placeholder noting management is not available yet.
