package com.calc580.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.calc580.app.ui.theme.Calc580Colors
import com.calc580.calculator.keyboard.KeyCategory
import com.calc580.calculator.keyboard.KeyId
import com.calc580.calculator.keyboard.KeySpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tactile calculator keycap with physical bevel, depression animation,
 * accessibility semantics, and long-press auto-repeat for DEL.
 */
@Composable
fun CalculatorKey(
    spec: KeySpec,
    keyHeight: Dp,
    legendHeight: Dp,
    labelSize: TextUnit,
    legendSize: TextUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBaseNMode: Boolean = false,
    isActiveModifier: Boolean = false,
    isVietnamese: Boolean = true,
    enableLongPressRepeat: Boolean = (spec.id == KeyId.DEL),
) {
    var pressed by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val pressOffset by animateFloatAsState(
        targetValue = if (pressed) 2.2f else 0f,
        animationSpec = tween(durationMillis = 45),
        label = "key_depress",
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 45),
        label = "key_scale",
    )

    val isRoundControl = spec.category == KeyCategory.MODIFIER_SHIFT ||
        spec.category == KeyCategory.MODIFIER_ALPHA ||
        spec.category == KeyCategory.CONTROL

    val cornerRadius = if (isRoundControl) 13.dp else 5.5.dp
    val shape = RoundedCornerShape(cornerRadius)

    val isNumericIvory = spec.category == KeyCategory.NUMERIC ||
        spec.category == KeyCategory.OPERATOR ||
        spec.category == KeyCategory.EQUALS

    val (topColor, bottomColor, textColor, borderColor, lipColor) = when {
        spec.id == KeyId.DEL || spec.id == KeyId.AC -> KeyPalette(
            Calc580Colors.KeyBlueHighlight,
            Calc580Colors.KeyBlue,
            Calc580Colors.TextLight,
            Calc580Colors.KeyBlueEdge,
            Color(0xFF162E5E),
        )
        spec.category == KeyCategory.MODIFIER_SHIFT -> KeyPalette(
            if (isActiveModifier) Calc580Colors.ShiftLegend else Calc580Colors.KeyControl,
            if (isActiveModifier) Color(0xFFB5A252) else Calc580Colors.KeyControlDark,
            if (isActiveModifier) Calc580Colors.TextDark else Color(0xFF2B240E),
            Color(0xFF47484C),
            Color(0xFF2C2D30),
        )
        spec.category == KeyCategory.MODIFIER_ALPHA -> KeyPalette(
            if (isActiveModifier) Calc580Colors.AlphaLegend else Calc580Colors.KeyControl,
            if (isActiveModifier) Color(0xFFAB5975) else Calc580Colors.KeyControlDark,
            if (isActiveModifier) Calc580Colors.TextLight else Color(0xFF4F1D30),
            Color(0xFF47484C),
            Color(0xFF2C2D30),
        )
        spec.category == KeyCategory.CONTROL -> KeyPalette(
            Calc580Colors.DpadHighlight,
            Calc580Colors.KeyControl,
            Calc580Colors.TextDark,
            Color(0xFF4D4F54),
            Color(0xFF2E3034),
        )
        isNumericIvory -> KeyPalette(
            Calc580Colors.KeyNumericHighlight,
            Calc580Colors.KeyNumeric,
            Calc580Colors.TextDark,
            Calc580Colors.KeyNumericEdge,
            Color(0xFF6B6A64),
        )
        else -> KeyPalette(
            Calc580Colors.KeyScientificHighlight,
            Calc580Colors.KeyScientific,
            Calc580Colors.TextLight,
            Calc580Colors.KeyScientificEdge,
            Color(0xFF0A0B0D),
        )
    }

    val a11yLabel = spec.accessibilityDescription(isVietnamese)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Above-key SHIFT / ALPHA / Base-N legend strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(legendHeight)
                .padding(horizontal = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = spec.shiftLabel.orEmpty(),
                color = Calc580Colors.ShiftLegend,
                fontSize = legendSize,
                fontWeight = FontWeight.SemiBold,
                lineHeight = legendSize,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
            val rightLegend = if (isBaseNMode && spec.baseNLabel != null) {
                spec.baseNLabel
            } else {
                spec.alphaLabel
            }
            val rightColor = if (isBaseNMode && spec.baseNLabel != null) {
                Calc580Colors.BaseNLegend
            } else {
                Calc580Colors.AlphaLegend
            }
            Text(
                text = rightLegend.orEmpty(),
                color = rightColor,
                fontSize = legendSize,
                fontWeight = FontWeight.SemiBold,
                lineHeight = legendSize,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }

        // Physical keycap socket + slightly raised face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(keyHeight)
                .clip(shape)
                .background(lipColor)
                .padding(bottom = if (isNumericIvory) 2.dp else 1.5.dp)
                .graphicsLayer {
                    translationY = pressOffset
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(width = 0.8.dp, color = borderColor, shape = shape)
                .semantics {
                    contentDescription = a11yLabel
                    if (spec.enabled) {
                        onClick(label = a11yLabel) {
                            onClick()
                            true
                        }
                    }
                }
                .testTag("key_${spec.id.name}")
                .pointerInput(spec.id, enableLongPressRepeat, spec.enabled) {
                    if (!spec.enabled) return@pointerInput
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            var repeatJob: kotlinx.coroutines.Job? = null
                            if (enableLongPressRepeat) {
                                onClick()
                                repeatJob = coroutineScope.launch {
                                    delay(380L)
                                    while (true) {
                                        onClick()
                                        delay(75L)
                                    }
                                }
                                tryAwaitRelease()
                                repeatJob.cancel()
                            } else {
                                val released = tryAwaitRelease()
                                if (released) onClick()
                            }
                            pressed = false
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = spec.primaryLabel,
                color = textColor,
                fontSize = labelSize,
                fontWeight = if (isNumericIvory) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

private data class KeyPalette(
    val top: Color,
    val bottom: Color,
    val text: Color,
    val border: Color,
    val lip: Color,
)
