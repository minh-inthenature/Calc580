package com.calc580

import com.calc580.calculator.keyboard.Fx580KeyboardLayout
import com.calc580.calculator.keyboard.KeyId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardLayoutTest {

    @Test
    fun layoutContainsExactly50UniqueKeys() {
        val all = Fx580KeyboardLayout.allKeys
        assertEquals(50, all.size)
        assertEquals(50, all.map { it.id }.toSet().size)
    }

    @Test
    fun gridDimensionsMatchClassWizReference() {
        assertEquals(4, Fx580KeyboardLayout.topControlRow1.size)
        assertEquals(4, Fx580KeyboardLayout.topControlRow2.size)
        assertEquals(4, Fx580KeyboardLayout.dpadKeys.size)
        assertEquals(3, Fx580KeyboardLayout.scientificGrid.size)
        Fx580KeyboardLayout.scientificGrid.forEach { assertEquals(6, it.size) }
        assertEquals(4, Fx580KeyboardLayout.numericGrid.size)
        Fx580KeyboardLayout.numericGrid.forEach { assertEquals(5, it.size) }
    }

    @Test
    fun requiredShiftMappingsAreDefined() {
        assertEquals("SETUP", Fx580KeyboardLayout.specOf(KeyId.MENU).shiftLabel)
        assertEquals("SOLVE", Fx580KeyboardLayout.specOf(KeyId.CALC).shiftLabel)
        assertEquals("OFF", Fx580KeyboardLayout.specOf(KeyId.AC).shiftLabel)
        assertEquals("INS", Fx580KeyboardLayout.specOf(KeyId.DEL).shiftLabel)
        assertEquals("RESET", Fx580KeyboardLayout.specOf(KeyId.DIGIT_9).shiftLabel)
        assertEquals("CONST", Fx580KeyboardLayout.specOf(KeyId.DIGIT_7).shiftLabel)
        assertEquals("CONV", Fx580KeyboardLayout.specOf(KeyId.DIGIT_8).shiftLabel)
        assertEquals("sin⁻¹", Fx580KeyboardLayout.specOf(KeyId.SIN).shiftLabel)
        assertEquals("cos⁻¹", Fx580KeyboardLayout.specOf(KeyId.COS).shiftLabel)
        assertEquals("tan⁻¹", Fx580KeyboardLayout.specOf(KeyId.TAN).shiftLabel)
        assertEquals("nPr", Fx580KeyboardLayout.specOf(KeyId.MUL).shiftLabel)
        assertEquals("nCr", Fx580KeyboardLayout.specOf(KeyId.DIV).shiftLabel)
    }

    @Test
    fun everyKeyHasNonBlankAccessibilityLabels() {
        Fx580KeyboardLayout.allKeys.forEach { spec ->
            assertTrue("EN a11y blank for ${spec.id}", spec.accessibilityLabelEn.isNotBlank())
            assertTrue("VI a11y blank for ${spec.id}", spec.accessibilityLabelVi.isNotBlank())
        }
    }
}
