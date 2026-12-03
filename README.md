# Leverage Calculator Android app

A fully offline Android app built with Kotlin and Jetpack Compose.

## Features
- Default risk: ₹300; selectable risk: ₹100, ₹200, ... ₹1,000.
- Default capital: ₹2,000; editable from ₹2,000 to ₹1,00,000.
- Instrument selector: BTC, ETH, DOGE, SOL, XRP, BNB, ADA, AVAX, LINK, XAU, Other.
- Editable stop-loss percentage (0.10%–3.00%).
- Calculates whole-number leverage rounded down, position size, stop-loss amount, brokerage, and estimated total loss.
- No internet permission; calculations happen on-device.

## Formula from the supplied PDF

`Leverage = floor(Risk / (Capital × (SL% + 0.10%)))`

The 0.10% is the PDF's assumed round-trip fee (0.05% entry + 0.05% exit). The PDF's printed lookup table covers risk values ₹100–₹500; this app extends its stated formula to ₹600–₹1,000. The selected instrument is a label only: because the formula uses percentage SL distance, instrument selection does not change the calculation.

## Build APK
1. Open this folder in Android Studio (Giraffe or newer; recent version recommended).
2. Allow Gradle sync and install the Android SDK platform 35 if prompted.
3. Choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Android Studio writes the APK under `app/build/outputs/apk/debug/app-debug.apk`.

The APK binary is not included because this environment does not have the Android SDK/Gradle build toolchain installed.

## Build in the cloud with GitHub Actions
1. Create a GitHub repository and upload the contents of this project.
2. Open the repository's **Actions** tab and run **Build Android APK** (or push to `main`/`master`).
3. When the workflow finishes, open its run and download the `LeverageCalculator-debug-apk` artifact.
4. Extract the ZIP and install `app-debug.apk` on your Android phone. You may need to allow installation from that source.
