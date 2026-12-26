package com.calc580.core.math

/**
 * Phase 2 boundary: exact & floating-point mathematical value hierarchy.
 * No evaluation logic is implemented in Phase 1.
 */
interface MathValue

/**
 * Phase 2 boundary: offline JVM evaluator contract.
 * Implementations must be deterministic, cancellable, and Android-independent.
 */
interface MathEvaluator {
    val isImplementedInCurrentPhase: Boolean get() = false
}
