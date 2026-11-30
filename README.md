<div align="center">

<img src="app/src/main/res/drawable/liquid_player_icon_1796009619185.jpg" width="112" alt="Liquid Player App Icon" />

# Liquid Player

**An Apple-inspired Liquid Glass media player for Android — built with Kotlin, Jetpack Compose, ntvien/liquid-glass, Media3 ExoPlayer, and Room.**

**مشغل وسائط احترافي لنظام أندرويد بتصميم زجاجي سائل، يدعم اللغة العربية بالكامل (RTL) والإنجليزية.**

<p>
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/Liquid%20Glass-v0.4.0-00D2FF?style=for-the-badge" alt="Liquid Glass" />
  <img src="https://img.shields.io/badge/Media3-ExoPlayer%201.4.1-00C853?style=for-the-badge" alt="Media3 ExoPlayer" />
  <img src="https://img.shields.io/badge/Android-SDK%2026%E2%80%9336-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android SDK" />
  <img src="https://img.shields.io/badge/i18n-Arabic%20RTL%20%7C%20English%20LTR-FF2E93?style=for-the-badge" alt="Bilingual RTL/LTR" />
</p>

</div>

---

## Table of Contents

- [Overview](#overview)
- [Screenshots](#screenshots)
- [Key Features](#key-features)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Author](#author)

---

## Overview

**Liquid Player** is a modern Android video and audio player designed around adaptive **Liquid Glass** surfaces powered by [ntvien/liquid-glass](https://github.com/ntvien/liquid-glass). Every screen—from the animated splash emblem and floating `WaterMorphNavigationBar` (`LiquidTabBar`) to the analytics dashboard, settings panels, and full-screen player HUD—uses coordinated `LiquidGlassScene` rendering with automatic quality tiers (`Full` on Android 13+, `BlurOnly` on Android 12, and crisp lightweight frosted materials on Android 11 and below), dedicated Light and Dark themes, and responsive layouts tailored for phones, foldables, and tablets.

Under the hood, it combines **MediaStore** local scanning (with streaming playback fallback), **Media3 ExoPlayer** with interactive touch gestures and live speech-to-text captioning, **Room** persistence for playback resume and favorites, and a procedural PCM **Water-Morph Sound Synthesizer** for tactile UI audio feedback.

---

## Screenshots

> All screenshots below are captured directly from the Jetpack Compose UI of **Liquid Player**.

### Launch Experience, Dark Mode & Arabic RTL Light Mode

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/01_splash_dark.png" width="230" alt="Splash Screen" />
      <br />
      <strong>Splash Screen</strong>
      <br />
      <sub>Liquid Glass emblem with sweep gradient halo</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/02_home_dark.png" width="230" alt="Media Library Dark Mode" />
      <br />
      <strong>Media Library (Dark)</strong>
      <br />
      <sub>Segmented tabs, view modes &amp; floating glass bar</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/03_home_light_ar.png" width="230" alt="Media Library Light Mode Arabic RTL" />
      <br />
      <strong>Arabic RTL (Light Mode)</strong>
      <br />
      <sub>Full right-to-left mirroring &amp; bright optical glass</sub>
    </td>
  </tr>
</table>

### Discovery Hub, Folder Explorer & Favorites

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/04_explore_dark.png" width="230" alt="Explore Analytics Hub" />
      <br />
      <strong>Explore &amp; Analytics</strong>
      <br />
      <sub>KPI carousel, format breakdown &amp; Canvas donut chart</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/05_folders_dark.png" width="230" alt="Folders Screen" />
      <br />
      <strong>Smart Folders</strong>
      <br />
      <sub>Adaptive directory grid with item counts</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/06_favorites_dark.png" width="230" alt="Favorites Screen" />
      <br />
      <strong>Favorites</strong>
      <br />
      <sub>Room-backed real-time favorite media collection</sub>
    </td>
  </tr>
</table>

### Customization & App Information

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/screenshots/07_settings_dark.png" width="240" alt="Settings Screen" />
      <br />
      <strong>Settings &amp; Personalization</strong>
      <br />
      <sub>Theme mode, reduced transparency, SFX &amp; format filters</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/screenshots/08_about_dark.png" width="240" alt="About Screen" />
      <br />
      <strong>About &amp; Engine Specs</strong>
      <br />
      <sub>Feature checklist, technical stack &amp; developer info</sub>
    </td>
  </tr>
</table>

---

## Key Features

### 1. Adaptive Liquid Glass Visual System (`LiquidGlassKit`)
- **Adaptive Rendering Tiers**: Uses `LiquidGlassScene`, `GlassLook.Auto`, and `GlassQuality` (`Full` on Android 13+, `BlurOnly` on Android 12, and lightweight frosted materials on Android 11/older) for smooth 60fps scrolling and zero shader overhead on legacy devices.
- **Reusable Glass Components**: `GlassScaffold`, `GlassBackground`, `GlassCard`, `GlassSurface`, `GlassButton`, `GlassIconButton`, `GlassTopBar`, `GlassToolbar`, `GlassDialog`, `GlassBottomSheet`, `GlassMenu`, `GlassSegmentedControl`, `GlassSearchField`, `GlassSwitch`, `GlassSlider`, and `GlassChip`.
- **Liquid Tab Navigation**: Floating pill-shaped `LiquidTabBar` (`WaterMorphNavigationBar`) with smooth droplet selection and audio feedback on phones, switching automatically to a vertical `WaterMorphNavigationRail` on expanded tablet/foldable widths (`>= 840.dp`).
- **Accessibility & Theme Control**: Supports **System / Light / Dark** appearance modes, **Reduce Visual Effects** (`reduceEffects`), **Reduced Motion**, and minimum `48.dp` interactive targets.

### 2. Media3 ExoPlayer & Interactive Playback (`PlayerScreen`)
- **Adaptive Orientation**: Automatically adjusts portrait or sensor-landscape orientation based on `VideoSize` aspect ratio.
- **Touch Gestures**: Vertical drag on the left half adjusts screen brightness; vertical drag on the right half controls `AudioManager` media volume; double-tap seeks `±10s` with a live glass gesture HUD.
- **Playback Tools**: Variable playback speed (`0.5x` – `2.0x`), Picture-in-Picture (**PiP**) mode, accidental-touch screen lock, and automatic watch-progress persistence via Room.
- **Live Auto-Captions**: On-device `SpeechRecognizer` integration with a customizable subtitle overlay (font size `12sp`–`32sp` and color presets).
- **Resilient Error Recovery**: Built-in `PlaybackException` overlay with one-tap retry for network or stream interruptions.

### 3. Library Organization & Smart Analytics (`HomeScreen` & `ExploreScreen`)
- **MediaStore Scanner**: Discovers local video (`MP4`, `MKV`, `AVI`, `MOV`, `WEBM`, `FLV`, `WMV`, `M4V`, `3GP`, `MPEG`, `TS`, `3G2`, `ASF`) and audio (`MP3`, `WAV`, `FLAC`, `AAC`, `OGG`, `OPUS`, `M4A`, `WMA`, `AMR`) files, with reference HD stream fallback when storage is empty.
- **8 Layout View Modes**: `COMPACT_GRID`, `LARGE_GRID`, `DETAILED_LIST`, `CARD_VIEW`, `THUMBNAIL_FOCUS`, `MASONRY_GRID`, `HORIZONTAL_CAROUSEL`, and `ADAPTIVE_RESPONSIVE_GRID`.
- **16 Sort Criteria**: Sort by date added/modified/played, name (`A–Z` / `Z–A`), file size, duration, resolution, play count, favorites, folder, or file extension.
- **Explore Hub**: Multi-filter panel (type, format, file size, date range, resolution, duration), smart recommendations, "Continue Watching" cards, and custom Jetpack Compose `Canvas` charts.

### 4. Tactile Audio & Adaptive Performance
- **Procedural Sound Synth (`WaterMorphSoundSynth`)**: Synthesizes real-time 44.1 kHz PCM water-droplet tones via `AudioTrack` during tab transitions and respects system silent/vibrate modes.
- **Smart Thumbnail & Artwork Pipeline (`SmartMediaIdentityView`)**: Extracts scaled video frames and embedded audio album art with optional disk caching, plus low-RAM device auto-tuning (`SettingsManager.isLowEndDevice`).
- **Bilingual Localization**: Instant runtime switching between **Arabic (RTL)** with `Cairo` typography and **English (LTR)** with `Plus Jakarta Sans`.

---

## Architecture & Tech Stack

**Liquid Player** follows an **MVVM + Repository** architecture with unidirectional state flow (`StateFlow` / `MutableStateFlow`) and offline-first Room persistence:

```text
┌─────────────────────────────────────────────────────────────┐
│               Jetpack Compose UI + Liquid Glass             │
│  Splash · Home · Explore · Folders · Favorites · Settings   │
│                  About · Media3 PlayerScreen                │
└──────────────────────────────┬──────────────────────────────┘
                               │ StateFlow / Events
┌──────────────────────────────▼──────────────────────────────┐
│                         ViewModels                          │
│        VideoScannerViewModel  │  VideoPlayerViewModel       │
└──────────────┬───────────────────────────────┬──────────────┘
               │                               │
┌──────────────▼──────────────┐ ┌──────────────▼──────────────┐
│       VideoRepository       │ │       SettingsManager       │
│  MediaStore · Metadata ·    │ │  SharedPreferences · Theme  │
│  Room VideoDao (Progress &  │ │  Language · Formats · BG    │
│  Favorites)                 │ │  Adaptive Low-End Tuning    │
└─────────────────────────────┘ └─────────────────────────────┘
```

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.4.21` |
| **UI Toolkit** | Jetpack Compose + Material 3 | BOM `2026.09.00` |
| **Liquid Glass Engine** | [ntvien/liquid-glass](https://github.com/ntvien/liquid-glass) | `v0.4.0` |
| **Media Playback** | AndroidX Media3 (`ExoPlayer`, `UI`, `Session`) | `1.4.1` |
| **Local Database** | AndroidX Room (`Runtime`, `KTX`, `KSP`) | `2.7.0` |
| **Image Loading** | Coil Compose | `2.7.0` |
| **Permissions** | Accompanist Permissions | `0.37.3` |
| **Networking** | Retrofit / OkHttp / Moshi | `2.12.0` / `4.10.0` / `1.15.2` |
| **Screenshot Testing** | Robolectric + Roborazzi | `4.16.1` / `1.59.0` |
| **Android SDK** | `minSdk 26` · `compileSdk 36.1` · `targetSdk 36` | — |

---

## Project Structure

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── local/          # Room Database, DAO, Entities, SettingsManager
│   │   │   ├── model/          # LocalVideo domain model
│   │   │   ├── repository/     # MediaStore scanner & Room repository
│   │   │   └── utility/        # MediaMetadataExtractor (frames & artwork)
│   │   └── ui/
│   │       ├── components/     # LiquidGlassKit, WaterMorphNavigationBar, SoundSynth, SmartMediaIdentityView
│   │       ├── localization/   # Arabic (RTL) & English (LTR) strings
│   │       ├── screens/        # Splash, Home, Explore, Folders, Favorites, Settings, About, Player
│   │       ├── theme/          # AppGlassTokens (Light/Dark), Typography, Colors
│   │       └── viewmodel/      # VideoScannerViewModel, VideoPlayerViewModel
│   └── res/
│       ├── drawable/           # App emblem artwork & adaptive icon layers
│       ├── font/               # Cairo & Plus Jakarta Sans .ttf fonts
│       └── mipmap-*/           # Custom adaptive launcher icons
└── test/
    └── java/com/example/
        └── AppScreenshotsTest.kt   # Roborazzi visual verification suite
docs/
└── screenshots/                # Real UI screenshots showcased in this README
```

---

## Getting Started

### Prerequisites
- **Android Studio** (Meerkat or newer recommended)
- **JDK 11+**
- **Android SDK 36**

### Build & Run

1. **Clone the repository**
   ```bash
   git clone <your-repository-url>
   cd liquid-player
   ```

2. **Build the debug APK**
   ```bash
   gradle :app:assembleDebug
   ```

3. **Regenerate README screenshots with Roborazzi**
   ```bash
   gradle :app:recordRoborazziDebug --tests com.example.AppScreenshotsTest
   ```

---

## Author

Developed by **ABN Hakem**.
