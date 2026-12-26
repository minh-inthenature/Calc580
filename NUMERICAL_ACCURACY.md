# Numerical Accuracy Specification

> **Phase 1 Notice:** No mathematical evaluation engine is implemented in Phase 1. This document specifies the target accuracy envelope for Phases 2–4.

## Target Reference Envelope (fx-580VN X Documentation — UNVERIFIED until Phase 2/4 tests)

- Internal calculation precision target: **15+ significant digits** (`BigDecimal` / extended precision for decimal/exact arithmetic where applicable; `Double` IEEE-754 checked against 10-digit display rounding).
- Exact representation priority: preserve rational fractions (`p/q`), surds, and symbolic multiples of `π` where exact simplification is deterministic before presentation rounding.
- Display precision target: **10-digit mantissa + 2-digit exponent** (`10^-99` to `10^99`).
- Presentation boundary rounding: `Norm 1`, `Norm 2`, `Fix (0–9)`, and `Sci (0–9)` applied only during output formatting, never mutating stored internal values.
- Numerical calculus & solvers (Phase 2/3): adaptive Simpson / Gauss-Kronrod quadrature for `∫dx`, centered difference for `d/dx`, damped Newton-Raphson for `SOLVE`, all cancellable via Kotlin Coroutines with timeout emission (`TimeOutError` / `CanNotSolveError`).

## Prohibited Approaches

- No JavaScript `eval`.
- No string-substitution math engine.
- No hardcoded calculation results or fake outputs.
- No remote/cloud calculation APIs.
