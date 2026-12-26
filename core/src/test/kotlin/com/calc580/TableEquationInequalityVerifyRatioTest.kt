package com.calc580

import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import com.calc580.modes.equation.EquationEngine
import com.calc580.modes.equation.LinearSystemResult
import com.calc580.modes.inequality.InequalityEngine
import com.calc580.modes.inequality.InequalityOperator
import com.calc580.modes.inequality.InequalitySolution
import com.calc580.modes.ratio.RatioEngine
import com.calc580.modes.ratio.RatioForm
import com.calc580.modes.table.TableEngine
import com.calc580.modes.verify.VerifyEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TableEquationInequalityVerifyRatioTest {

    @Test fun tableSingleAndDualFunction() {
        val single = TableEngine.generate("x^2", start = 0.0, end = 4.0, step = 1.0)
        assertEquals(5, single.size)
        assertEquals(16.0, single.last().fx!!, 1e-12)

        val dual = TableEngine.generate("x^2", "2*x", start = 1.0, end = 3.0, step = 1.0)
        assertEquals(3, dual.size)
        assertEquals(9.0, dual.last().fx!!, 1e-12)
        assertEquals(6.0, dual.last().gx!!, 1e-12)

        assertThrows(CalculatorException::class.java) { TableEngine.generate("x", start = 0.0, end = 100.0, step = 1.0) }
        assertThrows(CalculatorException::class.java) { TableEngine.generate("x", start = 5.0, end = 1.0, step = 1.0) }
        assertThrows(CalculatorException::class.java) { TableEngine.generate("x", start = 0.0, end = 5.0, step = 0.0) }
    }

    @Test fun linearSystems2_3_4AndDegenerate() {
        val r2 = EquationEngine.solveLinear(
            arrayOf(doubleArrayOf(2.0, 1.0), doubleArrayOf(1.0, -1.0)),
            doubleArrayOf(5.0, 1.0),
        ) as LinearSystemResult.Unique
        assertEquals(2.0, r2.values[0], 1e-10)
        assertEquals(1.0, r2.values[1], 1e-10)

        val r3 = EquationEngine.solveLinear(
            arrayOf(doubleArrayOf(1.0, 1.0, 1.0), doubleArrayOf(2.0, -1.0, 1.0), doubleArrayOf(1.0, 2.0, -1.0)),
            doubleArrayOf(6.0, 3.0, 2.0),
        ) as LinearSystemResult.Unique
        assertEquals(1.0, r3.values[0], 1e-10)
        assertEquals(2.0, r3.values[1], 1e-10)
        assertEquals(3.0, r3.values[2], 1e-10)

        val r4 = EquationEngine.solveLinear(
            arrayOf(
                doubleArrayOf(1.0, 0.0, 0.0, 0.0),
                doubleArrayOf(0.0, 2.0, 0.0, 0.0),
                doubleArrayOf(0.0, 0.0, 3.0, 0.0),
                doubleArrayOf(0.0, 0.0, 0.0, 4.0),
            ),
            doubleArrayOf(2.0, 6.0, 12.0, 20.0),
        ) as LinearSystemResult.Unique
        assertEquals(listOf(2.0, 3.0, 4.0, 5.0), r4.values.map { Math.round(it * 1e6) / 1e6 })

        val noSol = EquationEngine.solveLinear(
            arrayOf(doubleArrayOf(1.0, 1.0), doubleArrayOf(2.0, 2.0)),
            doubleArrayOf(3.0, 7.0),
        )
        assertEquals(LinearSystemResult.NoSolution, noSol)

        val infSol = EquationEngine.solveLinear(
            arrayOf(doubleArrayOf(1.0, 1.0), doubleArrayOf(2.0, 2.0)),
            doubleArrayOf(3.0, 6.0),
        )
        assertEquals(LinearSystemResult.InfiniteSolutions, infSol)
    }

    @Test fun polynomialQuadraticCubicQuartic() {
        val q = EquationEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertEquals(3.0, q.roots[0].real, 1e-10)
        assertEquals(2.0, q.roots[1].real, 1e-10)
        assertEquals(2.5, q.extrema!!.xVertex, 1e-10)
        assertEquals(-0.25, q.extrema!!.yVertex, 1e-10)
        assertTrue(q.maxResidual < 1e-9)

        val qComplex = EquationEngine.solveQuadratic(1.0, 0.0, 1.0, includeComplex = true)
        assertEquals(2, qComplex.roots.size)
        assertEquals(1.0, kotlin.math.abs(qComplex.roots[0].imag), 1e-10)

        // (x-1)(x-2)(x-3) = x^3 - 6x^2 + 11x - 6
        val cub = EquationEngine.solveCubic(1.0, -6.0, 11.0, -6.0)
        assertEquals(3.0, cub.roots[0].real, 1e-9)
        assertEquals(2.0, cub.roots[1].real, 1e-9)
        assertEquals(1.0, cub.roots[2].real, 1e-9)
        assertTrue(cub.maxResidual < 1e-9)

        // (x-1)(x-2)(x-3)(x-4) = x^4 - 10x^3 + 35x^2 - 50x + 24
        val qt = EquationEngine.solveQuartic(1.0, -10.0, 35.0, -50.0, 24.0)
        assertEquals(4, qt.roots.size)
        assertEquals(4.0, qt.roots[0].real, 1e-7)
        assertEquals(3.0, qt.roots[1].real, 1e-7)
        assertEquals(2.0, qt.roots[2].real, 1e-7)
        assertEquals(1.0, qt.roots[3].real, 1e-7)
        assertTrue(qt.maxResidual < 1e-7)
    }

    @Test fun inequalitiesDegree2_3_4() {
        // x^2 - 4 < 0 => -2 < x < 2
        val i1 = InequalityEngine.solve(doubleArrayOf(1.0, 0.0, -4.0), InequalityOperator.LT) as InequalitySolution.Intervals
        assertEquals(1, i1.list.size)
        assertEquals(-2.0, i1.list[0].lower!!, 1e-7)
        assertEquals(2.0, i1.list[0].upper!!, 1e-7)
        assertFalse(i1.list[0].lowerInclusive)

        // x^2 + 1 < 0 => No Solution
        assertEquals(InequalitySolution.NoSolution, InequalityEngine.solve(doubleArrayOf(1.0, 0.0, 1.0), InequalityOperator.LT))
        // x^2 + 1 > 0 => All Reals
        assertEquals(InequalitySolution.AllReals, InequalityEngine.solve(doubleArrayOf(1.0, 0.0, 1.0), InequalityOperator.GT))
        // x^2 >= 0 => All Reals
        assertEquals(InequalitySolution.AllReals, InequalityEngine.solve(doubleArrayOf(1.0, 0.0, 0.0), InequalityOperator.GE))
        // x^2 <= 0 => x = 0
        val i0 = InequalityEngine.solve(doubleArrayOf(1.0, 0.0, 0.0), InequalityOperator.LE) as InequalitySolution.Intervals
        assertEquals("x = 0", i0.format())
    }

    @Test fun verifySingleAndChained() {
        assertTrue(VerifyEngine.verifyExpression("1/2 + 1/2 = 1"))
        assertTrue(VerifyEngine.verifyExpression("2 ≠ 3"))
        assertTrue(VerifyEngine.verifyExpression("1 < 2 < 3"))
        assertFalse(VerifyEngine.verifyExpression("1 < 5 < 3"))
        assertTrue(VerifyEngine.verifyExpression("sin(30) = 0.5", CalculatorSettings(angleUnit = AngleUnit.DEG)))
        assertTrue(VerifyEngine.verifyExpression("2^3 ≥ 8"))
        assertTrue(VerifyEngine.verifyExpression("2^3 ≤ 8"))
    }

    @Test fun ratioSolver() {
        val x1 = RatioEngine.solve(RatioForm.A_B_EQ_X_D, MathNumber.Rational.of(2), MathNumber.Rational.of(3), MathNumber.Rational.of(9))
        assertEquals(MathNumber.Rational.of(6), x1)

        val x2 = RatioEngine.solve(RatioForm.A_B_EQ_C_X, MathNumber.Rational.of(2), MathNumber.Rational.of(5), MathNumber.Rational.of(4))
        assertEquals(MathNumber.Rational.of(10), x2)

        assertThrows(CalculatorException::class.java) {
            RatioEngine.solve(RatioForm.A_B_EQ_X_D, MathNumber.Rational.of(1), MathNumber.Rational.ZERO, MathNumber.Rational.of(2))
        }
    }
}
