package com.calc580.core.expression

import com.calc580.core.math.MathNumber

enum class UnaryOperator {
    NEGATE,
    PLUS,
}

enum class BinaryOperator {
    ADD,
    SUB,
    MUL,
    DIV,
    POWER,
    NPR,
    NCR,
}

/**
 * Common AST shared by both linear Pratt parsing and the 2D Natural Textbook Editor compiler.
 */
sealed interface ExprNode : MathExpression {
    data class NumberLiteral(val value: MathNumber, val raw: String = "") : ExprNode
    data class VariableRef(val name: String) : ExprNode
    data class ConstantRef(val symbol: String) : ExprNode
    data class UnaryOp(val op: UnaryOperator, val operand: ExprNode) : ExprNode
    data class BinaryOp(val op: BinaryOperator, val left: ExprNode, val right: ExprNode) : ExprNode
    data class FunctionCall(val name: String, val args: List<ExprNode>) : ExprNode
    data class FractionNode(val numerator: ExprNode, val denominator: ExprNode) : ExprNode
    data class MixedFractionNode(val whole: ExprNode, val numerator: ExprNode, val denominator: ExprNode) : ExprNode
    data class SquareRootNode(val radicand: ExprNode) : ExprNode
    data class NthRootNode(val index: ExprNode, val radicand: ExprNode) : ExprNode
    data class PowerNode(val base: ExprNode, val exponent: ExprNode) : ExprNode
    data class LogarithmNode(val base: ExprNode, val argument: ExprNode) : ExprNode
    data class FactorialNode(val operand: ExprNode) : ExprNode
    data class PercentageNode(val operand: ExprNode) : ExprNode
    data class AbsoluteValueNode(val operand: ExprNode) : ExprNode
    data class ParenNode(val inner: ExprNode) : ExprNode
    data class IntegralNode(val integrand: ExprNode, val lower: ExprNode, val upper: ExprNode) : ExprNode
    data class DerivativeNode(val body: ExprNode, val atX: ExprNode) : ExprNode
    data class SummationNode(val body: ExprNode, val lower: ExprNode, val upper: ExprNode) : ExprNode
    data class ProductNode(val body: ExprNode, val lower: ExprNode, val upper: ExprNode) : ExprNode
    data class PlaceholderNode(val label: String = "□") : ExprNode
    data class ScientificNotationNode(val mantissa: ExprNode, val exponent: ExprNode) : ExprNode
    data class DmsNode(val degrees: ExprNode, val minutes: ExprNode, val seconds: ExprNode) : ExprNode
    data class MultiStatementNode(val statements: List<ExprNode>) : ExprNode
    data class EquationNode(val left: ExprNode, val right: ExprNode) : ExprNode
}
