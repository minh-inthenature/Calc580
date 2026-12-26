package com.calc580.core.formatting

import com.calc580.core.math.ExactArithmetic
import com.calc580.core.math.MathNumber
import com.calc580.core.math.MathPrecision
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.ComplexResultFormat
import com.calc580.core.settings.DecimalMark
import com.calc580.core.settings.FractionResultFormat
import com.calc580.core.settings.InputOutputFormat
import com.calc580.core.settings.NumberFormat
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.log10

/**
 * Presentation-boundary formatter for all MathNumber types.
 * Never mutates the underlying stored MathNumber.
 */
object ResultFormatterImpl : ResultFormatter {

    override val isImplementedInCurrentPhase: Boolean = true

    private val siPrefixes = mapOf(
        -12 to "p", -9 to "n", -6 to "μ", -3 to "m",
        3 to "k", 6 to "M", 9 to "G", 12 to "T", 15 to "P",
    )

    fun format(
        value: MathNumber,
        settings: CalculatorSettings = CalculatorSettings(),
        forceDecimal: Boolean = false,
        engShift: Int = 0,
        showPrimeFactors: Boolean = false,
        showDms: Boolean = false,
    ): String {
        if (showDms) {
            return formatDms(value.toDouble())
        }
        if (showPrimeFactors && value is MathNumber.Rational && value.isInteger && value.num.signum() > 0 && value.num.bitLength() < 62) {
            return formatPrimeFactors(value.num.toLong())
        }
        if (value is MathNumber.BooleanResult) {
            return if (value.value) "True" else "False"
        }
        if (value is MathNumber.PairResult) {
            return "${value.firstLabel}=${format(value.first, settings, forceDecimal = true)}, ${value.secondLabel}=${format(value.second, settings, forceDecimal = true)}"
        }
        if (value is MathNumber.ComplexValue) {
            return formatComplex(value, settings)
        }
        if (value is MathNumber.MatrixValue) {
            return "[${value.rows}×${value.cols} Matrix]"
        }
        if (value is MathNumber.VectorValue) {
            return "(" + value.components.joinToString(", ") { formatDecimalDouble(it, settings) } + ")"
        }

        val wantExact = !forceDecimal &&
            (settings.ioFormat == InputOutputFormat.MATH_MATH || settings.ioFormat == InputOutputFormat.LINE_LINE) &&
            engShift == 0 &&
            settings.numberFormat != NumberFormat.FIX &&
            settings.numberFormat != NumberFormat.SCI

        if (wantExact) {
            when (value) {
                is MathNumber.Rational -> return formatRational(value, settings)
                is MathNumber.Radical -> return formatRadical(value, settings)
                is MathNumber.PiMultiple -> return formatPiMultiple(value, settings)
                else -> Unit
            }
        }

        if (engShift != 0 || (settings.engineerSymbol && shouldUseEngineering(value))) {
            return formatEngineering(value.toDouble(), settings, engShift)
        }

        return formatDecimal(value.toBigDecimal(MathPrecision.INTERNAL_MC), settings)
    }

    private fun shouldUseEngineering(value: MathNumber): Boolean {
        val d = abs(value.toDouble())
        return d != 0.0 && (d >= 1000.0 || d < 0.01)
    }

    fun formatRational(r: MathNumber.Rational, settings: CalculatorSettings): String {
        if (r.isInteger) {
            val s = r.num.toString()
            return if (s.length > 10) {
                formatDecimal(BigDecimal(r.num), settings)
            } else {
                applyDigitSeparator(s, settings)
            }
        }
        if (settings.fractionFormat == FractionResultFormat.MIXED) {
            val absNum = r.num.abs()
            if (absNum > r.den) {
                val whole = absNum.divide(r.den)
                val rem = absNum.mod(r.den)
                val sign = if (r.isNegative) "-" else ""
                return "$sign$whole ${rem}/${r.den}"
            }
        }
        return "${r.num}/${r.den}"
    }

    fun formatRadical(rad: MathNumber.Radical, settings: CalculatorSettings): String {
        val parts = mutableListOf<String>()
        if (!rad.rationalPart.isZero()) {
            parts.add(formatRational(rad.rationalPart, settings))
        }
        rad.terms.forEach { (radicand, coeff) ->
            val absC = coeff.abs()
            val sign = if (coeff.isNegative) "-" else if (parts.isNotEmpty()) "+" else ""
            val termStr = when {
                absC == MathNumber.Rational.ONE -> "${sign}√$radicand"
                absC.isInteger -> "${sign}${absC.num}√$radicand"
                absC.num == BigInteger.ONE -> "${sign}(√$radicand)/${absC.den}"
                else -> "${sign}(${absC.num}√$radicand)/${absC.den}"
            }
            parts.add(termStr)
        }
        return if (parts.isEmpty()) "0" else parts.joinToString("")
    }

    fun formatPiMultiple(p: MathNumber.PiMultiple, settings: CalculatorSettings): String {
        val c = p.coeff
        return when {
            c.isZero() -> "0"
            c == MathNumber.Rational.ONE -> "π"
            c == MathNumber.Rational.MINUS_ONE -> "-π"
            c.isInteger -> "${c.num}π"
            c.num == BigInteger.ONE -> "π/${c.den}"
            c.num == BigInteger.ONE.negate() -> "-π/${c.den}"
            else -> "${c.num}π/${c.den}"
        }
    }

    fun formatComplex(c: MathNumber.ComplexValue, settings: CalculatorSettings): String {
        val r = if (abs(c.real) < 1e-12) 0.0 else c.real
        val im = if (abs(c.imag) < 1e-12) 0.0 else c.imag
        if (settings.complexFormat == ComplexResultFormat.POLAR) {
            val mag = hypot(r, im)
            val ang = ExactArithmetic.fromRadians(atan2(im, r), settings.angleUnit)
            return "${formatDecimalDouble(mag, settings)}∠${formatDecimalDouble(ang, settings)}"
        }
        if (im == 0.0) return formatDecimalDouble(r, settings)
        val imAbs = abs(im)
        val imStr = if (abs(imAbs - 1.0) < 1e-12) "i" else "${formatDecimalDouble(imAbs, settings)}i"
        if (r == 0.0) return if (im < 0) "-$imStr" else imStr
        val sign = if (im < 0) "-" else "+"
        return "${formatDecimalDouble(r, settings)}$sign$imStr"
    }

    fun formatDecimalDouble(d: Double, settings: CalculatorSettings): String {
        if (d.isNaN() || d.isInfinite()) return "Math ERROR"
        if (abs(d) < 1e-13) return "0"
        val bd = BigDecimal(d, MathPrecision.CASIO_INTERNAL_MC).stripTrailingZeros()
        return formatDecimal(bd, settings)
    }

    fun formatDecimal(raw: BigDecimal, settings: CalculatorSettings): String {
        if (raw.compareTo(BigDecimal.ZERO) == 0) return "0"
        val absVal = raw.abs()

        val result = when (settings.numberFormat) {
            NumberFormat.FIX -> {
                val digits = settings.fixDigits.coerceIn(0, 9)
                raw.setScale(digits, RoundingMode.HALF_UP).toPlainString()
            }
            NumberFormat.SCI -> {
                val sig = settings.sciDigits.coerceIn(1, 10)
                val rounded = raw.round(java.math.MathContext(sig, RoundingMode.HALF_UP))
                formatScientific(rounded, includeZeroExp = true)
            }
            NumberFormat.NORM1 -> {
                // Scientific if |x| >= 10^10 or |x| < 10^-2
                if (absVal >= BigDecimal("1E10") || absVal < BigDecimal("0.01")) {
                    formatScientific(raw.round(MathPrecision.DISPLAY_MC))
                } else {
                    raw.round(MathPrecision.DISPLAY_MC).stripTrailingZeros().toPlainString()
                }
            }
            NumberFormat.NORM2 -> {
                // Scientific if |x| >= 10^10 or |x| < 10^-9
                if (absVal >= BigDecimal("1E10") || absVal < BigDecimal("1E-9")) {
                    formatScientific(raw.round(MathPrecision.DISPLAY_MC))
                } else {
                    raw.round(MathPrecision.DISPLAY_MC).stripTrailingZeros().toPlainString()
                }
            }
        }
        return applyDecimalAndSeparator(result, settings)
    }

    fun formatEngineering(d: Double, settings: CalculatorSettings, shiftSteps: Int = 0): String {
        if (d == 0.0 || abs(d) < 1e-100) return "0"
        val sign = if (d < 0) "-" else ""
        val absD = abs(d)
        val rawExp = floor(log10(absD)).toInt()
        var engExp = Math.floorDiv(rawExp, 3) * 3
        engExp += shiftSteps * 3
        val mantissa = absD / Math.pow(10.0, engExp.toDouble())
        val mStr = BigDecimal(mantissa, MathPrecision.DISPLAY_MC).stripTrailingZeros().toPlainString()
        val prefix = if (settings.engineerSymbol && siPrefixes.containsKey(engExp)) siPrefixes[engExp] else null
        return if (prefix != null) {
            applyDecimalAndSeparator("$sign$mStr$prefix", settings)
        } else if (engExp == 0) {
            applyDecimalAndSeparator("$sign$mStr", settings)
        } else {
            applyDecimalAndSeparator("$sign${mStr}×10^$engExp", settings)
        }
    }

    private fun formatScientific(bd: BigDecimal, includeZeroExp: Boolean = false): String {
        val norm = bd.stripTrailingZeros()
        val sign = if (norm.signum() < 0) "-" else ""
        val absBd = norm.abs()
        val exp = absBd.precision() - absBd.scale() - 1
        val mant = absBd.movePointLeft(exp).stripTrailingZeros().toPlainString()
        return if (exp == 0 && !includeZeroExp) "$sign$mant" else "$sign${mant}×10^$exp"
    }

    fun formatDms(value: Double): String {
        val (d, m, s) = ExactArithmetic.decimalToDms(value)
        val sFormatted = BigDecimal(s, java.math.MathContext(4, RoundingMode.HALF_UP)).stripTrailingZeros().toPlainString()
        return "${d}°${m}'${sFormatted}\""
    }

    fun formatPrimeFactors(n: Long): String {
        val factors = ExactArithmetic.primeFactorize(n)
        if (factors.isEmpty()) return n.toString()
        return factors.joinToString("×") { (p, e) ->
            if (e == 1) p.toString() else "$p^$e"
        }
    }

    private fun applyDecimalAndSeparator(text: String, settings: CalculatorSettings): String {
        val expSplit = text.split("×10^", limit = 2)
        val mainFormatted = applyDigitSeparator(expSplit[0], settings)
        return if (expSplit.size == 2) "$mainFormatted×10^${expSplit[1]}" else mainFormatted
    }

    private fun applyDigitSeparator(numberText: String, settings: CalculatorSettings): String {
        val sep = if (settings.decimalMark == DecimalMark.COMMA) "," else "."
        val groupSep = if (settings.decimalMark == DecimalMark.COMMA) "." else ","
        val dotParts = numberText.split(".", limit = 2)
        val rawInt = dotParts[0]
        val formattedInt = if (settings.digitSeparator) {
            val isNeg = rawInt.startsWith("-")
            val digits = if (isNeg) rawInt.substring(1) else rawInt
            val grouped = digits.reversed().chunked(3).joinToString(groupSep).reversed()
            if (isNeg) "-$grouped" else grouped
        } else {
            rawInt
        }
        return if (dotParts.size == 2) "$formattedInt$sep${dotParts[1]}" else formattedInt
    }
}
