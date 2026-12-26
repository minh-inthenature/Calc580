package com.calc580.core.parser

import com.calc580.core.errors.CalculatorError
import com.calc580.core.expression.BinaryOperator
import com.calc580.core.expression.ExprNode
import com.calc580.core.expression.UnaryOperator
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber
import java.math.BigDecimal

/**
 * Pratt precedence parser matching Casio fx-580VN X rules:
 *   Postfix (!, ², ³, ⁻¹, %, °) > Power (^ right-assoc) > Implicit Mul > Unary (-, +)
 *   > nPr / nCr > × / ÷ > + / − > = > :
 *
 * Ensures -2^2 = -4 and (-2)^2 = 4.
 */
object PrattParser : ExpressionParser {

    override val isImplementedInCurrentPhase: Boolean = true

    private const val MAX_DEPTH = 64

    private const val BP_NONE = 0
    private const val BP_COLON = 5
    private const val BP_EQ = 10
    private const val BP_ADD = 20
    private const val BP_MUL = 30
    private const val BP_COMB = 35
    private const val BP_UNARY = 40
    private const val BP_IMPLICIT_MUL = 45
    private const val BP_POWER = 50
    private const val BP_POSTFIX = 60

    fun parse(input: String): ExprNode {
        if (input.isBlank()) throw CalculatorException(CalculatorError.SyntaxError, errorOffset = 0, message = "Empty expression")
        val tokens = Lexer.tokenize(input)
        val parser = ParserCursor(tokens)
        val node = parser.parseMultiStatement()
        if (parser.peek().type != LexTokenType.EOF) {
            throw CalculatorException(CalculatorError.SyntaxError, errorOffset = parser.peek().offset, message = "Unexpected token: ${parser.peek().text}")
        }
        return node
    }

    private class ParserCursor(private val tokens: List<LexToken>) {
        private var pos = 0
        private var depth = 0

        fun peek(ahead: Int = 0): LexToken = tokens.getOrElse(pos + ahead) { tokens.last() }

        fun consume(): LexToken = tokens[pos++]

        fun match(type: LexTokenType): Boolean {
            if (peek().type == type) {
                pos++
                return true
            }
            return false
        }

        fun parseMultiStatement(): ExprNode {
            val first = parseEquation()
            if (peek().type != LexTokenType.COLON) return first
            val stmts = mutableListOf(first)
            while (match(LexTokenType.COLON)) {
                stmts.add(parseEquation())
            }
            return ExprNode.MultiStatementNode(stmts)
        }

        private fun parseEquation(): ExprNode {
            val left = parseExpression(BP_EQ)
            return if (match(LexTokenType.EQUALS)) {
                val right = parseExpression(BP_EQ)
                ExprNode.EquationNode(left, right)
            } else {
                left
            }
        }

        fun parseExpression(minBp: Int): ExprNode {
            depth++
            if (depth > MAX_DEPTH) throw CalculatorException(CalculatorError.StackError)
            try {
                var left = parsePrefix()

                while (true) {
                    val tok = peek()
                    // Handle postfix operators first
                    when (tok.type) {
                        LexTokenType.FACTORIAL -> {
                            consume()
                            left = ExprNode.FactorialNode(left)
                            continue
                        }
                        LexTokenType.PERCENT -> {
                            consume()
                            left = ExprNode.PercentageNode(left)
                            continue
                        }
                        LexTokenType.SUP_SQ -> {
                            consume()
                            left = ExprNode.PowerNode(left, ExprNode.NumberLiteral(MathNumber.Rational.TWO, "2"))
                            continue
                        }
                        LexTokenType.SUP_CUBE -> {
                            consume()
                            left = ExprNode.PowerNode(left, ExprNode.NumberLiteral(MathNumber.Rational.of(3), "3"))
                            continue
                        }
                        LexTokenType.SUP_RECIP -> {
                            consume()
                            left = ExprNode.PowerNode(left, ExprNode.NumberLiteral(MathNumber.Rational.MINUS_ONE, "-1"))
                            continue
                        }
                        LexTokenType.DEGREE_MARK -> {
                            consume()
                            // Allow DMS chaining: d°m°s°
                            if (startsDmsPart(peek().type)) {
                                val mins = parseExpression(BP_POSTFIX)
                                if (match(LexTokenType.DEGREE_MARK)) {
                                    val secs = if (startsDmsPart(peek().type)) {
                                        val s = parseExpression(BP_POSTFIX)
                                        match(LexTokenType.DEGREE_MARK)
                                        s
                                    } else {
                                        ExprNode.NumberLiteral(MathNumber.Rational.ZERO, "0")
                                    }
                                    left = ExprNode.DmsNode(left, mins, secs)
                                } else {
                                    left = ExprNode.DmsNode(left, mins, ExprNode.NumberLiteral(MathNumber.Rational.ZERO, "0"))
                                }
                            }
                            continue
                        }
                        else -> Unit
                    }

                    // Binary / implicit mul binding power
                    val lbp = infixBindingPower(tok.type)
                    if (lbp != BP_NONE && lbp > minBp) {
                        val opTok = consume()
                        val rbp = if (opTok.type == LexTokenType.POWER || opTok.type == LexTokenType.EXP10) lbp - 1 else lbp
                        val right = parseExpression(rbp)
                        left = when (opTok.type) {
                            LexTokenType.PLUS -> ExprNode.BinaryOp(BinaryOperator.ADD, left, right)
                            LexTokenType.MINUS -> ExprNode.BinaryOp(BinaryOperator.SUB, left, right)
                            LexTokenType.MUL -> ExprNode.BinaryOp(BinaryOperator.MUL, left, right)
                            LexTokenType.DIV -> ExprNode.BinaryOp(BinaryOperator.DIV, left, right)
                            LexTokenType.POWER -> ExprNode.PowerNode(left, right)
                            LexTokenType.EXP10 -> ExprNode.ScientificNotationNode(left, right)
                            LexTokenType.NPR -> ExprNode.BinaryOp(BinaryOperator.NPR, left, right)
                            LexTokenType.NCR -> ExprNode.BinaryOp(BinaryOperator.NCR, left, right)
                            else -> throw CalculatorException(CalculatorError.SyntaxError, errorOffset = opTok.offset)
                        }
                        continue
                    }

                    // Check implicit multiplication: e.g., 2π, 2x, 2(3), (1+2)(3+4), 2sin(30), 2√(2)
                    if (isImplicitMulStart(tok.type) && BP_IMPLICIT_MUL > minBp) {
                        val right = parseExpression(BP_IMPLICIT_MUL)
                        left = ExprNode.BinaryOp(BinaryOperator.MUL, left, right)
                        continue
                    }

                    break
                }
                return left
            } finally {
                depth--
            }
        }

        private fun startsDmsPart(type: LexTokenType): Boolean =
            type == LexTokenType.NUMBER || type == LexTokenType.LPAREN || type == LexTokenType.IDENT

        private fun infixBindingPower(type: LexTokenType): Int = when (type) {
            LexTokenType.PLUS, LexTokenType.MINUS -> BP_ADD
            LexTokenType.MUL, LexTokenType.DIV -> BP_MUL
            LexTokenType.NPR, LexTokenType.NCR -> BP_COMB
            LexTokenType.POWER, LexTokenType.EXP10 -> BP_POWER
            else -> BP_NONE
        }

        private fun isImplicitMulStart(type: LexTokenType): Boolean = when (type) {
            LexTokenType.IDENT,
            LexTokenType.FUNCTION,
            LexTokenType.LPAREN,
            LexTokenType.PI,
            LexTokenType.CONST_E,
            LexTokenType.CONST_I,
            LexTokenType.SQRT,
            LexTokenType.CBRT,
            LexTokenType.ANS,
            LexTokenType.PRE_ANS -> true
            else -> false
        }

        private fun parsePrefix(): ExprNode {
            val tok = peek()
            return when (tok.type) {
                LexTokenType.NUMBER -> {
                    consume()
                    val bd = BigDecimal(tok.text)
                    val num: MathNumber = if (tok.text.contains('.')) {
                        MathNumber.Decimal.of(bd)
                    } else {
                        MathNumber.Rational.fromBigDecimalExact(bd) ?: MathNumber.Decimal.of(bd)
                    }
                    ExprNode.NumberLiteral(num, tok.text)
                }
                LexTokenType.MINUS -> {
                    consume()
                    // Unary minus binds at BP_UNARY < BP_POWER, so -2^2 parses as -(2^2)
                    ExprNode.UnaryOp(UnaryOperator.NEGATE, parseExpression(BP_UNARY))
                }
                LexTokenType.PLUS -> {
                    consume()
                    ExprNode.UnaryOp(UnaryOperator.PLUS, parseExpression(BP_UNARY))
                }
                LexTokenType.PI -> {
                    consume()
                    ExprNode.ConstantRef("π")
                }
                LexTokenType.CONST_E -> {
                    consume()
                    ExprNode.ConstantRef("e")
                }
                LexTokenType.CONST_I -> {
                    consume()
                    ExprNode.ConstantRef("i")
                }
                LexTokenType.ANS -> {
                    consume()
                    ExprNode.VariableRef("Ans")
                }
                LexTokenType.PRE_ANS -> {
                    consume()
                    ExprNode.VariableRef("PreAns")
                }
                LexTokenType.IDENT -> {
                    consume()
                    ExprNode.VariableRef(tok.text.lowercase().let { if (it in setOf("x", "y", "z")) it else tok.text.uppercase() })
                }
                LexTokenType.EXP10 -> {
                    consume()
                    val exp = parseExpression(BP_POWER - 1)
                    ExprNode.ScientificNotationNode(ExprNode.NumberLiteral(MathNumber.Rational.ONE, "1"), exp)
                }
                LexTokenType.SQRT -> {
                    consume()
                    val arg = if (match(LexTokenType.LPAREN)) {
                        val inner = parseExpression(BP_NONE)
                        match(LexTokenType.RPAREN) // Casio allows implicit closing paren at EOF
                        inner
                    } else {
                        parseExpression(BP_IMPLICIT_MUL)
                    }
                    ExprNode.SquareRootNode(arg)
                }
                LexTokenType.CBRT -> {
                    consume()
                    val arg = if (match(LexTokenType.LPAREN)) {
                        val inner = parseExpression(BP_NONE)
                        match(LexTokenType.RPAREN)
                        inner
                    } else {
                        parseExpression(BP_IMPLICIT_MUL)
                    }
                    ExprNode.NthRootNode(ExprNode.NumberLiteral(MathNumber.Rational.of(3), "3"), arg)
                }
                LexTokenType.FUNCTION -> {
                    consume()
                    val name = tok.text
                    val args = if (match(LexTokenType.LPAREN)) {
                        val list = mutableListOf<ExprNode>()
                        if (peek().type != LexTokenType.RPAREN && peek().type != LexTokenType.EOF) {
                            list.add(parseExpression(BP_NONE))
                            while (match(LexTokenType.COMMA)) {
                                list.add(parseExpression(BP_NONE))
                            }
                        }
                        if (peek().type == LexTokenType.RPAREN) {
                            consume()
                        }
                        list
                    } else {
                        listOf(parseExpression(BP_IMPLICIT_MUL))
                    }
                    ExprNode.FunctionCall(name, args)
                }
                LexTokenType.LPAREN -> {
                    consume()
                    val inner = parseExpression(BP_NONE)
                    if (peek().type == LexTokenType.RPAREN) {
                        consume()
                    }
                    ExprNode.ParenNode(inner)
                }
                else -> throw CalculatorException(CalculatorError.SyntaxError, errorOffset = tok.offset, message = "Unexpected token: ${tok.text}")
            }
        }
    }
}
