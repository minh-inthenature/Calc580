package com.calc580.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calc580.app.ui.calculator.CalculatorGeometry
import com.calc580.app.ui.theme.Calc580Colors
import com.calc580.calculator.keyboard.Fx580KeyboardLayout
import com.calc580.calculator.keyboard.KeyId
import com.calc580.core.settings.Language
import com.calc580.core.state.CalculatorState
import com.calc580.core.state.ModifierState
import com.calc580.modes.CalculatorMode

/**
 * Full responsive physical calculator chassis anchored to 165.5 x 77.0 mm proportions.
 * No unrelated app bars, FABs, or dashboard chrome compete with the calculator body.
 * Long-pressing the Calc580 header opens the optional auxiliary settings sheet.
 */
@Composable
fun CalculatorChassis(
    state: CalculatorState,
    onKeyPressed: (KeyId) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBaseN = state.mode == CalculatorMode.BASE_N
    val isVietnamese = state.settings.language == Language.VI

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Calc580Colors.Backdrop),
        contentAlignment = Alignment.Center,
    ) {
        val g = CalculatorGeometry.compute(
            availableWidthDp = maxWidth.value,
            availableHeightDp = maxHeight.value,
            enlargedKeypad = state.settings.enlargedKeypad,
        )

        Box(
            modifier = Modifier
                .width(g.bodyWidthDp.dp)
                .height(g.bodyHeightDp.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Calc580Colors.ChassisTop, Calc580Colors.ChassisBottom),
                    ),
                )
                .border(1.8.dp, Calc580Colors.ChassisEdge, RoundedCornerShape(22.dp)),
        ) {
            // Subtle matte texture lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 10.dp.toPx()
                var y = 0f
                while (y < size.height) {
                    drawLine(
                        color = Calc580Colors.CarbonWeave.copy(alpha = 0.25f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.8f,
                    )
                    y += step
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = g.horizontalPaddingDp.dp, vertical = g.verticalPaddingDp.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                HeaderRow(
                    height = g.headerHeightDp.dp,
                    onLongPressSettings = onOpenSettings,
                )

                LcdDisplay(
                    state = state,
                    expressionFontSize = g.lcdExprSp.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(g.lcdHeightDp.dp),
                )

                Spacer(modifier = Modifier.height(g.sectionGapDp.dp))

                // Top control cluster + central elliptical silver D-pad
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(g.rowGapDp.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val shiftSpec = Fx580KeyboardLayout.topControlRow1[0]
                            val alphaSpec = Fx580KeyboardLayout.topControlRow1[1]
                            CalculatorKey(
                                spec = shiftSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isActiveModifier = state.modifier == ModifierState.SHIFT,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(shiftSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                            CalculatorKey(
                                spec = alphaSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isActiveModifier = state.modifier == ModifierState.ALPHA,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(alphaSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val optnSpec = Fx580KeyboardLayout.topControlRow2[0]
                            val calcSpec = Fx580KeyboardLayout.topControlRow2[1]
                            CalculatorKey(
                                spec = optnSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(optnSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                            CalculatorKey(
                                spec = calcSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(calcSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    DirectionalPad(
                        onDirection = onKeyPressed,
                        modifier = Modifier
                            .width(g.dpadWidthDp.dp)
                            .height(g.dpadHeightDp.dp),
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(g.rowGapDp.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val menuSpec = Fx580KeyboardLayout.topControlRow1[2]
                            val onSpec = Fx580KeyboardLayout.topControlRow1[3]
                            CalculatorKey(
                                spec = menuSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(menuSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                            CalculatorKey(
                                spec = onSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(onSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val intSpec = Fx580KeyboardLayout.topControlRow2[2]
                            val varXSpec = Fx580KeyboardLayout.topControlRow2[3]
                            CalculatorKey(
                                spec = intSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = g.controlLabelSp.sp,
                                legendSize = g.legendSp.sp,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(intSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                            CalculatorKey(
                                spec = varXSpec,
                                keyHeight = g.controlKeyHeightDp.dp,
                                legendHeight = g.legendHeightDp.dp,
                                labelSize = (g.controlLabelSp + 1.5f).sp,
                                legendSize = g.legendSp.sp,
                                isVietnamese = isVietnamese,
                                onClick = { onKeyPressed(varXSpec.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(g.sectionGapDp.dp))

                // 3×6 Scientific key grid (#222327)
                Column(verticalArrangement = Arrangement.spacedBy(g.rowGapDp.dp)) {
                    Fx580KeyboardLayout.scientificGrid.forEach { rowSpecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            rowSpecs.forEach { spec ->
                                CalculatorKey(
                                    spec = spec,
                                    keyHeight = g.sciKeyHeightDp.dp,
                                    legendHeight = g.legendHeightDp.dp,
                                    labelSize = g.sciLabelSp.sp,
                                    legendSize = g.legendSp.sp,
                                    isBaseNMode = isBaseN,
                                    isVietnamese = isVietnamese,
                                    onClick = { onKeyPressed(spec.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(g.sectionGapDp.dp))

                // 4×5 Numeric (#F1F0EC ivory raised) & DEL/AC (#315DB4 blue) grid
                Column(verticalArrangement = Arrangement.spacedBy(g.rowGapDp.dp)) {
                    Fx580KeyboardLayout.numericGrid.forEach { rowSpecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            rowSpecs.forEach { spec ->
                                val labelSp = if (spec.primaryLabel.length > 2) {
                                    (g.numLabelSp * 0.72f).sp
                                } else {
                                    g.numLabelSp.sp
                                }
                                CalculatorKey(
                                    spec = spec,
                                    keyHeight = g.numKeyHeightDp.dp,
                                    legendHeight = g.legendHeightDp.dp,
                                    labelSize = labelSp,
                                    legendSize = g.legendSp.sp,
                                    isVietnamese = isVietnamese,
                                    onClick = { onKeyPressed(spec.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeaderRow(
    height: Dp,
    onLongPressSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = "Calc580 header, long press for settings" }
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPressSettings,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "Calc580",
                color = Calc580Colors.TextLight,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.1.sp,
            )
            Text(
                text = "CLASS-SIM  •  NATURAL-V.P.A.M.",
                color = Calc580Colors.TextMuted,
                fontSize = 7.2.sp,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 0.5.sp,
            )
        }

        // Decorative solar cell panel matching reference silhouette
        Box(
            modifier = Modifier
                .width(78.dp)
                .height((height * 0.54f).coerceIn(18.dp, 26.dp))
                .clip(RoundedCornerShape(3.dp))
                .border(1.dp, Calc580Colors.ChassisEdge, RoundedCornerShape(3.dp)),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(Calc580Colors.SolarPanelBase)
                val cells = 4
                val cellW = size.width / cells
                for (i in 0 until cells) {
                    drawLine(
                        color = Color(0xFF5A403A),
                        start = Offset(i * cellW, 0f),
                        end = Offset(i * cellW, size.height),
                        strokeWidth = 1.2f,
                    )
                }
            }
        }
    }
}
