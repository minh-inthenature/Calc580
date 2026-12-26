# Development Status

| Phase | Scope | Status |
| :--- | :--- | :--- |
| **Phase 1** | Physical calculator UI, 50-key keyboard, LCD, D-pad, navigation, state machine, DataStore, responsive `CalculatorGeometry` | **TESTED** |
| **Phase 2** | Pure Kotlin math engine, exact `Rational`/`Decimal`/`Radical`/`PiMultiple`, Pratt parser, 2D `NaturalMathEditor`, `MathCanvasRenderer`, numerical calculus, memory & history, Calculate mode | **TESTED** |
| **Phase 3** | Complex, Base-N, Matrix (4×4), Vector (2D/3D), Statistics (1/2-var + 7 regressions), Distribution (7 functions), Table, Equation/Func (2–4 linear, deg 2–4 poly), Inequality (deg 2–4), Verify, Ratio, full SETUP | **TESTED** (core engines verified; dedicated interactive grid editors per mode pending UI wiring) |
| **Phase 4** | Audit, 1,070 automated tests (incl. 720 seeded property tests & 30 key-sequence replays), benchmarks, Android UX settings, adaptive icon, R8 release APK & AAB | **TESTED** (unsigned release artifacts built; physical-device verification pending) |
