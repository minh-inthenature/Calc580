package com.calc580

import com.calc580.calculator.editor.DisplayToken
import com.calc580.calculator.editor.ExpressionBuffer
import com.calc580.calculator.editor.TokenKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionBufferTest {

    private fun tok(s: String) = DisplayToken(s, TokenKind.DIGIT)

    @Test
    fun insertAndCursorMovementWorkCorrectly() {
        val buf = ExpressionBuffer()
            .insert(tok("1"))
            .insert(tok("2"))
            .insert(tok("3"))
        assertEquals("123", buf.toPlainText())
        assertEquals(3, buf.cursorIndex)

        val inserted = buf.moveLeft().insert(tok("9"))
        assertEquals("1293", inserted.toPlainText())
        assertEquals(3, inserted.cursorIndex)
    }

    @Test
    fun cursorClampsAtBounds() {
        val buf = ExpressionBuffer().insert(tok("5"))
        assertEquals(0, buf.moveLeft().moveLeft().moveLeft().cursorIndex)
        assertEquals(1, buf.moveRight().moveRight().cursorIndex)
    }

    @Test
    fun deleteBackwardRemovesPrecedingToken() {
        val buf = ExpressionBuffer()
            .insert(tok("1"))
            .insert(tok("2"))
            .insert(tok("3"))
            .moveLeft()
            .deleteBackward()
        assertEquals("13", buf.toPlainText())
        assertEquals(1, buf.cursorIndex)
    }

    @Test
    fun overwriteInsertModeReplacesTokenAtCursor() {
        val buf = ExpressionBuffer()
            .insert(tok("1"))
            .insert(tok("2"))
            .insert(tok("3"))
            .moveLeft()
            .moveLeft()
            .toggleInsertMode()
        assertTrue(buf.insertMode)

        val replaced = buf.insert(tok("8"))
        assertEquals("183", replaced.toPlainText())
        assertFalse(buf.clear().insertMode)
    }
}
