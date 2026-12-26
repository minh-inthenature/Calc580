# Reference Tests

## Phase 1 Automated Test Inventory

| Test File | Module | Scope |
| :--- | :--- | :--- |
| `KeyboardLayoutTest.kt` | `:core` | 50 unique keys, row/column dimensions, 12 required SHIFT mappings, EN/VI accessibility labels |
| `ExpressionBufferTest.kt` | `:core` | Token insertion, cursor movement/clamping, backward deletion, overwrite (`INS`) mode, clear |
| `CalculatorReducerTest.kt` | `:core` | One-shot SHIFT/ALPHA, MENU D-pad & shortcuts (`1`–`9`, `A`–`C`), SETUP language & angle unit, PowerOff/ON, STO/RCL/M indicator, RESET SelectionList, honest Phase 1 `=` notice |
| `CalculatorGeometryTest.kt` | `:app` | Non-overflow & key-height invariants across `320×640`, `360×800`, `393×873`, `412×915`, `480×960`, `800×1280` tablet, `915×412` landscape (standard & enlarged keypad) |
| `CalculatorScreenUiTest.kt` | `:app` (androidTest) | Compose UI rendering, `SHIFT` -> `S` indicator, `SHIFT+MENU` -> `SetupMenu`, `AC` -> exit, `MENU` -> `ModeMenu` |

## Phase 2–4 Reference Test Plan (Pending)

- Exact fraction arithmetic & mixed/improper conversions from official fx-580VN X manual.
- Trigonometric, inverse trig, hyperbolic, log, power, and root identities in DEG/RAD/GRA.
- Numerical integration, differentiation, summation, and `SOLVE` edge cases.
- Complex, Base-N, Matrix, Vector, Statistics, Distribution, Table, Equation, Inequality, Verify, and Ratio mode reference vectors.
