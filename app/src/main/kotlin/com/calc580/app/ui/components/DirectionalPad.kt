package com.calc580.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.calc580.app.ui.theme.Calc580Colors
import com.calc580.calculator.keyboard.KeyId
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Custom Canvas elliptical metallic silver (#B9B7B2) 4-way directional pad
 * with four independent touch sectors and hold-to-repeat navigation.
 */
@Composable
fun DirectionalPad(
    onDirection: (KeyId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pressedKey by remember { mutableStateOf<KeyId?>(null) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .semantics { contentDescription = "Directional navigation pad" }
            .testTag("key_DPAD")
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        val dx = (offset.x - size.width / 2f) / (size.width / 2f)
                        val dy = (offset.y - size.height / 2f) / (size.height / 2f)
                        val chosen = if (abs(dx) > abs(dy)) {
                            if (dx < 0) KeyId.LEFT else KeyId.RIGHT
                        } else {
                            if (dy < 0) KeyId.UP else KeyId.DOWN
                        }
                        pressedKey = chosen
                        onDirection(chosen)
                        val repeatJob = coroutineScope.launch {
                            delay(360L)
                            while (true) {
                                onDirection(chosen)
                                delay(90L)
                            }
                        }
                        tryAwaitRelease()
                        repeatJob.cancel()
                        pressedKey = null
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Outer dark recessed socket
            drawOval(
                color = Calc580Colors.BezelInner,
                topLeft = Offset(0f, h * 0.04f),
                size = Size(w, h * 0.96f),
            )

            // Main metallic silver (#B9B7B2) pad body
            val padBrush = Brush.verticalGradient(
                colors = listOf(
                    Calc580Colors.DpadHighlight,
                    Calc580Colors.DpadOuter,
                    Calc580Colors.DpadInner,
                ),
            )
            drawOval(
                brush = padBrush,
                topLeft = Offset(w * 0.04f, h * 0.04f),
                size = Size(w * 0.92f, h * 0.90f),
            )

            // Subtle sector depression highlight
            val sectorHighlight = Color(0x36000000)
            val sectorPath = Path()
            when (pressedKey) {
                KeyId.UP -> {
                    sectorPath.moveTo(cx, cy)
                    sectorPath.lineTo(w * 0.22f, h * 0.14f)
                    sectorPath.lineTo(w * 0.78f, h * 0.14f)
                    sectorPath.close()
                    drawPath(sectorPath, color = sectorHighlight)
                }
                KeyId.DOWN -> {
                    sectorPath.moveTo(cx, cy)
                    sectorPath.lineTo(w * 0.22f, h * 0.86f)
                    sectorPath.lineTo(w * 0.78f, h * 0.86f)
                    sectorPath.close()
                    drawPath(sectorPath, color = sectorHighlight)
                }
                KeyId.LEFT -> {
                    sectorPath.moveTo(cx, cy)
                    sectorPath.lineTo(w * 0.10f, h * 0.26f)
                    sectorPath.lineTo(w * 0.10f, h * 0.74f)
                    sectorPath.close()
                    drawPath(sectorPath, color = sectorHighlight)
                }
                KeyId.RIGHT -> {
                    sectorPath.moveTo(cx, cy)
                    sectorPath.lineTo(w * 0.90f, h * 0.26f)
                    sectorPath.lineTo(w * 0.90f, h * 0.74f)
                    sectorPath.close()
                    drawPath(sectorPath, color = sectorHighlight)
                }
                else -> Unit
            }

            // Inner metallic ring bevel
            drawOval(
                color = Calc580Colors.DpadBevel,
                topLeft = Offset(w * 0.04f, h * 0.04f),
                size = Size(w * 0.92f, h * 0.90f),
                style = Stroke(width = 2.0f),
            )
            drawRoundRect(
                color = Color(0x55222428),
                topLeft = Offset(cx - w * 0.15f, cy - h * 0.17f),
                size = Size(w * 0.30f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.15f, h * 0.17f),
                style = Stroke(width = 1.4f),
            )

            // Engraved directional arrows
            val arrowColor = Color(0xFF191A1C)
            val aw = w * 0.064f
            val ah = h * 0.092f

            // UP
            drawPath(
                Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(cx - aw, h * 0.14f + ah)
                    lineTo(cx + aw, h * 0.14f + ah)
                    close()
                },
                color = if (pressedKey == KeyId.UP) Calc580Colors.KeyBlue else arrowColor,
            )
            // DOWN
            drawPath(
                Path().apply {
                    moveTo(cx, h * 0.84f)
                    lineTo(cx - aw, h * 0.84f - ah)
                    lineTo(cx + aw, h * 0.84f - ah)
                    close()
                },
                color = if (pressedKey == KeyId.DOWN) Calc580Colors.KeyBlue else arrowColor,
            )
            // LEFT
            drawPath(
                Path().apply {
                    moveTo(w * 0.13f, cy - h * 0.01f)
                    lineTo(w * 0.13f + aw * 1.15f, cy - h * 0.01f - ah * 0.85f)
                    lineTo(w * 0.13f + aw * 1.15f, cy - h * 0.01f + ah * 0.85f)
                    close()
                },
                color = if (pressedKey == KeyId.LEFT) Calc580Colors.KeyBlue else arrowColor,
            )
            // RIGHT
            drawPath(
                Path().apply {
                    moveTo(w * 0.87f, cy - h * 0.01f)
                    lineTo(w * 0.87f - aw * 1.15f, cy - h * 0.01f - ah * 0.85f)
                    lineTo(w * 0.87f - aw * 1.15f, cy - h * 0.01f + ah * 0.85f)
                    close()
                },
                color = if (pressedKey == KeyId.RIGHT) Calc580Colors.KeyBlue else arrowColor,
            )
        }
    }
}
