package com.calc580.core.math

import com.calc580.core.errors.CalculatorError
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs

class CalculatorException(
    val error: CalculatorError,
    val errorOffset: Int? = null,
    message: String = error.titleEn,
) : RuntimeException(message)

/**
 * Shared math precision policy:
 * - INTERNAL_MC: 20 significant digits guard during intermediate BigDecimal operations
 * - CASIO_INTERNAL_MC: 15 significant digits matching reference calculator internal precision
 */
object MathPrecision {
    val INTERNAL_MC = MathContext(20, RoundingMode.HALF_UP)
    val CASIO_INTERNAL_MC = MathContext(15, RoundingMode.HALF_UP)
    val DISPLAY_MC = MathContext(10, RoundingMode.HALF_UP)
    val OVERFLOW_LIMIT = BigDecimal("1E100")
    const val OVERFLOW_DOUBLE = 1e100
    const val ZERO_EPS = 1e-13
}

/**
 * Unified immutable numeric & mathematical value hierarchy for Calc580.
 */
sealed interface MathNumber : MathValue {

    fun toDouble(): Double

    fun toBigDecimal(mc: MathContext = MathPrecision.INTERNAL_MC): BigDecimal

    fun isZero(): Boolean

    data class Rational private constructor(
        val num: BigInteger,
        val den: BigInteger,
    ) : MathNumber {

        val isInteger: Boolean get() = den == BigInteger.ONE

        val isNegative: Boolean get() = num.signum() < 0

        override fun isZero(): Boolean = num.signum() == 0

        override fun toDouble(): Double {
            if (isZero()) return 0.0
            val bd = toBigDecimal(MathPrecision.INTERNAL_MC)
            return bd.toDouble()
        }

        override fun toBigDecimal(mc: MathContext): BigDecimal {
            if (isZero()) return BigDecimal.ZERO
            return BigDecimal(num).divide(BigDecimal(den), mc).stripTrailingZeros()
        }

        fun negate(): Rational = Rational(num.negate(), den)

        fun abs(): Rational = if (isNegative) negate() else this

        operator fun plus(other: Rational): Rational {
            val g = den.gcd(other.den)
            val newNum = num.multiply(other.den.divide(g)).add(other.num.multiply(den.divide(g)))
            val newDen = den.divide(g).multiply(other.den)
            return of(newNum, newDen)
        }

        operator fun minus(other: Rational): Rational = plus(other.negate())

        operator fun times(other: Rational): Rational {
            if (isZero() || other.isZero()) return ZERO
            val g1 = num.abs().gcd(other.den)
            val g2 = other.num.abs().gcd(den)
            return Rational(
                num.divide(g1).multiply(other.num.divide(g2)),
                den.divide(g2).multiply(other.den.divide(g1)),
            )
        }

        operator fun div(other: Rational): Rational {
            if (other.isZero()) throw CalculatorException(CalculatorError.MathError, message = "Division by zero")
            return times(of(other.den, other.num))
        }

        fun powInt(exp: Int): Rational {
            if (exp == 0) return ONE
            if (exp < 0) {
                if (isZero()) throw CalculatorException(CalculatorError.MathError, message = "Division by zero")
                return of(den, num).powInt(-exp)
            }
            if (num.bitLength() * exp > 1200 || den.bitLength() * exp > 1200) {
                throw CalculatorException(CalculatorError.MathError, message = "Rational exponent overflow")
            }
            return Rational(num.pow(exp), den.pow(exp))
        }

        fun compareToRational(other: Rational): Int =
            num.multiply(other.den).compareTo(other.num.multiply(den))

        companion object {
            val ZERO = Rational(BigInteger.ZERO, BigInteger.ONE)
            val ONE = Rational(BigInteger.ONE, BigInteger.ONE)
            val MINUS_ONE = Rational(BigInteger.ONE.negate(), BigInteger.ONE)
            val HALF = Rational(BigInteger.ONE, BigInteger.valueOf(2))
            val TWO = Rational(BigInteger.valueOf(2), BigInteger.ONE)

            fun of(num: Long, den: Long = 1L): Rational =
                of(BigInteger.valueOf(num), BigInteger.valueOf(den))

            fun of(num: BigInteger, den: BigInteger = BigInteger.ONE): Rational {
                if (den.signum() == 0) {
                    throw CalculatorException(CalculatorError.MathError, message = "Division by zero")
                }
                if (num.signum() == 0) return ZERO
                var n = num
                var d = den
                if (d.signum() < 0) {
                    n = n.negate()
                    d = d.negate()
                }
                val g = n.abs().gcd(d)
                return Rational(n.divide(g), d.divide(g))
            }

            fun fromBigDecimalExact(bd: BigDecimal): Rational? {
                val stripped = bd.stripTrailingZeros()
                if (stripped.scale() > 12 || stripped.precision() > 18) return null
                return if (stripped.scale() <= 0) {
                    of(stripped.toBigIntegerExact(), BigInteger.ONE)
                } else {
                    val den = BigInteger.TEN.pow(stripped.scale())
                    of(stripped.unscaledValue(), den)
                }
            }
        }
    }

    data class Decimal(val value: BigDecimal) : MathNumber {
        val normalized: BigDecimal = if (value.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal.ZERO
        } else {
            value.round(MathPrecision.INTERNAL_MC).stripTrailingZeros()
        }

        override fun isZero(): Boolean = normalized.compareTo(BigDecimal.ZERO) == 0

        override fun toDouble(): Double = normalized.toDouble()

        override fun toBigDecimal(mc: MathContext): BigDecimal =
            if (isZero()) BigDecimal.ZERO else normalized.round(mc).stripTrailingZeros()

        companion object {
            fun of(value: BigDecimal): MathNumber {
                val absVal = value.abs()
                if (absVal.compareTo(MathPrecision.OVERFLOW_LIMIT) >= 0) {
                    throw CalculatorException(CalculatorError.MathError, message = "Overflow")
                }
                if (value.compareTo(BigDecimal.ZERO) == 0) return Rational.ZERO
                return Decimal(value.round(MathPrecision.INTERNAL_MC).stripTrailingZeros())
            }

            fun ofDouble(d: Double): MathNumber {
                if (d.isNaN() || d.isInfinite()) {
                    throw CalculatorException(CalculatorError.MathError, message = "Invalid floating value")
                }
                if (abs(d) >= MathPrecision.OVERFLOW_DOUBLE) {
                    throw CalculatorException(CalculatorError.MathError, message = "Overflow")
                }
                if (d == 0.0 || abs(d) < 1e-100) return Rational.ZERO
                // Round through 15-digit Casio internal precision to suppress binary artifacts
                val bd = BigDecimal(d, MathPrecision.CASIO_INTERNAL_MC).stripTrailingZeros()
                return Decimal(bd)
            }
        }
    }

    /**
     * Exact quadratic radical expression: rationalPart + Σ (coeff * √radicand),
     * where every radicand key is square-free and > 1, and every coeff is non-zero.
     */
    data class Radical(
        val rationalPart: Rational,
        val terms: Map<BigInteger, Rational>,
    ) : MathNumber {
        override fun isZero(): Boolean = rationalPart.isZero() && terms.isEmpty()

        override fun toDouble(): Double {
            var acc = rationalPart.toDouble()
            terms.forEach { (rad, coeff) ->
                acc += coeff.toDouble() * kotlin.math.sqrt(rad.toDouble())
            }
            return acc
        }

        override fun toBigDecimal(mc: MathContext): BigDecimal {
            var acc = rationalPart.toBigDecimal(mc)
            terms.forEach { (rad, coeff) ->
                val sqrtBd = sqrtBigDecimal(BigDecimal(rad), MathPrecision.INTERNAL_MC)
                acc = acc.add(coeff.toBigDecimal(MathPrecision.INTERNAL_MC).multiply(sqrtBd, MathPrecision.INTERNAL_MC), MathPrecision.INTERNAL_MC)
            }
            return acc.round(mc).stripTrailingZeros()
        }

        fun negate(): Radical = Radical(
            rationalPart.negate(),
            terms.mapValues { it.value.negate() },
        )

        companion object {
            fun simplify(rationalPart: Rational, rawTerms: Map<BigInteger, Rational>): MathNumber {
                var rPart = rationalPart
                val cleaned = sortedMapOf<BigInteger, Rational>()
                rawTerms.forEach { (rad, coeff) ->
                    if (!coeff.isZero()) {
                        if (rad == BigInteger.ONE) {
                            rPart += coeff
                        } else {
                            val (outside, inside) = factorSquareFree(rad)
                            val scaled = coeff * Rational.of(outside)
                            if (inside == BigInteger.ONE) {
                                rPart += scaled
                            } else {
                                val next = (cleaned[inside] ?: Rational.ZERO) + scaled
                                if (next.isZero()) cleaned.remove(inside) else cleaned[inside] = next
                            }
                        }
                    }
                }
                return if (cleaned.isEmpty()) rPart else Radical(rPart, cleaned.toMap())
            }

            fun ofSqrt(value: Rational): MathNumber? {
                if (value.isNegative) return null
                if (value.isZero()) return Rational.ZERO
                if (value == Rational.ONE) return Rational.ONE
                // Only keep exact symbolic radical for manageable denominators/numerators
                if (value.num.bitLength() > 48 || value.den.bitLength() > 48) return null
                val (numOut, numIn) = factorSquareFree(value.num)
                val (denOut, denIn) = factorSquareFree(value.den)
                // sqrt(num / den) = (numOut / (denOut * denIn)) * sqrt(numIn * denIn)
                val combinedRad = numIn.multiply(denIn)
                val coeff = Rational.of(numOut, denOut.multiply(denIn))
                return if (combinedRad == BigInteger.ONE) {
                    coeff
                } else {
                    Radical(Rational.ZERO, mapOf(combinedRad to coeff))
                }
            }

            /**
             * Factors positive integer n into (outside, squareFreeInside) such that n = outside² * inside.
             */
            fun factorSquareFree(n: BigInteger): Pair<BigInteger, BigInteger> {
                if (n <= BigInteger.ONE) return BigInteger.ONE to n
                var remaining = n
                var outside = BigInteger.ONE
                var d = BigInteger.valueOf(2)
                var limit = 0
                while (d.multiply(d) <= remaining && limit < 10_000) {
                    val d2 = d.multiply(d)
                    while (remaining.mod(d2) == BigInteger.ZERO) {
                        outside = outside.multiply(d)
                        remaining = remaining.divide(d2)
                    }
                    d = if (d == BigInteger.valueOf(2)) BigInteger.valueOf(3) else d.add(BigInteger.valueOf(2))
                    limit++
                }
                return outside to remaining
            }
        }
    }

    /**
     * Exact rational multiple of π (e.g., π/2, 2π, -π/6).
     */
    data class PiMultiple(val coeff: Rational) : MathNumber {
        override fun isZero(): Boolean = coeff.isZero()

        override fun toDouble(): Double = coeff.toDouble() * Math.PI

        override fun toBigDecimal(mc: MathContext): BigDecimal =
            coeff.toBigDecimal(MathPrecision.INTERNAL_MC)
                .multiply(MathConstants.PI_BD, MathPrecision.INTERNAL_MC)
                .round(mc)
                .stripTrailingZeros()

        companion object {
            fun of(coeff: Rational): MathNumber =
                if (coeff.isZero()) Rational.ZERO else PiMultiple(coeff)
        }
    }

    /**
     * Complex number representation (used in Phase 3 Mode 2 and polynomial roots).
     */
    data class ComplexValue(val real: Double, val imag: Double) : MathNumber {
        override fun isZero(): Boolean = abs(real) < MathPrecision.ZERO_EPS && abs(imag) < MathPrecision.ZERO_EPS

        override fun toDouble(): Double {
            if (abs(imag) > MathPrecision.ZERO_EPS) {
                throw CalculatorException(CalculatorError.MathError, message = "Non-real value")
            }
            return real
        }

        override fun toBigDecimal(mc: MathContext): BigDecimal =
            BigDecimal(toDouble(), mc).stripTrailingZeros()
    }

    /**
     * Dual output result used by Pol(x,y) -> (r, θ) and Rec(r,θ) -> (x, y).
     */
    data class PairResult(
        val first: MathNumber,
        val second: MathNumber,
        val firstLabel: String,
        val secondLabel: String,
    ) : MathNumber {
        override fun isZero(): Boolean = first.isZero() && second.isZero()
        override fun toDouble(): Double = first.toDouble()
        override fun toBigDecimal(mc: MathContext): BigDecimal = first.toBigDecimal(mc)
    }

    /**
     * Matrix value container (Phase 3 Mode 4).
     */
    data class MatrixValue(
        val rows: Int,
        val cols: Int,
        val data: List<List<Double>>,
    ) : MathNumber {
        override fun isZero(): Boolean = data.all { row -> row.all { abs(it) < MathPrecision.ZERO_EPS } }
        override fun toDouble(): Double = throw CalculatorException(CalculatorError.DimensionError)
        override fun toBigDecimal(mc: MathContext): BigDecimal = throw CalculatorException(CalculatorError.DimensionError)
    }

    /**
     * Vector value container (Phase 3 Mode 5).
     */
    data class VectorValue(val components: List<Double>) : MathNumber {
        override fun isZero(): Boolean = components.all { abs(it) < MathPrecision.ZERO_EPS }
        override fun toDouble(): Double = throw CalculatorException(CalculatorError.DimensionError)
        override fun toBigDecimal(mc: MathContext): BigDecimal = throw CalculatorException(CalculatorError.DimensionError)
    }

    /**
     * Boolean verification result (Phase 3 Mode B Verify).
     */
    data class BooleanResult(val value: Boolean) : MathNumber {
        override fun isZero(): Boolean = !value
        override fun toDouble(): Double = if (value) 1.0 else 0.0
        override fun toBigDecimal(mc: MathContext): BigDecimal = if (value) BigDecimal.ONE else BigDecimal.ZERO
    }
}

internal fun sqrtBigDecimal(x: BigDecimal, mc: MathContext): BigDecimal {
    if (x.signum() < 0) throw CalculatorException(CalculatorError.MathError, message = "Negative sqrt")
    if (x.signum() == 0) return BigDecimal.ZERO
    val two = BigDecimal.valueOf(2)
    var guess = BigDecimal(kotlin.math.sqrt(x.toDouble()), mc)
    if (guess.signum() == 0) guess = x.divide(two, mc)
    repeat(8) {
        val next = guess.add(x.divide(guess, mc), mc).divide(two, mc)
        if (next.compareTo(guess) == 0) return next
        guess = next
    }
    return guess
}
