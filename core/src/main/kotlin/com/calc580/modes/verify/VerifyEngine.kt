package com.calc580.modes.verify

import com.calc580.core.math.EvaluationContext
import com.calc580.core.math.ExpressionEvaluator
import com.calc580.core.parser.PrattParser
import com.calc580.core.settings.CalculatorSettings
import kotlin.math.abs

enum class RelationOp(val symbol: String) {
    EQ("="),
    NEQ("≠"),
    GT(">"),
    LT("<"),
    GE("≥"),
    LE("≤"),
}

/**
 * Pure Kotlin mathematical verification engine for Mode B (Verify).
 * Supports single and chained comparisons (e.g., 1 < 2 < 3).
 */
object VerifyEngine {

    private const val TOL = 1e-10

    fun compare(left: Double, op: RelationOp, right: Double): Boolean = when (op) {
        RelationOp.EQ -> abs(left - right) <= TOL * maxOf(1.0, abs(left), abs(right))
        RelationOp.NEQ -> abs(left - right) > TOL * maxOf(1.0, abs(left), abs(right))
        RelationOp.GT -> left > right + TOL * maxOf(1.0, abs(left), abs(right))
        RelationOp.LT -> left < right - TOL * maxOf(1.0, abs(left), abs(right))
        RelationOp.GE -> left >= right - TOL * maxOf(1.0, abs(left), abs(right))
        RelationOp.LE -> left <= right + TOL * maxOf(1.0, abs(left), abs(right))
    }

    fun verifyChained(
        expressions: List<String>,
        operators: List<RelationOp>,
        settings: CalculatorSettings = CalculatorSettings(),
    ): Boolean {
        require(expressions.size == operators.size + 1 && operators.isNotEmpty())
        val ctx = EvaluationContext(settings = settings)
        val values = expressions.map { ExpressionEvaluator.evaluate(PrattParser.parse(it), ctx).toDouble() }
        for (i in operators.indices) {
            if (!compare(values[i], operators[i], values[i + 1])) return false
        }
        return true
    }

    fun verifyExpression(input: String, settings: CalculatorSettings = CalculatorSettings()): Boolean {
        // Parse chained relational operators
        val opRegex = Regex("(≠|≥|≤|!=|>=|<=|=|>|<)")
        val matches = opRegex.findAll(input).toList()
        if (matches.isEmpty()) throw IllegalArgumentException("No relation operator found")

        val exprs = mutableListOf<String>()
        val ops = mutableListOf<RelationOp>()
        var last = 0
        for (m in matches) {
            exprs.add(input.substring(last, m.range.first).trim())
            ops.add(
                when (m.value) {
                    "=" -> RelationOp.EQ
                    "≠", "!=" -> RelationOp.NEQ
                    ">" -> RelationOp.GT
                    "<" -> RelationOp.LT
                    "≥", ">=" -> RelationOp.GE
                    "≤", "<=" -> RelationOp.LE
                    else -> throw IllegalArgumentException("Unknown operator ${m.value}")
                },
            )
            last = m.range.last + 1
        }
        exprs.add(input.substring(last).trim())
        return verifyChained(exprs, ops, settings)
    }
}
