<div align="center">

# 📖 Quran KPI

**An offline Quran reading KPI tracker & incentive payroll calculator for Android and Web.**

<p align="center">
  <a href="https://github.com/sayedmdsafwan/QuranKPI/releases/latest">
    <img alt="Latest Release" src="https://img.shields.io/github/v/release/sayedmdsafwan/QuranKPI?style=flat-square&color=15493C&logo=github">
  </a>
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%20%26%20iOS%20(PWA)-3DDC84?style=flat-square&logo=android&logoColor=white">
  <img alt="min SDK" src="https://img.shields.io/badge/min%20SDK-29%20(Android%2010)-15493C?style=flat-square">
  <img alt="target SDK" src="https://img.shields.io/badge/target%20SDK-37%20(Android%2017)-15493C?style=flat-square">
  <img alt="Zero Permissions" src="https://img.shields.io/badge/permissions-0%20(No%20Internet)-2FC48D?style=flat-square">
  <img alt="Offline" src="https://img.shields.io/badge/works-100%25%20offline-8C8371?style=flat-square">
  <a href="LICENSE">
    <img alt="License" src="https://img.shields.io/badge/license-MIT-15493C?style=flat-square">
  </a>
</p>

<br>

<p align="center">
  <a href="https://sayedmdsafwan.github.io/QuranKPI/">
    <img alt="Open Web App (iPhone & Android)" src="https://img.shields.io/badge/%F0%9F%8C%90%20Open%20Web%20App%20(iPhone%20%26%20Android)-B9821A?style=for-the-badge" height="42">
  </a>
  &nbsp;&nbsp;
  <a href="https://github.com/sayedmdsafwan/QuranKPI/releases/latest/download/QuranKPI-release.apk">
    <img alt="Download APK" src="https://img.shields.io/badge/%E2%AC%87%20Download%20APK-15493C?style=for-the-badge&logo=android&logoColor=white" height="42">
  </a>
</p>

<p align="center">
  <a href="https://sayedmdsafwan.github.io/"><strong>🏠 Safwan Apps Homepage</strong></a> •
  <a href="https://sayedmdsafwan.github.io/QuranKPI/"><strong>🌐 Direct App Page (PWA)</strong></a> •
  <a href="https://github.com/sayedmdsafwan/QuranKPI/releases"><strong>📦 All Releases</strong></a> •
  <a href="https://github.com/sayedmdsafwan/QuranKPI/issues"><strong>🐛 Report an Issue</strong></a>
</p>

</div>

---

## 🌟 Overview

**Quran KPI** is a calm, zero-dependency, privacy-first application built to track Quran reading consistency and calculate performance-linked incentives or monthly stipends for students, children, and hifz mentors.

Traditional spreadsheets are cumbersome to update on mobile devices, while cloud-based habit apps leak personal routines and require account logins. Quran KPI solves this with a purpose-built calendar engine:
- **Tracks daily paras read** with Saturday-to-Friday academic week structures (Friday off).
- **Automatically scales targets** for partial weeks at the beginning or end of a month.
- **Evaluates weekly performance** against configurable attendance and volume thresholds.
- **Calculates pro-rated payables** (salary + performance bonus - deductions for failed weeks).
- **Renders publication-ready monthly statements** on a high-resolution 2× canvas for instant image sharing to WhatsApp or mentors.
- **Guarantees 100% data sovereignty**: operates strictly offline with zero trackers, zero ads, zero external CDNs, and zero internet permissions.

---

## ✨ Features

### 📅 Smart Weekly KPI Engine
- **Saturday–Friday Calendar Structure**: Tailored for Islamic schooling and study weeks (Friday marked as default day off).
- **Partial Week Pro-Rating**: Weeks that start mid-month or end mid-month dynamically scale their required days and paras based on the ratio of working days (`working_days / 6`).
- **Real-Time Evaluation**: Weeks are tagged dynamically:
  - `PASS` (Green): Met both minimum days and paras requirements.
  - `FAIL` (Red): Closed week where attendance or volume fell short.
  - `PAID (OVERRIDE)` (Gold): Discretionary approval by mentor/parent to award base salary.
  - `IN PROGRESS` / `PENDING`: Ongoing week awaiting completion.

### 💰 Payroll & Incentive Accounting
- **Transparent Formula**: Pro-rates base monthly salary and bonus across working days of the month.
- **Bonus Target Tracking**: Rewards students when exceeding standard targets within a passed week.
- **Failed Week Deductions**: Clearly highlights deducted amounts for weeks not passed.
- **Mentor Override ("Pay anyway")**: Allows awarding base salary under special circumstances (e.g., sickness or travel) while preserving bonus target integrity.

### 🖼️ High-Res Statement Generator & Sharing
- **Built-in 2× Canvas Renderer**: Generates crisp, clean PNG statements without any heavy third-party graphics libraries.
- **Native Android Bridge**: In the native app, statements are saved directly to `Pictures/QuranKPI` and shared instantly via Android's native share sheet (`Intent.ACTION_SEND`).
- **Browser Fallback**: When run on GitHub Pages, gracefully falls back to the Web Share API or direct browser download.

### 🛡️ 100% Offline & Private
- **Zero Permissions**: The native app requests **0 runtime permissions**. It does not even ask for `android.permission.INTERNET`.
- **Pure Local Storage**: All entries, customized rules, and salaries remain strictly in the device's local storage (`localStorage`).
- **One-Tap JSON Backup & Restore**: Export the entire database into a timestamped `.json` file anytime, and restore it on any new device or browser.

### 🖥️ Desktop & Web Optimized
- **Responsive Workspace**: Seamlessly transforms on wider screens (900px+) into a 2-column layout with a sticky sidebar, side navigation, multi-column week grids, and interactive hover feedback.
- **Zero Build / Static**: Pure CSS media queries (`@media(min-width:900px)`) with zero layout shift, preserving mobile shell performance while providing an expansive desktop web dashboard.

---

## 📐 KPI Calculation Logic

Each calendar month is segmented into Saturday-to-Friday weeks:

| Parameter | Default Value | Description |
| :--- | :---: | :--- |
| **Full Week Working Days** | 6 days | Saturday through Thursday (Friday off) |
| **Min Days Read / Full Week** | 3 days | Attendance requirement |
| **Min Paras / Full Week** | 6.0 paras | Volume requirement |
| **Bonus Target / Full Week** | 9.0 paras | Quota required to unlock bonus |
| **Max Counted / Day** | 2.0 paras | Cap to prevent cramming and foster consistent daily reading |

### Scaling & Math:
1. **Working Days Weight**: For any week $i$ with $W_i$ working days:
   $$\text{Required Days}_i = \left\lceil 3 \times \frac{W_i}{6} \right\rceil, \quad \text{Required Paras}_i = 6 \times \frac{W_i}{6}$$
2. **Daily Earnings Rate**:
   $$\text{Daily Salary} = \frac{\text{Monthly Salary}}{\sum W_i}, \quad \text{Daily Bonus} = \frac{\text{Monthly Bonus}}{\sum W_i}$$
3. **Week Status**:
   $$\text{PASS} \iff \text{Days Read}_i \ge \text{Required Days}_i \land \text{Paras Read}_i \ge \text{Required Paras}_i$$
4. **Final Week Payout**:
   $$\text{Payout}_i = \begin{cases} 
   (\text{Daily Salary} \times W_i) + (\text{Daily Bonus} \times W_i) & \text{if PASS and Paras}_i \ge \text{Bonus Target}_i \\
   \text{Daily Salary} \times W_i & \text{if PASS or OVERRIDE} \\
   0 & \text{if FAIL} 
   \end{cases}$$

---

## 🏗️ Architecture & Dual Experience

Quran KPI is designed with a lightweight **dual-runtime architecture**:

```
Quran KPI
├── Web Runtime (GitHub Pages / Browser)
│   └── docs/index.html (Single-file zero-dependency HTML5 / CSS3 / Vanilla JS)
│       ├── LocalStorage Database ("quranKPI.v1")
│       ├── 2× Canvas Statement Renderer
│       └── Web Share / Blob Download fallback
│
└── Android Runtime (Native Shell)
    └── app/src/main/java/.../MainActivity.java
        ├── Hardware-accelerated Edge-to-Edge WebView
        ├── Native Android 13+ Predictive Back-to-Home
        ├── WebChromeClient SAF onShowFileChooser (JSON restore)
        └── Native JavaScriptInterface Bridge:
            ├── Android.saveFile()   -> Atomic MediaStore.Downloads (IS_PENDING)
            └── Android.shareImage()  -> Atomic MediaStore.Images + ClipData Intent.ACTION_SEND
```

- **Android App**: Fast, smooth native container under **31 KB**, targeting Android 17 (API 37) with minimum SDK 29.
- **Web App**: Direct drop-in static page hosted on GitHub Pages that requires no build tools, bundlers, or servers.

---

## 📲 Installation

Browse all apps on the **[Safwan Apps Homepage](https://sayedmdsafwan.github.io/)**, or open Quran KPI directly below:

### Option 1: Installable Web App — iPhone & Android (Zero Warnings)
- **Direct link:** [https://sayedmdsafwan.github.io/QuranKPI/](https://sayedmdsafwan.github.io/QuranKPI/)
- **Android (Chrome):** Open the link and tap **Install App** for a 1-tap offline install.
- **iPhone / iPad (Safari):** Open the link, tap **Share → Add to Home Screen** — supports offline use, 2× statement image sharing, and native iOS Share Sheet JSON backups.

### Option 2: Native Android APK (Signed Release)
1. Download the pre-built signed release APK:  
   👉 **[Download QuranKPI-release.apk](https://github.com/sayedmdsafwan/QuranKPI/releases/latest/download/QuranKPI-release.apk)**
2. Open the downloaded file on your Android phone.
3. If prompted by Android, grant permission to **Install unknown apps** for your browser or file manager.
4. Tap **Install** and launch **Quran KPI**.

> *Note: This is a signed release build using the unified SafwanApps release certificate. The app has zero internet permissions and its complete source code is open in this repository.*

---

## 🛠️ Building & Development

### Web App
To run or edit the web frontend locally:
1. Open [`docs/index.html`](docs/index.html) directly in any modern web browser.
2. No Node.js, npm, or build step required!

### Android App
To compile the Android APK locally:
```powershell
# In the repository root
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

# Compile debug APK
.\gradlew.bat assembleDebug

# Compile release APK
.\gradlew.bat assembleRelease
```
The compiled APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

> **For Developers & AI Agents:** See [`AGENTS.md`](./AGENTS.md) for the complete architecture map, `assets/Quran_KPI.html ↔ docs/index.html` PWA mirroring rules, `minSdk 29` zero-permission rationale, unified `SafwanApps` release signing workflow, and verification checklist.

---

## 🔐 Privacy & Security

- **0 Permissions**: No `android.permission.INTERNET`, no location, no contacts, no camera, no mic.
- **Zero Third-Party SDKs**: No Google Analytics, no Firebase, no Facebook SDK, no crash reporters.
- **Scoped Storage**: Statement images are written safely via `MediaStore` directly to `Pictures/QuranKPI`, and backups are stored in your device's `Download` folder.
- **No Remote Server**: Your data never leaves your device unless you manually share a generated statement or export a backup file.

---

## 🆕 Release Highlights (v1.0.3)

- **Android Native Polish**: Eliminated cold-start black flash (`#F3F6F4` window background), enabled true native Android 14–17 Predictive Back-to-Home animation, made MediaStore backup/image writes atomic via `IS_PENDING` with orphan cleanup and `ClipData` URI grants, and hardened WebView teardown.
- **Data Integrity & Live Input**: Added strict `sanitizeDb()` schema validation & XSS protection on both boot and JSON restore (with 2 MB file cap), live debounced para entry updates without cursor jumps, local-timezone backup timestamps, and read-only month browsing (`peekMo`) to prevent phantom empty months.
- **UI & Rendering Performance**: Switched to single-pass `calc()`, cached per-week DOM refs with in-place patching, lazy Summary rendering, `DocumentFragment` batching, zero-reflow `requestAnimationFrame` badge animations, hoisted `Intl.NumberFormat`, canvas text `maxWidth` clamping, and midnight calendar rollover refresh.
- **PWA Hardening**: Fixed iOS standalone sticky-header notch overlap with a safe-area top mask, upgraded the Service Worker (`qurankpi-pwa-v1.0.5`) with same-origin guards and `waitUntil` caching, and updated the Web App Manifest with explicit `id` and split `any`/`maskable` icon entries.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE) — see the LICENSE file for details.

Developed with care by **[Md. Safwan](https://github.com/sayedmdsafwan)** · **[Safwan Apps Hub](https://sayedmdsafwan.github.io/)** · [Hafezi Quran](https://github.com/sayedmdsafwan/HifzQuran) · [Salat Time](https://github.com/sayedmdsafwan/SalatTime) · [Safwan Exp](https://github.com/sayedmdsafwan/SafwanExp) · [Fuel Metrics](https://github.com/sayedmdsafwan/Fuel-Metrics)
