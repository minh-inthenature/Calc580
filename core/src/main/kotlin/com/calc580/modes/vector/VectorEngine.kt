package com.calc580.modes.vector

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.ExactArithmetic
import com.calc580.core.math.MathNumber.VectorValue
import com.calc580.core.settings.AngleUnit
import kotlin.math.acos
import kotlin.math.sqrt

/**
 * Pure Kotlin 2D/3D vector engine for Mode 5 (Vector).
 */
object VectorEngine {

    fun create(vararg components: Double): VectorValue {
        if (components.size !in 2..3) throw CalculatorException(CalculatorError.DimensionError)
        return VectorValue(components.toList())
    }

    private fun requireSameDim(a: VectorValue, b: VectorValue) {
        if (a.components.size != b.components.size || a.components.size !in 2..3) {
            throw CalculatorException(CalculatorError.DimensionError)
        }
    }

    fun add(a: VectorValue, b: VectorValue): VectorValue {
        requireSameDim(a, b)
        return VectorValue(a.components.zip(b.components) { x, y -> x + y })
    }

    fun sub(a: VectorValue, b: VectorValue): VectorValue {
        requireSameDim(a, b)
        return VectorValue(a.components.zip(b.components) { x, y -> x - y })
    }

    fun scalarMul(k: Double, v: VectorValue): VectorValue =
        VectorValue(v.components.map { it * k })

    fun dot(a: VectorValue, b: VectorValue): Double {
        requireSameDim(a, b)
        return a.components.zip(b.components) { x, y -> x * y }.sum()
    }

    fun cross(a: VectorValue, b: VectorValue): VectorValue {
        requireSameDim(a, b)
        return if (a.components.size == 3) {
            val (ax, ay, az) = a.components
            val (bx, by, bz) = b.components
            VectorValue(
                listOf(
                    ay * bz - az * by,
                    az * bx - ax * bz,
                    ax * by - ay * bx,
                ),
            )
        } else {
            // Embed 2D vectors into 3D z=0 plane as fx-580VN X does
            val (ax, ay) = a.components
            val (bx, by) = b.components
            VectorValue(listOf(0.0, 0.0, ax * by - ay * bx))
        }
    }

    fun magnitude(v: VectorValue): Double =
        sqrt(v.components.sumOf { it * it })

    fun unitVector(v: VectorValue): VectorValue {
        val m = magnitude(v)
        if (m < 1e-15) throw CalculatorException(CalculatorError.MathError, message = "Zero vector has no unit vector")
        return VectorValue(v.components.map { it / m })
    }

    fun angleBetween(a: VectorValue, b: VectorValue, unit: AngleUnit = AngleUnit.DEG): Double {
        requireSameDim(a, b)
        val ma = magnitude(a)
        val mb = magnitude(b)
        if (ma < 1e-15 || mb < 1e-15) {
            throw CalculatorException(CalculatorError.MathError, message = "Angle undefined for zero vector")
        }
        val cosTheta = (dot(a, b) / (ma * mb)).coerceIn(-1.0, 1.0)
        return ExactArithmetic.fromRadians(acos(cosTheta), unit)
    }
}
