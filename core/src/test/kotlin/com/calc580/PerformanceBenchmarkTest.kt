package com.calc580

import com.calc580.calculator.keyboard.KeyId
import com.calc580.calculator.navigation.CalculatorReducer
import com.calc580.core.math.MathNumber.MatrixValue
import com.calc580.core.numerical.NumericalCalculus
import com.calc580.core.parser.PrattParser
import com.calc580.core.state.CalculatorAction
import com.calc580.core.state.CalculatorState
import com.calc580.modes.equation.EquationEngine
import com.calc580.modes.matrix.MatrixEngine
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin

class PerformanceBenchmarkTest {

    @Test fun measureCoreEngineLatencies() {
        // 1. 1,000 keypress state transitions
        var state = CalculatorState()
        val tKeyStart = System.nanoTime()
        repeat(250) {
            state = CalculatorReducer.reduce(state, CalculatorAction.KeyPressed(KeyId.DIGIT_2))
            state = CalculatorReducer.reduce(state, CalculatorAction.KeyPressed(KeyId.PLUS))
            state = CalculatorReducer.reduce(state, CalculatorAction.KeyPressed(KeyId.DIGIT_3))
            state = CalculatorReducer.reduce(state, CalculatorAction.KeyPressed(KeyId.AC))
        }
        val keyMs = (System.nanoTime() - tKeyStart) / 1e6

        // 2. 1,000 Pratt parses
        val tParseStart = System.nanoTime()
        repeat(1000) { PrattParser.parse("2*sin(30)+sqrt(8)+(-2)^2+log(2,8)") }
        val parseMs = (System.nanoTime() - tParseStart) / 1e6

        // 3. 100 Gauss-Kronrod integrations
        val tIntStart = System.nanoTime()
        repeat(100) { NumericalCalculus.integrate(::sin, 0.0, Math.PI) }
        val intMs = (System.nanoTime() - tIntStart) / 1e6

        // 4. 200 4x4 matrix inversions
        val m4 = MatrixValue(
            4, 4,
            listOf(
                listOf(4.0, 1.0, 0.0, 0.0),
                listOf(1.0, 4.0, 1.0, 0.0),
                listOf(0.0, 1.0, 4.0, 1.0),
                listOf(0.0, 0.0, 1.0, 4.0),
            ),
        )
        val tMatStart = System.nanoTime()
        repeat(200) { MatrixEngine.inverse(m4) }
        val matMs = (System.nanoTime() - tMatStart) / 1e6

        // 5. 100 quartic solves
        val tQuartStart = System.nanoTime()
        repeat(100) { EquationEngine.solveQuartic(1.0, -10.0, 35.0, -50.0, 24.0) }
        val quartMs = (System.nanoTime() - tQuartStart) / 1e6

        println(
            "PERF_BENCHMARK: 1000_keypresses=${"%.2f".format(keyMs)}ms, " +
                "1000_parses=${"%.2f".format(parseMs)}ms, " +
                "100_gk_integrals=${"%.2f".format(intMs)}ms, " +
                "200_4x4_inverses=${"%.2f".format(matMs)}ms, " +
                "100_quartics=${"%.2f".format(quartMs)}ms",
        )

        assertTrue("Keypress too slow: $keyMs ms", keyMs < 5000.0)
        assertTrue("Parse too slow: $parseMs ms", parseMs < 5000.0)
        assertTrue("Integration too slow: $intMs ms", intMs < 5000.0)
        assertTrue("Matrix inverse too slow: $matMs ms", matMs < 5000.0)
        assertTrue("Quartic solve too slow: $quartMs ms", quartMs < 5000.0)
    }
}
