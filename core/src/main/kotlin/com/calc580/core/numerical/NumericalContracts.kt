package com.calc580.core.numerical

/**
 * Phase 2/3 boundary: numerical calculus, SOLVE, polynomial & linear system solvers.
 * Long-running operations must accept coroutine cancellation.
 */
interface NumericalSolver {
    val isImplementedInCurrentPhase: Boolean get() = false
}
