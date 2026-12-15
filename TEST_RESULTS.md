# UniFi QR verification notes

## Executed in this environment

The Android-independent `UpiPayment.kt` logic was compiled with Kotlin/JVM and exercised with a small local test harness.

- Valid UPI ID with surrounding spaces: passed.
- Empty and malformed UPI IDs: passed.
- ₹0.01 minimum and ₹1,00,00,000.00 maximum: passed.
- Empty, zero, negative, above-limit, non-numeric, and more-than-two-decimal amounts: passed.
- URL-encoded UPI payment URI and two-decimal amount: passed.
- Indian digit grouping, including ₹1,00,00,000.00: passed.

The same checks are included as JUnit tests under `app/src/test`.

## Not executed here

An Android APK build and device/emulator UI test could not be run in this environment because the Android SDK and Gradle are not installed. Open the project in Android Studio and build/run it on an Android 10 (API 29) or newer device to complete the platform-level checks, including QR scanning, Downloads saving, and Android share-sheet behavior.

## Branding update

- App label and in-app brand text: `UniFi QR`.
- Android namespace and application ID: `com.unifi.qr`.
- Accent gradient: indigo `#4F46E5` to deep teal `#0F766E` on white surfaces.
- Launcher icons recoloured to match the updated gradient.
