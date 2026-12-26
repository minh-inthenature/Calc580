package com.calc580

import com.calc580.calculator.editor.MathItem
import com.calc580.calculator.editor.NaturalMathCompiler
import com.calc580.calculator.editor.NaturalMathEditor
import com.calc580.core.errors.CalculatorError
import com.calc580.core.formatting.ResultFormatterImpl
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.ExpressionEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class NaturalMathEditorTest {

    @Test
    fun fractionTemplateGrabsPrecedingDigitsAndEvaluates() {
        val ed = NaturalMathEditor()
            .insertSymbol("1")
            .insertFraction()
            .insertSymbol("2")
            .moveRight()
            .insertSymbol("+")
            .insertSymbol("1")
            .insertFraction()
            .insertSymbol("3")
        val ast = NaturalMathCompiler.compile(ed.root)
        val res = ExpressionEvaluator.evaluate(ast)
        assertEquals("5/6", ResultFormatterImpl.format(res))
    }

    @Test
    fun nestedFractionCompilesAndEvaluates() {
        // 1 / (1 + 1/2) = 2/3
        val ed = NaturalMathEditor()
            .insertSymbol("1")
            .insertFraction()
            .insertSymbol("1")
            .insertSymbol("+")
            .insertSymbol("1")
            .insertFraction()
            .insertSymbol("2")
        val res = ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(ed.root))
        assertEquals("2/3", ResultFormatterImpl.format(res))
    }

    @Test
    fun sqrtAndPowerTemplatesEvaluate() {
        val sqrtEd = NaturalMathEditor().insertSqrt().insertSymbol("8")
        assertEquals("2√2", ResultFormatterImpl.format(ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(sqrtEd.root))))

        val powEd = NaturalMathEditor().insertSymbol("2").insertPower().insertSymbol("5")
        assertEquals("32", ResultFormatterImpl.format(ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(powEd.root))))
    }

    @Test
    fun logBaseTemplateEvaluates() {
        val logEd = NaturalMathEditor().insertLogBase().insertSymbol("2").moveRight().insertSymbol("8")
        assertEquals("3", ResultFormatterImpl.format(ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(logEd.root))))
    }

    @Test
    fun nthRootTemplateEvaluates() {
        val rootEd = NaturalMathEditor().insertNthRoot().insertSymbol("3").moveRight().insertSymbol("2").insertSymbol("7")
        assertEquals("3", ResultFormatterImpl.format(ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(rootEd.root))))
    }

    @Test
    fun upDownNavigatesBetweenNumeratorAndDenominator() {
        val ed = NaturalMathEditor().insertFraction().insertSymbol("3")
        assertEquals(0, ed.cursor.path.last().slotIndex)
        val down = ed.moveDown()!!
        assertEquals(1, down.cursor.path.last().slotIndex)
        val up = down.moveUp()!!
        assertEquals(0, up.cursor.path.last().slotIndex)
    }

    @Test
    fun undoRestoresPreviousEditorState() {
        val s1 = NaturalMathEditor().insertSymbol("1").insertSymbol("2")
        val s2 = s1.insertSymbol("3")
        assertEquals("123", s2.toPlainText())
        assertEquals("12", s2.undo().toPlainText())
        assertEquals("1", s2.undo().undo().toPlainText())
    }

    @Test
    fun incompleteFractionThrowsSyntaxError() {
        val ed = NaturalMathEditor().insertFraction().insertSymbol("3")
        val ex = assertThrows(CalculatorException::class.java) {
            NaturalMathCompiler.compile(ed.root)
        }
        assertEquals(CalculatorError.SyntaxError, ex.error)
    }

    @Test
    fun integralTemplateCompilesAndEvaluates() {
        val ed = NaturalMathEditor()
            .insertIntegral()
            .insertSymbol("x")
            .moveRight()
            .insertSymbol("0")
            .moveRight()
            .insertSymbol("2")
        val res = ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(ed.root)).toDouble()
        assertEquals(2.0, res, 1e-9)
    }

    @Test
    fun derivativeTemplateCompilesAndEvaluates() {
        val ed = NaturalMathEditor()
            .insertDerivative()
            .insertSymbol("x")
            .insertPower()
            .insertSymbol("2")
            .moveRight() // exit exp
            .moveRight() // move to atX
            .insertSymbol("4")
        val res = ExpressionEvaluator.evaluate(NaturalMathCompiler.compile(ed.root)).toDouble()
        assertEquals(8.0, res, 1e-7)
    }

    @Test
    fun deleteBackwardUnwrapsEmptyTemplate() {
        val ed = NaturalMathEditor().insertSqrt()
        assertTrue(ed.root.items.first() is MathItem.SqrtItem)
        val deleted = ed.deleteBackward()
        assertTrue(deleted.isEmpty)
    }
}
