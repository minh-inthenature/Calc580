package com.calc580

import com.calc580.core.math.CalculatorException
import com.calc580.modes.distribution.DistributionEngine
import com.calc580.modes.statistics.OneVarRow
import com.calc580.modes.statistics.RegressionType
import com.calc580.modes.statistics.StatisticsEngine
import com.calc580.modes.statistics.TwoVarRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.math.exp

class StatisticsAndDistributionTest {

    @Test fun oneVarStatisticsAndQuartiles() {
        val rows = listOf(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0).map { OneVarRow(it) }
        val s = StatisticsEngine.computeOneVar(rows)
        assertEquals(7.0, s.n, 1e-12)
        assertEquals(28.0, s.sumX, 1e-12)
        assertEquals(140.0, s.sumX2, 1e-12)
        assertEquals(4.0, s.meanX, 1e-12)
        assertEquals(4.0, s.popVarX, 1e-12)
        assertEquals(2.0, s.popStdX, 1e-12)
        assertEquals(2.0, s.q1, 1e-12)
        assertEquals(4.0, s.median, 1e-12)
        assertEquals(6.0, s.q3, 1e-12)
        assertEquals(1.0, s.minX, 1e-12)
        assertEquals(7.0, s.maxX, 1e-12)
    }

    @Test fun oneVarFrequencySupport() {
        val rows = listOf(OneVarRow(10.0, 2.0), OneVarRow(20.0, 3.0))
        val s = StatisticsEngine.computeOneVar(rows)
        assertEquals(5.0, s.n, 1e-12)
        assertEquals(16.0, s.meanX, 1e-12)
        assertThrows(CalculatorException::class.java) { StatisticsEngine.computeOneVar(emptyList()) }
    }

    @Test fun twoVarAndAllSevenRegressions() {
        // Linear y = 2 + 3x
        val linRows = (1..5).map { TwoVarRow(it.toDouble(), 2.0 + 3.0 * it) }
        val lin = StatisticsEngine.regression(linRows, RegressionType.LINEAR)
        assertEquals(2.0, lin.a, 1e-10)
        assertEquals(3.0, lin.b, 1e-10)
        assertEquals(1.0, lin.r!!, 1e-10)
        assertEquals(17.0, lin.predictY(5.0), 1e-10)
        assertEquals(5.0, lin.predictX(17.0), 1e-10)

        // Quadratic y = 1 + 2x + 3x^2
        val quadRows = (0..4).map { TwoVarRow(it.toDouble(), 1.0 + 2.0 * it + 3.0 * it * it) }
        val quad = StatisticsEngine.regression(quadRows, RegressionType.QUADRATIC)
        assertEquals(1.0, quad.a, 1e-9)
        assertEquals(2.0, quad.b, 1e-9)
        assertEquals(3.0, quad.c!!, 1e-9)

        // Log y = 1 + 2*ln(x)
        val logRows = listOf(1.0, 2.0, 4.0, 8.0).map { TwoVarRow(it, 1.0 + 2.0 * kotlin.math.ln(it)) }
        val logFit = StatisticsEngine.regression(logRows, RegressionType.LOGARITHMIC)
        assertEquals(1.0, logFit.a, 1e-9)
        assertEquals(2.0, logFit.b, 1e-9)

        // e-Exp y = 2 * e^(0.5x)
        val eRows = (0..4).map { TwoVarRow(it.toDouble(), 2.0 * exp(0.5 * it)) }
        val eFit = StatisticsEngine.regression(eRows, RegressionType.E_EXP)
        assertEquals(2.0, eFit.a, 1e-9)
        assertEquals(0.5, eFit.b, 1e-9)

        // ab-Exp y = 3 * 2^x
        val abRows = (0..4).map { TwoVarRow(it.toDouble(), 3.0 * Math.pow(2.0, it.toDouble())) }
        val abFit = StatisticsEngine.regression(abRows, RegressionType.AB_EXP)
        assertEquals(3.0, abFit.a, 1e-9)
        assertEquals(2.0, abFit.b, 1e-9)

        // Power y = 4 * x^1.5
        val pRows = (1..5).map { TwoVarRow(it.toDouble(), 4.0 * Math.pow(it.toDouble(), 1.5)) }
        val pFit = StatisticsEngine.regression(pRows, RegressionType.POWER)
        assertEquals(4.0, pFit.a, 1e-9)
        assertEquals(1.5, pFit.b, 1e-9)

        // Inverse y = 2 + 6/x
        val invRows = (1..5).map { TwoVarRow(it.toDouble(), 2.0 + 6.0 / it) }
        val invFit = StatisticsEngine.regression(invRows, RegressionType.INVERSE)
        assertEquals(2.0, invFit.a, 1e-9)
        assertEquals(6.0, invFit.b, 1e-9)
    }

    @Test fun allSevenDistributionsAccurate() {
        assertEquals(0.3989422804, DistributionEngine.normalPd(0.0, 1.0, 0.0), 1e-9)
        assertEquals(0.6826894921, DistributionEngine.normalCd(-1.0, 1.0, 1.0, 0.0), 1e-6)
        assertEquals(0.9544997361, DistributionEngine.normalCd(-2.0, 2.0, 1.0, 0.0), 1e-6)
        assertEquals(1.9599639845, DistributionEngine.inverseNormal(0.975, 1.0, 0.0), 1e-5)
        assertEquals(0.0, DistributionEngine.inverseNormal(0.5, 1.0, 0.0), 1e-9)
        assertEquals(0.3125, DistributionEngine.binomialPd(2, 5, 0.5), 1e-10)
        assertEquals(0.5, DistributionEngine.binomialCd(2, 5, 0.5), 1e-10)
        assertEquals(1.0, DistributionEngine.binomialCd(5, 5, 0.3), 1e-10)
        assertEquals(exp(-2.0) * 4.0 / 2.0, DistributionEngine.poissonPd(2, 2.0), 1e-10)
        assertEquals(exp(-2.0) * (1.0 + 2.0 + 2.0), DistributionEngine.poissonCd(2, 2.0), 1e-10)
        assertEquals(listOf(0.25, 0.5, 0.25), DistributionEngine.binomialPdList(listOf(0, 1, 2), 2, 0.5).map { Math.round(it * 1e6) / 1e6 })

        assertThrows(CalculatorException::class.java) { DistributionEngine.normalPd(0.0, 0.0, 0.0) }
        assertThrows(CalculatorException::class.java) { DistributionEngine.inverseNormal(1.0, 1.0, 0.0) }
        assertThrows(CalculatorException::class.java) { DistributionEngine.binomialPd(1, 5, 1.5) }
        assertThrows(CalculatorException::class.java) { DistributionEngine.poissonPd(1, -1.0) }
    }
}
