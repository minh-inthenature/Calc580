package com.calc580

import com.calc580.core.errors.CalculatorError
import com.calc580.core.formatting.ResultFormatterImpl
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber
import com.calc580.core.numerical.NumericalCalculus
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.DecimalMark
import com.calc580.core.settings.FractionResultFormat
import com.calc580.core.settings.InputOutputFormat
import com.calc580.core.settings.NumberFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

class NumericalCalculusAndFormattingTest {

    // Integration
    @Test fun integratePolynomialExact() = assertEquals(1.0 / 3.0, NumericalCalculus.integrate({ it * it }, 0.0, 1.0), 1e-10)
    @Test fun integrateCubic() = assertEquals(4.0, NumericalCalculus.integrate({ it * it * it }, 0.0, 2.0), 1e-10)
    @Test fun integrateSin0ToPi() = assertEquals(2.0, NumericalCalculus.integrate(::sin, 0.0, PI), 1e-10)
    @Test fun integrateCos0ToHalfPi() = assertEquals(1.0, NumericalCalculus.integrate(::cos, 0.0, PI / 2.0), 1e-10)
    @Test fun integrateExp0To1() = assertEquals(Math.E - 1.0, NumericalCalculus.integrate(::exp, 0.0, 1.0), 1e-10)
    @Test fun integrateReversedBounds() = assertEquals(-1.0 / 3.0, NumericalCalculus.integrate({ it * it }, 1.0, 0.0), 1e-10)
    @Test fun integrateZeroWidth() = assertEquals(0.0, NumericalCalculus.integrate({ it * it }, 5.0, 5.0), 1e-12)
    @Test fun integrateGaussian() = assertEquals(0.6826894921, NumericalCalculus.integrate({ exp(-0.5 * it * it) / kotlin.math.sqrt(2 * PI) }, -1.0, 1.0), 1e-8)
    @Test fun integrateReciprocal() = assertEquals(Math.log(2.0), NumericalCalculus.integrate({ 1.0 / it }, 1.0, 2.0), 1e-10)
    @Test fun integrateCancelledThrowsTimeout() {
        assertThrows(CalculatorException::class.java) {
            NumericalCalculus.integrate({ it }, 0.0, 1.0, isCancelled = { true })
        }
    }

    // Differentiation
    @Test fun diffXSquared() = assertEquals(6.0, NumericalCalculus.differentiate({ it * it }, 3.0), 1e-7)
    @Test fun diffXCubed() = assertEquals(12.0, NumericalCalculus.differentiate({ it * it * it }, 2.0), 1e-7)
    @Test fun diffSinAt0() = assertEquals(1.0, NumericalCalculus.differentiate(::sin, 0.0), 1e-8)
    @Test fun diffCosAtHalfPi() = assertEquals(-1.0, NumericalCalculus.differentiate(::cos, PI / 2.0), 1e-8)
    @Test fun diffExpAt1() = assertEquals(Math.E, NumericalCalculus.differentiate(::exp, 1.0), 1e-7)
    @Test fun diffLnAt2() = assertEquals(0.5, NumericalCalculus.differentiate({ Math.log(it) }, 2.0), 1e-8)
    @Test fun diffReciprocalAt2() = assertEquals(-0.25, NumericalCalculus.differentiate({ 1.0 / it }, 2.0), 1e-8)

    // Summation & Product
    @Test fun sum1To100() = assertEquals(5050.0, NumericalCalculus.summation({ it.toDouble() }, 1.0, 100.0), 1e-10)
    @Test fun sumSquares1To10() = assertEquals(385.0, NumericalCalculus.summation({ (it * it).toDouble() }, 1.0, 10.0), 1e-10)
    @Test fun sumGeometric() = assertEquals(1023.0, NumericalCalculus.summation({ Math.pow(2.0, it.toDouble()) }, 0.0, 9.0), 1e-10)
    @Test fun sumInvalidBoundsThrows() {
        assertThrows(CalculatorException::class.java) { NumericalCalculus.summation({ it.toDouble() }, 1.5, 5.0) }
        assertThrows(CalculatorException::class.java) { NumericalCalculus.summation({ it.toDouble() }, 10.0, 1.0) }
    }
    @Test fun product1To5Factorial() = assertEquals(120.0, NumericalCalculus.product({ it.toDouble() }, 1.0, 5.0), 1e-10)
    @Test fun product1To7Factorial() = assertEquals(5040.0, NumericalCalculus.product({ it.toDouble() }, 1.0, 7.0), 1e-10)

    // Root solving (SOLVE)
    @Test fun solveLinear() = assertEquals(2.5, NumericalCalculus.solveRoot({ 2 * it - 5 }, 0.0), 1e-10)
    @Test fun solveSqrt2() = assertEquals(Math.sqrt(2.0), NumericalCalculus.solveRoot({ it * it - 2 }, 1.0), 1e-10)
    @Test fun solveNegSqrt2() = assertEquals(-Math.sqrt(2.0), NumericalCalculus.solveRoot({ it * it - 2 }, -1.0), 1e-10)
    @Test fun solveCubic() = assertEquals(2.0, NumericalCalculus.solveRoot({ it * it * it - 8 }, 1.5), 1e-10)
    @Test fun solveCosXEqX() = assertEquals(0.7390851332, NumericalCalculus.solveRoot({ cos(it) - it }, 0.5), 1e-9)
    @Test fun solveExpMinus3() = assertEquals(Math.log(3.0), NumericalCalculus.solveRoot({ exp(it) - 3 }, 1.0), 1e-10)
    @Test fun solveNoRealRootThrows() {
        val ex = assertThrows(CalculatorException::class.java) {
            NumericalCalculus.solveRoot({ it * it + 1 }, 0.5)
        }
        assertEquals(CalculatorError.CanNotSolveError, ex.error)
    }

    // Formatting boundaries
    @Test fun formatImproperAndMixed() {
        val r = MathNumber.Rational.of(7, 3)
        assertEquals("7/3", ResultFormatterImpl.format(r, CalculatorSettings(fractionFormat = FractionResultFormat.IMPROPER)))
        assertEquals("2 1/3", ResultFormatterImpl.format(r, CalculatorSettings(fractionFormat = FractionResultFormat.MIXED)))
        val neg = MathNumber.Rational.of(-7, 3)
        assertEquals("-2 1/3", ResultFormatterImpl.format(neg, CalculatorSettings(fractionFormat = FractionResultFormat.MIXED)))
    }

    @Test fun formatFixSciNorm1Norm2() {
        val v = MathNumber.Decimal.ofDouble(3.14159265)
        assertEquals("3.14", ResultFormatterImpl.format(v, CalculatorSettings(numberFormat = NumberFormat.FIX, fixDigits = 2)))
        assertEquals("3.142", ResultFormatterImpl.format(v, CalculatorSettings(numberFormat = NumberFormat.FIX, fixDigits = 3)))
        assertEquals("3", ResultFormatterImpl.format(v, CalculatorSettings(numberFormat = NumberFormat.FIX, fixDigits = 0)))
        assertEquals("3.14×10^0", ResultFormatterImpl.format(v, CalculatorSettings(numberFormat = NumberFormat.SCI, sciDigits = 3)))

        val small = MathNumber.Decimal.ofDouble(0.0005)
        assertEquals("5×10^-4", ResultFormatterImpl.format(small, CalculatorSettings(numberFormat = NumberFormat.NORM1)))
        assertEquals("0.0005", ResultFormatterImpl.format(small, CalculatorSettings(numberFormat = NumberFormat.NORM2)))
    }

    @Test fun formatDecimalOutputMode() {
        val r = MathNumber.Rational.of(1, 2)
        assertEquals("0.5", ResultFormatterImpl.format(r, CalculatorSettings(ioFormat = InputOutputFormat.MATH_DEC)))
        assertEquals("0.5", ResultFormatterImpl.format(r, CalculatorSettings(ioFormat = InputOutputFormat.LINE_DEC)))
        assertEquals("1/2", ResultFormatterImpl.format(r, CalculatorSettings(ioFormat = InputOutputFormat.MATH_MATH)))
    }

    @Test fun formatEngineeringAndSiPrefixes() {
        assertEquals("1.23k", ResultFormatterImpl.formatEngineering(1230.0, CalculatorSettings(engineerSymbol = true)))
        assertEquals("4.5m", ResultFormatterImpl.formatEngineering(0.0045, CalculatorSettings(engineerSymbol = true)))
        assertEquals("2.5×10^3", ResultFormatterImpl.formatEngineering(2500.0, CalculatorSettings(engineerSymbol = false)))
        assertEquals("2500", ResultFormatterImpl.formatEngineering(2500.0, CalculatorSettings(engineerSymbol = false), shiftSteps = -1))
    }

    @Test fun formatDigitSeparatorAndCommaMark() {
        val n = MathNumber.Rational.of(1234567)
        assertEquals("1,234,567", ResultFormatterImpl.format(n, CalculatorSettings(digitSeparator = true, decimalMark = DecimalMark.DOT)))
        assertEquals("1.234.567", ResultFormatterImpl.format(n, CalculatorSettings(digitSeparator = true, decimalMark = DecimalMark.COMMA)))
        val d = MathNumber.Decimal.ofDouble(1234.5)
        assertEquals("1.234,5", ResultFormatterImpl.format(d, CalculatorSettings(digitSeparator = true, decimalMark = DecimalMark.COMMA)))
    }

    @Test fun formatPrimeFactorizationAndDms() {
        assertEquals("2^2×3^2×5", ResultFormatterImpl.formatPrimeFactors(180))
        assertEquals("2×3×5×7", ResultFormatterImpl.formatPrimeFactors(210))
        assertEquals("13", ResultFormatterImpl.formatPrimeFactors(13))
        assertEquals("12°30'0\"", ResultFormatterImpl.formatDms(12.5))
        assertTrue(ResultFormatterImpl.formatDms(1.5083333333).startsWith("1°30'30"))
    }
}
