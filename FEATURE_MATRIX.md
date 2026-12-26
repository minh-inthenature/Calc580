# Feature Matrix (Target: 521 Functions)

Status legend: `NOT_STARTED` | `IN_PROGRESS` | `IMPLEMENTED` | `TESTED` | `REFERENCE_VERIFIED` | `BLOCKED`.

| Area / Mode | Engine Status | Interactive Keypad UI Status | Notes |
| :--- | :--- | :--- | :--- |
| Physical Chassis & `CalculatorGeometry` (165.5×77.0 mm) | `TESTED` | `TESTED` | 7 viewports (standard & enlarged) |
| 50-Key Multi-Layer Keypad & EN/VI Accessibility | `TESTED` | `TESTED` | Some secondary legends flagged `UNVERIFIED` |
| 2D Natural Textbook Editor & `MathCanvasRenderer` | `TESTED` | `IMPLEMENTED` | Fractions, roots, powers, logs, `∫`, `d/dx`, `Σ`, `Π` |
| Exact Arithmetic (`Rational`, `Decimal`, `Radical`, `PiMultiple`) | `TESTED` | `TESTED` | `0.1+0.2=0.3`, `√8=2√2`, `1/2+1/3=5/6` |
| Calculate Mode (Trig/Inv/Hyp/Log/Comb/GCD/LCM/DMS/Pol/Rec) | `TESTED` | `TESTED` | Pratt parser matches `-2^2=-4`, `(-2)^2=4` |
| Numerical Calculus (`∫dx`, `d/dx`, `Σ`, `Π`, `CALC`, `SOLVE`) | `TESTED` | `IMPLEMENTED` | Adaptive Gauss-Kronrod, Richardson, Newton-Raphson |
| Memory (`Ans`, `PreAns`, `A`–`F`, `x`–`z`, `M+`/`M-`, `STO`/`RCL`) | `TESTED` | `TESTED` | `PreAns` clears leaving Calculate |
| History Replay & Result Formatting (`S⇔D`, `ENG`, `FIX`/`SCI`/`NORM`, `FACT`) | `TESTED` | `TESTED` | Non-mutating presentation rounding |
| Mode 2: Complex | `TESTED` | `IMPLEMENTED` | `ComplexEngine` complete; mode switcher active |
| Mode 3: Base-N (32-bit signed BIN/OCT/DEC/HEX + logic) | `TESTED` | `TESTED` | Live base switching (`x²`/`x^□`/`log□`/`ln`) |
| Mode 4: Matrix (up to 4×4, LU/pivoted det & inverse) | `TESTED` | `IN_PROGRESS` | `MatrixEngine` verified; full LCD matrix editor UI pending |
| Mode 5: Vector (2D/3D dot/cross/mag/unit/angle) | `TESTED` | `IN_PROGRESS` | `VectorEngine` verified; interactive Vct editor UI pending |
| Mode 6: Statistics (1/2-var + freq + 7 regressions) | `TESTED` | `IN_PROGRESS` | `StatisticsEngine` verified; interactive table UI pending |
| Mode 7: Distribution (Normal/Binomial/Poisson PD/CD/Inv) | `TESTED` | `IN_PROGRESS` | `DistributionEngine` verified; interactive prompt UI pending |
| Mode 8: Table (`f(x)`, `g(x)`, max 45/30 rows) | `TESTED` | `IN_PROGRESS` | `TableEngine` verified; interactive scrolling UI pending |
| Mode 9: Equation/Func (2–4 linear, deg 2–4 poly) | `TESTED` | `IN_PROGRESS` | `EquationEngine` verified; coefficient grid UI pending |
| Mode A: Inequality (deg 2–4 intervals) | `TESTED` | `IN_PROGRESS` | `InequalityEngine` verified; coefficient grid UI pending |
| Mode B: Verify (`=`, `≠`, `<`, `>`, `≤`, `≥`, chained) | `TESTED` | `TESTED` | Live evaluation wired into `CalculatorReducer` |
| Mode C: Ratio (`A:B=X:D`, `A:B=C:X`) | `TESTED` | `IN_PROGRESS` | `RatioEngine` verified; coefficient grid UI pending |
| Full 4-Page SETUP + Android UX Settings + DataStore | `TESTED` | `TESTED` | Long-press `Calc580` header for app settings |
| Release Build (R8, adaptive icon, unsigned APK + AAB) | `TESTED` | `TESTED` | See [RELEASE_SIGNING.md](RELEASE_SIGNING.md) |
