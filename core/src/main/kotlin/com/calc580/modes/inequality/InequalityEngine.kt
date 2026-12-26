package com.calc580.modes.inequality

import com.calc580.modes.equation.EquationEngine
import kotlin.math.abs

enum class InequalityOperator(val symbol: String) {
    GT(">"),
    LT("<"),
    GE("≥"),
    LE("≤"),
}

data class RealInterval(
    val lower: Double?, // null means -∞
    val upper: Double?, // null means +∞
    val lowerInclusive: Boolean,
    val upperInclusive: Boolean,
) {
    fun format(): String = when {
        lower == null && upper == null -> "All Real Numbers"
        lower == null -> "x ${if (upperInclusive) "≤" else "<"} ${fmt(upper!!)}"
        upper == null -> "${fmt(lower)} ${if (lowerInclusive) "≤" else "<"} x"
        abs(lower - upper) < 1e-9 && lowerInclusive && upperInclusive -> "x = ${fmt(lower)}"
        else -> "${fmt(lower)} ${if (lowerInclusive) "≤" else "<"} x ${if (upperInclusive) "≤" else "<"} ${fmt(upper)}"
    }

    private fun fmt(v: Double): String {
        val clean = if (abs(v) < 1e-12) 0.0 else v
        val rounded = Math.round(clean)
        return if (abs(clean - rounded) < 1e-9) rounded.toString() else String.format("%.4g", clean)
    }
}

sealed interface InequalitySolution {
    data object NoSolution : InequalitySolution
    data object AllReals : InequalitySolution
    data class Intervals(val list: List<RealInterval>) : InequalitySolution {
        fun format(): String = list.joinToString(" , ") { it.format() }
    }
}

/**
 * Pure Kotlin polynomial inequality solver for Mode A (Inequality), degrees 2, 3, 4.
 */
object InequalityEngine {

    fun solve(coefficients: DoubleArray, operator: InequalityOperator): InequalitySolution {
        val polySol = when (coefficients.size) {
            3 -> EquationEngine.solveQuadratic(coefficients[0], coefficients[1], coefficients[2], includeComplex = false)
            4 -> EquationEngine.solveCubic(coefficients[0], coefficients[1], coefficients[2], coefficients[3], includeComplex = false)
            5 -> EquationEngine.solveQuartic(coefficients[0], coefficients[1], coefficients[2], coefficients[3], coefficients[4], includeComplex = false)
            else -> throw IllegalArgumentException("Degree must be 2..4")
        }

        // Deduplicate sorted real roots
        val sortedRoots = polySol.roots
            .filter { abs(it.imag) < 1e-8 }
            .map { if (abs(it.real) < 1e-10) 0.0 else it.real }
            .sorted()
            .fold(mutableListOf<Double>()) { acc, r ->
                if (acc.isEmpty() || abs(r - acc.last()) > 1e-7) acc.add(r)
                acc
            }

        fun eval(x: Double): Double =
            coefficients.fold(0.0) { acc, c -> acc * x + c }

        fun satisfies(v: Double): Boolean = when (operator) {
            InequalityOperator.GT -> v > 1e-11
            InequalityOperator.LT -> v < -1e-11
            InequalityOperator.GE -> v >= -1e-11
            InequalityOperator.LE -> v <= 1e-11
        }
        val inclusive = operator == InequalityOperator.GE || operator == InequalityOperator.LE

        // Test open intervals between roots
        val boundaries = listOf<Double?>(null) + sortedRoots + listOf<Double?>(null)
        val rawIntervals = mutableListOf<RealInterval>()
        for (i in 0 until boundaries.lastIndex) {
            val lo = boundaries[i]
            val hi = boundaries[i + 1]
            val sample = when {
                lo == null && hi == null -> 0.0
                lo == null -> hi!! - 1.0
                hi == null -> lo + 1.0
                else -> 0.5 * (lo + hi)
            }
            if (satisfies(eval(sample))) {
                rawIntervals.add(RealInterval(lo, hi, inclusive && lo != null, inclusive && hi != null))
            }
        }

        // Include isolated roots when operator is >= or <=
        if (inclusive) {
            sortedRoots.forEach { r ->
                val alreadyCovered = rawIntervals.any { iv ->
                    (iv.lower != null && abs(iv.lower - r) < 1e-9) ||
                        (iv.upper != null && abs(iv.upper - r) < 1e-9)
                }
                if (!alreadyCovered) {
                    rawIntervals.add(RealInterval(r, r, true, true))
                }
            }
        }

        // Merge adjacent intervals sharing an inclusive boundary
        val sortedIv = rawIntervals.sortedBy { it.lower ?: Double.NEGATIVE_INFINITY }
        val merged = mutableListOf<RealInterval>()
        for (iv in sortedIv) {
            val prev = merged.lastOrNull()
            if (prev != null && prev.upper != null && iv.lower != null &&
                abs(prev.upper - iv.lower) < 1e-7 && (prev.upperInclusive || iv.lowerInclusive)
            ) {
                merged[merged.lastIndex] = RealInterval(prev.lower, iv.upper, prev.lowerInclusive, iv.upperInclusive)
            } else {
                merged.add(iv)
            }
        }

        return when {
            merged.isEmpty() -> InequalitySolution.NoSolution
            merged.size == 1 && merged[0].lower == null && merged[0].upper == null -> InequalitySolution.AllReals
            else -> InequalitySolution.Intervals(merged)
        }
    }
}
