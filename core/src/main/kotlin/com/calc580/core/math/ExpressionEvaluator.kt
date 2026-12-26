package com.calc580.core.math

import com.calc580.core.errors.CalculatorError
import com.calc580.core.expression.BinaryOperator
import com.calc580.core.expression.ExprNode
import com.calc580.core.expression.UnaryOperator
import com.calc580.core.memory.MemorySlot
import com.calc580.core.memory.MemoryState
import com.calc580.core.numerical.NumericalCalculus
import com.calc580.core.settings.CalculatorSettings
import java.math.BigInteger
import kotlin.math.PI
import kotlin.random.Random

data class EvaluationContext(
    val settings: CalculatorSettings = CalculatorSettings(),
    val memory: MemoryState = MemoryState(),
    val localBindings: Map<String, MathNumber> = emptyMap(),
    val isCancelled: () -> Boolean = { false },
    val random: Random = Random.Default,
)

/**
 * Pure Kotlin deterministic evaluator for the common Calc580 ExprNode AST.
 */
object ExpressionEvaluator : MathEvaluator {

    override val isImplementedInCurrentPhase: Boolean = true

    fun evaluate(node: ExprNode, context: EvaluationContext = EvaluationContext()): MathNumber {
        if (context.isCancelled()) throw CalculatorException(CalculatorError.TimeOutError)
        return when (node) {
            is ExprNode.NumberLiteral -> node.value
            is ExprNode.PlaceholderNode -> throw CalculatorException(CalculatorError.SyntaxError, message = "Incomplete expression placeholder")
            is ExprNode.ParenNode -> evaluate(node.inner, context)
            is ExprNode.UnaryOp -> {
                val v = evaluate(node.operand, context)
                when (node.op) {
                    UnaryOperator.NEGATE -> ExactArithmetic.negate(v)
                    UnaryOperator.PLUS -> v
                }
            }
            is ExprNode.ConstantRef -> when (node.symbol) {
                "π" -> MathNumber.PiMultiple(MathNumber.Rational.ONE)
                "e" -> MathNumber.Decimal.of(MathConstants.E_BD)
                "i" -> MathNumber.ComplexValue(0.0, 1.0)
                else -> {
                    val found = MathConstants.constantBySymbolOrCode(node.symbol)
                        ?: throw CalculatorException(CalculatorError.VariableError)
                    MathNumber.Decimal.ofDouble(found.value)
                }
            }
            is ExprNode.VariableRef -> resolveVariable(node.name, context)
            is ExprNode.BinaryOp -> evaluateBinary(node, context)
            is ExprNode.FractionNode -> {
                val n = evaluate(node.numerator, context)
                val d = evaluate(node.denominator, context)
                ExactArithmetic.div(n, d)
            }
            is ExprNode.MixedFractionNode -> {
                val w = evaluate(node.whole, context)
                val n = evaluate(node.numerator, context)
                val d = evaluate(node.denominator, context)
                val frac = ExactArithmetic.div(n, d)
                if (w is MathNumber.Rational && w.isNegative) {
                    ExactArithmetic.sub(w, frac)
                } else {
                    ExactArithmetic.add(w, frac)
                }
            }
            is ExprNode.SquareRootNode -> ExactArithmetic.sqrt(evaluate(node.radicand, context))
            is ExprNode.NthRootNode -> {
                val idx = evaluate(node.index, context)
                val rad = evaluate(node.radicand, context)
                ExactArithmetic.nthRoot(idx, rad)
            }
            is ExprNode.PowerNode -> {
                val b = evaluate(node.base, context)
                val e = evaluate(node.exponent, context)
                ExactArithmetic.pow(b, e)
            }
            is ExprNode.LogarithmNode -> {
                val b = evaluate(node.base, context)
                val x = evaluate(node.argument, context)
                ExactArithmetic.logBase(b, x)
            }
            is ExprNode.FactorialNode -> ExactArithmetic.factorial(evaluate(node.operand, context))
            is ExprNode.PercentageNode -> ExactArithmetic.percentage(evaluate(node.operand, context))
            is ExprNode.AbsoluteValueNode -> ExactArithmetic.absValue(evaluate(node.operand, context))
            is ExprNode.ScientificNotationNode -> {
                val m = evaluate(node.mantissa, context)
                val e = evaluate(node.exponent, context)
                ExactArithmetic.mul(m, ExactArithmetic.exp10(e))
            }
            is ExprNode.DmsNode -> {
                val d = evaluate(node.degrees, context).toDouble()
                val m = evaluate(node.minutes, context).toDouble()
                val s = evaluate(node.seconds, context).toDouble()
                ExactArithmetic.dmsToDecimal(d, m, s)
            }
            is ExprNode.FunctionCall -> evaluateFunction(node, context)
            is ExprNode.IntegralNode -> {
                val a = evaluate(node.lower, context).toDouble()
                val b = evaluate(node.upper, context).toDouble()
                val res = NumericalCalculus.integrate(
                    f = { x ->
                        val childCtx = context.copy(localBindings = context.localBindings + ("x" to MathNumber.Decimal.ofDouble(x)))
                        evaluate(node.integrand, childCtx).toDouble()
                    },
                    a = a,
                    b = b,
                    isCancelled = context.isCancelled,
                )
                MathNumber.Decimal.ofDouble(res)
            }
            is ExprNode.DerivativeNode -> {
                val atX = evaluate(node.atX, context).toDouble()
                val res = NumericalCalculus.differentiate(
                    f = { x ->
                        val childCtx = context.copy(localBindings = context.localBindings + ("x" to MathNumber.Decimal.ofDouble(x)))
                        evaluate(node.body, childCtx).toDouble()
                    },
                    x = atX,
                    isCancelled = context.isCancelled,
                )
                MathNumber.Decimal.ofDouble(res)
            }
            is ExprNode.SummationNode -> {
                val lo = evaluate(node.lower, context).toDouble()
                val hi = evaluate(node.upper, context).toDouble()
                val res = NumericalCalculus.summation(
                    f = { k ->
                        val childCtx = context.copy(localBindings = context.localBindings + ("x" to MathNumber.Rational.of(k.toLong())))
                        evaluate(node.body, childCtx).toDouble()
                    },
                    lower = lo,
                    upper = hi,
                    isCancelled = context.isCancelled,
                )
                simplifyNumeric(res)
            }
            is ExprNode.ProductNode -> {
                val lo = evaluate(node.lower, context).toDouble()
                val hi = evaluate(node.upper, context).toDouble()
                val res = NumericalCalculus.product(
                    f = { k ->
                        val childCtx = context.copy(localBindings = context.localBindings + ("x" to MathNumber.Rational.of(k.toLong())))
                        evaluate(node.body, childCtx).toDouble()
                    },
                    lower = lo,
                    upper = hi,
                    isCancelled = context.isCancelled,
                )
                simplifyNumeric(res)
            }
            is ExprNode.MultiStatementNode -> {
                if (node.statements.isEmpty()) throw CalculatorException(CalculatorError.SyntaxError)
                var last: MathNumber = MathNumber.Rational.ZERO
                node.statements.forEach { stmt -> last = evaluate(stmt, context) }
                last
            }
            is ExprNode.EquationNode -> {
                val l = evaluate(node.left, context)
                val r = evaluate(node.right, context)
                ExactArithmetic.sub(l, r)
            }
        }
    }

    fun solveEquation(
        equation: ExprNode,
        initialGuess: Double = 0.0,
        variableName: String = "x",
        context: EvaluationContext = EvaluationContext(),
    ): MathNumber {
        val diffExpr = when (equation) {
            is ExprNode.EquationNode -> ExprNode.BinaryOp(BinaryOperator.SUB, equation.left, equation.right)
            else -> equation
        }
        val root = NumericalCalculus.solveRoot(
            f = { x ->
                val childCtx = context.copy(localBindings = context.localBindings + (variableName to MathNumber.Decimal.ofDouble(x)))
                evaluate(diffExpr, childCtx).toDouble()
            },
            initialGuess = initialGuess,
            isCancelled = context.isCancelled,
        )
        return MathNumber.Decimal.ofDouble(root)
    }

    private fun evaluateBinary(node: ExprNode.BinaryOp, context: EvaluationContext): MathNumber {
        val left = evaluate(node.left, context)
        val right = evaluate(node.right, context)
        return when (node.op) {
            BinaryOperator.ADD -> ExactArithmetic.add(left, right)
            BinaryOperator.SUB -> ExactArithmetic.sub(left, right)
            BinaryOperator.MUL -> ExactArithmetic.mul(left, right)
            BinaryOperator.DIV -> ExactArithmetic.div(left, right)
            BinaryOperator.POWER -> ExactArithmetic.pow(left, right)
            BinaryOperator.NPR -> ExactArithmetic.nPr(left, right)
            BinaryOperator.NCR -> ExactArithmetic.nCr(left, right)
        }
    }

    private fun evaluateFunction(node: ExprNode.FunctionCall, context: EvaluationContext): MathNumber {
        val name = node.name
        val unit = context.settings.angleUnit
        fun requireArgs(count: Int): List<MathNumber> {
            if (node.args.size != count) throw CalculatorException(CalculatorError.ArgumentError)
            return node.args.map { evaluate(it, context) }
        }
        return when (name) {
            "sin" -> ExactArithmetic.sinValue(requireArgs(1)[0], unit)
            "cos" -> ExactArithmetic.cosValue(requireArgs(1)[0], unit)
            "tan" -> ExactArithmetic.tanValue(requireArgs(1)[0], unit)
            "asin", "sin⁻¹" -> ExactArithmetic.asinValue(requireArgs(1)[0], unit)
            "acos", "cos⁻¹" -> ExactArithmetic.acosValue(requireArgs(1)[0], unit)
            "atan", "tan⁻¹" -> ExactArithmetic.atanValue(requireArgs(1)[0], unit)
            "sinh" -> ExactArithmetic.sinhValue(requireArgs(1)[0])
            "cosh" -> ExactArithmetic.coshValue(requireArgs(1)[0])
            "tanh" -> ExactArithmetic.tanhValue(requireArgs(1)[0])
            "asinh" -> ExactArithmetic.asinhValue(requireArgs(1)[0])
            "acosh" -> ExactArithmetic.acoshValue(requireArgs(1)[0])
            "atanh" -> ExactArithmetic.atanhValue(requireArgs(1)[0])
            "log" -> when (node.args.size) {
                1 -> ExactArithmetic.log10Value(evaluate(node.args[0], context))
                2 -> ExactArithmetic.logBase(evaluate(node.args[0], context), evaluate(node.args[1], context))
                else -> throw CalculatorException(CalculatorError.ArgumentError)
            }
            "ln" -> ExactArithmetic.lnValue(requireArgs(1)[0])
            "exp" -> ExactArithmetic.expE(requireArgs(1)[0])
            "abs", "Abs" -> ExactArithmetic.absValue(requireArgs(1)[0])
            "gcd", "GCD" -> {
                val (a, b) = requireArgs(2)
                ExactArithmetic.gcd(a, b)
            }
            "lcm", "LCM" -> {
                val (a, b) = requireArgs(2)
                ExactArithmetic.lcm(a, b)
            }
            "pol", "Pol" -> {
                val (x, y) = requireArgs(2)
                ExactArithmetic.pol(x, y, unit)
            }
            "rec", "Rec" -> {
                val (r, theta) = requireArgs(2)
                ExactArithmetic.rec(r, theta, unit)
            }
            "rnd", "Rnd" -> ExactArithmetic.rnd(requireArgs(1)[0])
            "int", "Int" -> ExactArithmetic.intPart(requireArgs(1)[0])
            "floor" -> ExactArithmetic.floorValue(requireArgs(1)[0])
            "mod" -> {
                val (a, b) = requireArgs(2)
                ExactArithmetic.remainderDiv(a, b)
            }
            "ran#", "Ran#" -> {
                val r = (context.random.nextInt(1000)) / 1000.0
                MathNumber.Decimal.ofDouble(r)
            }
            "ranInt", "RanInt" -> {
                val (loV, hiV) = requireArgs(2)
                val lo = ExactArithmetic.asExactInt(loV) ?: throw CalculatorException(CalculatorError.ArgumentError)
                val hi = ExactArithmetic.asExactInt(hiV) ?: throw CalculatorException(CalculatorError.ArgumentError)
                if (hi < lo) throw CalculatorException(CalculatorError.ArgumentError)
                MathNumber.Rational.of(context.random.nextInt(lo, hi + 1).toLong())
            }
            else -> throw CalculatorException(CalculatorError.SyntaxError, message = "Unknown function: $name")
        }
    }

    private fun resolveVariable(name: String, context: EvaluationContext): MathNumber {
        context.localBindings[name]?.let { return it }
        context.localBindings[name.lowercase()]?.let { return it }
        val slot = MemorySlot.entries.firstOrNull { it.symbol.equals(name, ignoreCase = true) }
            ?: throw CalculatorException(CalculatorError.VariableError, message = "Unknown variable $name")
        return context.memory.valueOf(slot)
    }

    private fun simplifyNumeric(d: Double): MathNumber {
        val rounded = Math.round(d)
        return if (kotlin.math.abs(d - rounded.toDouble()) < 1e-11 && kotlin.math.abs(d) < 1e15) {
            MathNumber.Rational.of(BigInteger.valueOf(rounded))
        } else {
            MathNumber.Decimal.ofDouble(d)
        }
    }

    fun collectVariables(node: ExprNode): Set<String> {
        val out = linkedSetOf<String>()
        fun walk(n: ExprNode) {
            when (n) {
                is ExprNode.VariableRef -> if (n.name != "Ans" && n.name != "PreAns") out.add(n.name)
                is ExprNode.UnaryOp -> walk(n.operand)
                is ExprNode.BinaryOp -> { walk(n.left); walk(n.right) }
                is ExprNode.FunctionCall -> n.args.forEach(::walk)
                is ExprNode.FractionNode -> { walk(n.numerator); walk(n.denominator) }
                is ExprNode.MixedFractionNode -> { walk(n.whole); walk(n.numerator); walk(n.denominator) }
                is ExprNode.SquareRootNode -> walk(n.radicand)
                is ExprNode.NthRootNode -> { walk(n.index); walk(n.radicand) }
                is ExprNode.PowerNode -> { walk(n.base); walk(n.exponent) }
                is ExprNode.LogarithmNode -> { walk(n.base); walk(n.argument) }
                is ExprNode.FactorialNode -> walk(n.operand)
                is ExprNode.PercentageNode -> walk(n.operand)
                is ExprNode.AbsoluteValueNode -> walk(n.operand)
                is ExprNode.ParenNode -> walk(n.inner)
                is ExprNode.ScientificNotationNode -> { walk(n.mantissa); walk(n.exponent) }
                is ExprNode.DmsNode -> { walk(n.degrees); walk(n.minutes); walk(n.seconds) }
                is ExprNode.EquationNode -> { walk(n.left); walk(n.right) }
                is ExprNode.MultiStatementNode -> n.statements.forEach(::walk)
                else -> Unit
            }
        }
        walk(node)
        return out
    }
}
