package com.calc580.modes.table

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.EvaluationContext
import com.calc580.core.math.ExpressionEvaluator
import com.calc580.core.math.MathNumber
import com.calc580.core.parser.PrattParser
import com.calc580.core.settings.CalculatorSettings
import kotlin.math.abs

data class TableRow(
    val x: Double,
    val fx: Double?,
    val gx: Double? = null,
    val errorFx: CalculatorError? = null,
    val errorGx: CalculatorError? = null,
)

/**
 * Pure Kotlin function table generator for Mode 8 (Table).
 * Supports single f(x) (max 45 rows) and dual f(x), g(x) (max 30 rows).
 */
object TableEngine {

    const val MAX_ROWS_SINGLE = 45
    const val MAX_ROWS_DUAL = 30

    fun generate(
        fxExpr: String,
        gxExpr: String? = null,
        start: Double,
        end: Double,
        step: Double,
        settings: CalculatorSettings = CalculatorSettings(),
    ): List<TableRow> {
        if (step <= 0.0 || end < start) {
            throw CalculatorException(CalculatorError.RangeError, message = "Invalid table range")
        }
        val dual = !gxExpr.isNullOrBlank()
        val maxRows = if (dual) MAX_ROWS_DUAL else MAX_ROWS_SINGLE
        val estimatedRows = ((end - start) / step).toInt() + 1
        if (estimatedRows > maxRows) {
            throw CalculatorException(CalculatorError.RangeError, message = "Exceeds max $maxRows rows")
        }
        val fNode = PrattParser.parse(fxExpr)
        val gNode = if (dual) PrattParser.parse(gxExpr!!) else null

        val rows = mutableListOf<TableRow>()
        var idx = 0
        while (idx < maxRows) {
            val x = start + idx * step
            if (x > end + step * 1e-9) break
            val cleanX = if (abs(x) < 1e-13) 0.0 else x
            val ctx = EvaluationContext(
                settings = settings,
                localBindings = mapOf("x" to MathNumber.Decimal.ofDouble(cleanX)),
            )
            var fVal: Double? = null
            var fErr: CalculatorError? = null
            try {
                fVal = ExpressionEvaluator.evaluate(fNode, ctx).toDouble()
            } catch (e: CalculatorException) {
                fErr = e.error
            }
            var gVal: Double? = null
            var gErr: CalculatorError? = null
            if (gNode != null) {
                try {
                    gVal = ExpressionEvaluator.evaluate(gNode, ctx).toDouble()
                } catch (e: CalculatorException) {
                    gErr = e.error
                }
            }
            rows.add(TableRow(cleanX, fVal, gVal, fErr, gErr))
            idx++
        }
        return rows
    }
}
