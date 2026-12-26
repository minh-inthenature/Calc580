package com.calc580.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.calc580.calculator.editor.CursorPathStep
import com.calc580.calculator.editor.MathItem
import com.calc580.calculator.editor.MathSequence
import com.calc580.calculator.editor.StructuralCursor

/**
 * Layout metrics for every rendered node in the 2D natural mathematical textbook tree.
 */
data class MathLayoutBox(
    val width: Float,
    val height: Float,
    val baseline: Float,
)

/**
 * Custom Compose Canvas renderer for 2D Natural Textbook Mathematical Display.
 * Avoids WebView and renders crisp fractions, radicals, superscripts, subscripts,
 * integrals, derivatives, summations, products, placeholder boxes, and structural cursor.
 */
@Composable
fun MathCanvasRenderer(
    sequence: MathSequence,
    cursor: StructuralCursor,
    insertMode: Boolean,
    ink: Color,
    cursorAlpha: Float,
    baseFontSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val basePx = baseFontSize.toPx()
        var cursorX = 4f
        var cursorTop = 2f
        var cursorBottom = size.height - 2f

        val layoutCtx = RenderContext(
            measurer = measurer,
            ink = ink,
            cursorPath = cursor.path,
            cursorOffset = cursor.offset,
            onCursorLocated = { x, top, bottom ->
                cursorX = x
                cursorTop = top
                cursorBottom = bottom
            },
        )

        val rootBox = layoutCtx.measureSequence(sequence, baseFontSize, emptyList())
        val scrollX = if (cursorX > size.width - 14f) {
            (size.width - 18f) - cursorX
        } else if (rootBox.width < size.width) {
            0f
        } else {
            0f
        }
        val offsetY = ((size.height - rootBox.height) * 0.5f).coerceAtLeast(1f)

        translate(left = 4f + scrollX, top = offsetY) {
            layoutCtx.drawSequence(
                scope = this,
                sequence = sequence,
                fontSize = baseFontSize,
                originX = 0f,
                baselineY = rootBox.baseline,
                currentPath = emptyList(),
            )
            // Draw blinking cursor at structural cursor location
            val cursorColor = ink.copy(alpha = cursorAlpha)
            if (insertMode) {
                drawRect(
                    color = cursorColor.copy(alpha = cursorAlpha * 0.5f),
                    topLeft = Offset(cursorX, cursorTop),
                    size = Size((basePx * 0.48f).coerceAtLeast(5f), (cursorBottom - cursorTop).coerceAtLeast(8f)),
                )
            } else {
                drawLine(
                    color = cursorColor,
                    start = Offset(cursorX, cursorTop),
                    end = Offset(cursorX, cursorBottom),
                    strokeWidth = 2.0f,
                )
            }
        }
    }
}

private class RenderContext(
    private val measurer: TextMeasurer,
    private val ink: Color,
    private val cursorPath: List<CursorPathStep>,
    private val cursorOffset: Int,
    private val onCursorLocated: (x: Float, top: Float, bottom: Float) -> Unit,
) {
    private fun style(fontSize: TextUnit, bold: Boolean = false) = TextStyle(
        color = ink,
        fontSize = fontSize,
        fontFamily = FontFamily.Monospace,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
    )

    private fun placeholderSize(fontSize: TextUnit): MathLayoutBox {
        val w = fontSize.value * 1.15f
        val h = fontSize.value * 1.45f
        return MathLayoutBox(w.coerceAtLeast(9f), h.coerceAtLeast(12f), h * 0.78f)
    }

    private fun childSize(fontSize: TextUnit): TextUnit = (fontSize.value * 0.72f).coerceAtLeast(8f).sp

    fun measureSequence(seq: MathSequence, fontSize: TextUnit, path: List<CursorPathStep>): MathLayoutBox {
        if (seq.isEmpty) return placeholderSize(fontSize)
        var totalW = 0f
        var maxAscent = fontSize.value * 1.0f
        var maxDescent = fontSize.value * 0.45f
        seq.items.forEachIndexed { idx, item ->
            val b = measureItem(item, fontSize, path + CursorPathStep(idx, 0))
            totalW += b.width + 1.5f
            maxAscent = maxOf(maxAscent, b.baseline)
            maxDescent = maxOf(maxDescent, b.height - b.baseline)
        }
        return MathLayoutBox(totalW.coerceAtLeast(8f), maxAscent + maxDescent, maxAscent)
    }

    private fun measureItem(item: MathItem, fontSize: TextUnit, dummyPath: List<CursorPathStep>): MathLayoutBox =
        when (item) {
            is MathItem.SymbolItem -> {
                val measured = measurer.measure(item.text, style(fontSize))
                val w = measured.size.width.toFloat().coerceAtLeast(4f)
                val h = measured.size.height.toFloat().coerceAtLeast(fontSize.value * 1.3f)
                MathLayoutBox(w, h, h * 0.76f)
            }
            is MathItem.FractionItem -> {
                val sub = childSize(fontSize)
                val numB = measureSequence(item.numerator, sub, emptyList())
                val denB = measureSequence(item.denominator, sub, emptyList())
                val w = maxOf(numB.width, denB.width) + 8f
                val h = numB.height + 5f + denB.height
                MathLayoutBox(w, h, numB.height + 2.5f + fontSize.value * 0.25f)
            }
            is MathItem.MixedFractionItem -> {
                val sub = childSize(fontSize)
                val wholeB = measureSequence(item.whole, fontSize, emptyList())
                val numB = measureSequence(item.numerator, sub, emptyList())
                val denB = measureSequence(item.denominator, sub, emptyList())
                val fracW = maxOf(numB.width, denB.width) + 6f
                val h = maxOf(wholeB.height, numB.height + 5f + denB.height)
                MathLayoutBox(wholeB.width + 3f + fracW, h, h * 0.56f)
            }
            is MathItem.SqrtItem -> {
                val inner = measureSequence(item.radicand, fontSize, emptyList())
                MathLayoutBox(inner.width + 13f, inner.height + 5f, inner.baseline + 4f)
            }
            is MathItem.NthRootItem -> {
                val sub = childSize(fontSize)
                val idxB = measureSequence(item.index, sub, emptyList())
                val radB = measureSequence(item.radicand, fontSize, emptyList())
                MathLayoutBox(idxB.width + radB.width + 12f, maxOf(radB.height + 5f, idxB.height + 6f), radB.baseline + 4f)
            }
            is MathItem.PowerItem -> {
                val sub = childSize(fontSize)
                val baseB = measureSequence(item.base, fontSize, emptyList())
                val expB = measureSequence(item.exponent, sub, emptyList())
                val h = baseB.height + expB.height * 0.55f
                MathLayoutBox(baseB.width + expB.width + 2f, h, baseB.baseline + expB.height * 0.45f)
            }
            is MathItem.LogBaseItem -> {
                val sub = childSize(fontSize)
                val lbl = measurer.measure("log", style(fontSize))
                val baseB = measureSequence(item.base, sub, emptyList())
                val argB = measureSequence(item.argument, fontSize, emptyList())
                val h = maxOf(lbl.size.height.toFloat(), argB.height) + baseB.height * 0.35f
                MathLayoutBox(lbl.size.width + baseB.width + argB.width + 8f, h, maxOf(lbl.size.height.toFloat(), argB.height) * 0.75f)
            }
            is MathItem.AbsItem -> {
                val inner = measureSequence(item.inner, fontSize, emptyList())
                MathLayoutBox(inner.width + 8f, inner.height, inner.baseline)
            }
            is MathItem.IntegralItem, is MathItem.SummationItem, is MathItem.ProductItem -> {
                val sub = childSize(fontSize)
                val body = measureSequence(item.slots[0], fontSize, emptyList())
                val lo = measureSequence(item.slots[1], sub, emptyList())
                val hi = measureSequence(item.slots[2], sub, emptyList())
                val symW = maxOf(lo.width, hi.width, fontSize.value * 1.4f) + 4f
                val h = hi.height + fontSize.value * 1.1f + lo.height
                MathLayoutBox(symW + body.width + 6f, h, hi.height + fontSize.value * 0.8f)
            }
            is MathItem.DerivativeItem -> {
                val sub = childSize(fontSize)
                val body = measureSequence(item.body, fontSize, emptyList())
                val atX = measureSequence(item.atX, sub, emptyList())
                MathLayoutBox(26f + body.width + atX.width + 10f, body.height + 6f, body.baseline + 3f)
            }
        }

    fun drawSequence(
        scope: DrawScope,
        sequence: MathSequence,
        fontSize: TextUnit,
        originX: Float,
        baselineY: Float,
        currentPath: List<CursorPathStep>,
    ) {
        val isCursorHere = currentPath == cursorPath
        if (sequence.isEmpty) {
            val pb = placeholderSize(fontSize)
            scope.drawRect(
                color = ink.copy(alpha = 0.55f),
                topLeft = Offset(originX + 1f, baselineY - pb.baseline + 1f),
                size = Size(pb.width - 2f, pb.height - 2f),
                style = Stroke(width = 1.1f),
            )
            if (isCursorHere) {
                onCursorLocated(originX + pb.width * 0.5f, baselineY - pb.baseline + 2f, baselineY - pb.baseline + pb.height - 2f)
            }
            return
        }

        var x = originX
        val ascent = fontSize.value * 1.0f
        val descent = fontSize.value * 0.45f
        sequence.items.forEachIndexed { idx, item ->
            if (isCursorHere && cursorOffset == idx) {
                onCursorLocated(x, baselineY - ascent, baselineY + descent)
            }
            val b = measureItem(item, fontSize, emptyList())
            drawItem(scope, item, fontSize, x, baselineY, currentPath, idx, b)
            x += b.width + 1.5f
        }
        if (isCursorHere && cursorOffset >= sequence.items.size) {
            onCursorLocated(x, baselineY - ascent, baselineY + descent)
        }
    }

    private fun drawItem(
        scope: DrawScope,
        item: MathItem,
        fontSize: TextUnit,
        x: Float,
        baselineY: Float,
        parentPath: List<CursorPathStep>,
        itemIdx: Int,
        box: MathLayoutBox,
    ) {
        when (item) {
            is MathItem.SymbolItem -> {
                val measured = measurer.measure(item.text, style(fontSize))
                scope.drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(x, baselineY - box.baseline),
                )
            }
            is MathItem.FractionItem -> {
                val sub = childSize(fontSize)
                val numB = measureSequence(item.numerator, sub, emptyList())
                val denB = measureSequence(item.denominator, sub, emptyList())
                val barY = baselineY - fontSize.value * 0.25f
                scope.drawLine(ink, Offset(x + 2f, barY), Offset(x + box.width - 2f, barY), strokeWidth = 1.6f)
                drawSequence(scope, item.numerator, sub, x + (box.width - numB.width) / 2f, barY - 2f - (numB.height - numB.baseline), parentPath + CursorPathStep(itemIdx, 0))
                drawSequence(scope, item.denominator, sub, x + (box.width - denB.width) / 2f, barY + 3f + denB.baseline, parentPath + CursorPathStep(itemIdx, 1))
            }
            is MathItem.MixedFractionItem -> {
                val sub = childSize(fontSize)
                val wholeB = measureSequence(item.whole, fontSize, emptyList())
                val numB = measureSequence(item.numerator, sub, emptyList())
                val denB = measureSequence(item.denominator, sub, emptyList())
                drawSequence(scope, item.whole, fontSize, x, baselineY, parentPath + CursorPathStep(itemIdx, 0))
                val fx = x + wholeB.width + 3f
                val fracW = box.width - wholeB.width - 3f
                val barY = baselineY - fontSize.value * 0.25f
                scope.drawLine(ink, Offset(fx + 1f, barY), Offset(fx + fracW - 1f, barY), strokeWidth = 1.6f)
                drawSequence(scope, item.numerator, sub, fx + (fracW - numB.width) / 2f, barY - 2f - (numB.height - numB.baseline), parentPath + CursorPathStep(itemIdx, 1))
                drawSequence(scope, item.denominator, sub, fx + (fracW - denB.width) / 2f, barY + 3f + denB.baseline, parentPath + CursorPathStep(itemIdx, 2))
            }
            is MathItem.SqrtItem -> {
                val topY = baselineY - box.baseline + 1.5f
                val bottomY = baselineY + (box.height - box.baseline) - 1f
                val path = Path().apply {
                    moveTo(x + 1f, baselineY - 2f)
                    lineTo(x + 4f, bottomY)
                    lineTo(x + 9f, topY)
                    lineTo(x + box.width - 1f, topY)
                }
                scope.drawPath(path, color = ink, style = Stroke(width = 1.6f))
                drawSequence(scope, item.radicand, fontSize, x + 11f, baselineY, parentPath + CursorPathStep(itemIdx, 0))
            }
            is MathItem.NthRootItem -> {
                val sub = childSize(fontSize)
                val idxB = measureSequence(item.index, sub, emptyList())
                drawSequence(scope, item.index, sub, x, baselineY - box.baseline * 0.45f, parentPath + CursorPathStep(itemIdx, 0))
                val rx = x + idxB.width
                val topY = baselineY - box.baseline + 1.5f
                val bottomY = baselineY + (box.height - box.baseline) - 1f
                val path = Path().apply {
                    moveTo(rx + 1f, baselineY - 2f)
                    lineTo(rx + 4f, bottomY)
                    lineTo(rx + 9f, topY)
                    lineTo(x + box.width - 1f, topY)
                }
                scope.drawPath(path, color = ink, style = Stroke(width = 1.6f))
                drawSequence(scope, item.radicand, fontSize, rx + 11f, baselineY, parentPath + CursorPathStep(itemIdx, 1))
            }
            is MathItem.PowerItem -> {
                val sub = childSize(fontSize)
                val baseB = measureSequence(item.base, fontSize, emptyList())
                drawSequence(scope, item.base, fontSize, x, baselineY, parentPath + CursorPathStep(itemIdx, 0))
                val expBaseline = baselineY - baseB.baseline * 0.55f
                drawSequence(scope, item.exponent, sub, x + baseB.width + 1f, expBaseline, parentPath + CursorPathStep(itemIdx, 1))
            }
            is MathItem.LogBaseItem -> {
                val sub = childSize(fontSize)
                val lbl = measurer.measure("log", style(fontSize))
                scope.drawText(lbl, topLeft = Offset(x, baselineY - lbl.size.height * 0.78f))
                val bx = x + lbl.size.width + 1f
                val baseB = measureSequence(item.base, sub, emptyList())
                drawSequence(scope, item.base, sub, bx, baselineY + baseB.height * 0.35f, parentPath + CursorPathStep(itemIdx, 0))
                val ax = bx + baseB.width + 3f
                drawSequence(scope, item.argument, fontSize, ax, baselineY, parentPath + CursorPathStep(itemIdx, 1))
            }
            is MathItem.AbsItem -> {
                val topY = baselineY - box.baseline + 1f
                val botY = baselineY + (box.height - box.baseline) - 1f
                scope.drawLine(ink, Offset(x + 2f, topY), Offset(x + 2f, botY), 1.5f)
                scope.drawLine(ink, Offset(x + box.width - 2f, topY), Offset(x + box.width - 2f, botY), 1.5f)
                drawSequence(scope, item.inner, fontSize, x + 4f, baselineY, parentPath + CursorPathStep(itemIdx, 0))
            }
            is MathItem.IntegralItem, is MathItem.SummationItem, is MathItem.ProductItem -> {
                val sub = childSize(fontSize)
                val glyph = when (item) {
                    is MathItem.IntegralItem -> "∫"
                    is MathItem.SummationItem -> "Σ"
                    else -> "Π"
                }
                val loB = measureSequence(item.slots[1], sub, emptyList())
                val hiB = measureSequence(item.slots[2], sub, emptyList())
                val symW = maxOf(loB.width, hiB.width, fontSize.value * 1.4f) + 4f
                val glyphRes = measurer.measure(glyph, style((fontSize.value * 1.25f).sp, bold = true))
                scope.drawText(glyphRes, topLeft = Offset(x + (symW - glyphRes.size.width) / 2f, baselineY - glyphRes.size.height * 0.65f))
                drawSequence(scope, item.slots[2], sub, x + (symW - hiB.width) / 2f, baselineY - fontSize.value * 0.85f, parentPath + CursorPathStep(itemIdx, 2))
                drawSequence(scope, item.slots[1], sub, x + (symW - loB.width) / 2f, baselineY + loB.baseline + 3f, parentPath + CursorPathStep(itemIdx, 1))
                drawSequence(scope, item.slots[0], fontSize, x + symW + 2f, baselineY, parentPath + CursorPathStep(itemIdx, 0))
            }
            is MathItem.DerivativeItem -> {
                val sub = childSize(fontSize)
                val lbl = measurer.measure("d/dx", style(sub, bold = true))
                scope.drawText(lbl, topLeft = Offset(x, baselineY - lbl.size.height * 0.65f))
                val bx = x + 26f
                drawSequence(scope, item.body, fontSize, bx, baselineY, parentPath + CursorPathStep(itemIdx, 0))
                val bodyB = measureSequence(item.body, fontSize, emptyList())
                val ax = bx + bodyB.width + 4f
                val eqRes = measurer.measure("|", style(fontSize))
                scope.drawText(eqRes, topLeft = Offset(ax, baselineY - eqRes.size.height * 0.72f))
                drawSequence(scope, item.atX, sub, ax + 5f, baselineY + 2f, parentPath + CursorPathStep(itemIdx, 1))
            }
        }
    }
}
