<div align="center">

<img src="assets/UniFiQR-Logo.png" alt="UniFi QR Logo" width="128" />

# UniFi QR

**Instant, offline UPI payment QR code generator for Android**

[![Platform](https://img.shields.io/badge/Platform-Android%2010%2B%20(API%2029%2B)-0F766E?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Kotlin-2.0.21-4F46E5?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Package](https://img.shields.io/badge/Package-com.unifi.qr-171717?style=flat-square)](app/build.gradle.kts)
[![Release](https://img.shields.io/badge/Release-v1.0.0-4F46E5?style=flat-square)](https://github.com/buildsbydipankar/unifiqr/releases)

<br />

<img src="docs/banner.jpg" alt="UniFi QR Banner" width="100%" />

</div>

---

## Overview & Uses

**UniFi QR** is a lightweight, zero-permission, offline-first Android utility that generates standard Indian **UPI (`upi://pay`) payment QR codes** directly on your device. Built entirely in Kotlin using programmatic Android views and [ZXing](https://github.com/zxing/zxing), it launches cleanly into a single white-surface screen accented with an indigo-to-teal (`#4F46E5` → `#0F766E`) gradient.

### Ideal Use Cases
- **Small Businesses & Merchants:** Quickly generate fixed-amount UPI QR codes for counter checkouts or customer invoices without printing static amounts.
- **Freelancers & Service Providers:** Enter a client fee in INR and immediately share the scannable PNG image via WhatsApp, email, or Android's share sheet.
- **Peer-to-Peer Splitting & Requests:** Request an exact amount (with automatic Indian digit grouping like `₹1,250.00` or `₹1,00,00,000.00`) so payers don't mistype numbers.
- **Privacy-Conscious Users:** Works **100% offline** with no `INTERNET` permission, no ads, no accounts, no analytics, and no payment history stored on disk.

---

## Screenshots (UI Previews)

| Home Input Form | Generated UPI QR Card | Inline Validation State |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01-home-screen.png" alt="UniFi QR Home Screen" width="250" /> | <img src="docs/screenshots/02-qr-generated.png" alt="UniFi QR Generated Screen" width="250" /> | <img src="docs/screenshots/03-validation-error.png" alt="UniFi QR Validation Error" width="250" /> |
| Clean white UI with UPI ID (`yourname@upi`) and INR (`₹`) inputs | Displays formatted INR total, UPI ID, high-ECC QR code, Download & Share actions | Real-time validation banner with accessibility live region & focus highlight |

---

## Key Features

- **100% On-Device QR Generation:** Encodes `upi://pay` payment URIs locally via ZXing `MultiFormatWriter` (`864 × 864` px ARGB_8888 bitmap, UTF-8, `ErrorCorrectionLevel.H`, quiet-zone margin `1`, `#111111` modules on pure white).
- **Strict UPI ID & INR Amount Validation:**
  - Validates VPA / UPI ID syntax and automatically trims surrounding whitespace.
  - Accepts INR amounts from **`₹0.01`** up to **`₹1,00,00,000.00`** (1 Crore) with up to 2 decimal places using exact `BigDecimal` arithmetic.
- **Indian Number Formatting:** Formats generated totals using Indian digit grouping (`₹1,250.00`, `₹1,00,00,000.00`).
- **One-Tap Save to Downloads:** Uses Android Scoped Storage (`MediaStore.Downloads` with `IS_PENDING`) to save `upi-qr-code.png` straight to the public `Downloads` directory—no legacy storage permissions needed on Android 10+.
- **System Share Sheet + Fallbacks:** Shares the temporary PNG via `FileProvider` (`com.unifi.qr.fileprovider`) using `ACTION_SEND`, with automatic fallback to sharing the plain `upi://pay?...` URI text or copying it to the clipboard if no image-share target exists.
- **Accessible & Edge-to-Edge UI:** Light status/navigation bars, `WindowInsetsCompat` system-bar and IME keyboard padding, `labelFor` input bindings, and `ACCESSIBILITY_LIVE_REGION_POLITE` announcements for errors and generated QR results.

---

## Architecture & Code Breakdown

```text
UniFiQR/
├── app/
│   ├── build.gradle.kts                          # App config (API 29–35, Kotlin 2.0.21, ZXing, Core-KTX)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml               # MainActivity launcher + FileProvider declaration
│       │   ├── java/com/unifi/qr/
│       │   │   ├── MainActivity.kt               # Programmatic UI, insets, focus, animation, actions
│       │   │   ├── UpiPayment.kt                 # Pure-Kotlin UPI validation, URI builder & INR formatter
│       │   │   ├── QrCodeGenerator.kt            # ZXing QR matrix-to-Bitmap encoder (864×864, Level H)
│       │   │   └── QrImageSaver.kt               # MediaStore Downloads export & cache FileProvider writer
│       │   └── res/
│       │       ├── mipmap-*/ic_launcher.png      # Density-specific launcher icons (mdpi → xxxhdpi)
│       │       ├── values/styles.xml             # Light Material NoActionBar theme (#FFFFFF surfaces)
│       │       └── xml/file_paths.xml            # FileProvider cache-path ("shared/") definition
│       └── test/java/com/unifi/qr/
│           └── UpiPaymentTest.kt                 # JUnit 4 unit tests for validation, URI & formatting
├── assets/
│   └── UniFiQR-Logo.png                          # 1024×1024 master vector-styled PNG logo
├── docs/
│   ├── banner.jpg                                # Promotional showcase banner
│   └── screenshots/                              # Code-accurate UI preview screenshots
├── build.gradle.kts                              # AGP 8.7.3 & Kotlin Android 2.0.21 plugins
├── settings.gradle.kts                           # Project repositories & :app module
├── gradle.properties                             # AndroidX & JVM build properties
└── TEST_RESULTS.md                               # Verification notes for UpiPayment logic
```

### Module Details

| Component | Responsibility | Key Implementation Details |
| :--- | :--- | :--- |
| [`MainActivity.kt`](app/src/main/java/com/unifi/qr/MainActivity.kt) | Single-screen UI & flow | Builds all views programmatically (`ScrollView`, rounded `GradientDrawable` cards/buttons, `isFillViewport = true`). Animates the result section in (`alpha` + `translationY`) and auto-scrolls to reveal the generated QR. |
| [`UpiPayment.kt`](app/src/main/java/com/unifi/qr/UpiPayment.kt) | Payment logic (zero Android deps) | Validates UPI IDs against `^[A-Za-z0-9][A-Za-z0-9._-]{0,254}@[A-Za-z][A-Za-z0-9.-]{0,63}$`, validates amounts (`0.01`–`10000000.00`), encodes `upi://pay` URIs, and formats Indian-grouped currency strings. |
| [`QrCodeGenerator.kt`](app/src/main/java/com/unifi/qr/QrCodeGenerator.kt) | QR bitmap creation | Wraps ZXing `MultiFormatWriter` with `ErrorCorrectionLevel.H` and `MARGIN = 1`, rendering `#111111` modules onto a `#FFFFFF` `864×864` `ARGB_8888` bitmap. |
| [`QrImageSaver.kt`](app/src/main/java/com/unifi/qr/QrImageSaver.kt) | Image persistence & sharing | `saveToDownloads()` inserts a pending `image/png` entry into `MediaStore.Downloads`; `createShareFile()` writes `cacheDir/shared/upi-qr-code.png` for `FileProvider`. |
| [`UpiPaymentTest.kt`](app/src/test/java/com/unifi/qr/UpiPaymentTest.kt) | Unit test suite | 6 JUnit 4 tests covering VPA trimming/validation, amount bounds & decimal rejection, URI encoding, and Indian lakh/crore grouping. |

### Generated UPI URI Format

When valid inputs are submitted (for example, `merchant@okaxis` and `1250`), `UpiPayment.buildPaymentUri()` produces a standard NPCI UPI deep-link URI:

```text
upi://pay?pa=merchant%40okaxis&pn=UPI%20Payment&am=1250.00&cu=INR
```

- **`pa`** — URL-encoded Payee VPA (`upiId.trim()`)
- **`pn`** — Payee Name (`UPI Payment`, spaces encoded as `%20`)
- **`am`** — Fixed transaction amount formatted to exactly 2 decimal places
- **`cu`** — Currency code (`INR`)

---

## Tech Stack & Specifications

- **Application ID / Namespace:** `com.unifi.qr`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Min SDK:** Android 10 (`API 29`)
- **Compile & Target SDK:** `API 35`
- **Build Toolchain:** Gradle `8.9`, Android Gradle Plugin `8.7.3`, Kotlin `2.0.21`, Java `17`
- **Dependencies:**
  - `androidx.core:core-ktx:1.15.0`
  - `com.google.zxing:core:3.5.3`
  - `junit:junit:4.13.2` (unit tests)

---

## Installation & Building

### Option 1: Install Prebuilt APK
1. Download **`UniFiQR-v1.0.0.apk`** from the [Releases](https://github.com/buildsbydipankar/unifiqr/releases) page on an Android 10 (API 29) or newer device.
2. Allow installation from your browser/file manager if prompted, and install **UniFi QR**.

### Option 2: Build from Source
1. Ensure **JDK 17+**, **Android SDK Platform 35**, and **Gradle 8.9+** are installed (or open the `UniFiQR` folder directly in Android Studio).
2. Build the debug APK:
   ```bash
   gradle :app:assembleDebug
   ```
   Output APK path: `app/build/outputs/apk/debug/app-debug.apk`
3. Run unit tests:
   ```bash
   gradle :app:testDebugUnitTest
   ```

---

## Privacy & Payment Safety

- **Zero Network Access:** The manifest requests no `INTERNET` or dangerous runtime permissions.
- **No Data Storage:** UPI IDs and amounts exist only in memory while generating the QR code; no database, preferences file, or transaction log is kept.
- **Payment Verification Disclaimer:** Creating, saving, or sharing a QR code only encodes the payment request URI. **UniFi QR** does not process transfers or confirm settlement—always verify completed payments directly inside your UPI app or bank statement.
