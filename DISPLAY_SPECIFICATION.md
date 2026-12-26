# Display Specification

## Reference Model

- Logical dot-matrix reference: **192 × 63 pixels**
- Background color: `#A6AD88` (powered-off dim: `#8E9475`)
- Foreground ink color: `#192019` (modulated by `CalculatorSettings.lcdContrast` in `0.25..1.0`)
- Subtle dot-matrix grid overlay drawn via Compose `Canvas`.

## Status Indicator Row

Left-to-right indicators rendered in the top 14 dp bar:
- `S`: SHIFT modifier active (inverted badge)
- `A`: ALPHA modifier active (inverted badge)
- `M`: Independent memory flagged non-zero
- `STO` / `RCL`: Pending store/recall target key
- `D` / `R` / `G`: Active angle unit (Degree / Radian / Gradian)
- `FIX` / `SCI`: Active rounding/scientific format badge
- `Math`: Natural textbook input format active (`MathI/*`)
- `i`: Complex mode active
- `INS`: Overwrite cursor mode active
- `◀` / `▶`: Horizontal expression cursor navigation available
- `▲` / `▼`: History or menu page scroll available
- Mode badge (`COMP`, `CMPLX`, `BASE`, `MAT`, `VCT`, `STAT`, `DIST`, `TABLE`, `EQN`, `INEQ`, `VERIF`, `RATIO`)

## Screen States (`ScreenOverlay`)

1. **Powered Off** (`PowerOff`): dim LCD with subtle `Calc580 OFF` watermark; wakes only on `ON`.
2. **Normal Expression Input** (`None`): mode/history header, editable expression token line with blinking cursor (`|` insert, `▌` overwrite), and result/status footer (`ExpressionViewportRenderer` seam for Phase 2 textbook math).
3. **Main Menu** (`ModeMenu`): 4 × 3 monochrome Canvas icon grid (`1`–`9`, `A`–`C`) with highlighted selection tile and localized header title.
4. **Setup Menu** (`SetupMenu`): 3-page numbered list (`1:`–`4:`) with sub-menu selection (Input/Output, Angle Unit, Number Format, Engineer Symbol, Fraction Result, Digit Separator, Decimal Mark, Language, Contrast, Haptic Feedback, Keypad Size).
5. **Option Menu** (`OptnMenu`): mode-specific context commands.
6. **Selection List** (`SelectionList`): numbered list for `RESET`, `CONST`, and `CONV`.
7. **Data Entry Grid** (`DataEntryGrid`): tabular viewport scaffold ready for Phase 3 Statistics, Matrix, Vector, and Table modes.
8. **Error Dialog** (`ErrorDialog`): localized EN/VI title, detail line, and recovery hints (`[AC] : Cancel`, `[◀][▶] : Goto`).
