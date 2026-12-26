package com.calc580.calculator.editor

import com.calc580.core.errors.CalculatorError
import com.calc580.core.expression.BinaryOperator
import com.calc580.core.expression.ExprNode
import com.calc580.core.math.CalculatorException
import com.calc580.core.parser.PrattParser

/**
 * Compiles a 2D MathSequence into the common ExprNode AST.
 * Combines structured templates with PrattParser for inline symbol runs.
 */
object NaturalMathCompiler {

    fun compile(sequence: MathSequence): ExprNode {
        if (sequence.isEmpty) {
            throw CalculatorException(CalculatorError.SyntaxError, message = "Empty expression")
        }
        // Fast path: pure inline symbol sequence -> direct PrattParser
        if (sequence.items.all { it is MathItem.SymbolItem }) {
            return PrattParser.parse(sequence.toPlainText())
        }

        // Convert structured items using temporary unique variable placeholders,
        // parse the combined linear expression with full Pratt precedence, then substitute AST nodes back!
        val placeholders = mutableMapOf<String, ExprNode>()
        val sb = StringBuilder()
        var counter = 0

        for (item in sequence.items) {
            when (item) {
                is MathItem.SymbolItem -> sb.append(item.text)
                else -> {
                    val token = "__T${counter++}__"
                    placeholders[token] = compileTemplate(item)
                    sb.append(token)
                }
            }
        }
        // Replace placeholder names with single-letter safe tokens for Lexer if simple,
        // or handle directly via recursive segment splitting:
        return compileMixedSequence(sequence.items)
    }

    private fun compileMixedSequence(items: List<MathItem>): ExprNode {
        // Parse top-level binary operators between symbol runs and structured templates
        // Respecting +, -, ×, ÷, implicit multiplication, and ^
        val segments = mutableListOf<Any>() // Either String (op/text) or ExprNode
        val textBuf = StringBuilder()

        fun flushBuf() {
            if (textBuf.isNotEmpty()) {
                segments.add(textBuf.toString())
                textBuf.clear()
            }
        }

        for (item in items) {
            when (item) {
                is MathItem.SymbolItem -> textBuf.append(item.text)
                else -> {
                    flushBuf()
                    segments.add(compileTemplate(item))
                }
            }
        }
        flushBuf()

        // If single template
        if (segments.size == 1 && segments[0] is ExprNode) {
            return segments[0] as ExprNode
        }

        // Tokenize segments into operands & operators preserving precedence
        val terms = mutableListOf<ExprNode>()
        val ops = mutableListOf<BinaryOperator>()

        var i = 0
        while (i < segments.size) {
            val seg = segments[i]
            if (seg is ExprNode) {
                if (terms.size > ops.size) {
                    ops.add(BinaryOperator.MUL) // implicit multiplication
                }
                terms.add(seg)
            } else {
                val s = (seg as String).trim()
                if (s.isNotEmpty()) {
                    // Check leading operator
                    var rem = s
                    if (terms.isNotEmpty() && terms.size == ops.size + 1) {
                        val leadOp = when (rem.first()) {
                            '+' -> BinaryOperator.ADD
                            '-', '−' -> BinaryOperator.SUB
                            '×', '*' -> BinaryOperator.MUL
                            '÷', '/' -> BinaryOperator.DIV
                            '^' -> BinaryOperator.POWER
                            else -> null
                        }
                        if (leadOp != null) {
                            ops.add(leadOp)
                            rem = rem.substring(1).trim()
                        }
                    }
                    // Check trailing operator
                    var trailOp: BinaryOperator? = null
                    if (rem.isNotEmpty() && i < segments.lastIndex) {
                        trailOp = when (rem.last()) {
                            '+' -> BinaryOperator.ADD
                            '-', '−' -> BinaryOperator.SUB
                            '×', '*' -> BinaryOperator.MUL
                            '÷', '/' -> BinaryOperator.DIV
                            '^' -> BinaryOperator.POWER
                            else -> null
                        }
                        if (trailOp != null) {
                            rem = rem.dropLast(1).trim()
                        }
                    }
                    if (rem.isNotEmpty()) {
                        if (terms.size > ops.size) {
                            ops.add(BinaryOperator.MUL)
                        }
                        terms.add(PrattParser.parse(rem))
                    }
                    if (trailOp != null) {
                        ops.add(trailOp)
                    }
                }
            }
            i++
        }

        if (terms.isEmpty()) throw CalculatorException(CalculatorError.SyntaxError)
        if (terms.size != ops.size + 1) throw CalculatorException(CalculatorError.SyntaxError)

        // Fold by precedence: POWER (right) -> MUL/DIV (left) -> ADD/SUB (left)
        fun fold(tList: MutableList<ExprNode>, oList: MutableList<BinaryOperator>, pred: (BinaryOperator) -> Boolean, rightAssoc: Boolean = false) {
            if (rightAssoc) {
                var idx = oList.lastIndex
                while (idx >= 0) {
                    if (pred(oList[idx])) {
                        val op = oList.removeAt(idx)
                        val r = tList.removeAt(idx + 1)
                        val l = tList[idx]
                        tList[idx] = if (op == BinaryOperator.POWER) ExprNode.PowerNode(l, r) else ExprNode.BinaryOp(op, l, r)
                    }
                    idx--
                }
            } else {
                var idx = 0
                while (idx < oList.size) {
                    if (pred(oList[idx])) {
                        val op = oList.removeAt(idx)
                        val r = tList.removeAt(idx + 1)
                        val l = tList[idx]
                        tList[idx] = ExprNode.BinaryOp(op, l, r)
                    } else {
                        idx++
                    }
                }
            }
        }

        val tMut = terms.toMutableList()
        val oMut = ops.toMutableList()
        fold(tMut, oMut, { it == BinaryOperator.POWER }, rightAssoc = true)
        fold(tMut, oMut, { it == BinaryOperator.MUL || it == BinaryOperator.DIV })
        fold(tMut, oMut, { it == BinaryOperator.ADD || it == BinaryOperator.SUB })
        return tMut.single()
    }

    private fun compileTemplate(item: MathItem): ExprNode = when (item) {
        is MathItem.FractionItem -> {
            if (item.numerator.isEmpty || item.denominator.isEmpty) {
                throw CalculatorException(CalculatorError.SyntaxError, message = "Incomplete fraction")
            }
            ExprNode.FractionNode(compile(item.numerator), compile(item.denominator))
        }
        is MathItem.MixedFractionItem -> {
            if (item.whole.isEmpty || item.numerator.isEmpty || item.denominator.isEmpty) {
                throw CalculatorException(CalculatorError.SyntaxError, message = "Incomplete mixed fraction")
            }
            ExprNode.MixedFractionNode(compile(item.whole), compile(item.numerator), compile(item.denominator))
        }
        is MathItem.SqrtItem -> ExprNode.SquareRootNode(compileOrSyntaxError(item.radicand))
        is MathItem.NthRootItem -> ExprNode.NthRootNode(compileOrSyntaxError(item.index), compileOrSyntaxError(item.radicand))
        is MathItem.PowerItem -> ExprNode.PowerNode(compileOrSyntaxError(item.base), compileOrSyntaxError(item.exponent))
        is MathItem.LogBaseItem -> ExprNode.LogarithmNode(compileOrSyntaxError(item.base), compileOrSyntaxError(item.argument))
        is MathItem.AbsItem -> ExprNode.AbsoluteValueNode(compileOrSyntaxError(item.inner))
        is MathItem.IntegralItem -> ExprNode.IntegralNode(
            compileOrSyntaxError(item.integrand),
            compileOrSyntaxError(item.lower),
            compileOrSyntaxError(item.upper),
        )
        is MathItem.DerivativeItem -> ExprNode.DerivativeNode(
            compileOrSyntaxError(item.body),
            compileOrSyntaxError(item.atX),
        )
        is MathItem.SummationItem -> ExprNode.SummationNode(
            compileOrSyntaxError(item.body),
            compileOrSyntaxError(item.lower),
            compileOrSyntaxError(item.upper),
        )
        is MathItem.ProductItem -> ExprNode.ProductNode(
            compileOrSyntaxError(item.body),
            compileOrSyntaxError(item.lower),
            compileOrSyntaxError(item.upper),
        )
        is MathItem.SymbolItem -> PrattParser.parse(item.text)
    }

    private fun compileOrSyntaxError(seq: MathSequence): ExprNode {
        if (seq.isEmpty) throw CalculatorException(CalculatorError.SyntaxError, message = "Empty template slot")
        return compile(seq)
    }
}
