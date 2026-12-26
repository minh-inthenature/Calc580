# Architecture

## Module Separation

```text
:core   (Pure Kotlin JVM library — zero Android imports)
├── com.calc580.core.settings      CalculatorSettings & enums
├── com.calc580.core.errors        CalculatorError taxonomy (EN/VI)
├── com.calc580.core.memory        MemorySlot & MemoryState (Phase 1 flags)
├── com.calc580.core.state         CalculatorState, ScreenOverlay, DisplayIndicators, CalculatorAction
├── com.calc580.core.math          Phase 2 contracts
├── com.calc580.core.parser        Phase 2 contracts
├── com.calc580.core.expression    Phase 2 contracts
├── com.calc580.core.numerical     Phase 2/3 contracts
├── com.calc580.core.formatting    Phase 2 contracts
├── com.calc580.calculator.keyboard KeyModels & Fx580KeyboardLayout (50 keys)
├── com.calc580.calculator.editor   ExpressionBuffer (immutable token buffer)
├── com.calc580.calculator.navigation CalculatorReducer (pure deterministic state machine)
└── com.calc580.modes.*            12 mode subpackages & ModeDescriptor definitions

:app    (Native Android + Jetpack Compose UI)
├── com.calc580.app.data           SettingsRepository (Preferences DataStore)
├── com.calc580.app.ui.theme       Calc580Colors & Calc580Theme
├── com.calc580.app.ui.calculator  CalculatorGeometry, CalculatorViewModel, CalculatorScreen
├── com.calc580.app.ui.components  CalculatorChassis, LcdDisplay, DirectionalPad, CalculatorKey
└── com.calc580.app.ui.settings    SettingsSheet (auxiliary long-press header modal)
```

## Unidirectional Data Flow

1. User taps or holds a `CalculatorKey` or `DirectionalPad` sector.
2. UI triggers `haptic` feedback (if enabled) and sends `KeyId` to `CalculatorViewModel.onKeyPressed`.
3. `CalculatorViewModel` calls the pure `CalculatorReducer.reduce(currentState, CalculatorAction.KeyPressed(keyId))`.
4. Resulting immutable `CalculatorState` is emitted via `StateFlow<CalculatorState>`.
5. If `CalculatorSettings` changed, `SettingsRepository` persists asynchronously via DataStore.
6. `LcdDisplay`, `CalculatorChassis`, and `CalculatorKey` recompose declaratively.

## Rendering Seams for Phase 2+

- `ExpressionViewportRenderer` inside `LcdDisplay.kt` isolates expression/result drawing so Phase 2 can replace plain token text with structured 2D mathematical textbook rendering without changing chassis or keypad code.
- `ScreenOverlay.DataEntryGrid` is already defined and rendered for Phase 3 Statistics, Matrix, Vector, and Table modes.
- Core math evaluation contracts live under `core/math`, `core/parser`, `core/expression`, `core/numerical`, and `core/formatting` to remain Android-independent and cancellable via Coroutines.
