package com.calc580.modes.complex

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.ExactArithmetic
import com.calc580.core.math.MathNumber.ComplexValue
import com.calc580.core.settings.AngleUnit
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin complex number engine for Mode 2 (Complex).
 */
object ComplexEngine {

    private fun clean(c: ComplexValue): ComplexValue {
        if (c.real.isNaN() || c.imag.isNaN() || c.real.isInfinite() || c.imag.isInfinite()) {
            throw CalculatorException(CalculatorError.MathError)
        }
        val r = if (abs(c.real) < 1e-14) 0.0 else c.real
        val i = if (abs(c.imag) < 1e-14) 0.0 else c.imag
        return ComplexValue(r, i)
    }

    fun add(a: ComplexValue, b: ComplexValue): ComplexValue = clean(ComplexValue(a.real + b.real, a.imag + b.imag))

    fun sub(a: ComplexValue, b: ComplexValue): ComplexValue = clean(ComplexValue(a.real - b.real, a.imag - b.imag))

    fun mul(a: ComplexValue, b: ComplexValue): ComplexValue = clean(
        ComplexValue(
            a.real * b.real - a.imag * b.imag,
            a.real * b.imag + a.imag * b.real,
        ),
    )

    fun div(a: ComplexValue, b: ComplexValue): ComplexValue {
        val denom = b.real * b.real + b.imag * b.imag
        if (denom == 0.0) throw CalculatorException(CalculatorError.MathError, message = "Complex division by zero")
        return clean(
            ComplexValue(
                (a.real * b.real + a.imag * b.imag) / denom,
                (a.imag * b.real - a.real * b.imag) / denom,
            ),
        )
    }

    fun conjugate(a: ComplexValue): ComplexValue = clean(ComplexValue(a.real, -a.imag))

    fun magnitude(a: ComplexValue): Double = hypot(a.real, a.imag)

    fun argument(a: ComplexValue, unit: AngleUnit = AngleUnit.DEG): Double {
        if (a.real == 0.0 && a.imag == 0.0) throw CalculatorException(CalculatorError.MathError, message = "arg(0) undefined")
        return ExactArithmetic.fromRadians(atan2(a.imag, a.real), unit)
    }

    fun realPart(a: ComplexValue): Double = a.real

    fun imagPart(a: ComplexValue): Double = a.imag

    fun fromPolar(r: Double, angle: Double, unit: AngleUnit = AngleUnit.DEG): ComplexValue {
        val rad = ExactArithmetic.toRadians(angle, unit)
        return clean(ComplexValue(r * cos(rad), r * sin(rad)))
    }

    fun toPolar(a: ComplexValue, unit: AngleUnit = AngleUnit.DEG): Pair<Double, Double> {
        val r = magnitude(a)
        val theta = if (r == 0.0) 0.0 else argument(a, unit)
        return r to theta
    }

    fun powInt(a: ComplexValue, n: Int): ComplexValue {
        if (n == 0) return ComplexValue(1.0, 0.0)
        if (n < 0) return div(ComplexValue(1.0, 0.0), powInt(a, -n))
        // Reference fx-580VN X supports integer powers up to 3 directly in Complex mode
        var result = ComplexValue(1.0, 0.0)
        var base = a
        var exp = n
        while (exp > 0) {
            if (exp and 1 == 1) result = mul(result, base)
            exp = exp shr 1
            if (exp > 0) base = mul(base, base)
        }
        return clean(result)
    }

    fun sqrtPrincipal(a: ComplexValue): ComplexValue {
        val r = magnitude(a)
        val re = sqrt((r + a.real) * 0.5)
        val imSign = if (a.imag < 0.0) -1.0 else 1.0
        val im = imSign * sqrt(maxOf(0.0, (r - a.real) * 0.5))
        return clean(ComplexValue(re, im))
    }

    fun powReal(a: ComplexValue, exp: Double): ComplexValue {
        if (a.real == 0.0 && a.imag == 0.0) {
            if (exp <= 0.0) throw CalculatorException(CalculatorError.MathError)
            return ComplexValue(0.0, 0.0)
        }
        val r = magnitude(a)
        val theta = atan2(a.imag, a.real)
        val newR = r.pow(exp)
        val newTheta = theta * exp
        return clean(ComplexValue(newR * cos(newTheta), newR * sin(newTheta)))
    }
}
