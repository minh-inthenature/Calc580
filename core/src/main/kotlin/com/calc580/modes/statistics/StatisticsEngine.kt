package com.calc580.modes.statistics

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

data class OneVarRow(val x: Double, val freq: Double = 1.0)
data class TwoVarRow(val x: Double, val y: Double, val freq: Double = 1.0)

data class OneVarStats(
    val n: Double,
    val sumX: Double,
    val sumX2: Double,
    val meanX: Double,
    val popVarX: Double,
    val popStdX: Double,
    val sampleVarX: Double,
    val sampleStdX: Double,
    val minX: Double,
    val q1: Double,
    val median: Double,
    val q3: Double,
    val maxX: Double,
)

data class TwoVarStats(
    val n: Double,
    val sumX: Double,
    val sumX2: Double,
    val meanX: Double,
    val popStdX: Double,
    val sampleStdX: Double,
    val sumY: Double,
    val sumY2: Double,
    val meanY: Double,
    val popStdY: Double,
    val sampleStdY: Double,
    val sumXY: Double,
    val covariancePop: Double,
    val covarianceSample: Double,
    val correlation: Double,
    val minX: Double,
    val maxX: Double,
    val minY: Double,
    val maxY: Double,
)

enum class RegressionType {
    LINEAR,       // y = a + b*x
    QUADRATIC,    // y = a + b*x + c*x^2
    LOGARITHMIC,  // y = a + b*ln(x)
    E_EXP,        // y = a * e^(b*x)
    AB_EXP,       // y = a * b^x
    POWER,        // y = a * x^b
    INVERSE,      // y = a + b/x
}

data class RegressionResult(
    val type: RegressionType,
    val a: Double,
    val b: Double,
    val c: Double? = null,
    val r: Double? = null,
) {
    fun predictY(x: Double): Double = when (type) {
        RegressionType.LINEAR -> a + b * x
        RegressionType.QUADRATIC -> a + b * x + (c ?: 0.0) * x * x
        RegressionType.LOGARITHMIC -> {
            if (x <= 0.0) throw CalculatorException(CalculatorError.MathError)
            a + b * ln(x)
        }
        RegressionType.E_EXP -> a * exp(b * x)
        RegressionType.AB_EXP -> a * b.pow(x)
        RegressionType.POWER -> {
            if (x <= 0.0) throw CalculatorException(CalculatorError.MathError)
            a * x.pow(b)
        }
        RegressionType.INVERSE -> {
            if (x == 0.0) throw CalculatorException(CalculatorError.MathError)
            a + b / x
        }
    }

    fun predictX(y: Double): Double = when (type) {
        RegressionType.LINEAR -> {
            if (abs(b) < 1e-15) throw CalculatorException(CalculatorError.MathError)
            (y - a) / b
        }
        RegressionType.LOGARITHMIC -> exp((y - a) / b)
        RegressionType.E_EXP -> {
            if (y / a <= 0.0) throw CalculatorException(CalculatorError.MathError)
            ln(y / a) / b
        }
        RegressionType.AB_EXP -> {
            if (y / a <= 0.0 || b <= 0.0 || b == 1.0) throw CalculatorException(CalculatorError.MathError)
            ln(y / a) / ln(b)
        }
        RegressionType.POWER -> {
            if (y / a <= 0.0) throw CalculatorException(CalculatorError.MathError)
            (y / a).pow(1.0 / b)
        }
        RegressionType.INVERSE -> {
            if (abs(y - a) < 1e-15) throw CalculatorException(CalculatorError.MathError)
            b / (y - a)
        }
        RegressionType.QUADRATIC -> throw CalculatorException(CalculatorError.ArgumentError, message = "Use quadratic roots for x̂")
    }
}

/**
 * Pure Kotlin statistics & regression engine for Mode 6 (Statistics).
 */
object StatisticsEngine {

    const val MAX_ROWS_1VAR = 160
    const val MAX_ROWS_2VAR = 80

    fun computeOneVar(rows: List<OneVarRow>): OneVarStats {
        if (rows.isEmpty()) throw CalculatorException(CalculatorError.InsufficientDataError)
        if (rows.size > MAX_ROWS_1VAR) throw CalculatorException(CalculatorError.MemoryFullError)
        rows.forEach { if (it.freq < 0.0) throw CalculatorException(CalculatorError.ArgumentError) }

        val n = rows.sumOf { it.freq }
        if (n <= 0.0) throw CalculatorException(CalculatorError.InsufficientDataError)

        val sumX = rows.sumOf { it.x * it.freq }
        val sumX2 = rows.sumOf { it.x * it.x * it.freq }
        val meanX = sumX / n
        val ss = rows.sumOf { it.freq * (it.x - meanX) * (it.x - meanX) }
        val popVar = ss / n
        val sampleVar = if (n > 1.0) ss / (n - 1.0) else Double.NaN

        val sorted = rows.filter { it.freq > 0.0 }.sortedBy { it.x }
        val expanded = mutableListOf<Double>()
        // If all integer frequencies and total <= 5000, use exact discrete Casio quartile rule
        val allInt = sorted.all { abs(it.freq - Math.round(it.freq)) < 1e-12 } && n <= 5000.0
        val minX = sorted.first().x
        val maxX = sorted.last().x
        val (q1, med, q3) = if (allInt) {
            sorted.forEach { row -> repeat(Math.round(row.freq).toInt()) { expanded.add(row.x) } }
            val count = expanded.size
            val m = medianOf(expanded)
            val lower = expanded.subList(0, count / 2)
            val upper = expanded.subList((count + 1) / 2, count)
            Triple(
                if (lower.isEmpty()) minX else medianOf(lower),
                m,
                if (upper.isEmpty()) maxX else medianOf(upper),
            )
        } else {
            Triple(
                weightedQuantile(sorted, n, 0.25),
                weightedQuantile(sorted, n, 0.50),
                weightedQuantile(sorted, n, 0.75),
            )
        }

        return OneVarStats(
            n = n,
            sumX = sumX,
            sumX2 = sumX2,
            meanX = meanX,
            popVarX = popVar,
            popStdX = sqrt(maxOf(0.0, popVar)),
            sampleVarX = sampleVar,
            sampleStdX = if (sampleVar.isNaN()) Double.NaN else sqrt(maxOf(0.0, sampleVar)),
            minX = minX,
            q1 = q1,
            median = med,
            q3 = q3,
            maxX = maxX,
        )
    }

    private fun medianOf(sorted: List<Double>): Double {
        val n = sorted.size
        return if (n % 2 == 1) sorted[n / 2] else 0.5 * (sorted[n / 2 - 1] + sorted[n / 2])
    }

    private fun weightedQuantile(sorted: List<OneVarRow>, total: Double, q: Double): Double {
        val target = total * q
        var cum = 0.0
        for (row in sorted) {
            cum += row.freq
            if (cum >= target) return row.x
        }
        return sorted.last().x
    }

    fun computeTwoVar(rows: List<TwoVarRow>): TwoVarStats {
        if (rows.isEmpty()) throw CalculatorException(CalculatorError.InsufficientDataError)
        if (rows.size > MAX_ROWS_2VAR) throw CalculatorException(CalculatorError.MemoryFullError)
        val n = rows.sumOf { it.freq }
        if (n <= 0.0) throw CalculatorException(CalculatorError.InsufficientDataError)

        val sumX = rows.sumOf { it.x * it.freq }
        val sumX2 = rows.sumOf { it.x * it.x * it.freq }
        val meanX = sumX / n
        val ssX = rows.sumOf { it.freq * (it.x - meanX) * (it.x - meanX) }

        val sumY = rows.sumOf { it.y * it.freq }
        val sumY2 = rows.sumOf { it.y * it.y * it.freq }
        val meanY = sumY / n
        val ssY = rows.sumOf { it.freq * (it.y - meanY) * (it.y - meanY) }

        val sumXY = rows.sumOf { it.x * it.y * it.freq }
        val sXY = rows.sumOf { it.freq * (it.x - meanX) * (it.y - meanY) }

        val r = if (ssX <= 0.0 || ssY <= 0.0) 0.0 else (sXY / sqrt(ssX * ssY)).coerceIn(-1.0, 1.0)

        return TwoVarStats(
            n = n,
            sumX = sumX,
            sumX2 = sumX2,
            meanX = meanX,
            popStdX = sqrt(maxOf(0.0, ssX / n)),
            sampleStdX = if (n > 1.0) sqrt(maxOf(0.0, ssX / (n - 1.0))) else Double.NaN,
            sumY = sumY,
            sumY2 = sumY2,
            meanY = meanY,
            popStdY = sqrt(maxOf(0.0, ssY / n)),
            sampleStdY = if (n > 1.0) sqrt(maxOf(0.0, ssY / (n - 1.0))) else Double.NaN,
            sumXY = sumXY,
            covariancePop = sXY / n,
            covarianceSample = if (n > 1.0) sXY / (n - 1.0) else Double.NaN,
            correlation = r,
            minX = rows.minOf { it.x },
            maxX = rows.maxOf { it.x },
            minY = rows.minOf { it.y },
            maxY = rows.maxOf { it.y },
        )
    }

    fun regression(rows: List<TwoVarRow>, type: RegressionType): RegressionResult {
        if (rows.size < 2) throw CalculatorException(CalculatorError.InsufficientDataError)
        return when (type) {
            RegressionType.LINEAR -> linearFit(rows, type)
            RegressionType.LOGARITHMIC -> {
                val t = rows.map {
                    if (it.x <= 0.0) throw CalculatorException(CalculatorError.MathError)
                    TwoVarRow(ln(it.x), it.y, it.freq)
                }
                linearFit(t, type)
            }
            RegressionType.E_EXP -> {
                val t = rows.map {
                    if (it.y <= 0.0) throw CalculatorException(CalculatorError.MathError)
                    TwoVarRow(it.x, ln(it.y), it.freq)
                }
                val lin = linearFit(t, type)
                RegressionResult(type, a = exp(lin.a), b = lin.b, r = lin.r)
            }
            RegressionType.AB_EXP -> {
                val t = rows.map {
                    if (it.y <= 0.0) throw CalculatorException(CalculatorError.MathError)
                    TwoVarRow(it.x, ln(it.y), it.freq)
                }
                val lin = linearFit(t, type)
                RegressionResult(type, a = exp(lin.a), b = exp(lin.b), r = lin.r)
            }
            RegressionType.POWER -> {
                val t = rows.map {
                    if (it.x <= 0.0 || it.y <= 0.0) throw CalculatorException(CalculatorError.MathError)
                    TwoVarRow(ln(it.x), ln(it.y), it.freq)
                }
                val lin = linearFit(t, type)
                RegressionResult(type, a = exp(lin.a), b = lin.b, r = lin.r)
            }
            RegressionType.INVERSE -> {
                val t = rows.map {
                    if (it.x == 0.0) throw CalculatorException(CalculatorError.MathError)
                    TwoVarRow(1.0 / it.x, it.y, it.freq)
                }
                linearFit(t, type)
            }
            RegressionType.QUADRATIC -> quadraticFit(rows)
        }
    }

    private fun linearFit(rows: List<TwoVarRow>, type: RegressionType): RegressionResult {
        val stats = computeTwoVar(rows)
        val denom = stats.n * stats.sumX2 - stats.sumX * stats.sumX
        if (abs(denom) < 1e-15) throw CalculatorException(CalculatorError.MathError)
        val b = (stats.n * stats.sumXY - stats.sumX * stats.sumY) / denom
        val a = (stats.sumY - b * stats.sumX) / stats.n
        return RegressionResult(type = type, a = a, b = b, r = stats.correlation)
    }

    private fun quadraticFit(rows: List<TwoVarRow>): RegressionResult {
        if (rows.size < 3) throw CalculatorException(CalculatorError.InsufficientDataError)
        val n = rows.sumOf { it.freq }
        val sx = rows.sumOf { it.freq * it.x }
        val sx2 = rows.sumOf { it.freq * it.x.pow(2) }
        val sx3 = rows.sumOf { it.freq * it.x.pow(3) }
        val sx4 = rows.sumOf { it.freq * it.x.pow(4) }
        val sy = rows.sumOf { it.freq * it.y }
        val sxy = rows.sumOf { it.freq * it.x * it.y }
        val sx2y = rows.sumOf { it.freq * it.x.pow(2) * it.y }

        val mat = arrayOf(
            doubleArrayOf(n, sx, sx2, sy),
            doubleArrayOf(sx, sx2, sx3, sxy),
            doubleArrayOf(sx2, sx3, sx4, sx2y),
        )
        // Partial-pivoted Gaussian elimination 3x3
        for (col in 0 until 3) {
            var pivot = col
            for (r in col + 1 until 3) {
                if (abs(mat[r][col]) > abs(mat[pivot][col])) pivot = r
            }
            if (abs(mat[pivot][col]) < 1e-15) throw CalculatorException(CalculatorError.MathError)
            val tmp = mat[col]; mat[col] = mat[pivot]; mat[pivot] = tmp
            for (r in col + 1 until 3) {
                val f = mat[r][col] / mat[col][col]
                for (c in col until 4) mat[r][c] -= f * mat[col][c]
            }
        }
        val sol = DoubleArray(3)
        for (r in 2 downTo 0) {
            var s = mat[r][3]
            for (c in r + 1 until 3) s -= mat[r][c] * sol[c]
            sol[r] = s / mat[r][r]
        }
        return RegressionResult(RegressionType.QUADRATIC, a = sol[0], b = sol[1], c = sol[2])
    }
}
