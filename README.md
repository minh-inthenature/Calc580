# Calc580

Independent, fully offline Android scientific calculator simulator inspired by the Casio fx-580VN X ClassWiz physical hardware and workflow. Built with **Kotlin**, **Jetpack Compose**, **Custom Canvas**, **MVVM + StateFlow**, and **DataStore**.

> **Branding Notice:** Calc580 is an independent project and is not affiliated with, endorsed by, or an official product of Casio Computer Co., Ltd.

## Current Phase: Phase 1 — Physical UI, Keyboard, LCD & Interaction Shell

- Complete 50-key physical ClassWiz-inspired keyboard with SHIFT (`#D7C574`), ALPHA (`#D6809D`), and Base-N (`#63A8CD`) multi-layer legends.
- Exact reference proportions (`165.5 × 77.0 mm`, H/W ratio `≈ 2.149`) via centralized `CalculatorGeometry`.
- High-contrast monochrome LCD (`#A6AD88` background / `#192019` ink, `192 × 63` logical reference) with dot-matrix grid, status indicators, blinking cursor, 12-mode icon menu, 3-page SETUP menu, mode-specific OPTN menu, RESET/CONST/CONV selection lists, error dialog, and power-off state.
- Pure JVM `:core` module with zero Android dependencies.
- **No mathematical evaluation is implemented yet.** Pressing `=` displays an honest Phase 1 status notice (`Phase 1 UI — Evaluation in Phase 2`).

## Build & Test

```powershell
.\gradlew.bat :core:test :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
```

Minimum Android API: **26** (Android 8.0) | Target / Compile SDK: **36**.
No unnecessary Android permissions are requested.

## Documentation Index

- [ARCHITECTURE.md](ARCHITECTURE.md)
- [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)
- [FEATURE_MATRIX.md](FEATURE_MATRIX.md)
- [KEYBOARD_MAPPING.md](KEYBOARD_MAPPING.md)
- [DISPLAY_SPECIFICATION.md](DISPLAY_SPECIFICATION.md)
- [NUMERICAL_ACCURACY.md](NUMERICAL_ACCURACY.md)
- [REFERENCE_TESTS.md](REFERENCE_TESTS.md)
- [KNOWN_LIMITATIONS.md](KNOWN_LIMITATIONS.md)
