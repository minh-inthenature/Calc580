# Known Limitations (v1.0.0)

1. **Interactive Mode Sub-Screens:** All 11 advanced mode engines (Modes 2–C) are implemented and unit-tested in pure Kotlin inside `:core`, and `Calculate`, `Base-N`, and `Verify` are wired live to `=` in `CalculatorReducer`. Dedicated keypad-driven coefficient/matrix/stat grid screens inside the LCD for Modes 4–9, A, and C remain scheduled for UI polish.
2. **Physical Device / Emulator Validation:** The instrumentation test APK (`app-debug-androidTest.apk`) compiled cleanly, and all JVM + property tests passed, but `connectedDebugAndroidTest` and visual screenshot comparison against the physical calculator photo were not executed in this run.
3. **Unverified Manual Details:** Certain secondary key legends in [KEYBOARD_MAPPING.md](KEYBOARD_MAPPING.md) and exact last-digit CODATA constant revisions remain tagged `UNVERIFIED` because no PDF rendering library or physical device was available locally.
4. **Release Signing:** Release APK (`app-release-unsigned.apk`) is unsigned because no local keystore was supplied; follow [RELEASE_SIGNING.md](RELEASE_SIGNING.md) to sign locally.
5. **Minor Deprecation Warning:** `CalculatorScreen.kt` uses `LocalClipboardManager` (Compose BOM `2025.05.00` warns to migrate to `LocalClipboard` in a future update).
