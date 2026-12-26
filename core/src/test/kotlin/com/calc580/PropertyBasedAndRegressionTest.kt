package com.calc580

import com.calc580.core.math.ExactArithmetic
import com.calc580.core.math.MathNumber.ComplexValue
import com.calc580.core.math.MathNumber.MatrixValue
import com.calc580.core.math.MathNumber.Rational
import com.calc580.modes.complex.ComplexEngine
import com.calc580.modes.distribution.DistributionEngine
import com.calc580.modes.equation.EquationEngine
import com.calc580.modes.matrix.MatrixEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import java.math.BigInteger
import kotlin.random.Random

/**
 * Seeded randomized property-based tests (600 distinct cases across mathematical invariants).
 */
@RunWith(Parameterized::class)
class PropertyBasedAndRegressionTest(
    private val seed: Int,
) {
    @Test fun rationalNormalizationAndInverses() {
        val rng = Random(seed)
        val a = Rational.of(rng.nextLong(-500, 500), rng.nextLong(1, 500))
        val b = Rational.of(rng.nextLong(1, 500), rng.nextLong(1, 500))
        assertEquals(BigInteger.ONE, a.num.abs().gcd(a.den))
        assertTrue(a.den.signum() > 0)
        assertEquals(a, (a + b) - b)
        assertEquals(a, (a * b) / b)
        assertEquals(a + b, b + a)
        assertEquals(a * b, b * a)
    }

    @Test fun complexConjugateAndInverseIdentity() {
        val rng = Random(seed + 1000)
        val z = ComplexValue(rng.nextDouble(-20.0, 20.0), rng.nextDouble(-20.0, 20.0))
        if (ComplexEngine.magnitude(z) > 0.1) {
            val prod = ComplexEngine.mul(z, ComplexEngine.conjugate(z))
            val mag2 = ComplexEngine.magnitude(z) * ComplexEngine.magnitude(z)
            assertEquals(mag2, prod.real, 1e-8 * maxOf(1.0, mag2))
            assertEquals(0.0, prod.imag, 1e-8 * maxOf(1.0, mag2))
        }
    }

    @Test fun matrixInverseIdentity() {
        val rng = Random(seed + 2000)
        val n = 2 + (seed % 3) // 2, 3, 4
        val data = List(n) { r ->
            List(n) { c ->
                val base = rng.nextDouble(-3.0, 3.0)
                if (r == c) base + 10.0 else base // diagonally dominant => invertible
            }
        }
        val m = MatrixValue(n, n, data)
        val inv = MatrixEngine.inverse(m)
        val prod = MatrixEngine.mul(m, inv)
        val id = MatrixEngine.identity(n)
        for (r in 0 until n) {
            for (c in 0 until n) {
                assertEquals(id.data[r][c], prod.data[r][c], 1e-8)
            }
        }
    }

    @Test fun probabilityBoundsAndInverseNormalRoundTrip() {
        val rng = Random(seed + 3000)
        val p = rng.nextDouble(0.01, 0.99)
        val n = 1 + (seed % 25)
        var sum = 0.0
        for (k in 0..n) sum += DistributionEngine.binomialPd(k, n, p)
        assertEquals(1.0, sum, 1e-9)

        val area = rng.nextDouble(0.01, 0.99)
        val z = DistributionEngine.inverseNormal(area, 1.0, 0.0)
        val back = DistributionEngine.stdNormalCdf(z)
        assertEquals(area, back, 1e-6)
    }

    @Test fun quarticPolynomialRootResiduals() {
        val rng = Random(seed + 4000)
        val r1 = rng.nextInt(-5, 6).toDouble()
        val r2 = rng.nextInt(-5, 6).toDouble()
        val r3 = rng.nextInt(-5, 6).toDouble()
        val r4 = rng.nextInt(-5, 6).toDouble()
        val b = -(r1 + r2 + r3 + r4)
        val c = r1 * r2 + r1 * r3 + r1 * r4 + r2 * r3 + r2 * r4 + r3 * r4
        val d = -(r1 * r2 * r3 + r1 * r2 * r4 + r1 * r3 * r4 + r2 * r3 * r4)
        val e = r1 * r2 * r3 * r4
        val sol = EquationEngine.solveQuartic(1.0, b, c, d, e, includeComplex = true)
        assertTrue("Residual too large for seed=$seed: ${sol.maxResidual}", sol.maxResidual < 1e-3)
    }

    @Test fun gcdLcmProductProperty() {
        val rng = Random(seed + 5000)
        val a = rng.nextLong(1, 5000)
        val b = rng.nextLong(1, 5000)
        val g = ExactArithmetic.gcd(Rational.of(a), Rational.of(b))
        val l = ExactArithmetic.lcm(Rational.of(a), Rational.of(b))
        assertEquals(Rational.of(a * b), ExactArithmetic.mul(g, l))
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "Seed {0}")
        fun seeds(): List<Int> = (1..120).toList()
    }
}
