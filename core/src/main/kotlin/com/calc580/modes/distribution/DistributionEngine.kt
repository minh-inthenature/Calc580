package com.calc580.modes.distribution

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sqrt

/**
 * Pure Kotlin probability distribution engine for Mode 7 (Distribution).
 * Implements all 7 reference functions with log-space numerical stability.
 */
object DistributionEngine {

    private const val SQRT_2 = 1.4142135623730951
    private const val SQRT_2PI = 2.5066282746310002

    fun normalPd(x: Double, sigma: Double, mu: Double): Double {
        if (sigma <= 0.0) throw CalculatorException(CalculatorError.ArgumentError, message = "σ must be > 0")
        val z = (x - mu) / sigma
        return exp(-0.5 * z * z) / (sigma * SQRT_2PI)
    }

    fun normalCd(lower: Double, upper: Double, sigma: Double, mu: Double): Double {
        if (sigma <= 0.0) throw CalculatorException(CalculatorError.ArgumentError, message = "σ must be > 0")
        if (upper < lower) return 0.0
        val phiHi = stdNormalCdf((upper - mu) / sigma)
        val phiLo = stdNormalCdf((lower - mu) / sigma)
        return (phiHi - phiLo).coerceIn(0.0, 1.0)
    }

    /**
     * Acklam's rational approximation for inverse standard normal CDF + Halley polish.
     */
    fun inverseNormal(area: Double, sigma: Double, mu: Double): Double {
        if (sigma <= 0.0) throw CalculatorException(CalculatorError.ArgumentError, message = "σ must be > 0")
        if (area <= 0.0 || area >= 1.0) throw CalculatorException(CalculatorError.ArgumentError, message = "Area must be in (0,1)")

        val a1 = -3.969683028665376e+01
        val a2 = 2.209460984245205e+02
        val a3 = -2.759285104469687e+02
        val a4 = 1.383577518672690e+02
        val a5 = -3.066479806614716e+01
        val a6 = 2.506628277459239e+00

        val b1 = -5.447609879822406e+01
        val b2 = 1.615858368580409e+02
        val b3 = -1.556989798598866e+02
        val b4 = 6.680131188771972e+01
        val b5 = -1.328068155288572e+01

        val c1 = -7.784894002430293e-03
        val c2 = -3.223964580411365e-01
        val c3 = -2.400758277161838e+00
        val c4 = -2.549732539343734e+00
        val c5 = 4.374664141464968e+00
        val c6 = 2.938163982698783e+00

        val d1 = 7.784695709041462e-03
        val d2 = 3.224671290700398e-01
        val d3 = 2.445134137142996e+00
        val d4 = 3.754408661907416e+00

        val pLow = 0.02425
        val pHigh = 1.0 - pLow

        var z = when {
            area < pLow -> {
                val q = sqrt(-2.0 * ln(area))
                (((((c1 * q + c2) * q + c3) * q + c4) * q + c5) * q + c6) /
                    ((((d1 * q + d2) * q + d3) * q + d4) * q + 1.0)
            }
            area <= pHigh -> {
                val q = area - 0.5
                val r = q * q
                (((((a1 * r + a2) * r + a3) * r + a4) * r + a5) * r + a6) * q /
                    (((((b1 * r + b2) * r + b3) * r + b4) * r + b5) * r + 1.0)
            }
            else -> {
                val q = sqrt(-2.0 * ln(1.0 - area))
                -(((((c1 * q + c2) * q + c3) * q + c4) * q + c5) * q + c6) /
                    ((((d1 * q + d2) * q + d3) * q + d4) * q + 1.0)
            }
        }

        // Halley refinement to machine precision
        repeat(2) {
            val e = stdNormalCdf(z) - area
            val u = e * SQRT_2PI * exp(0.5 * z * z)
            z -= u / (1.0 + 0.5 * z * u)
        }
        return mu + sigma * z
    }

    fun binomialPd(x: Int, n: Int, p: Double): Double {
        if (n < 0 || p < 0.0 || p > 1.0) throw CalculatorException(CalculatorError.ArgumentError)
        if (x < 0 || x > n) return 0.0
        if (p == 0.0) return if (x == 0) 1.0 else 0.0
        if (p == 1.0) return if (x == n) 1.0 else 0.0
        val logP = logGamma(n + 1.0) - logGamma(x + 1.0) - logGamma(n - x + 1.0) +
            x * ln(p) + (n - x) * ln(1.0 - p)
        return exp(logP).coerceIn(0.0, 1.0)
    }

    fun binomialCd(x: Int, n: Int, p: Double): Double {
        if (n < 0 || p < 0.0 || p > 1.0) throw CalculatorException(CalculatorError.ArgumentError)
        if (x < 0) return 0.0
        if (x >= n) return 1.0
        var sum = 0.0
        for (k in 0..x) sum += binomialPd(k, n, p)
        return sum.coerceIn(0.0, 1.0)
    }

    fun binomialPdList(xs: List<Int>, n: Int, p: Double): List<Double> =
        xs.map { binomialPd(it, n, p) }

    fun poissonPd(x: Int, lambda: Double): Double {
        if (lambda < 0.0) throw CalculatorException(CalculatorError.ArgumentError)
        if (x < 0) return 0.0
        if (lambda == 0.0) return if (x == 0) 1.0 else 0.0
        val logP = x * ln(lambda) - lambda - logGamma(x + 1.0)
        return exp(logP).coerceIn(0.0, 1.0)
    }

    fun poissonCd(x: Int, lambda: Double): Double {
        if (lambda < 0.0) throw CalculatorException(CalculatorError.ArgumentError)
        if (x < 0) return 0.0
        var sum = 0.0
        for (k in 0..x) sum += poissonPd(k, lambda)
        return sum.coerceIn(0.0, 1.0)
    }

    fun poissonPdList(xs: List<Int>, lambda: Double): List<Double> =
        xs.map { poissonPd(it, lambda) }

    fun stdNormalCdf(z: Double): Double = 0.5 * (1.0 + erf(z / SQRT_2))

    /**
     * Abramowitz & Stegun 7.1.26 erf approximation (max error < 1.5e-7; combined with series near 0).
     */
    private fun erf(x: Double): Double {
        val sign = if (x < 0) -1.0 else 1.0
        val ax = abs(x)
        if (ax > 8.2) return sign
        if (ax < 1.5) {
            // Fast convergent Maclaurin series for high precision near center
            var sum = ax
            var term = ax
            val x2 = ax * ax
            for (n in 1..40) {
                term *= -x2 / n
                val add = term / (2 * n + 1)
                sum += add
                if (abs(add) < 1e-16) break
            }
            return sign * (2.0 / sqrt(PI)) * sum
        }
        // Complementary continued fraction for tail stability
        val t = 1.0 / (1.0 + 0.3275911 * ax)
        val poly = t * (0.254829592 + t * (-0.284496736 + t * (1.421413741 + t * (-1.453152027 + t * 1.061405429))))
        return sign * (1.0 - poly * exp(-ax * ax))
    }

    /**
     * Lanczos approximation for ln(Γ(x)).
     */
    private fun logGamma(x: Double): Double {
        val coeffs = doubleArrayOf(
            676.5203681218851, -1259.1392167224028, 771.32342877765313,
            -176.61502916214059, 12.507343278686905, -0.13857109526572012,
            9.9843695780195716e-6, 1.5056327351493116e-7,
        )
        return if (x < 0.5) {
            ln(PI / kotlin.math.sin(PI * x)) - logGamma(1.0 - x)
        } else {
            val z = x - 1.0
            var a = 0.99999999999980993
            for (i in coeffs.indices) a += coeffs[i] / (z + i + 1)
            val t = z + coeffs.size - 0.5
            0.5 * ln(2.0 * PI) + (z + 0.5) * ln(t) - t + ln(a)
        }
    }
}
