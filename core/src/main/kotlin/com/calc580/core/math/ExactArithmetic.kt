package com.calc580.core.math

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.MathNumber.Decimal
import com.calc580.core.math.MathNumber.PairResult
import com.calc580.core.math.MathNumber.PiMultiple
import com.calc580.core.math.MathNumber.Radical
import com.calc580.core.math.MathNumber.Rational
import com.calc580.core.settings.AngleUnit
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

/**
 * Pure Kotlin exact & numerical arithmetic kernel for Calc580 Calculate mode.
 * Preserves Rational, Radical, and PiMultiple results whenever mathematically exact.
 */
object ExactArithmetic {

    private val HALF = Rational.HALF
    private val ZERO = Rational.ZERO
    private val ONE = Rational.ONE
    private val MINUS_ONE = Rational.MINUS_ONE

    // Exact trig table for multiples of 15 degrees (0..360)
    private val exactSinDeg: Map<Int, MathNumber> by lazy {
        val sqrt2 = Radical.simplify(ZERO, mapOf(BigInteger.valueOf(2) to ONE))
        val sqrt3 = Radical.simplify(ZERO, mapOf(BigInteger.valueOf(3) to ONE))
        val sin15 = Radical.simplify(
            ZERO,
            mapOf(
                BigInteger.valueOf(6) to Rational.of(1, 4),
                BigInteger.valueOf(2) to Rational.of(-1, 4),
            ),
        )
        val sin75 = Radical.simplify(
            ZERO,
            mapOf(
                BigInteger.valueOf(6) to Rational.of(1, 4),
                BigInteger.valueOf(2) to Rational.of(1, 4),
            ),
        )
        mapOf(
            0 to ZERO,
            15 to sin15,
            30 to HALF,
            45 to mul(sqrt2, HALF),
            60 to mul(sqrt3, HALF),
            75 to sin75,
            90 to ONE,
        )
    }

    fun negate(a: MathNumber): MathNumber = when (a) {
        is Rational -> a.negate()
        is Decimal -> Decimal.of(a.normalized.negate())
        is Radical -> a.negate()
        is PiMultiple -> PiMultiple.of(a.coeff.negate())
        is MathNumber.ComplexValue -> MathNumber.ComplexValue(-a.real, -a.imag)
        else -> throw CalculatorException(CalculatorError.MathError)
    }

    fun absValue(a: MathNumber): MathNumber = when (a) {
        is Rational -> a.abs()
        is Decimal -> Decimal.of(a.normalized.abs())
        is Radical -> if (a.toDouble() < 0) a.negate() else a
        is PiMultiple -> PiMultiple.of(a.coeff.abs())
        is MathNumber.ComplexValue -> Decimal.ofDouble(kotlin.math.hypot(a.real, a.imag))
        else -> throw CalculatorException(CalculatorError.MathError)
    }

    fun add(a: MathNumber, b: MathNumber): MathNumber {
        if (a.isZero()) return b
        if (b.isZero()) return a
        return when {
            a is Rational && b is Rational -> checkRationalSize(a + b)
            a is Radical && b is Rational -> Radical.simplify(a.rationalPart + b, a.terms)
            a is Rational && b is Radical -> Radical.simplify(b.rationalPart + a, b.terms)
            a is Radical && b is Radical -> {
                val merged = a.terms.toMutableMap()
                b.terms.forEach { (k, v) -> merged[k] = (merged[k] ?: ZERO) + v }
                Radical.simplify(a.rationalPart + b.rationalPart, merged)
            }
            a is PiMultiple && b is PiMultiple -> PiMultiple.of(a.coeff + b.coeff)
            a is Decimal && b is Decimal -> Decimal.of(a.normalized.add(b.normalized, MathPrecision.INTERNAL_MC))
            a is Decimal && b is Rational -> Decimal.of(a.normalized.add(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
            a is Rational && b is Decimal -> Decimal.of(a.toBigDecimal().add(b.normalized, MathPrecision.INTERNAL_MC))
            else -> Decimal.of(a.toBigDecimal().add(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
        }
    }

    fun sub(a: MathNumber, b: MathNumber): MathNumber = add(a, negate(b))

    fun mul(a: MathNumber, b: MathNumber): MathNumber {
        if (a.isZero() || b.isZero()) return ZERO
        return when {
            a is Rational && b is Rational -> checkRationalSize(a * b)
            a is Rational && b is Radical -> Radical.simplify(a * b.rationalPart, b.terms.mapValues { it.value * a })
            a is Radical && b is Rational -> mul(b, a)
            a is Radical && b is Radical -> mulRadicals(a, b)
            a is Rational && b is PiMultiple -> PiMultiple.of(a * b.coeff)
            a is PiMultiple && b is Rational -> PiMultiple.of(b * a.coeff)
            a is Decimal && b is Decimal -> Decimal.of(a.normalized.multiply(b.normalized, MathPrecision.INTERNAL_MC))
            a is Decimal && b is Rational -> Decimal.of(a.normalized.multiply(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
            a is Rational && b is Decimal -> Decimal.of(a.toBigDecimal().multiply(b.normalized, MathPrecision.INTERNAL_MC))
            else -> Decimal.of(a.toBigDecimal().multiply(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
        }
    }

    private fun mulRadicals(a: Radical, b: Radical): MathNumber {
        if (a.terms.size > 4 || b.terms.size > 4) {
            return Decimal.of(a.toBigDecimal().multiply(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
        }
        var rPart = a.rationalPart * b.rationalPart
        val terms = mutableMapOf<BigInteger, Rational>()

        fun addTerm(rad: BigInteger, coeff: Rational) {
            val (out, inside) = Radical.factorSquareFree(rad)
            val scaled = coeff * Rational.of(out)
            if (inside == BigInteger.ONE) {
                rPart += scaled
            } else {
                terms[inside] = (terms[inside] ?: ZERO) + scaled
            }
        }

        a.terms.forEach { (k, v) -> addTerm(k, v * b.rationalPart) }
        b.terms.forEach { (k, v) -> addTerm(k, v * a.rationalPart) }
        a.terms.forEach { (k1, v1) ->
            b.terms.forEach { (k2, v2) ->
                addTerm(k1.multiply(k2), v1 * v2)
            }
        }
        if (terms.size > 6) {
            return Decimal.of(a.toBigDecimal().multiply(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
        }
        return Radical.simplify(rPart, terms)
    }

    fun div(a: MathNumber, b: MathNumber): MathNumber {
        if (b.isZero()) throw CalculatorException(CalculatorError.MathError, message = "Division by zero")
        if (a.isZero()) return ZERO
        return when {
            a is Rational && b is Rational -> checkRationalSize(a / b)
            a is PiMultiple && b is PiMultiple -> checkRationalSize(a.coeff / b.coeff)
            a is PiMultiple && b is Rational -> PiMultiple.of(a.coeff / b)
            a is Radical && b is Rational -> mul(a, ONE / b)
            b is Radical && b.terms.size == 1 && b.rationalPart.isZero() && (a is Rational || a is Radical) -> {
                // Rationalize denominator: x / (c√k) = (x * √k) / (c*k)
                val (rad, coeff) = b.terms.entries.first()
                val denom = coeff * Rational.of(rad)
                val radNode = Radical(ZERO, mapOf(rad to ONE))
                div(mul(a, radNode), denom)
            }
            b is Radical && b.terms.size == 1 && !b.rationalPart.isZero() && (a is Rational || a is Radical) -> {
                // Rationalize conjugate: x / (p + q√k) = x(p - q√k) / (p² - q²k)
                val (rad, q) = b.terms.entries.first()
                val p = b.rationalPart
                val denom = (p * p) - (q * q * Rational.of(rad))
                if (denom.isZero()) throw CalculatorException(CalculatorError.MathError, message = "Division by zero")
                val conj = Radical(p, mapOf(rad to q.negate()))
                div(mul(a, conj), denom)
            }
            a is Decimal && b is Decimal -> Decimal.of(a.normalized.divide(b.normalized, MathPrecision.INTERNAL_MC))
            else -> Decimal.of(a.toBigDecimal().divide(b.toBigDecimal(), MathPrecision.INTERNAL_MC))
        }
    }

    fun reciprocal(a: MathNumber): MathNumber = div(ONE, a)

    fun percentage(a: MathNumber): MathNumber = div(a, Rational.of(100))

    fun pow(base: MathNumber, exp: MathNumber): MathNumber {
        // Exact integer exponent path
        val intExp = asExactInt(exp)
        if (intExp != null) {
            if (intExp == 0) {
                if (base.isZero()) throw CalculatorException(CalculatorError.MathError, message = "0^0 undefined")
                return ONE
            }
            if (base is Rational && abs(intExp) <= 1000) {
                return checkRationalSize(base.powInt(intExp))
            }
            if (base is Radical && intExp in 1..6) {
                var acc: MathNumber = ONE
                repeat(intExp) { acc = mul(acc, base) }
                return acc
            }
            if (base is Rational && intExp in -1000..1000) {
                return checkRationalSize(base.powInt(intExp))
            }
        }
        val b = base.toDouble()
        val e = exp.toDouble()
        if (b == 0.0 && e <= 0.0) throw CalculatorException(CalculatorError.MathError, message = "0 to non-positive power")
        // Negative base with rational odd denominator (e.g. (-8)^(1/3) = -2)
        if (b < 0.0 && exp is Rational && exp.den.testBit(0)) {
            val mag = (-b).pow(e)
            val signed = if (exp.num.testBit(0)) -mag else mag
            return simplifyIfCleanInteger(signed)
        }
        if (b < 0.0 && intExp == null) {
            throw CalculatorException(CalculatorError.MathError, message = "Negative base with fractional exponent")
        }
        val res = b.pow(e)
        return Decimal.ofDouble(res)
    }

    fun sqrt(a: MathNumber): MathNumber {
        val d = a.toDouble()
        if (d < 0.0) throw CalculatorException(CalculatorError.MathError, message = "sqrt of negative")
        if (a.isZero()) return ZERO
        if (a == ONE) return ONE
        if (a is Rational) {
            val exact = Radical.ofSqrt(a)
            if (exact != null) return exact
        }
        return Decimal.of(sqrtBigDecimal(a.toBigDecimal(), MathPrecision.INTERNAL_MC))
    }

    fun cbrtValue(a: MathNumber): MathNumber {
        if (a.isZero()) return ZERO
        if (a == ONE) return ONE
        if (a == MINUS_ONE) return MINUS_ONE
        if (a is Rational && a.isInteger && a.num.abs().bitLength() < 62) {
            val n = a.num.toLong()
            val r = cbrt(n.toDouble()).roundToLong()
            if (r * r * r == n) return Rational.of(r)
        }
        return Decimal.ofDouble(cbrt(a.toDouble()))
    }

    fun nthRoot(n: MathNumber, x: MathNumber): MathNumber {
        val nInt = asExactInt(n) ?: throw CalculatorException(CalculatorError.MathError, message = "Non-integer root index")
        if (nInt == 0) throw CalculatorException(CalculatorError.MathError, message = "Zero root index")
        val xd = x.toDouble()
        if (xd < 0.0) {
            if (abs(nInt) % 2 == 0) throw CalculatorException(CalculatorError.MathError, message = "Even root of negative")
            val mag = (-xd).pow(1.0 / nInt.toDouble())
            return simplifyIfCleanInteger(-mag)
        }
        if (xd == 0.0) {
            if (nInt < 0) throw CalculatorException(CalculatorError.MathError)
            return ZERO
        }
        val res = xd.pow(1.0 / nInt.toDouble())
        return simplifyIfCleanInteger(res)
    }

    fun log10Value(a: MathNumber): MathNumber {
        val d = a.toDouble()
        if (d <= 0.0) throw CalculatorException(CalculatorError.MathError, message = "log10 domain error")
        if (a is Rational) {
            exactPowerOfBase(Rational.of(10), a)?.let { return it }
        }
        return Decimal.ofDouble(log10(d))
    }

    fun lnValue(a: MathNumber): MathNumber {
        val d = a.toDouble()
        if (d <= 0.0) throw CalculatorException(CalculatorError.MathError, message = "ln domain error")
        if (a == ONE) return ZERO
        return Decimal.ofDouble(ln(d))
    }

    fun logBase(base: MathNumber, x: MathNumber): MathNumber {
        val bd = base.toDouble()
        val xd = x.toDouble()
        if (bd <= 0.0 || abs(bd - 1.0) < MathPrecision.ZERO_EPS || xd <= 0.0) {
            throw CalculatorException(CalculatorError.MathError, message = "log base domain error")
        }
        if (base is Rational && x is Rational) {
            exactPowerOfBase(base, x)?.let { return it }
        }
        val raw = ln(xd) / ln(bd)
        return simplifyIfCleanInteger(raw)
    }

    private fun exactPowerOfBase(base: Rational, target: Rational): Rational? {
        if (target == ONE) return ZERO
        if (base == target) return ONE
        // Check positive & negative integer powers first
        var cur = ONE
        for (k in 1..40) {
            cur *= base
            if (cur == target) return Rational.of(k.toLong())
            if (cur.num.bitLength() > 200 || cur.den.bitLength() > 200) break
        }
        val inv = ONE / base
        cur = ONE
        for (k in 1..40) {
            cur *= inv
            if (cur == target) return Rational.of((-k).toLong())
            if (cur.num.bitLength() > 200 || cur.den.bitLength() > 200) break
        }
        return null
    }

    fun exp10(a: MathNumber): MathNumber {
        val i = asExactInt(a)
        if (i != null && i in -99..99) {
            return if (i >= 0) Rational.of(BigInteger.TEN.pow(i)) else Rational.of(BigInteger.ONE, BigInteger.TEN.pow(-i))
        }
        val d = a.toDouble()
        if (d >= 100.0) throw CalculatorException(CalculatorError.MathError, message = "Overflow")
        return Decimal.ofDouble(10.0.pow(d))
    }

    fun expE(a: MathNumber): MathNumber {
        if (a.isZero()) return ONE
        val d = a.toDouble()
        if (d > 230.2585) throw CalculatorException(CalculatorError.MathError, message = "Overflow")
        return Decimal.ofDouble(exp(d))
    }

    fun sinValue(a: MathNumber, unit: AngleUnit): MathNumber {
        exactDegFromAngle(a, unit)?.let { deg ->
            val norm = ((deg % 360) + 360) % 360
            return lookupSinDeg(norm)
        }
        val rad = toRadians(a.toDouble(), unit)
        val res = sin(rad)
        return Decimal.ofDouble(if (abs(res) < 1e-14) 0.0 else res)
    }

    fun cosValue(a: MathNumber, unit: AngleUnit): MathNumber {
        exactDegFromAngle(a, unit)?.let { deg ->
            val norm = (((deg + 90) % 360) + 360) % 360
            return lookupSinDeg(norm)
        }
        val rad = toRadians(a.toDouble(), unit)
        val res = cos(rad)
        return Decimal.ofDouble(if (abs(res) < 1e-14) 0.0 else res)
    }

    fun tanValue(a: MathNumber, unit: AngleUnit): MathNumber {
        exactDegFromAngle(a, unit)?.let { deg ->
            val norm = ((deg % 180) + 180) % 180
            if (norm == 90) throw CalculatorException(CalculatorError.MathError, message = "tan(90°) undefined")
            val s = lookupSinDeg(norm)
            val c = lookupSinDeg((norm + 90) % 360)
            return div(s, c)
        }
        val rad = toRadians(a.toDouble(), unit)
        val c = cos(rad)
        if (abs(c) < 1e-14) throw CalculatorException(CalculatorError.MathError, message = "tan asymptote")
        val res = sin(rad) / c
        return Decimal.ofDouble(if (abs(res) < 1e-14) 0.0 else res)
    }

    private fun lookupSinDeg(norm: Int): MathNumber = when {
        norm in 0..90 -> exactSinDeg[norm] ?: Decimal.ofDouble(sin(norm * PI / 180.0))
        norm in 91..180 -> exactSinDeg[180 - norm] ?: Decimal.ofDouble(sin(norm * PI / 180.0))
        norm in 181..270 -> exactSinDeg[norm - 180]?.let { negate(it) } ?: Decimal.ofDouble(sin(norm * PI / 180.0))
        else -> exactSinDeg[360 - norm]?.let { negate(it) } ?: Decimal.ofDouble(sin(norm * PI / 180.0))
    }

    private fun exactDegFromAngle(a: MathNumber, unit: AngleUnit): Int? =
        when (unit) {
            AngleUnit.DEG -> asExactInt(a)
            AngleUnit.RAD -> if (a is PiMultiple) {
                val deg = a.coeff * Rational.of(180)
                if (deg.isInteger && deg.num.abs().bitLength() < 31) deg.num.toInt() else null
            } else {
                null
            }
            AngleUnit.GRA -> if (a is Rational) {
                val deg = a * Rational.of(9, 10)
                if (deg.isInteger && deg.num.abs().bitLength() < 31) deg.num.toInt() else null
            } else {
                null
            }
        }

    fun asinValue(a: MathNumber, unit: AngleUnit): MathNumber {
        val d = a.toDouble()
        if (d < -1.0 || d > 1.0) throw CalculatorException(CalculatorError.MathError, message = "asin domain [-1, 1]")
        if (unit == AngleUnit.DEG) {
            if (d == 0.0) return ZERO
            if (abs(d - 0.5) < 1e-15) return Rational.of(30)
            if (abs(d + 0.5) < 1e-15) return Rational.of(-30)
            if (d == 1.0) return Rational.of(90)
            if (d == -1.0) return Rational.of(-90)
        }
        if (unit == AngleUnit.RAD) {
            if (d == 0.0) return ZERO
            if (abs(d - 0.5) < 1e-15) return PiMultiple.of(Rational.of(1, 6))
            if (d == 1.0) return PiMultiple.of(HALF)
            if (d == -1.0) return PiMultiple.of(Rational.of(-1, 2))
        }
        return Decimal.ofDouble(fromRadians(asin(d), unit))
    }

    fun acosValue(a: MathNumber, unit: AngleUnit): MathNumber {
        val d = a.toDouble()
        if (d < -1.0 || d > 1.0) throw CalculatorException(CalculatorError.MathError, message = "acos domain [-1, 1]")
        if (unit == AngleUnit.DEG) {
            if (d == 1.0) return ZERO
            if (d == 0.0) return Rational.of(90)
            if (d == -1.0) return Rational.of(180)
            if (abs(d - 0.5) < 1e-15) return Rational.of(60)
            if (abs(d + 0.5) < 1e-15) return Rational.of(120)
        }
        if (unit == AngleUnit.RAD) {
            if (d == 1.0) return ZERO
            if (d == 0.0) return PiMultiple.of(HALF)
            if (d == -1.0) return PiMultiple.of(ONE)
            if (abs(d - 0.5) < 1e-15) return PiMultiple.of(Rational.of(1, 3))
        }
        return Decimal.ofDouble(fromRadians(acos(d), unit))
    }

    fun atanValue(a: MathNumber, unit: AngleUnit): MathNumber {
        val d = a.toDouble()
        if (unit == AngleUnit.DEG) {
            if (d == 0.0) return ZERO
            if (d == 1.0) return Rational.of(45)
            if (d == -1.0) return Rational.of(-45)
        }
        if (unit == AngleUnit.RAD) {
            if (d == 0.0) return ZERO
            if (d == 1.0) return PiMultiple.of(Rational.of(1, 4))
            if (d == -1.0) return PiMultiple.of(Rational.of(-1, 4))
        }
        return Decimal.ofDouble(fromRadians(atan(d), unit))
    }

    fun sinhValue(a: MathNumber): MathNumber = Decimal.ofDouble(sinh(a.toDouble()))
    fun coshValue(a: MathNumber): MathNumber = Decimal.ofDouble(cosh(a.toDouble()))
    fun tanhValue(a: MathNumber): MathNumber = Decimal.ofDouble(tanh(a.toDouble()))
    fun asinhValue(a: MathNumber): MathNumber = Decimal.ofDouble(asinh(a.toDouble()))
    fun acoshValue(a: MathNumber): MathNumber {
        val d = a.toDouble()
        if (d < 1.0) throw CalculatorException(CalculatorError.MathError, message = "acosh domain [1, inf)")
        return Decimal.ofDouble(acosh(d))
    }
    fun atanhValue(a: MathNumber): MathNumber {
        val d = a.toDouble()
        if (d <= -1.0 || d >= 1.0) throw CalculatorException(CalculatorError.MathError, message = "atanh domain (-1, 1)")
        return Decimal.ofDouble(atanh(d))
    }

    fun factorial(a: MathNumber): MathNumber {
        val n = asExactInt(a) ?: throw CalculatorException(CalculatorError.MathError, message = "Factorial requires integer")
        if (n < 0 || n > 69) throw CalculatorException(CalculatorError.MathError, message = "Factorial range 0..69")
        var acc = BigInteger.ONE
        for (i in 2..n) acc = acc.multiply(BigInteger.valueOf(i.toLong()))
        return Rational.of(acc)
    }

    fun nPr(nVal: MathNumber, rVal: MathNumber): MathNumber {
        val n = asExactInt(nVal) ?: throw CalculatorException(CalculatorError.MathError)
        val r = asExactInt(rVal) ?: throw CalculatorException(CalculatorError.MathError)
        if (n < 0 || r < 0 || r > n || n > 1000) throw CalculatorException(CalculatorError.MathError)
        var acc = BigInteger.ONE
        for (i in 0 until r) {
            acc = acc.multiply(BigInteger.valueOf((n - i).toLong()))
            if (acc.bitLength() > 333) throw CalculatorException(CalculatorError.MathError, message = "Overflow")
        }
        return Rational.of(acc)
    }

    fun nCr(nVal: MathNumber, rVal: MathNumber): MathNumber {
        val n = asExactInt(nVal) ?: throw CalculatorException(CalculatorError.MathError)
        val rRaw = asExactInt(rVal) ?: throw CalculatorException(CalculatorError.MathError)
        if (n < 0 || rRaw < 0 || rRaw > n || n > 1000) throw CalculatorException(CalculatorError.MathError)
        val r = minOf(rRaw, n - rRaw)
        var acc = BigInteger.ONE
        for (i in 1..r) {
            acc = acc.multiply(BigInteger.valueOf((n - r + i).toLong()))
                .divide(BigInteger.valueOf(i.toLong()))
        }
        if (acc.bitLength() > 333) throw CalculatorException(CalculatorError.MathError, message = "Overflow")
        return Rational.of(acc)
    }

    fun gcd(aVal: MathNumber, bVal: MathNumber): MathNumber {
        val a = asExactBigInt(aVal) ?: throw CalculatorException(CalculatorError.ArgumentError)
        val b = asExactBigInt(bVal) ?: throw CalculatorException(CalculatorError.ArgumentError)
        return Rational.of(a.abs().gcd(b.abs()))
    }

    fun lcm(aVal: MathNumber, bVal: MathNumber): MathNumber {
        val a = asExactBigInt(aVal) ?: throw CalculatorException(CalculatorError.ArgumentError)
        val b = asExactBigInt(bVal) ?: throw CalculatorException(CalculatorError.ArgumentError)
        if (a.signum() == 0 || b.signum() == 0) return ZERO
        val g = a.abs().gcd(b.abs())
        return Rational.of(a.abs().divide(g).multiply(b.abs()))
    }

    /**
     * Prime factorization returning list of (prime, exponent) pairs.
     */
    fun primeFactorize(nLong: Long): List<Pair<Long, Int>> {
        if (nLong <= 1L) return emptyList()
        var remaining = nLong
        val factors = mutableListOf<Pair<Long, Int>>()
        var count = 0
        while (remaining % 2L == 0L) {
            remaining /= 2L
            count++
        }
        if (count > 0) factors.add(2L to count)
        var d = 3L
        while (d * d <= remaining) {
            count = 0
            while (remaining % d == 0L) {
                remaining /= d
                count++
            }
            if (count > 0) factors.add(d to count)
            d += 2L
        }
        if (remaining > 1L) factors.add(remaining to 1)
        return factors
    }

    fun intPart(a: MathNumber): MathNumber {
        val bd = a.toBigDecimal().setScale(0, RoundingMode.DOWN)
        return Rational.of(bd.toBigInteger())
    }

    fun floorValue(a: MathNumber): MathNumber =
        Rational.of(BigDecimal(floor(a.toDouble())).toBigInteger())

    fun remainderDiv(aVal: MathNumber, bVal: MathNumber): PairResult {
        val a = asExactBigInt(aVal) ?: throw CalculatorException(CalculatorError.MathError)
        val b = asExactBigInt(bVal) ?: throw CalculatorException(CalculatorError.MathError)
        if (b.signum() == 0) throw CalculatorException(CalculatorError.MathError)
        val (q, r) = a.divideAndRemainder(b)
        return PairResult(Rational.of(q), Rational.of(r), "Q", "R")
    }

    fun dmsToDecimal(deg: Double, min: Double, sec: Double): MathNumber {
        val sign = if (deg < 0 || min < 0 || sec < 0) -1.0 else 1.0
        val total = abs(deg) + abs(min) / 60.0 + abs(sec) / 3600.0
        return Decimal.ofDouble(sign * total)
    }

    fun decimalToDms(value: Double): Triple<Long, Long, Double> {
        val sign = if (value < 0) -1L else 1L
        val absV = abs(value)
        val d = absV.toLong()
        val mFull = (absV - d) * 60.0
        val m = mFull.toLong()
        val s = (mFull - m) * 60.0
        return Triple(sign * d, m, s)
    }

    fun pol(x: MathNumber, y: MathNumber, unit: AngleUnit): PairResult {
        val xd = x.toDouble()
        val yd = y.toDouble()
        val r = kotlin.math.hypot(xd, yd)
        val theta = fromRadians(atan2(yd, xd), unit)
        return PairResult(Decimal.ofDouble(r), Decimal.ofDouble(theta), "r", "θ")
    }

    fun rec(r: MathNumber, theta: MathNumber, unit: AngleUnit): PairResult {
        val rd = r.toDouble()
        val rad = toRadians(theta.toDouble(), unit)
        return PairResult(Decimal.ofDouble(rd * cos(rad)), Decimal.ofDouble(rd * sin(rad)), "x", "y")
    }

    fun rnd(a: MathNumber): MathNumber =
        Decimal.of(a.toBigDecimal(MathPrecision.DISPLAY_MC))

    fun toRadians(value: Double, unit: AngleUnit): Double = when (unit) {
        AngleUnit.DEG -> value * PI / 180.0
        AngleUnit.RAD -> value
        AngleUnit.GRA -> value * PI / 200.0
    }

    fun fromRadians(rad: Double, unit: AngleUnit): Double = when (unit) {
        AngleUnit.DEG -> rad * 180.0 / PI
        AngleUnit.RAD -> rad
        AngleUnit.GRA -> rad * 200.0 / PI
    }

    fun convertAngle(value: Double, from: AngleUnit, to: AngleUnit): Double =
        fromRadians(toRadians(value, from), to)

    fun asExactInt(a: MathNumber): Int? {
        val bi = asExactBigInt(a) ?: return null
        return if (bi >= BigInteger.valueOf(Int.MIN_VALUE.toLong()) && bi <= BigInteger.valueOf(Int.MAX_VALUE.toLong())) {
            bi.toInt()
        } else {
            null
        }
    }

    fun asExactBigInt(a: MathNumber): BigInteger? = when (a) {
        is Rational -> if (a.isInteger) a.num else null
        is Decimal -> {
            val stripped = a.normalized.stripTrailingZeros()
            if (stripped.scale() <= 0) stripped.toBigIntegerExact() else null
        }
        else -> null
    }

    private fun simplifyIfCleanInteger(d: Double): MathNumber {
        val rounded = d.roundToLong()
        return if (abs(d - rounded.toDouble()) < 1e-12 && abs(d) < 1e15) {
            Rational.of(rounded)
        } else {
            Decimal.ofDouble(d)
        }
    }

    private fun checkRationalSize(r: Rational): MathNumber {
        val absDouble = abs(r.toDouble())
        if (absDouble >= MathPrecision.OVERFLOW_DOUBLE) {
            throw CalculatorException(CalculatorError.MathError, message = "Overflow")
        }
        // Keep exact Rational unless numerator/denominator grows pathologically large
        return if (r.num.bitLength() > 260 || r.den.bitLength() > 260) {
            Decimal.of(r.toBigDecimal(MathPrecision.INTERNAL_MC))
        } else {
            r
        }
    }
}
