# zPay — Money, simplified.

A modern Android fintech digital wallet and motion-based contactless payment simulator built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**.

> **Safety & Simulation Disclaimer:** zPay is a local fintech simulation. All accounts, balances, exchange rates, virtual cards, merchants, and payment receipts are fictional. **zPay Tap** is clearly labeled `SIMULATED TAP` and uses Android motion sensors (not actual NFC) — it never connects to real banking infrastructure or processes real financial transactions.

---

## Key Features

- **Premium Visual Identity**: Dark-first Midnight Navy (`#0B1020`) & Deep Navy (`#111A30`) design with Electric Violet (`#7357FF`) and Cyan (`#35D5F5`) accents, custom zPay vector logo and adaptive launcher icon, glassmorphic cards, and full Light Mode support.
- **Complete Onboarding & Auth Flow**: Animated Splash, Welcome, 4-slide Feature Intro, Sign In, Create Account, Account Confirmation, 4-Digit Demo PIN Setup, and Biometric Authentication Simulation with DataStore persistence.
- **Main Dashboard**: Personalized greeting, balance visibility toggle, EGP/USD/EUR currency switcher, pending balance & monthly spend, quick actions (Send, Receive, Top Up, Pay), promotional banners, virtual card preview, monthly budget overview, upcoming simulated bills, and recent activity.
- **Digital Wallet**: Multi-currency display with clearly labeled demo FX rates, Top Up simulation, Room-persisted transaction history, search, category filters, date filters, pending filter, and detailed transaction receipts.
- **Send & Receive Money**:
  - 10-step Send Money workflow with contact search, manual `@handle`/phone entry, balance validation, review, PIN verification, processing animation, duplicate prevention, and receipts.
  - Receive Money with real ZXing-generated QR codes (`zpay://demo-pay?...`), clipboard copy, Android share sheet, payment request generator, and request fulfillment simulation.
- **Virtual Debit Cards**: 3 designer demo virtual cards (Obsidian Violet, Cyber Cyan, Midnight Prism), show/hide fictional details, freeze/unfreeze simulation, active Tap card selection, and per-card transaction history.
- **zPay Tap (Motion-Based Contactless Payment Simulator)**:
  - Uses `SensorManager` (`TYPE_GYROSCOPE`, `TYPE_LINEAR_ACCELERATION`, and `TYPE_ACCELEROMETER` fallback).
  - Multi-sensor fusion (`TapMotionAnalyzer`) with baseline calibration, gravity filtering, forward thrust + deceleration detection, gyroscope rotation confirmation, configurable sensitivity (Low / Medium / High), debouncing, 3-second cooldown, and strict one-shot arming.
  - Animated glowing circular radar UI, live motion energy meter, haptic feedback via Android `Vibrator`, explicit confirmation before arming, and a manual tap fallback when sensors are unavailable.
- **Payment Center**: QR payment simulation, utility bill mockups, fictional mobile carrier recharges, and a merchant directory.
- **Live Analytics & Statistics**: Weekly/monthly spending KPIs, Income vs. Expenses comparison, 7-day spending trend bar chart, interactive category donut chart, and monthly budget progress — all dynamically computed from Room transactions.
- **Notifications & Settings**: Persistent notification center with unread badges and mark-read actions; full profile editor, PIN management, theme/currency/language preferences, Tap sensitivity, and haptic toggles.

---

## Tech Stack

- **Language**: Kotlin 2.0.21
- **UI**: Jetpack Compose (BOM `2024.12.01`) + Material 3
- **Navigation**: Navigation Compose `2.8.5`
- **Persistence**: Room `2.6.1` (KSP) + Jetpack DataStore Preferences `1.1.1`
- **QR Generation**: ZXing Core `3.5.3`
- **Sensors & Haptics**: Android `SensorManager` + `Vibrator` / `VibratorManager`
- **Architecture**: MVVM + Repository Pattern

---

## Cloud Development (GitHub Codespaces)

This repository includes a complete `.devcontainer/devcontainer.json` and `.devcontainer/setup-android.sh` that installs JDK 17, Android SDK Platform 35, Build Tools 35.0.0, and Platform Tools automatically.

```bash
# Inside GitHub Codespaces:
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Generated APK output:
`app/build/outputs/apk/debug/app-debug.apk`

---

## GitHub Actions CI/CD & APK Download

Every push to `main` (and manual workflow dispatch) runs `.github/workflows/build.yml`, which:
1. Sets up JDK 17, Android SDK 35, and Gradle caching.
2. Runs unit tests (`./gradlew testDebugUnitTest`).
3. Builds the debug APK (`./gradlew assembleDebug`).
4. Verifies the APK exists with nonzero file size.
5. Uploads `zpay-debug-apk` as a GitHub Actions artifact and publishes `zpay-debug.apk` to the repository's **Releases** page.

### Installing on Android
1. Download `zpay-debug.apk` from the latest **GitHub Release** (or GitHub Actions artifacts).
2. On your Android device (Android 8.0 / API 26 or higher), open the downloaded APK.
3. If prompted, enable **Install unknown apps** for your browser or file manager.
4. Tap **Install** and launch **zPay**.
