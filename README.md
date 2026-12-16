# DownCalc — Download Time & Speed Calculator

**Know Before You Download.**

DownCalc is an offline-first Android application built with Kotlin, Jetpack Compose, and Material 3 for calculating download durations, required speeds, data capacity, batch download queues, and speed fluctuations with `BigDecimal` precision.

## Download APK (All Android Devices)

- **Universal APK:** [DownCalc-v1.1.0-universal.apk](releases/DownCalc-v1.1.0-universal.apk)
- **Supported Android Versions:** Android 7.0 (API 24) and higher
- **Supported Architectures:** Universal (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`)
- **Permissions:** Works 100% offline — no internet permission, no ads, no tracking

## Features

- **Main Download Time Calculator:** Supports `b`, `Kb`, `Mb`, `Gb`, `Tb`, `B`, `KB`/`KiB`, `MB`/`MiB`, `GB`/`GiB`, `TB`/`TiB`, `PB`/`PiB`, both **Decimal (SI, 1,000)** and **Binary (IEC, 1,024)** unit systems, speed units (`bps`–`GB/s`), network efficiency adjustment, and quick presets.
- **Min / Avg / Max Speed Calculator:** Slowest, average, and fastest connection estimates with independent single-speed fallback and validation.
- **Reverse Speed Finder & Deadline Speed:** Calculate required speed for a given file size and duration or deadline.
- **Download Capacity Finder:** Estimate maximum downloadable data (`KB`–`TB`) within a time window.
- **Batch Download Queue:** Sequential and parallel (equal bandwidth split with dynamic redistribution) multi-file calculations.
- **Speed Fluctuation Simulator:** Four connection profiles with reproducible seeded simulation.
- **Internet Speed Converter:** Simultaneous conversion across all 8 speed units with one-tap copy and `Mbps ↔ MB/s` shortcuts.
- **Pause & Resume Estimator & Speed Comparison Mode:** Remaining download time from partial progress and side-by-side speed comparisons.
- **Local History & Settings:** Stored locally via Jetpack DataStore with reuse, delete, clear all, theme, default units, haptics, and number formatting options.

## Build & Test

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```
