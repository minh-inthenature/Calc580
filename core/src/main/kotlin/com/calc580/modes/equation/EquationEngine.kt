package com.calc580.modes.equation

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber.ComplexValue
import com.calc580.modes.complex.ComplexEngine
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.PI
import kotlin.math.sqrt

sealed interface LinearSystemResult {
    data class Unique(val values: List<Double>) : LinearSystemResult
    data object NoSolution : LinearSystemResult
    data object InfiniteSolutions : LinearSystemResult
}

data class QuadraticExtrema(
    val xVertex: Double,
    val yVertex: Double,
    val isMinimum: Boolean,
)

data class PolynomialSolution(
    val roots: List<ComplexValue>,
    val extrema: QuadraticExtrema? = null,
    val maxResidual: Double = 0.0,
)

/**
 * Pure Kotlin equation solver for Mode 9 (Equation/Func):
 * - Simultaneous linear systems (2, 3, 4 unknowns)
 * - Polynomial equations (degree 2, 3, 4) with real & complex roots + residual verification.
 */
object EquationEngine {

    private const val EPS = 1e-11

    fun solveLinear(coefficients: Array<DoubleArray>, constants: DoubleArray): LinearSystemResult {
        val n = coefficients.size
        if (n !in 2..4 || constants.size != n || coefficients.any { it.size != n }) {
            throw CalculatorException(CalculatorError.DimensionError)
        }
        val aug = Array(n) { r -> DoubleArray(n + 1) { c -> if (c < n) coefficients[r][c] else constants[r] } }

        var rank = 0
        for (col in 0 until n) {
            var pivot = -1
            var maxVal = EPS
            for (r in rank until n) {
                val v = abs(aug[r][col])
                if (v > maxVal) {
                    maxVal = v
                    pivot = r
                }
            }
            if (pivot == -1) continue
            val tmp = aug[rank]; aug[rank] = aug[pivot]; aug[pivot] = tmp
            val diag = aug[rank][col]
            for (c in col..n) aug[rank][c] /= diag
            for (r in 0 until n) {
                if (r != rank) {
                    val f = aug[r][col]
                    for (c in col..n) aug[r][c] -= f * aug[rank][c]
                }
            }
            rank++
        }

        // Check consistency for zero-coefficient rows
        for (r in rank until n) {
            if (abs(aug[r][n]) > 1e-9) return LinearSystemResult.NoSolution
        }
        if (rank < n) return LinearSystemResult.InfiniteSolutions
        return LinearSystemResult.Unique(List(n) { r -> if (abs(aug[r][n]) < 1e-13) 0.0 else aug[r][n] })
    }

    /**
     * Solves a*x^2 + b*x + c = 0 (with vertex extrema).
     */
    fun solveQuadratic(a: Double, b: Double, c: Double, includeComplex: Boolean = true): PolynomialSolution {
        if (abs(a) < EPS) {
            if (abs(b) < EPS) throw CalculatorException(CalculatorError.MathError)
            val root = -c / b
            return PolynomialSolution(listOf(ComplexValue(root, 0.0)), maxResidual = abs(b * root + c))
        }
        val disc = b * b - 4.0 * a * c
        val vertexX = -b / (2.0 * a)
        val vertexY = a * vertexX * vertexX + b * vertexX + c
        val extrema = QuadraticExtrema(vertexX, vertexY, isMinimum = a > 0.0)

        val roots = when {
            abs(disc) < 1e-12 * maxOf(1.0, b * b) -> listOf(ComplexValue(vertexX, 0.0))
            disc > 0.0 -> {
                val sd = sqrt(disc)
                val r1 = (-b + sd) / (2.0 * a)
                val r2 = (-b - sd) / (2.0 * a)
                listOf(r1, r2).sortedDescending().map { ComplexValue(if (abs(it) < 1e-13) 0.0 else it, 0.0) }
            }
            includeComplex -> {
                val imag = sqrt(-disc) / (2.0 * abs(a))
                listOf(ComplexValue(vertexX, imag), ComplexValue(vertexX, -imag))
            }
            else -> emptyList()
        }
        val coeffs = doubleArrayOf(a, b, c)
        val res = roots.maxOfOrNull { ComplexEngine.magnitude(evalPoly(coeffs, it)) } ?: 0.0
        return PolynomialSolution(roots, extrema = extrema, maxResidual = res)
    }

    /**
     * Solves a*x^3 + b*x^2 + c*x + d = 0 using depressed cubic (Cardano / Viète trig).
     */
    fun solveCubic(a: Double, b: Double, c: Double, d: Double, includeComplex: Boolean = true): PolynomialSolution {
        if (abs(a) < EPS) return solveQuadratic(b, c, d, includeComplex)
        val p = (3.0 * a * c - b * b) / (3.0 * a * a)
        val q = (2.0 * b * b * b - 9.0 * a * b * c + 27.0 * a * a * d) / (27.0 * a * a * a)
        val shift = -b / (3.0 * a)
        val disc = (q * q) / 4.0 + (p * p * p) / 27.0

        val rawRoots = when {
            abs(disc) < 1e-13 -> {
                val u = cbrt(-q / 2.0)
                listOf(
                    ComplexValue(2.0 * u + shift, 0.0),
                    ComplexValue(-u + shift, 0.0),
                )
            }
            disc > 0.0 -> {
                val sd = sqrt(disc)
                val u = cbrt(-q / 2.0 + sd)
                val v = cbrt(-q / 2.0 - sd)
                val r1 = u + v + shift
                if (includeComplex) {
                    val re = -0.5 * (u + v) + shift
                    val im = 0.5 * sqrt(3.0) * (u - v)
                    listOf(ComplexValue(r1, 0.0), ComplexValue(re, im), ComplexValue(re, -im))
                } else {
                    listOf(ComplexValue(r1, 0.0))
                }
            }
            else -> {
                val r = 2.0 * sqrt(-p / 3.0)
                val phi = acos(((3.0 * q) / (2.0 * p) * sqrt(-3.0 / p)).coerceIn(-1.0, 1.0))
                (0..2).map { k ->
                    val valK = r * cos((phi - 2.0 * PI * k) / 3.0) + shift
                    ComplexValue(if (abs(valK) < 1e-13) 0.0 else valK, 0.0)
                }.sortedByDescending { it.real }
            }
        }
        val coeffs = doubleArrayOf(a, b, c, d)
        val maxRes = rawRoots.maxOfOrNull { ComplexEngine.magnitude(evalPoly(coeffs, it)) } ?: 0.0
        return PolynomialSolution(rawRoots, maxResidual = maxRes)
    }

    /**
     * Solves a*x^4 + b*x^3 + c*x^2 + d*x + e = 0 using Aberth-Ehrlich simultaneous iteration.
     */
    fun solveQuartic(
        a: Double,
        b: Double,
        c: Double,
        d: Double,
        e: Double,
        includeComplex: Boolean = true,
    ): PolynomialSolution {
        if (abs(a) < EPS) return solveCubic(b, c, d, e, includeComplex)
        val coeffs = doubleArrayOf(a, b, c, d, e)
        val norm = doubleArrayOf(1.0, b / a, c / a, d / a, e / a)
        // Cauchy bound radius
        val radius = 1.0 + (1..4).maxOf { abs(norm[it]) }
        val roots = Array(4) { k ->
            val ang = 2.0 * PI * k / 4.0 + 0.37
            ComplexValue(radius * cos(ang), radius * kotlin.math.sin(ang))
        }

        repeat(200) {
            var maxStep = 0.0
            for (k in 0 until 4) {
                val z = roots[k]
                val pz = evalPoly(norm, z)
                if (ComplexEngine.magnitude(pz) < 1e-14) continue
                val dpz = evalPolyDeriv(norm, z)
                if (ComplexEngine.magnitude(dpz) < 1e-14) continue
                val ratio = ComplexEngine.div(pz, dpz)
                var sum = ComplexValue(0.0, 0.0)
                for (j in 0 until 4) {
                    if (j != k) {
                        val diff = ComplexEngine.sub(z, roots[j])
                        if (ComplexEngine.magnitude(diff) > 1e-14) {
                            sum = ComplexEngine.add(sum, ComplexEngine.div(ComplexValue(1.0, 0.0), diff))
                        }
                    }
                }
                val denom = ComplexEngine.sub(ComplexValue(1.0, 0.0), ComplexEngine.mul(ratio, sum))
                val step = if (ComplexEngine.magnitude(denom) > 1e-14) ComplexEngine.div(ratio, denom) else ratio
                roots[k] = ComplexEngine.sub(z, step)
                maxStep = maxOf(maxStep, ComplexEngine.magnitude(step))
            }
            if (maxStep < 1e-13) return@repeat
        }

        val cleaned = roots.map { r ->
            ComplexValue(
                if (abs(r.real) < 1e-10) 0.0 else r.real,
                if (abs(r.imag) < 1e-9) 0.0 else r.imag,
            )
        }.let { list ->
            if (includeComplex) list else list.filter { abs(it.imag) < 1e-9 }
        }.sortedWith(compareByDescending<ComplexValue> { abs(it.imag) < 1e-9 }.thenByDescending { it.real })

        val maxRes = cleaned.maxOfOrNull { ComplexEngine.magnitude(evalPoly(coeffs, it)) } ?: 0.0
        return PolynomialSolution(cleaned, maxResidual = maxRes)
    }

    fun evalPoly(coeffs: DoubleArray, z: ComplexValue): ComplexValue {
        var acc = ComplexValue(0.0, 0.0)
        for (coeff in coeffs) {
            acc = ComplexEngine.add(ComplexEngine.mul(acc, z), ComplexValue(coeff, 0.0))
        }
        return acc
    }

    private fun evalPolyDeriv(coeffs: DoubleArray, z: ComplexValue): ComplexValue {
        val deg = coeffs.size - 1
        var acc = ComplexValue(0.0, 0.0)
        for (i in 0 until deg) {
            acc = ComplexEngine.add(ComplexEngine.mul(acc, z), ComplexValue(coeffs[i] * (deg - i), 0.0))
        }
        return acc
    }
}
