package com.calc580

import com.calc580.calculator.keyboard.KeyId
import com.calc580.calculator.navigation.CalculatorReducer
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.Language
import com.calc580.core.state.CalculatorAction
import com.calc580.core.state.CalculatorState
import com.calc580.core.state.ModifierState
import com.calc580.core.state.ScreenOverlay
import com.calc580.core.state.SelectionListKind
import com.calc580.modes.CalculatorMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorReducerTest {

    private fun press(state: CalculatorState, vararg keys: KeyId): CalculatorState =
        keys.fold(state) { acc, key -> CalculatorReducer.reduce(acc, CalculatorAction.KeyPressed(key)) }

    @Test
    fun shiftAndAlphaAreOneShotAndToggleable() {
        val s1 = press(CalculatorState(), KeyId.SHIFT)
        assertEquals(ModifierState.SHIFT, s1.modifier)
        assertTrue(s1.indicators.shift)

        val s2 = press(s1, KeyId.SHIFT)
        assertEquals(ModifierState.NONE, s2.modifier)

        val s3 = press(CalculatorState(), KeyId.ALPHA, KeyId.SIN)
        assertEquals(ModifierState.NONE, s3.modifier)
        assertEquals("D", s3.naturalEditor.toPlainText())
    }

    @Test
    fun menuGridNavigationAndShortcutsSelectModes() {
        val menu = press(CalculatorState(), KeyId.MENU)
        assertTrue(menu.overlay is ScreenOverlay.ModeMenu)

        val moved = press(menu, KeyId.RIGHT, KeyId.DOWN, KeyId.EQUALS)
        assertEquals(CalculatorMode.STATISTICS, moved.mode)
        assertEquals(ScreenOverlay.None, moved.overlay)

        val viaShortcut = press(CalculatorState(), KeyId.MENU, KeyId.RECIP) // C -> Ratio
        assertEquals(CalculatorMode.RATIO, viaShortcut.mode)

        val viaDigit = press(CalculatorState(), KeyId.MENU, KeyId.DIGIT_3) // 3 -> Base-N
        assertEquals(CalculatorMode.BASE_N, viaDigit.mode)
    }

    @Test
    fun setupMenuChangesLanguageAndAngleUnit() {
        val radState = press(CalculatorState(), KeyId.SHIFT, KeyId.MENU, KeyId.DIGIT_2, KeyId.DIGIT_2)
        assertEquals(AngleUnit.RAD, radState.settings.angleUnit)
        assertEquals(ScreenOverlay.None, radState.overlay)

        val enState = press(
            CalculatorState(),
            KeyId.SHIFT, KeyId.MENU,
            KeyId.DOWN, KeyId.DOWN, KeyId.DOWN, KeyId.DOWN,
            KeyId.DIGIT_4, KeyId.DIGIT_2,
        )
        assertEquals(Language.EN, enState.settings.language)
    }

    @Test
    fun powerOffIgnoresKeysUntilOnIsPressed() {
        val off = press(CalculatorState(), KeyId.SHIFT, KeyId.AC)
        assertEquals(ScreenOverlay.PowerOff, off.overlay)
        assertEquals(ScreenOverlay.PowerOff, press(off, KeyId.DIGIT_5, KeyId.MENU).overlay)
        assertEquals(ScreenOverlay.None, press(off, KeyId.ON).overlay)
    }

    @Test
    fun stoRclAndMemoryIndicatorWorkWithRealValues() {
        val computed = press(CalculatorState(), KeyId.DIGIT_7, KeyId.EQUALS)
        val stored = press(computed, KeyId.STO, KeyId.M_PLUS)
        assertTrue(stored.indicators.memoryM)

        val cleared = press(stored, KeyId.AC)
        val recalled = press(cleared, KeyId.SHIFT, KeyId.STO, KeyId.M_PLUS, KeyId.EQUALS)
        assertEquals("7", recalled.resultPreview)
    }

    @Test
    fun mPlusAndMMinusAccumulateIndependentMemory() {
        val s1 = press(CalculatorState(), KeyId.DIGIT_5, KeyId.M_PLUS)
        val s2 = press(s1, KeyId.AC, KeyId.DIGIT_3, KeyId.M_PLUS)
        val s3 = press(s2, KeyId.AC, KeyId.DIGIT_2, KeyId.SHIFT, KeyId.M_PLUS)
        val recalled = press(s3, KeyId.AC, KeyId.ALPHA, KeyId.M_PLUS, KeyId.EQUALS)
        assertEquals("6", recalled.resultPreview)
    }

    @Test
    fun resetSelectionListClearsMemoryAndMode() {
        val dirty = press(CalculatorState(), KeyId.MENU, KeyId.DIGIT_4, KeyId.DIGIT_9, KeyId.STO, KeyId.M_PLUS)
        assertEquals(CalculatorMode.MATRIX, dirty.mode)
        assertTrue(dirty.indicators.memoryM)

        val resetMenu = press(dirty, KeyId.SHIFT, KeyId.DIGIT_9)
        assertEquals(SelectionListKind.RESET, (resetMenu.overlay as ScreenOverlay.SelectionList).listKind)

        val resetAll = press(resetMenu, KeyId.DIGIT_3)
        assertEquals(CalculatorMode.CALCULATE, resetAll.mode)
        assertFalse(resetAll.indicators.memoryM)
    }

    @Test
    fun equalsEvaluatesRealArithmeticInPhase2() {
        val afterEq = press(CalculatorState(), KeyId.DIGIT_2, KeyId.PLUS, KeyId.DIGIT_3, KeyId.EQUALS)
        assertEquals("5", afterEq.resultPreview)
        assertNotNull(afterEq.lastResult)
    }

    @Test
    fun sToDTogglesExactFractionAndDecimal() {
        val exact = press(CalculatorState(), KeyId.DIGIT_1, KeyId.DIV, KeyId.DIGIT_4, KeyId.EQUALS)
        assertEquals("1/4", exact.resultPreview)
        val dec = press(exact, KeyId.S_TO_D)
        assertEquals("0.25", dec.resultPreview)
        val back = press(dec, KeyId.S_TO_D)
        assertEquals("1/4", back.resultPreview)
    }

    @Test
    fun ansAndPreAnsSurvivalAcrossModes() {
        val s1 = press(CalculatorState(), KeyId.DIGIT_4, KeyId.EQUALS)
        val s2 = press(s1, KeyId.DIGIT_9, KeyId.EQUALS)
        assertEquals("9", s2.memory.valueOf(com.calc580.core.memory.MemorySlot.ANS).toBigDecimal().toPlainString())
        assertEquals("4", s2.memory.valueOf(com.calc580.core.memory.MemorySlot.PRE_ANS).toBigDecimal().toPlainString())

        val inMatrix = press(s2, KeyId.MENU, KeyId.DIGIT_4)
        // Leaving Calculate clears PreAns while preserving Ans
        assertTrue(inMatrix.memory.valueOf(com.calc580.core.memory.MemorySlot.PRE_ANS).isZero())
        assertEquals("9", inMatrix.memory.valueOf(com.calc580.core.memory.MemorySlot.ANS).toBigDecimal().toPlainString())
    }

    @Test
    fun historyReplayRestoresPreviousExpression() {
        val s1 = press(CalculatorState(), KeyId.DIGIT_2, KeyId.PLUS, KeyId.DIGIT_3, KeyId.EQUALS)
        val s2 = press(s1, KeyId.DIGIT_6, KeyId.MUL, KeyId.DIGIT_7, KeyId.EQUALS)
        val replayed = press(s2, KeyId.UP, KeyId.UP)
        assertEquals("2+3", replayed.naturalEditor.toPlainText())
        assertEquals("5", replayed.resultPreview)
    }

    @Test
    fun engKeyShiftsExponentByMultiplesOf3() {
        val s1 = press(CalculatorState(), KeyId.DIGIT_1, KeyId.DIGIT_2, KeyId.DIGIT_3, KeyId.DIGIT_4, KeyId.EQUALS)
        val eng1 = press(s1, KeyId.ENG)
        assertEquals("0.001234×10^6", eng1.resultPreview)
        val engBack = press(eng1, KeyId.SHIFT, KeyId.ENG)
        assertEquals("1234", engBack.resultPreview)
    }

    @Test
    fun divisionByZeroShowsErrorDialogAndRecoversOnAc() {
        val err = press(CalculatorState(), KeyId.DIGIT_5, KeyId.DIV, KeyId.DIGIT_0, KeyId.EQUALS)
        assertTrue(err.overlay is ScreenOverlay.ErrorDialog)
        val recovered = press(err, KeyId.AC)
        assertEquals(ScreenOverlay.None, recovered.overlay)
    }

    @Test
    fun calcPromptSubstitutesVariableValue() {
        val expr = press(CalculatorState(), KeyId.VAR_X, KeyId.PLUS, KeyId.DIGIT_3)
        val prompt = press(expr, KeyId.CALC)
        assertNotNull(prompt.calcPrompt)
        val evaluated = press(prompt, KeyId.DIGIT_7, KeyId.EQUALS)
        assertEquals("10", evaluated.resultPreview)
    }
}
