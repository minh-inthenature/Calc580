package com.calc580

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.EvaluationContext
import com.calc580.core.math.ExpressionEvaluator
import com.calc580.core.parser.PrattParser
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrattParserAndPrecedenceTest {

    private fun eval(expr: String, unit: AngleUnit = AngleUnit.DEG): Double =
        ExpressionEvaluator.evaluate(
            PrattParser.parse(expr),
            EvaluationContext(settings = CalculatorSettings(angleUnit = unit)),
        ).toDouble()

    private fun expectError(expr: String, expected: CalculatorError) {
        try {
            val ast = PrattParser.parse(expr)
            ExpressionEvaluator.evaluate(ast)
            throw AssertionError("Expected $expected for '$expr' but succeeded")
        } catch (e: CalculatorException) {
            assertEquals("Wrong error for '$expr'", expected, e.error)
        }
    }

    @Test fun unaryMinusVsPower() {
        assertEquals(-4.0, eval("-2^2"), 1e-12)
        assertEquals(4.0, eval("(-2)^2"), 1e-12)
        assertEquals(-8.0, eval("-2^3"), 1e-12)
        assertEquals(-8.0, eval("(-2)^3"), 1e-12)
        assertEquals(16.0, eval("(-2)^4"), 1e-12)
        assertEquals(-16.0, eval("-2^4"), 1e-12)
    }

    @Test fun rightAssociativePower() {
        assertEquals(512.0, eval("2^3^2"), 1e-12)
        assertEquals(64.0, eval("(2^3)^2"), 1e-12)
        assertEquals(1.0, eval("2^0^5"), 1e-12)
    }

    @Test fun pemdasAndLeftAssociativity() {
        assertEquals(14.0, eval("2+3*4"), 1e-12)
        assertEquals(20.0, eval("(2+3)*4"), 1e-12)
        assertEquals(1.0, eval("10-6-3"), 1e-12)
        assertEquals(2.0, eval("24/6/2"), 1e-12)
        assertEquals(7.0, eval("10-3+0"), 1e-12)
        assertEquals(1.0, eval("10/2/5"), 1e-12)
    }

    @Test fun implicitMultiplication() {
        assertEquals(6.0, eval("2(3)"), 1e-12)
        assertEquals(21.0, eval("(1+2)(3+4)"), 1e-12)
        assertEquals(2 * Math.PI, eval("2π"), 1e-12)
        assertEquals(2 * Math.E, eval("2e"), 1e-12)
        assertEquals(1.0, eval("2sin(30)"), 1e-12)
        assertEquals(2 * Math.sqrt(2.0), eval("2√(2)"), 1e-12)
        assertEquals(12.0, eval("2(3)(2)"), 1e-12)
        assertEquals(1.0, eval("2(3)/6"), 1e-12)
        assertEquals(1.0, eval("6÷2(3)"), 1e-12) // Casio implicit mul tighter than ÷
    }

    @Test fun postfixPrecedence() {
        assertEquals(120.0, eval("5!"), 1e-12)
        assertEquals(121.0, eval("5!+1"), 1e-12)
        assertEquals(240.0, eval("2*5!"), 1e-12)
        assertEquals(9.0, eval("3²"), 1e-12)
        assertEquals(27.0, eval("3³"), 1e-12)
        assertEquals(0.25, eval("4⁻¹"), 1e-12)
        assertEquals(-4.0, eval("-2²"), 1e-12)
        assertEquals(4.0, eval("(-2)²"), 1e-12)
    }

    @Test fun scientificNotation() {
        assertEquals(2500.0, eval("2.5×10^3"), 1e-12)
        assertEquals(0.003, eval("3×10^-3"), 1e-12)
        assertEquals(1e5, eval("1×10^5"), 1e-6)
        assertEquals(2.5e-2, eval("2.5E-2"), 1e-12)
    }

    @Test fun multiStatementEvaluation() {
        assertEquals(9.0, eval("1+1:2+3:4+5"), 1e-12)
    }

    @Test fun hyperbolicFunctions() {
        assertEquals(0.0, eval("sinh(0)"), 1e-12)
        assertEquals(1.0, eval("cosh(0)"), 1e-12)
        assertEquals(0.0, eval("tanh(0)"), 1e-12)
        assertEquals(Math.sinh(1.5), eval("sinh(1.5)"), 1e-11)
        assertEquals(Math.cosh(1.5), eval("cosh(1.5)"), 1e-11)
        assertEquals(Math.tanh(1.5), eval("tanh(1.5)"), 1e-11)
        assertEquals(1.5, eval("asinh(sinh(1.5))"), 1e-11)
        assertEquals(2.0, eval("acosh(cosh(2.0))"), 1e-11)
        assertEquals(0.5, eval("atanh(tanh(0.5))"), 1e-11)
    }

    @Test fun dmsAndPolRecConversions() {
        assertEquals(12.5, eval("12°30°0°"), 1e-12)
        assertEquals(1.5083333333333333, eval("1°30°30°"), 1e-10)
        val polRes = ExpressionEvaluator.evaluate(PrattParser.parse("Pol(3,4)")) as com.calc580.core.math.MathNumber.PairResult
        assertEquals(5.0, polRes.first.toDouble(), 1e-12)
        assertEquals(53.13010235415598, polRes.second.toDouble(), 1e-9)
        val recRes = ExpressionEvaluator.evaluate(PrattParser.parse("Rec(2,60)")) as com.calc580.core.math.MathNumber.PairResult
        assertEquals(1.0, recRes.first.toDouble(), 1e-12)
        assertEquals(Math.sqrt(3.0), recRes.second.toDouble(), 1e-12)
    }

    @Test fun errorHandlingDomainSyntaxAndOverflow() {
        expectError("1/0", CalculatorError.MathError)
        expectError("0/0", CalculatorError.MathError)
        expectError("sqrt(-1)", CalculatorError.MathError)
        expectError("log(0)", CalculatorError.MathError)
        expectError("log(-5)", CalculatorError.MathError)
        expectError("ln(0)", CalculatorError.MathError)
        expectError("ln(-2)", CalculatorError.MathError)
        expectError("log(1,10)", CalculatorError.MathError)
        expectError("log(-2,8)", CalculatorError.MathError)
        expectError("tan(90)", CalculatorError.MathError)
        expectError("sin⁻¹(2)", CalculatorError.MathError)
        expectError("cos⁻¹(-1.5)", CalculatorError.MathError)
        expectError("acosh(0.5)", CalculatorError.MathError)
        expectError("atanh(1)", CalculatorError.MathError)
        expectError("(-1)!", CalculatorError.MathError)
        expectError("70!", CalculatorError.MathError)
        expectError("2.5!", CalculatorError.MathError)
        expectError("0^0", CalculatorError.MathError)
        expectError("10^100", CalculatorError.MathError)
        expectError("3 nCr 5", CalculatorError.MathError)
        expectError("3 nPr 5", CalculatorError.MathError)
        expectError("", CalculatorError.SyntaxError)
        expectError("+", CalculatorError.SyntaxError)
        expectError("2+", CalculatorError.SyntaxError)
        expectError("*3", CalculatorError.SyntaxError)
        expectError("2..3", CalculatorError.SyntaxError)
        expectError("foo(1)", CalculatorError.SyntaxError)
        expectError("((()))", CalculatorError.SyntaxError)
    }

    @Test fun deepNestingTriggersStackError() {
        val deep = "(".repeat(70) + "1" + ")".repeat(70)
        expectError(deep, CalculatorError.StackError)
    }

    @Test fun implicitUnclosedParenthesesEvaluateLikeCasio() {
        assertEquals(7.0, eval("(2+5"), 1e-12)
        assertEquals(0.5, eval("sin(30"), 1e-12)
        assertEquals(3.0, eval("sqrt(9"), 1e-12)
        assertTrue(eval("10^50") > 1e49)
    }
}
