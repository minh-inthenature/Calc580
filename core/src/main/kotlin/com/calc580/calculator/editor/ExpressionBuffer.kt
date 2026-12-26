package com.calc580.calculator.editor

enum class TokenKind {
    DIGIT,
    OPERATOR,
    FUNCTION,
    VARIABLE,
    CONSTANT,
    SYMBOL,
    PAREN,
}

data class DisplayToken(
    val text: String,
    val kind: TokenKind = TokenKind.SYMBOL,
)

/**
 * Immutable cursor-aware expression buffer for Phase 1 editing and navigation.
 * Phase 2 will wrap this with structured 2D mathematical template AST editing.
 */
data class ExpressionBuffer(
    val tokens: List<DisplayToken> = emptyList(),
    val cursorIndex: Int = 0,
    val insertMode: Boolean = false,
) {
    val isEmpty: Boolean get() = tokens.isEmpty()

    val canScrollLeft: Boolean get() = cursorIndex > 0

    val canScrollRight: Boolean get() = cursorIndex < tokens.size

    fun insert(token: DisplayToken): ExpressionBuffer {
        val safeCursor = cursorIndex.coerceIn(0, tokens.size)
        val mutable = tokens.toMutableList()
        if (insertMode && safeCursor < mutable.size) {
            mutable[safeCursor] = token
        } else {
            mutable.add(safeCursor, token)
        }
        return copy(tokens = mutable, cursorIndex = safeCursor + 1)
    }

    fun deleteBackward(): ExpressionBuffer {
        if (tokens.isEmpty() || cursorIndex <= 0) return this
        val safeCursor = cursorIndex.coerceIn(1, tokens.size)
        val mutable = tokens.toMutableList()
        mutable.removeAt(safeCursor - 1)
        return copy(tokens = mutable, cursorIndex = safeCursor - 1)
    }

    fun moveLeft(): ExpressionBuffer =
        copy(cursorIndex = (cursorIndex - 1).coerceAtLeast(0))

    fun moveRight(): ExpressionBuffer =
        copy(cursorIndex = (cursorIndex + 1).coerceAtMost(tokens.size))

    fun toggleInsertMode(): ExpressionBuffer =
        copy(insertMode = !insertMode)

    fun clear(): ExpressionBuffer = ExpressionBuffer(insertMode = false)

    fun toPlainText(): String = tokens.joinToString(separator = "") { it.text }
}
