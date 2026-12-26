package com.calc580.calculator.keyboard

import com.calc580.core.memory.MemorySlot

enum class VerificationStatus {
    VERIFIED,
    UNVERIFIED,
}

enum class KeyCategory {
    MODIFIER_SHIFT,
    MODIFIER_ALPHA,
    CONTROL,
    DPAD,
    SCIENTIFIC,
    NUMERIC,
    OPERATOR,
    DELETE_CLEAR,
    EQUALS,
}

/**
 * Complete 50-key physical mapping inspired by Casio fx-580VN X ClassWiz.
 */
enum class KeyId {
    // Top control row 1 (4)
    SHIFT,
    ALPHA,
    MENU,
    ON,

    // Top control row 2 (4)
    OPTN,
    CALC,
    INTEGRAL,
    VAR_X,

    // 4-way directional pad (4)
    UP,
    DOWN,
    LEFT,
    RIGHT,

    // Scientific row 1 (6)
    FRAC,
    SQRT,
    X_SQ,
    X_POW,
    LOG_BASE,
    LN,

    // Scientific row 2 (6)
    NEG,
    DMS,
    RECIP,
    SIN,
    COS,
    TAN,

    // Scientific row 3 (6)
    STO,
    ENG,
    LPAREN,
    RPAREN,
    S_TO_D,
    M_PLUS,

    // Numeric/Operator row 1 (5)
    DIGIT_7,
    DIGIT_8,
    DIGIT_9,
    DEL,
    AC,

    // Numeric/Operator row 2 (5)
    DIGIT_4,
    DIGIT_5,
    DIGIT_6,
    MUL,
    DIV,

    // Numeric/Operator row 3 (5)
    DIGIT_1,
    DIGIT_2,
    DIGIT_3,
    PLUS,
    MINUS,

    // Numeric/Operator row 4 (5)
    DIGIT_0,
    DOT,
    EXP10,
    ANS,
    EQUALS,
}

data class KeySpec(
    val id: KeyId,
    val primaryLabel: String,
    val shiftLabel: String? = null,
    val alphaLabel: String? = null,
    val baseNLabel: String? = null,
    val category: KeyCategory,
    val verificationStatus: VerificationStatus = VerificationStatus.VERIFIED,
    val menuShortcut: String? = null,
    val memorySlot: MemorySlot? = null,
    val primaryToken: String? = null,
    val shiftToken: String? = null,
    val alphaToken: String? = null,
    val accessibilityLabelEn: String = primaryLabel,
    val accessibilityLabelVi: String = primaryLabel,
    val enabled: Boolean = true,
    val rowIndex: Int = 0,
    val colIndex: Int = 0,
) {
    fun accessibilityDescription(isVietnamese: Boolean): String =
        if (isVietnamese) accessibilityLabelVi else accessibilityLabelEn
}
