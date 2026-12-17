# AGENTS.md — Quran KPI

> **Repository:** `https://github.com/sayedmdsafwan/QuranKPI`  
> **Live PWA:** `https://sayedmdsafwan.github.io/QuranKPI/` (GitHub Pages from `main` branch `/docs`)  
> **Safwan Apps Hub:** `https://sayedmdsafwan.github.io/`  
> **Owner:** Md. Safwan (`@sayedmdsafwan`)

---

## 1. Architecture & Core Invariants

Quran KPI is a **100% offline, zero-permission** Quran reading KPI tracker & incentive payroll calculator shipped as both a lightweight (<31 KB) native Android APK and an installable Cross-Platform PWA (Android Chrome & iOS Safari).

- **Android Shell:** Pure Android SDK `Activity` (Java 17, zero AndroidX dependencies). `minSdk 29`, `compileSdk 37`, `targetSdk 37`.
- **Why `minSdk 29` is locked:** Scoped `MediaStore.Downloads` (JSON backup) and `MediaStore.Images` (`Pictures/QuranKPI` + `Intent.ACTION_SEND`) require Android 10+ (API 29) to operate with **0 runtime permissions**. Do not lower `minSdk` without replacing MediaStore with SAF pickers.
- **Single-File SPA:** All HTML, CSS, Vanilla JS, and the 2× Canvas Statement Renderer live in `app/src/main/assets/Quran_KPI.html` (mirrored to `docs/index.html`).
- **Locked-In Domain Rules:**
  - **Saturday–Friday academic weeks** (Friday off) with automatic partial-week pro-rating (`W_i / 6`).
  - **Weekly Taka display:** Each weekly card displays its exact calculated weekly Taka amount (`৳`) directly inside the card.
  - **Week states:** `PASS`, `FAIL`, `PAID (OVERRIDE)` ("Pay anyway" awards base salary without faking bonus target), `IN PROGRESS`, `PENDING`.
  - **Persistence:** `localStorage` key `quranKPI.v1`.
- **PWA Install Pill Invariant:** Shown **only on mobile** (Android Chrome 1-tap `beforeinstallprompt` / iOS Safari *Share → Add to Home Screen*), never on desktop, never in standalone/installed mode, dismissible per session via `×`.

---

## 2. File Map & Mirroring Contract

| Path | Role |
| :--- | :--- |
| `app/src/main/java/com/safwan/qurankpi/MainActivity.java` | Edge-to-Edge WebView host, native API 33+ predictive back, atomic zero-permission MediaStore/Share bridge (`window.Android`) |
| `app/src/main/assets/Quran_KPI.html` | Authoritative single-file SPA bundled inside the Android APK |
| `docs/index.html` | **Mirrored GitHub Pages PWA** (adds manifest, SW registration, Web Share / iOS fallback, mobile install pill) |
| `docs/sw.js` | Offline Service Worker (Network-First navigate, Cache-First static) |
| `app/build.gradle` | SDK levels, versionCode/versionName, release signing loader |

**Mandatory Editing & Mirroring Rules:**
1. **Surgical edits only** on `Quran_KPI.html` and `docs/index.html` — never rewrite the full file for small changes.
2. **Keep `app/src/main/assets/Quran_KPI.html` and `docs/index.html` strictly in sync** on every UI or calculation change (preserving PWA tags/install pill in `docs/index.html`).
3. **Bump `CACHE_NAME` in `docs/sw.js`** whenever any file in `docs/` changes.

---

## 3. Universal Release Signing (`SafwanApps`)

**NEVER generate a new keystore.** All Safwan Android apps share the single `SafwanApps` release keystore:

- **Alias:** `safwanapps`
- **Owner DN:** `CN=Md. Safwan, OU=Mobile, O=SafwanApps, L=Dhaka, ST=Dhaka, C=BD`
- **SHA-256 (Colon):** `48:D4:5C:C0:30:BC:54:83:F2:E1:08:C6:C1:C6:42:8D:2B:CE:56:AF:E3:63:4A:86:3D:6C:C1:92:3E:7F:64:E2`
- **SHA-256 (Hex):** `48d45cc030bc5483f2e108c6c1c6428d2bce56afe3634a863d6cc1923e7f64e2`
- **Local Path:** `..\release.keystore` (referenced by git-ignored `keystore.properties`).
- **Recovery:** If missing on a new machine, download from Google Drive (`sayedmdsafwan@gmail.com`) folder `SafwanApps-Keystore-Backup` (`release.keystore` + `KEYSTORE_BACKUP_INFO.txt`) and verify SHA-256 before building.
- **Security:** NEVER commit `release.keystore`, `*.jks`, `keystore.properties`, or `local.properties`.

---

## 4. Build, Verification & Release Checklist

> **JDK Note:** Use Android Studio's embedded JBR (JDK 17/21) as `JAVA_HOME` if system Java is JDK 25+.

```powershell
# 1. Service worker syntax check
node --check docs/sw.js

# 2. Clean release build
.\gradlew.bat clean assembleRelease

# 3. Verify APK signature (must match SafwanApps SHA-256 above)
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk

# 4. Verify GitHub Pages deployment after pushing `main`
gh api repos/sayedmdsafwan/QuranKPI/pages --jq "{status, html_url}"
```

**Release & Hub Sync Rules:**
1. Bump `versionCode` (+1) and `versionName` incrementally in `app/build.gradle` only when shipping an APK release.
2. Upload signed APK to GitHub Releases as `QuranKPI-release.apk`.
3. Update `sayedmdsafwan.github.io` (`app.js` fallback version/URL if changed) and visually verify the live PWA & Hub after push.
