package com.calc580.core.settings

enum class Language(val code: String, val labelEn: String, val labelVi: String) {
    VI("vi", "Vietnamese", "Tiếng Việt"),
    EN("en", "English", "English"),
}

enum class AngleUnit(val indicator: String, val labelEn: String, val labelVi: String) {
    DEG("D", "Degree", "Độ"),
    RAD("R", "Radian", "Radian"),
    GRA("G", "Gradian", "Grad"),
}

enum class InputOutputFormat(val labelEn: String, val labelVi: String, val isMathInput: Boolean) {
    MATH_MATH("MathI/MathO", "Toán/Toán", true),
    MATH_DEC("MathI/DecimalO", "Toán/Thập phân", true),
    LINE_LINE("LineI/LineO", "Dòng/Dòng", false),
    LINE_DEC("LineI/DecimalO", "Dòng/Thập phân", false),
}

enum class NumberFormat(val badge: String?, val labelEn: String, val labelVi: String) {
    NORM1(null, "Norm 1", "Bình thường 1"),
    NORM2(null, "Norm 2", "Bình thường 2"),
    FIX("FIX", "Fix", "Cố định (Fix)"),
    SCI("SCI", "Sci", "Khoa học (Sci)"),
}

enum class FractionResultFormat(val labelEn: String, val labelVi: String) {
    IMPROPER("d/c", "d/c"),
    MIXED("ab/c", "ab/c"),
}

enum class DecimalMark(val symbol: String, val labelEn: String, val labelVi: String) {
    DOT(".", "Dot (.)", "Dấu chấm (.)"),
    COMMA(",", "Comma (,)", "Dấu phẩy (,)"),
}

enum class ComplexResultFormat(val labelEn: String, val labelVi: String) {
    RECTANGULAR("a+bi", "a+bi"),
    POLAR("r∠θ", "r∠θ"),
}

/**
 * Immutable persistent settings mirroring fx-580VN X SETUP + optional Android UX settings.
 */
data class CalculatorSettings(
    val language: Language = Language.VI,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val ioFormat: InputOutputFormat = InputOutputFormat.MATH_MATH,
    val numberFormat: NumberFormat = NumberFormat.NORM1,
    val fixDigits: Int = 2,
    val sciDigits: Int = 5,
    val fractionFormat: FractionResultFormat = FractionResultFormat.IMPROPER,
    val complexFormat: ComplexResultFormat = ComplexResultFormat.RECTANGULAR,
    val engineerSymbol: Boolean = false,
    val statFrequencyEnabled: Boolean = true,
    val tableDualFunction: Boolean = true,
    val equationComplexRoots: Boolean = true,
    val recurringDecimal: Boolean = false,
    val multiLineFontSmall: Boolean = false,
    val digitSeparator: Boolean = false,
    val decimalMark: DecimalMark = DecimalMark.DOT,
    val lcdContrast: Float = 0.92f,
    val hapticEnabled: Boolean = true,
    val keySoundEnabled: Boolean = false,
    val keepScreenAwake: Boolean = false,
    val enlargedKeypad: Boolean = false,
) {
    val normalizedContrast: Float
        get() = lcdContrast.coerceIn(0.25f, 1.0f)

    fun text(en: String, vi: String): String =
        if (language == Language.VI) vi else en
}
