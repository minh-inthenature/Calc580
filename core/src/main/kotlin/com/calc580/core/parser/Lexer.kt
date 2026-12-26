package com.calc580.core.parser

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException

enum class LexTokenType {
    NUMBER,
    IDENT,
    FUNCTION,
    PLUS,
    MINUS,
    MUL,
    DIV,
    POWER,
    FACTORIAL,
    PERCENT,
    SUP_SQ,
    SUP_CUBE,
    SUP_RECIP,
    DEGREE_MARK,
    LPAREN,
    RPAREN,
    COMMA,
    COLON,
    EQUALS,
    NPR,
    NCR,
    PI,
    CONST_E,
    CONST_I,
    SQRT,
    CBRT,
    EXP10,
    ANS,
    PRE_ANS,
    EOF,
}

data class LexToken(
    val type: LexTokenType,
    val text: String,
    val offset: Int,
)

/**
 * Pure Kotlin tokenizer for linear mathematical expressions and inline symbol runs.
 */
object Lexer {

    private val knownFunctions = setOf(
        "sin", "cos", "tan", "asin", "acos", "atan", "sin⁻¹", "cos⁻¹", "tan⁻¹",
        "sinh", "cosh", "tanh", "asinh", "acosh", "atanh",
        "log", "ln", "abs", "Abs", "gcd", "GCD", "lcm", "LCM",
        "pol", "Pol", "rec", "Rec", "rnd", "Rnd", "int", "Int", "floor",
        "ranInt", "RanInt", "ran#", "Ran#", "exp", "re", "ReP", "im", "ImP",
        "arg", "conjg", "Conjg", "det", "trn", "unit", "mod",
    )

    private val knownVars = setOf("A", "B", "C", "D", "E", "F", "M", "x", "y", "z", "X", "Y", "Z")

    fun tokenize(input: String): List<LexToken> {
        val tokens = mutableListOf<LexToken>()
        var i = 0
        val n = input.length

        while (i < n) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || (ch == '.' && i + 1 < n && input[i + 1].isDigit()) -> {
                    val start = i
                    var seenDot = false
                    while (i < n && (input[i].isDigit() || (input[i] == '.' && !seenDot))) {
                        if (input[i] == '.') seenDot = true
                        i++
                    }
                    tokens.add(LexToken(LexTokenType.NUMBER, input.substring(start, i), start))
                }
                ch == '×' -> {
                    // Detect ×10^ shorthand
                    if (input.startsWith("×10^", i)) {
                        tokens.add(LexToken(LexTokenType.EXP10, "×10^", i))
                        i += 4
                    } else if (input.startsWith("×10", i) && (i + 3 == n || !input[i + 3].isDigit())) {
                        tokens.add(LexToken(LexTokenType.EXP10, "×10^", i))
                        i += 3
                    } else {
                        tokens.add(LexToken(LexTokenType.MUL, "×", i))
                        i++
                    }
                }
                ch == '*' -> {
                    tokens.add(LexToken(LexTokenType.MUL, "*", i))
                    i++
                }
                ch == '÷' || ch == '/' || ch == '⁄' -> {
                    tokens.add(LexToken(LexTokenType.DIV, ch.toString(), i))
                    i++
                }
                ch == '+' -> {
                    tokens.add(LexToken(LexTokenType.PLUS, "+", i))
                    i++
                }
                ch == '-' || ch == '−' -> {
                    tokens.add(LexToken(LexTokenType.MINUS, "-", i))
                    i++
                }
                input.startsWith("(-)", i) -> {
                    tokens.add(LexToken(LexTokenType.MINUS, "(-)", i))
                    i += 3
                }
                ch == '^' -> {
                    tokens.add(LexToken(LexTokenType.POWER, "^", i))
                    i++
                }
                ch == '!' -> {
                    tokens.add(LexToken(LexTokenType.FACTORIAL, "!", i))
                    i++
                }
                ch == '%' -> {
                    tokens.add(LexToken(LexTokenType.PERCENT, "%", i))
                    i++
                }
                ch == '²' -> {
                    tokens.add(LexToken(LexTokenType.SUP_SQ, "²", i))
                    i++
                }
                ch == '³' -> {
                    tokens.add(LexToken(LexTokenType.SUP_CUBE, "³", i))
                    i++
                }
                input.startsWith("⁻¹", i) -> {
                    tokens.add(LexToken(LexTokenType.SUP_RECIP, "⁻¹", i))
                    i += 2
                }
                ch == '°' -> {
                    tokens.add(LexToken(LexTokenType.DEGREE_MARK, "°", i))
                    i++
                }
                ch == '(' -> {
                    tokens.add(LexToken(LexTokenType.LPAREN, "(", i))
                    i++
                }
                ch == ')' -> {
                    tokens.add(LexToken(LexTokenType.RPAREN, ")", i))
                    i++
                }
                ch == ',' -> {
                    tokens.add(LexToken(LexTokenType.COMMA, ",", i))
                    i++
                }
                ch == ':' -> {
                    tokens.add(LexToken(LexTokenType.COLON, ":", i))
                    i++
                }
                ch == '=' -> {
                    tokens.add(LexToken(LexTokenType.EQUALS, "=", i))
                    i++
                }
                ch == 'π' -> {
                    tokens.add(LexToken(LexTokenType.PI, "π", i))
                    i++
                }
                ch == '√' -> {
                    tokens.add(LexToken(LexTokenType.SQRT, "√", i))
                    i++
                }
                ch == '∛' -> {
                    tokens.add(LexToken(LexTokenType.CBRT, "∛", i))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < n && (input[i].isLetterOrDigit() || input[i] == '#' || input[i] == '_' || input[i] == '⁻' || input[i] == '¹')) {
                        // Stop before nPr/nCr splitting if needed? Keep full word first.
                        i++
                    }
                    val word = input.substring(start, i)
                    when {
                        word == "PreAns" -> tokens.add(LexToken(LexTokenType.PRE_ANS, word, start))
                        word == "Ans" -> tokens.add(LexToken(LexTokenType.ANS, word, start))
                        word == "pi" -> tokens.add(LexToken(LexTokenType.PI, word, start))
                        word == "e" -> tokens.add(LexToken(LexTokenType.CONST_E, word, start))
                        word == "i" -> tokens.add(LexToken(LexTokenType.CONST_I, word, start))
                        word == "nPr" || word == "P" -> tokens.add(LexToken(LexTokenType.NPR, word, start))
                        word == "nCr" || word == "C" -> {
                            // Single uppercase C can be variable C when not between numbers; handle carefully in parser
                            if (word == "nCr") {
                                tokens.add(LexToken(LexTokenType.NCR, word, start))
                            } else {
                                tokens.add(LexToken(LexTokenType.IDENT, "C", start))
                            }
                        }
                        word == "sqrt" -> tokens.add(LexToken(LexTokenType.SQRT, word, start))
                        word == "cbrt" -> tokens.add(LexToken(LexTokenType.CBRT, word, start))
                        word == "sin⁻¹" || word == "cos⁻¹" || word == "tan⁻¹" -> {
                            tokens.add(LexToken(LexTokenType.FUNCTION, word, start))
                        }
                        word in knownFunctions -> tokens.add(LexToken(LexTokenType.FUNCTION, word, start))
                        word.startsWith("sin⁻¹") || word.startsWith("cos⁻¹") || word.startsWith("tan⁻¹") -> {
                            tokens.add(LexToken(LexTokenType.FUNCTION, word.substring(0, 5), start))
                            i = start + 5
                        }
                        word == "E" && i < n && (input[i].isDigit() || input[i] == '-' || input[i] == '+') -> {
                            tokens.add(LexToken(LexTokenType.EXP10, "×10^", start))
                        }
                        word in knownVars -> tokens.add(LexToken(LexTokenType.IDENT, word, start))
                        else -> {
                            // Attempt split for implicit products like "2x" already handled; handle "xy", "2sin" etc.
                            var matched = false
                            for (fn in knownFunctions.sortedByDescending { it.length }) {
                                if (word.startsWith(fn)) {
                                    tokens.add(LexToken(LexTokenType.FUNCTION, fn, start))
                                    i = start + fn.length
                                    matched = true
                                    break
                                }
                            }
                            if (!matched) {
                                if (word.length > 1 && word.all { it.toString() in knownVars || it == 'π' || it == 'e' || it == 'i' }) {
                                    word.forEachIndexed { idx, c ->
                                        val type = when (c) {
                                            'π' -> LexTokenType.PI
                                            'e' -> LexTokenType.CONST_E
                                            'i' -> LexTokenType.CONST_I
                                            else -> LexTokenType.IDENT
                                        }
                                        tokens.add(LexToken(type, c.toString(), start + idx))
                                    }
                                } else {
                                    throw CalculatorException(CalculatorError.SyntaxError, errorOffset = start, message = "Unknown token: $word")
                                }
                            }
                        }
                    }
                }
                else -> throw CalculatorException(CalculatorError.SyntaxError, errorOffset = i, message = "Unexpected char: $ch")
            }
        }
        tokens.add(LexToken(LexTokenType.EOF, "", n))
        return tokens
    }
}
