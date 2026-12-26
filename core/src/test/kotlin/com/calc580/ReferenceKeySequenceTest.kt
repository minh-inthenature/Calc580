package com.calc580

import com.calc580.calculator.keyboard.KeyId
import com.calc580.calculator.navigation.CalculatorReducer
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.state.CalculatorAction
import com.calc580.core.state.CalculatorState
import com.calc580.core.state.ScreenOverlay
import com.calc580.modes.CalculatorMode
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/**
 * Physical key-sequence replay framework validating CalculatorReducer end-to-end.
 */
@RunWith(Parameterized::class)
class ReferenceKeySequenceTest(
    private val testId: String,
    private val angleUnit: AngleUnit,
    private val keys: List<KeyId>,
    private val expectedResult: String?,
    private val expectedPowerOff: Boolean,
) {
    @Test fun replayKeySequence() {
        var state = CalculatorState(settings = CalculatorSettings(angleUnit = angleUnit))
        keys.forEach { key ->
            state = CalculatorReducer.reduce(state, CalculatorAction.KeyPressed(key))
        }
        if (expectedPowerOff) {
            assertEquals("$testId expected PowerOff", ScreenOverlay.PowerOff, state.overlay)
        } else {
            assertEquals("$testId mismatch", expectedResult, state.resultPreview)
        }
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun data(): List<Array<Any?>> = listOf(
            arrayOf("REF-01: sin(30)=1/2", AngleUnit.DEG, listOf(KeyId.SIN, KeyId.DIGIT_3, KeyId.DIGIT_0, KeyId.RPAREN, KeyId.EQUALS), "1/2", false),
            arrayOf("REF-02: cos(60)=1/2", AngleUnit.DEG, listOf(KeyId.COS, KeyId.DIGIT_6, KeyId.DIGIT_0, KeyId.RPAREN, KeyId.EQUALS), "1/2", false),
            arrayOf("REF-03: tan(45)=1", AngleUnit.DEG, listOf(KeyId.TAN, KeyId.DIGIT_4, KeyId.DIGIT_5, KeyId.RPAREN, KeyId.EQUALS), "1", false),
            arrayOf("REF-04: 1/3 exact", AngleUnit.DEG, listOf(KeyId.DIGIT_1, KeyId.DIV, KeyId.DIGIT_3, KeyId.EQUALS), "1/3", false),
            arrayOf("REF-05: 1/3 S<=>D", AngleUnit.DEG, listOf(KeyId.DIGIT_1, KeyId.DIV, KeyId.DIGIT_3, KeyId.EQUALS, KeyId.S_TO_D), "0.3333333333", false),
            arrayOf("REF-06: SHIFT+AC off", AngleUnit.DEG, listOf(KeyId.SHIFT, KeyId.AC), null, true),
            arrayOf("REF-07: 2+3=5", AngleUnit.DEG, listOf(KeyId.DIGIT_2, KeyId.PLUS, KeyId.DIGIT_3, KeyId.EQUALS), "5", false),
            arrayOf("REF-08: 7*8=56", AngleUnit.DEG, listOf(KeyId.DIGIT_7, KeyId.MUL, KeyId.DIGIT_8, KeyId.EQUALS), "56", false),
            arrayOf("REF-09: 9-4=5", AngleUnit.DEG, listOf(KeyId.DIGIT_9, KeyId.MINUS, KeyId.DIGIT_4, KeyId.EQUALS), "5", false),
            arrayOf("REF-10: 0.1+0.2=0.3", AngleUnit.DEG, listOf(KeyId.DIGIT_0, KeyId.DOT, KeyId.DIGIT_1, KeyId.PLUS, KeyId.DIGIT_0, KeyId.DOT, KeyId.DIGIT_2, KeyId.EQUALS), "0.3", false),
            arrayOf("REF-11: sqrt(8)=2√2", AngleUnit.DEG, listOf(KeyId.SQRT, KeyId.DIGIT_8, KeyId.EQUALS), "2√2", false),
            arrayOf("REF-12: 5!=120", AngleUnit.DEG, listOf(KeyId.DIGIT_5, KeyId.SHIFT, KeyId.RECIP, KeyId.EQUALS), "120", false),
            arrayOf("REF-13: 2^5=32", AngleUnit.DEG, listOf(KeyId.DIGIT_2, KeyId.X_POW, KeyId.DIGIT_5, KeyId.EQUALS), "32", false),
            arrayOf("REF-14: log2(8)=3", AngleUnit.DEG, listOf(KeyId.LOG_BASE, KeyId.DIGIT_2, KeyId.RIGHT, KeyId.DIGIT_8, KeyId.EQUALS), "3", false),
            arrayOf("REF-15: 1/2+1/3=5/6", AngleUnit.DEG, listOf(KeyId.DIGIT_1, KeyId.FRAC, KeyId.DIGIT_2, KeyId.RIGHT, KeyId.PLUS, KeyId.DIGIT_1, KeyId.FRAC, KeyId.DIGIT_3, KeyId.EQUALS), "5/6", false),
            arrayOf("REF-16: Ans reuse", AngleUnit.DEG, listOf(KeyId.DIGIT_6, KeyId.EQUALS, KeyId.ANS, KeyId.MUL, KeyId.DIGIT_4, KeyId.EQUALS), "24", false),
            arrayOf("REF-17: 6²=36", AngleUnit.DEG, listOf(KeyId.DIGIT_6, KeyId.X_SQ, KeyId.EQUALS), "36", false),
            arrayOf("REF-18: 2³=8", AngleUnit.DEG, listOf(KeyId.DIGIT_2, KeyId.SHIFT, KeyId.X_SQ, KeyId.EQUALS), "8", false),
            arrayOf("REF-19: 10 nCr 3", AngleUnit.DEG, listOf(KeyId.DIGIT_1, KeyId.DIGIT_0, KeyId.SHIFT, KeyId.DIV, KeyId.DIGIT_3, KeyId.EQUALS), "120", false),
            arrayOf("REF-20: 10 nPr 3", AngleUnit.DEG, listOf(KeyId.DIGIT_1, KeyId.DIGIT_0, KeyId.SHIFT, KeyId.MUL, KeyId.DIGIT_3, KeyId.EQUALS), "720", false),
            arrayOf("REF-21: sin(pi/2) rad", AngleUnit.RAD, listOf(KeyId.SIN, KeyId.SHIFT, KeyId.EXP10, KeyId.DIV, KeyId.DIGIT_2, KeyId.RPAREN, KeyId.EQUALS), "1", false),
            arrayOf("REF-22: 50% = 1/2", AngleUnit.DEG, listOf(KeyId.DIGIT_5, KeyId.DIGIT_0, KeyId.SHIFT, KeyId.LPAREN, KeyId.EQUALS), "1/2", false),
            arrayOf("REF-23: cbrt(27)=3", AngleUnit.DEG, listOf(KeyId.SHIFT, KeyId.SQRT, KeyId.DIGIT_2, KeyId.DIGIT_7, KeyId.RPAREN, KeyId.EQUALS), "3", false),
            arrayOf("REF-24: 10^3=1000", AngleUnit.DEG, listOf(KeyId.SHIFT, KeyId.LOG_BASE, KeyId.DIGIT_3, KeyId.RPAREN, KeyId.EQUALS), "1000", false),
            arrayOf("REF-25: 4^-1=1/4", AngleUnit.DEG, listOf(KeyId.DIGIT_4, KeyId.RECIP, KeyId.EQUALS), "1/4", false),
            arrayOf("REF-26: DEL edits", AngleUnit.DEG, listOf(KeyId.DIGIT_1, KeyId.DIGIT_2, KeyId.DIGIT_9, KeyId.DEL, KeyId.DIGIT_3, KeyId.EQUALS), "123", false),
            arrayOf("REF-27: -2^2=-4", AngleUnit.DEG, listOf(KeyId.MINUS, KeyId.DIGIT_2, KeyId.X_SQ, KeyId.EQUALS), "-4", false),
            arrayOf("REF-28: (-2)^2=4", AngleUnit.DEG, listOf(KeyId.LPAREN, KeyId.MINUS, KeyId.DIGIT_2, KeyId.RPAREN, KeyId.X_SQ, KeyId.EQUALS), "4", false),
            arrayOf("REF-29: 2(3+4)=14", AngleUnit.DEG, listOf(KeyId.DIGIT_2, KeyId.LPAREN, KeyId.DIGIT_3, KeyId.PLUS, KeyId.DIGIT_4, KeyId.RPAREN, KeyId.EQUALS), "14", false),
            arrayOf("REF-30: ON wakes power off", AngleUnit.DEG, listOf(KeyId.SHIFT, KeyId.AC, KeyId.ON, KeyId.DIGIT_8, KeyId.EQUALS), "8", false),
        )
    }
}
