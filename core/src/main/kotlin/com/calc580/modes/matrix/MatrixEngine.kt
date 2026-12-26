package com.calc580.modes.matrix

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber.MatrixValue
import kotlin.math.abs

/**
 * Pure Kotlin matrix engine (up to 4x4) using partial-pivoted Gaussian elimination.
 */
object MatrixEngine {

    const val MAX_DIM = 4
    private const val SINGULAR_EPS = 1e-12

    fun create(rows: Int, cols: Int, fill: Double = 0.0): MatrixValue {
        if (rows !in 1..MAX_DIM || cols !in 1..MAX_DIM) {
            throw CalculatorException(CalculatorError.DimensionError)
        }
        return MatrixValue(rows, cols, List(rows) { List(cols) { fill } })
    }

    fun identity(n: Int): MatrixValue {
        if (n !in 1..MAX_DIM) throw CalculatorException(CalculatorError.DimensionError)
        return MatrixValue(n, n, List(n) { r -> List(n) { c -> if (r == c) 1.0 else 0.0 } })
    }

    fun add(a: MatrixValue, b: MatrixValue): MatrixValue {
        if (a.rows != b.rows || a.cols != b.cols) throw CalculatorException(CalculatorError.DimensionError)
        return MatrixValue(a.rows, a.cols, List(a.rows) { r -> List(a.cols) { c -> a.data[r][c] + b.data[r][c] } })
    }

    fun sub(a: MatrixValue, b: MatrixValue): MatrixValue {
        if (a.rows != b.rows || a.cols != b.cols) throw CalculatorException(CalculatorError.DimensionError)
        return MatrixValue(a.rows, a.cols, List(a.rows) { r -> List(a.cols) { c -> a.data[r][c] - b.data[r][c] } })
    }

    fun scalarMul(k: Double, a: MatrixValue): MatrixValue =
        MatrixValue(a.rows, a.cols, a.data.map { row -> row.map { it * k } })

    fun mul(a: MatrixValue, b: MatrixValue): MatrixValue {
        if (a.cols != b.rows) throw CalculatorException(CalculatorError.DimensionError)
        val out = List(a.rows) { r ->
            List(b.cols) { c ->
                var sum = 0.0
                for (k in 0 until a.cols) sum += a.data[r][k] * b.data[k][c]
                if (abs(sum) < 1e-14) 0.0 else sum
            }
        }
        return MatrixValue(a.rows, b.cols, out)
    }

    fun transpose(a: MatrixValue): MatrixValue =
        MatrixValue(a.cols, a.rows, List(a.cols) { c -> List(a.rows) { r -> a.data[r][c] } })

    fun determinant(a: MatrixValue): Double {
        if (a.rows != a.cols) throw CalculatorException(CalculatorError.DimensionError)
        val n = a.rows
        val m = Array(n) { r -> a.data[r].toDoubleArray() }
        var det = 1.0

        for (col in 0 until n) {
            var pivot = col
            var maxVal = abs(m[col][col])
            for (r in col + 1 until n) {
                if (abs(m[r][col]) > maxVal) {
                    maxVal = abs(m[r][col])
                    pivot = r
                }
            }
            if (maxVal < SINGULAR_EPS) return 0.0
            if (pivot != col) {
                val tmp = m[col]
                m[col] = m[pivot]
                m[pivot] = tmp
                det = -det
            }
            val diag = m[col][col]
            det *= diag
            for (r in col + 1 until n) {
                val factor = m[r][col] / diag
                for (c in col until n) m[r][c] -= factor * m[col][c]
            }
        }
        return if (abs(det) < 1e-14) 0.0 else det
    }

    fun inverse(a: MatrixValue): MatrixValue {
        if (a.rows != a.cols) throw CalculatorException(CalculatorError.DimensionError)
        val n = a.rows
        val aug = Array(n) { r ->
            DoubleArray(2 * n) { c ->
                if (c < n) a.data[r][c] else if (c - n == r) 1.0 else 0.0
            }
        }

        for (col in 0 until n) {
            var pivot = col
            var maxVal = abs(aug[col][col])
            for (r in col + 1 until n) {
                if (abs(aug[r][col]) > maxVal) {
                    maxVal = abs(aug[r][col])
                    pivot = r
                }
            }
            if (maxVal < SINGULAR_EPS) {
                throw CalculatorException(CalculatorError.MathError, message = "Singular matrix")
            }
            if (pivot != col) {
                val tmp = aug[col]
                aug[col] = aug[pivot]
                aug[pivot] = tmp
            }
            val diag = aug[col][col]
            for (c in 0 until 2 * n) aug[col][c] /= diag
            for (r in 0 until n) {
                if (r != col) {
                    val factor = aug[r][col]
                    for (c in 0 until 2 * n) aug[r][c] -= factor * aug[col][c]
                }
            }
        }
        return MatrixValue(
            n,
            n,
            List(n) { r -> List(n) { c -> aug[r][c + n].let { if (abs(it) < 1e-14) 0.0 else it } } },
        )
    }

    fun powInt(a: MatrixValue, exp: Int): MatrixValue {
        if (a.rows != a.cols) throw CalculatorException(CalculatorError.DimensionError)
        if (exp == 0) return identity(a.rows)
        if (exp < 0) return powInt(inverse(a), -exp)
        var result = identity(a.rows)
        var base = a
        var e = exp
        while (e > 0) {
            if (e and 1 == 1) result = mul(result, base)
            e = e shr 1
            if (e > 0) base = mul(base, base)
        }
        return result
    }

    fun trace(a: MatrixValue): Double {
        if (a.rows != a.cols) throw CalculatorException(CalculatorError.DimensionError)
        return (0 until a.rows).sumOf { a.data[it][it] }
    }
}
