package com.calc580.core.numerical

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import kotlin.math.abs
import kotlin.math.floor

/**
 * Pure Kotlin cancellable numerical calculus and root-finding engine.
 * - Integration: Adaptive 7/15-point Gauss-Kronrod quadrature
 * - Differentiation: Adaptive central finite differences with Richardson extrapolation
 * - Root solving: Safeguarded Newton-Raphson with damped step & secant fallback
 */
object NumericalCalculus : NumericalSolver {

    override val isImplementedInCurrentPhase: Boolean = true

    // 15-point Gauss-Kronrod nodes & weights on [-1, 1]
    private val GK_NODES = doubleArrayOf(
        -0.9914553711208126, -0.9491079123427585, -0.8648644233597691, -0.7415311855993945,
        -0.5860872354376911, -0.4058451513773972, -0.2077849550078985, 0.0,
        0.2077849550078985, 0.4058451513773972, 0.5860872354376911, 0.7415311855993945,
        0.8648644233597691, 0.9491079123427585, 0.9914553711208126,
    )
    private val GK_WEIGHTS_15 = doubleArrayOf(
        0.022935322010529224, 0.06309209262997855, 0.10479001032225018, 0.14065325971552592,
        0.1690047266392679, 0.1903505780647854, 0.20443294007529889, 0.20948214108472782,
        0.20443294007529889, 0.1903505780647854, 0.1690047266392679, 0.14065325971552592,
        0.10479001032225018, 0.06309209262997855, 0.022935322010529224,
    )
    private val G_WEIGHTS_7 = doubleArrayOf(
        0.1294849661688697, 0.27970539148927664, 0.3818300505051189, 0.4179591836734694,
        0.3818300505051189, 0.27970539148927664, 0.1294849661688697,
    )

    fun integrate(
        f: (Double) -> Double,
        a: Double,
        b: Double,
        tol: Double = 1e-10,
        maxDepth: Int = 18,
        maxEvaluations: Int = 20_000,
        isCancelled: () -> Boolean = { false },
    ): Double {
        if (a.isNaN() || b.isNaN() || a.isInfinite() || b.isInfinite()) {
            throw CalculatorException(CalculatorError.MathError, message = "Invalid integration bounds")
        }
        if (a == b) return 0.0
        val sign = if (a > b) -1.0 else 1.0
        val lo = minOf(a, b)
        val hi = maxOf(a, b)
        var evals = 0

        fun gkPair(left: Double, right: Double): Pair<Double, Double> {
            if (isCancelled()) throw CalculatorException(CalculatorError.TimeOutError, message = "Cancelled")
            val mid = 0.5 * (left + right)
            val half = 0.5 * (right - left)
            var sum15 = 0.0
            var sum7 = 0.0
            for (k in GK_NODES.indices) {
                val x = mid + half * GK_NODES[k]
                val y = f(x)
                evals++
                if (y.isNaN() || y.isInfinite()) {
                    throw CalculatorException(CalculatorError.MathError, message = "Discontinuity in integrand")
                }
                sum15 += GK_WEIGHTS_15[k] * y
                if (k % 2 == 1) {
                    sum7 += G_WEIGHTS_7[k / 2] * y
                }
            }
            return (sum15 * half) to (sum7 * half)
        }

        fun recurse(left: Double, right: Double, localTol: Double, depth: Int): Double {
            if (evals > maxEvaluations) {
                throw CalculatorException(CalculatorError.TimeOutError, message = "Integration evaluation limit")
            }
            val (i15, i7) = gkPair(left, right)
            val err = abs(i15 - i7)
            val scale = maxOf(1.0, abs(i15))
            if (err <= localTol * scale || depth >= maxDepth || right - left < 1e-13 * maxOf(1.0, abs(left) + abs(right))) {
                return i15
            }
            val mid = 0.5 * (left + right)
            return recurse(left, mid, localTol * 0.5, depth + 1) +
                recurse(mid, right, localTol * 0.5, depth + 1)
        }

        return sign * recurse(lo, hi, tol, 0)
    }

    /**
     * Adaptive central difference with Richardson extrapolation.
     */
    fun differentiate(
        f: (Double) -> Double,
        x: Double,
        isCancelled: () -> Boolean = { false },
    ): Double {
        if (isCancelled()) throw CalculatorException(CalculatorError.TimeOutError)
        val scale = maxOf(1.0, abs(x))
        val h1 = 1e-4 * scale
        val h2 = h1 * 0.5

        fun central(h: Double): Double {
            val fp = f(x + h)
            val fm = f(x - h)
            if (fp.isNaN() || fm.isNaN() || fp.isInfinite() || fm.isInfinite()) {
                throw CalculatorException(CalculatorError.MathError, message = "Non-differentiable point")
            }
            return (fp - fm) / (2.0 * h)
        }

        val d1 = central(h1)
        val d2 = central(h2)
        val richardson = (4.0 * d2 - d1) / 3.0
        val err = abs(richardson - d2)
        if (err < 1e-8 * maxOf(1.0, abs(richardson))) {
            return richardson
        }
        val h3 = h2 * 0.5
        val d3 = central(h3)
        val r2 = (4.0 * d3 - d2) / 3.0
        if (r2.isNaN() || r2.isInfinite()) {
            throw CalculatorException(CalculatorError.MathError)
        }
        return r2
    }

    fun summation(
        f: (Int) -> Double,
        lower: Double,
        upper: Double,
        maxIterations: Int = 100_000,
        isCancelled: () -> Boolean = { false },
    ): Double {
        if (lower != floor(lower) || upper != floor(upper)) {
            throw CalculatorException(CalculatorError.ArgumentError, message = "Summation bounds must be integers")
        }
        val lo = lower.toInt()
        val hi = upper.toInt()
        if (hi < lo || hi - lo > maxIterations) {
            throw CalculatorException(CalculatorError.RangeError, message = "Invalid summation range")
        }
        var sum = 0.0
        for (k in lo..hi) {
            if (k % 128 == 0 && isCancelled()) throw CalculatorException(CalculatorError.TimeOutError)
            val v = f(k)
            if (v.isNaN() || v.isInfinite()) throw CalculatorException(CalculatorError.MathError)
            sum += v
        }
        return sum
    }

    fun product(
        f: (Int) -> Double,
        lower: Double,
        upper: Double,
        maxIterations: Int = 10_000,
        isCancelled: () -> Boolean = { false },
    ): Double {
        if (lower != floor(lower) || upper != floor(upper)) {
            throw CalculatorException(CalculatorError.ArgumentError, message = "Product bounds must be integers")
        }
        val lo = lower.toInt()
        val hi = upper.toInt()
        if (hi < lo || hi - lo > maxIterations) {
            throw CalculatorException(CalculatorError.RangeError, message = "Invalid product range")
        }
        var prod = 1.0
        for (k in lo..hi) {
            if (k % 128 == 0 && isCancelled()) throw CalculatorException(CalculatorError.TimeOutError)
            val v = f(k)
            if (v.isNaN() || v.isInfinite()) throw CalculatorException(CalculatorError.MathError)
            prod *= v
            if (abs(prod) >= 1e100) throw CalculatorException(CalculatorError.MathError, message = "Product overflow")
        }
        return prod
    }

    /**
     * Safeguarded Newton-Raphson root solver with damping and secant fallback.
     * Returns root x such that f(x) ≈ 0 within tolerance.
     */
    fun solveRoot(
        f: (Double) -> Double,
        initialGuess: Double = 0.0,
        tol: Double = 1e-12,
        maxIterations: Int = 200,
        isCancelled: () -> Boolean = { false },
    ): Double {
        var x = if (initialGuess.isNaN() || initialGuess.isInfinite()) 0.0 else initialGuess
        var prevX = x + 1e-4 * maxOf(1.0, abs(x))
        var prevFx = try {
            f(prevX)
        } catch (_: CalculatorException) {
            Double.NaN
        }

        for (iter in 0 until maxIterations) {
            if (isCancelled()) throw CalculatorException(CalculatorError.TimeOutError)
            val fx = f(x)
            if (fx.isNaN() || fx.isInfinite()) {
                throw CalculatorException(CalculatorError.CanNotSolveError, message = "Domain invalid at x=$x")
            }
            if (abs(fx) <= tol) {
                return if (abs(x) < 1e-14) 0.0 else x
            }
            val dfx = try {
                differentiate(f, x, isCancelled)
            } catch (_: CalculatorException) {
                if (!prevFx.isNaN() && abs(x - prevX) > 1e-15) (fx - prevFx) / (x - prevX) else 0.0
            }
            val step = if (abs(dfx) > 1e-14 && !dfx.isNaN() && !dfx.isInfinite()) {
                fx / dfx
            } else if (!prevFx.isNaN() && abs(fx - prevFx) > 1e-15) {
                fx * (x - prevX) / (fx - prevFx)
            } else {
                // Perturb slightly away from flat extrema
                if (iter < 5) 0.1 * maxOf(1.0, abs(x)) else throw CalculatorException(CalculatorError.CanNotSolveError)
            }

            // Backtracking damping line search
            var alpha = 1.0
            var nextX = x - alpha * step
            var nextFx = Double.NaN
            var accepted = false
            repeat(12) {
                val cand = x - alpha * step
                val valCand = try {
                    f(cand)
                } catch (_: CalculatorException) {
                    Double.NaN
                }
                if (!valCand.isNaN() && !valCand.isInfinite() && abs(valCand) < abs(fx)) {
                    nextX = cand
                    nextFx = valCand
                    accepted = true
                    return@repeat
                }
                alpha *= 0.5
            }
            if (!accepted) {
                nextX = x - 0.5 * step
                nextFx = try { f(nextX) } catch (_: CalculatorException) { Double.NaN }
            }
            prevX = x
            prevFx = fx
            x = nextX
            if (!nextFx.isNaN() && abs(nextFx) <= tol) {
                return if (abs(x) < 1e-14) 0.0 else x
            }
            if (abs(x - prevX) <= 1e-14 * maxOf(1.0, abs(x)) && abs(fx) < 1e-9) {
                return if (abs(x) < 1e-14) 0.0 else x
            }
        }
        throw CalculatorException(CalculatorError.CanNotSolveError, message = "Did not converge")
    }
}
