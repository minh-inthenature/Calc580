package com.calc580

import com.calc580.core.errors.CalculatorError
import com.calc580.core.formatting.ResultFormatterImpl
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.EvaluationContext
import com.calc580.core.math.ExpressionEvaluator
import com.calc580.core.parser.PrattParser
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

@RunWith(Parameterized::class)
class ExactArithmeticTest(
    private val expr: String,
    private val expected: String,
    private val angleUnit: AngleUnit,
) {
    @Test
    fun evaluatesToExpectedExactOrCleanResult() {
        val settings = CalculatorSettings(angleUnit = angleUnit)
        val ast = PrattParser.parse(expr)
        val result = ExpressionEvaluator.evaluate(ast, EvaluationContext(settings = settings))
        val formatted = ResultFormatterImpl.format(result, settings)
        assertEquals("Failed for '$expr' ($angleUnit)", expected, formatted)
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} => {1} [{2}]")
        fun data(): List<Array<Any>> = listOf(
            // Required prompt examples
            arrayOf("1/2 + 1/3", "5/6", AngleUnit.DEG),
            arrayOf("sqrt(8)", "2√2", AngleUnit.DEG),
            arrayOf("sqrt(2) * sqrt(2)", "2", AngleUnit.DEG),
            arrayOf("sin(30)", "1/2", AngleUnit.DEG),
            arrayOf("cos(60)", "1/2", AngleUnit.DEG),
            arrayOf("tan(45)", "1", AngleUnit.DEG),
            arrayOf("sin(π/2)", "1", AngleUnit.RAD),
            arrayOf("log(2,8)", "3", AngleUnit.DEG),
            arrayOf("5!", "120", AngleUnit.DEG),
            arrayOf("10 nCr 3", "120", AngleUnit.DEG),
            arrayOf("10 nPr 3", "720", AngleUnit.DEG),
            arrayOf("GCD(48,18)", "6", AngleUnit.DEG),
            arrayOf("LCM(12,18)", "36", AngleUnit.DEG),
            arrayOf("0.1 + 0.2", "0.3", AngleUnit.DEG),
            arrayOf("-2^2", "-4", AngleUnit.DEG),
            arrayOf("(-2)^2", "4", AngleUnit.DEG),

            // Rational arithmetic
            arrayOf("1/4 + 1/4", "1/2", AngleUnit.DEG),
            arrayOf("1/3 + 1/6", "1/2", AngleUnit.DEG),
            arrayOf("3/4 - 1/2", "1/4", AngleUnit.DEG),
            arrayOf("2/3 * 3/5", "2/5", AngleUnit.DEG),
            arrayOf("(5/6) / (2/3)", "5/4", AngleUnit.DEG),
            arrayOf("1/2 + 1/3 + 1/6", "1", AngleUnit.DEG),
            arrayOf("7/8 - 3/8", "1/2", AngleUnit.DEG),
            arrayOf("-3/4 + 1/4", "-1/2", AngleUnit.DEG),
            arrayOf("(-2/3) * (-9/4)", "3/2", AngleUnit.DEG),
            arrayOf("100/25", "4", AngleUnit.DEG),
            arrayOf("0/5", "0", AngleUnit.DEG),
            arrayOf("1/7 + 2/7 + 4/7", "1", AngleUnit.DEG),
            arrayOf("1/10 + 2/10", "3/10", AngleUnit.DEG),
            arrayOf("1 - 1/3", "2/3", AngleUnit.DEG),
            arrayOf("2 + 1/2", "5/2", AngleUnit.DEG),
            arrayOf("11/12 - 5/12", "1/2", AngleUnit.DEG),
            arrayOf("3/7 * 14/9", "2/3", AngleUnit.DEG),
            arrayOf("(1/2)^3", "1/8", AngleUnit.DEG),
            arrayOf("(2/3)^2", "4/9", AngleUnit.DEG),
            arrayOf("(3/2)^-1", "2/3", AngleUnit.DEG),
            arrayOf("(2/5)^-2", "25/4", AngleUnit.DEG),
            arrayOf("2^-3", "1/8", AngleUnit.DEG),
            arrayOf("10^0", "1", AngleUnit.DEG),
            arrayOf("5^0", "1", AngleUnit.DEG),
            arrayOf("(-1)^3", "-1", AngleUnit.DEG),
            arrayOf("(-1)^4", "1", AngleUnit.DEG),

            // Decimal artifact prevention
            arrayOf("0.1 + 0.1 + 0.1", "0.3", AngleUnit.DEG),
            arrayOf("0.3 - 0.1", "0.2", AngleUnit.DEG),
            arrayOf("1.2 - 0.2", "1", AngleUnit.DEG),
            arrayOf("0.7 + 0.1", "0.8", AngleUnit.DEG),
            arrayOf("2.5 * 0.4", "1", AngleUnit.DEG),
            arrayOf("1.5 / 0.5", "3", AngleUnit.DEG),
            arrayOf("0.01 + 0.02", "0.03", AngleUnit.DEG),
            arrayOf("100 * 0.07", "7", AngleUnit.DEG),
            arrayOf("19.99 + 0.01", "20", AngleUnit.DEG),
            arrayOf("0.125 * 8", "1", AngleUnit.DEG),
            arrayOf("0.25 + 0.75", "1", AngleUnit.DEG),
            arrayOf("1.005 + 0.005", "1.01", AngleUnit.DEG),
            arrayOf("50%", "1/2", AngleUnit.DEG),
            arrayOf("25%", "1/4", AngleUnit.DEG),
            arrayOf("200 * 15%", "30", AngleUnit.DEG),
            arrayOf("120 * 10%", "12", AngleUnit.DEG),

            // Exact radicals & rationalization
            arrayOf("sqrt(1)", "1", AngleUnit.DEG),
            arrayOf("sqrt(0)", "0", AngleUnit.DEG),
            arrayOf("sqrt(4)", "2", AngleUnit.DEG),
            arrayOf("sqrt(9)", "3", AngleUnit.DEG),
            arrayOf("sqrt(12)", "2√3", AngleUnit.DEG),
            arrayOf("sqrt(18)", "3√2", AngleUnit.DEG),
            arrayOf("sqrt(20)", "2√5", AngleUnit.DEG),
            arrayOf("sqrt(27)", "3√3", AngleUnit.DEG),
            arrayOf("sqrt(32)", "4√2", AngleUnit.DEG),
            arrayOf("sqrt(50)", "5√2", AngleUnit.DEG),
            arrayOf("sqrt(72)", "6√2", AngleUnit.DEG),
            arrayOf("sqrt(1/4)", "1/2", AngleUnit.DEG),
            arrayOf("sqrt(1/2)", "(√2)/2", AngleUnit.DEG),
            arrayOf("sqrt(2) + sqrt(2)", "2√2", AngleUnit.DEG),
            arrayOf("sqrt(8) + sqrt(2)", "3√2", AngleUnit.DEG),
            arrayOf("sqrt(18) - sqrt(2)", "2√2", AngleUnit.DEG),
            arrayOf("sqrt(2) * sqrt(3)", "√6", AngleUnit.DEG),
            arrayOf("sqrt(3) * sqrt(12)", "6", AngleUnit.DEG),
            arrayOf("1 / sqrt(2)", "(√2)/2", AngleUnit.DEG),
            arrayOf("2 / sqrt(2)", "√2", AngleUnit.DEG),
            arrayOf("3 / sqrt(3)", "√3", AngleUnit.DEG),
            arrayOf("(sqrt(2) + 1) * (sqrt(2) - 1)", "1", AngleUnit.DEG),
            arrayOf("(sqrt(3) + 1)^2", "4+2√3", AngleUnit.DEG),
            arrayOf("sqrt(2)^2", "2", AngleUnit.DEG),
            arrayOf("sqrt(3)^2", "3", AngleUnit.DEG),
            arrayOf("cbrt(8)", "2", AngleUnit.DEG),
            arrayOf("cbrt(27)", "3", AngleUnit.DEG),
            arrayOf("cbrt(-8)", "-2", AngleUnit.DEG),
            arrayOf("cbrt(-27)", "-3", AngleUnit.DEG),

            // Exact trig in DEG, RAD, GRA
            arrayOf("sin(0)", "0", AngleUnit.DEG),
            arrayOf("sin(90)", "1", AngleUnit.DEG),
            arrayOf("sin(180)", "0", AngleUnit.DEG),
            arrayOf("sin(270)", "-1", AngleUnit.DEG),
            arrayOf("sin(360)", "0", AngleUnit.DEG),
            arrayOf("sin(-30)", "-1/2", AngleUnit.DEG),
            arrayOf("sin(150)", "1/2", AngleUnit.DEG),
            arrayOf("sin(210)", "-1/2", AngleUnit.DEG),
            arrayOf("sin(330)", "-1/2", AngleUnit.DEG),
            arrayOf("cos(0)", "1", AngleUnit.DEG),
            arrayOf("cos(90)", "0", AngleUnit.DEG),
            arrayOf("cos(180)", "-1", AngleUnit.DEG),
            arrayOf("cos(270)", "0", AngleUnit.DEG),
            arrayOf("cos(120)", "-1/2", AngleUnit.DEG),
            arrayOf("tan(0)", "0", AngleUnit.DEG),
            arrayOf("tan(180)", "0", AngleUnit.DEG),
            arrayOf("tan(-45)", "-1", AngleUnit.DEG),
            arrayOf("cos(0)", "1", AngleUnit.RAD),
            arrayOf("cos(π)", "-1", AngleUnit.RAD),
            arrayOf("cos(π/3)", "1/2", AngleUnit.RAD),
            arrayOf("sin(π/6)", "1/2", AngleUnit.RAD),
            arrayOf("tan(π/4)", "1", AngleUnit.RAD),
            arrayOf("sin(π)", "0", AngleUnit.RAD),
            arrayOf("sin(100)", "1", AngleUnit.GRA),
            arrayOf("cos(200)", "-1", AngleUnit.GRA),
            arrayOf("tan(50)", "1", AngleUnit.GRA),
            arrayOf("sin⁻¹(0.5)", "30", AngleUnit.DEG),
            arrayOf("sin⁻¹(1)", "90", AngleUnit.DEG),
            arrayOf("cos⁻¹(0.5)", "60", AngleUnit.DEG),
            arrayOf("cos⁻¹(0)", "90", AngleUnit.DEG),
            arrayOf("tan⁻¹(1)", "45", AngleUnit.DEG),
            arrayOf("tan⁻¹(0)", "0", AngleUnit.DEG),
            arrayOf("sin⁻¹(1)", "π/2", AngleUnit.RAD),
            arrayOf("cos⁻¹(-1)", "π", AngleUnit.RAD),
            arrayOf("tan⁻¹(1)", "π/4", AngleUnit.RAD),

            // Logs & Exponentials
            arrayOf("log(1)", "0", AngleUnit.DEG),
            arrayOf("log(10)", "1", AngleUnit.DEG),
            arrayOf("log(100)", "2", AngleUnit.DEG),
            arrayOf("log(1000)", "3", AngleUnit.DEG),
            arrayOf("log(0.1)", "-1", AngleUnit.DEG),
            arrayOf("log(2,1)", "0", AngleUnit.DEG),
            arrayOf("log(2,2)", "1", AngleUnit.DEG),
            arrayOf("log(2,16)", "4", AngleUnit.DEG),
            arrayOf("log(3,27)", "3", AngleUnit.DEG),
            arrayOf("log(5,125)", "3", AngleUnit.DEG),
            arrayOf("log(2,0.5)", "-1", AngleUnit.DEG),
            arrayOf("ln(1)", "0", AngleUnit.DEG),

            // Integer functions & combinatorics
            arrayOf("0!", "1", AngleUnit.DEG),
            arrayOf("1!", "1", AngleUnit.DEG),
            arrayOf("2!", "2", AngleUnit.DEG),
            arrayOf("3!", "6", AngleUnit.DEG),
            arrayOf("4!", "24", AngleUnit.DEG),
            arrayOf("6!", "720", AngleUnit.DEG),
            arrayOf("7!", "5040", AngleUnit.DEG),
            arrayOf("8!", "40320", AngleUnit.DEG),
            arrayOf("9!", "362880", AngleUnit.DEG),
            arrayOf("10!", "3628800", AngleUnit.DEG),
            arrayOf("5 nCr 0", "1", AngleUnit.DEG),
            arrayOf("5 nCr 5", "1", AngleUnit.DEG),
            arrayOf("6 nCr 2", "15", AngleUnit.DEG),
            arrayOf("5 nPr 2", "20", AngleUnit.DEG),
            arrayOf("5 nPr 5", "120", AngleUnit.DEG),
            arrayOf("GCD(12,18)", "6", AngleUnit.DEG),
            arrayOf("GCD(17,13)", "1", AngleUnit.DEG),
            arrayOf("GCD(0,9)", "9", AngleUnit.DEG),
            arrayOf("LCM(4,6)", "12", AngleUnit.DEG),
            arrayOf("LCM(7,5)", "35", AngleUnit.DEG),
            arrayOf("Int(3.9)", "3", AngleUnit.DEG),
            arrayOf("Int(-3.9)", "-3", AngleUnit.DEG),
            arrayOf("floor(3.9)", "3", AngleUnit.DEG),
            arrayOf("floor(-3.1)", "-4", AngleUnit.DEG),
            arrayOf("abs(-7)", "7", AngleUnit.DEG),
            arrayOf("abs(7)", "7", AngleUnit.DEG),
            arrayOf("abs(0)", "0", AngleUnit.DEG),
            arrayOf("π + π", "2π", AngleUnit.DEG),
            arrayOf("π/2 + π/2", "π", AngleUnit.DEG),
            arrayOf("2π - π/3", "5π/3", AngleUnit.DEG),
        )
    }
}
