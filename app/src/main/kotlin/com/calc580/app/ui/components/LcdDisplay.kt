package com.calc580.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calc580.app.ui.theme.Calc580Colors
import com.calc580.core.settings.Language
import com.calc580.core.state.CalculatorState
import com.calc580.core.state.ScreenOverlay
import com.calc580.core.state.SetupItem
import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeIconType

/**
 * ClassWiz-inspired high-resolution monochrome LCD simulator (logical 192 x 63 proportion).
 */
@Composable
fun LcdDisplay(
    state: CalculatorState,
    expressionFontSize: TextUnit = 19.sp,
    modifier: Modifier = Modifier,
) {
    val contrast = state.settings.normalizedContrast
    val ink = Calc580Colors.LcdInkBase.copy(alpha = contrast)
    val inkMuted = Calc580Colors.LcdInkBase.copy(alpha = contrast * 0.58f)
    val isPowerOff = state.overlay is ScreenOverlay.PowerOff

    val infiniteTransition = rememberInfiniteTransition(label = "cursor")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cursor_alpha",
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Calc580Colors.BezelInner)
            .border(1.5.dp, Calc580Colors.BezelOuter, RoundedCornerShape(8.dp))
            .padding(5.dp)
            .testTag("lcd_display"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(4.dp))
                .background(if (isPowerOff) Calc580Colors.LcdBackgroundOff else Calc580Colors.LcdBackground)
                .border(1.dp, Color(0xFF7D8578), RoundedCornerShape(4.dp)),
        ) {
            // Subtle dot-matrix grid overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 6.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(
                        color = Calc580Colors.LcdGridLine,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 0.5f,
                    )
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = Calc580Colors.LcdGridLine,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 0.5f,
                    )
                    y += step
                }
            }

            if (isPowerOff) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Calc580  OFF",
                        color = Calc580Colors.LcdInkBase.copy(alpha = 0.22f),
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                ) {
                    StatusIndicatorBar(state = state, ink = ink, inkMuted = inkMuted)
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(ink.copy(alpha = 0.25f)),
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (val overlay = state.overlay) {
                            ScreenOverlay.None -> ExpressionViewportRenderer(
                                state = state,
                                ink = ink,
                                inkMuted = inkMuted,
                                cursorAlpha = cursorAlpha,
                                expressionFontSize = expressionFontSize,
                            )
                            is ScreenOverlay.ModeMenu -> ModeMenuViewport(
                                selectedIndex = overlay.selectedIndex,
                                language = state.settings.language,
                                ink = ink,
                            )
                            is ScreenOverlay.SetupMenu -> SetupMenuViewport(
                                state = state,
                                menu = overlay,
                                ink = ink,
                            )
                            is ScreenOverlay.OptnMenu -> OptnMenuViewport(
                                state = state,
                                menu = overlay,
                                ink = ink,
                            )
                            is ScreenOverlay.SelectionList -> SelectionListViewport(
                                list = overlay,
                                language = state.settings.language,
                                ink = ink,
                            )
                            is ScreenOverlay.DataEntryGrid -> DataEntryGridViewport(
                                grid = overlay,
                                language = state.settings.language,
                                ink = ink,
                            )
                            is ScreenOverlay.ErrorDialog -> ErrorViewport(
                                error = overlay.error,
                                language = state.settings.language,
                                ink = ink,
                            )
                            ScreenOverlay.PowerOff -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusIndicatorBar(
    state: CalculatorState,
    ink: Color,
    inkMuted: Color,
) {
    val ind = state.indicators
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IndicatorChip("S", active = ind.shift, ink = ink, inverted = true, testTag = "ind_S")
        IndicatorChip("A", active = ind.alpha, ink = ink, inverted = true, testTag = "ind_A")
        IndicatorChip("M", active = ind.memoryM, ink = ink, testTag = "ind_M")
        if (ind.sto) IndicatorChip("STO", active = true, ink = ink, inverted = true, testTag = "ind_STO")
        if (ind.rcl) IndicatorChip("RCL", active = true, ink = ink, inverted = true, testTag = "ind_RCL")
        IndicatorChip(ind.angleUnit.indicator, active = true, ink = ink, inverted = true, testTag = "ind_ANGLE")
        val fmtBadge = ind.numberFormatBadge
        if (fmtBadge != null) {
            IndicatorChip(fmtBadge, active = true, ink = ink, testTag = "ind_FMT")
        }
        if (ind.mathIo) {
            Text("Math", color = ink, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
        if (ind.complexI) {
            Text("i", color = ink, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        }
        if (ind.insertMode) {
            IndicatorChip("INS", active = true, ink = ink, inverted = true)
        }

        Spacer(modifier = Modifier.weight(1f))

        if (ind.hasLeft) Text("◀", color = ink, fontSize = 8.sp)
        if (ind.hasRight) Text("▶", color = ink, fontSize = 8.sp)
        if (ind.hasUp) Text("▲", color = ink, fontSize = 8.sp)
        if (ind.hasDown) Text("▼", color = ink, fontSize = 8.sp)

        Text(
            text = ind.modeBadge,
            color = inkMuted,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun IndicatorChip(
    label: String,
    active: Boolean,
    ink: Color,
    inverted: Boolean = false,
    testTag: String? = null,
) {
    val mod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    if (!active) {
        Text(
            text = label,
            color = ink.copy(alpha = 0.14f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = mod.padding(horizontal = 1.dp),
        )
        return
    }
    if (inverted) {
        Box(
            modifier = mod
                .background(ink, RoundedCornerShape(1.5.dp))
                .padding(horizontal = 2.5.dp, vertical = 0.5.dp),
        ) {
            Text(
                text = label,
                color = Calc580Colors.LcdBackground,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 8.5.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
    } else {
        Text(
            text = label,
            color = ink,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            modifier = mod,
        )
    }
}

/**
 * Dedicated rendering seam for expression & result display.
 * Phase 2 plugs structured 2D mathematical textbook rendering into this composable.
 */
@Composable
private fun ExpressionViewportRenderer(
    state: CalculatorState,
    ink: Color,
    inkMuted: Color,
    cursorAlpha: Float,
    expressionFontSize: TextUnit,
) {
    val editor = state.editor
    val lang = state.settings.language
    Column(modifier = Modifier.fillMaxSize()) {
        // Optional subtle previous expression line
        Text(
            text = state.historyPreview ?: state.mode.title(lang),
            color = inkMuted,
            fontSize = 9.5.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("lcd_mode_title"),
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Main editable expression area: 2D MathCanvasRenderer in MathI/* or linear text in LineI/*
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (state.settings.ioFormat.isMathInput && state.calcPrompt == null) {
                MathCanvasRenderer(
                    sequence = state.naturalEditor.root,
                    cursor = state.naturalEditor.cursor,
                    insertMode = state.naturalEditor.insertMode,
                    ink = ink,
                    cursorAlpha = cursorAlpha,
                    baseFontSize = expressionFontSize,
                    modifier = Modifier.testTag("lcd_expression"),
                )
            } else {
                val cursorChar = if (editor.insertMode) "▌" else "|"
                val textBody = state.calcPrompt?.let { "${it.currentVariable}? ${it.inputText}" } ?: state.naturalEditor.toPlainText()
                val annotated = buildAnnotatedString {
                    append(textBody)
                    withStyle(SpanStyle(color = ink.copy(alpha = cursorAlpha), fontWeight = FontWeight.Bold)) {
                        append(cursorChar)
                    }
                }
                Text(
                    text = annotated,
                    color = ink,
                    fontSize = expressionFontSize,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("lcd_expression"),
                )
            }
        }

        // Result line (exact/decimal) or status footer
        val footer = state.resultPreview ?: state.statusNotice ?: state.settings.text(
            en = "Ready",
            vi = "Sẵn sàng",
        )
        Text(
            text = footer,
            color = if (state.resultPreview != null) ink else inkMuted,
            fontSize = if (state.resultPreview != null) 14.5.sp else 9.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (state.resultPreview != null) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lcd_status"),
        )
    }
}

@Composable
private fun ModeMenuViewport(
    selectedIndex: Int,
    language: Language,
    ink: Color,
) {
    val selectedMode = CalculatorMode.fromGridIndex(selectedIndex)
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${selectedMode.shortcutCode}:${selectedMode.title(language)}",
                color = ink,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("lcd_menu_title"),
            )
            Text(
                text = "1-9/A-C",
                color = ink.copy(alpha = 0.55f),
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val mode = CalculatorMode.fromGridIndex(idx)
                        val isSelected = idx == selectedIndex
                        val bg = if (isSelected) ink else Color.Transparent
                        val fg = if (isSelected) Calc580Colors.LcdBackground else ink
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(2.dp))
                                .background(bg)
                                .border(
                                    width = if (isSelected) 0.dp else 0.5.dp,
                                    color = ink.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(2.dp),
                                )
                                .padding(horizontal = 3.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = mode.shortcutCode,
                                color = fg.copy(alpha = 0.78f),
                                fontSize = 7.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.TopStart),
                            )
                            ModeGlyphCanvas(
                                iconType = mode.descriptor.iconType,
                                color = fg,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.Center),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeGlyphCanvas(
    iconType: ModeIconType,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6f)
        when (iconType) {
            ModeIconType.CALCULATE -> {
                drawLine(color, Offset(w * 0.15f, h * 0.30f), Offset(w * 0.45f, h * 0.30f), 1.6f)
                drawLine(color, Offset(w * 0.30f, h * 0.15f), Offset(w * 0.30f, h * 0.45f), 1.6f)
                drawLine(color, Offset(w * 0.55f, h * 0.30f), Offset(w * 0.85f, h * 0.30f), 1.6f)
                drawLine(color, Offset(w * 0.18f, h * 0.62f), Offset(w * 0.42f, h * 0.86f), 1.6f)
                drawLine(color, Offset(w * 0.42f, h * 0.62f), Offset(w * 0.18f, h * 0.86f), 1.6f)
                drawLine(color, Offset(w * 0.55f, h * 0.68f), Offset(w * 0.85f, h * 0.68f), 1.6f)
                drawLine(color, Offset(w * 0.55f, h * 0.82f), Offset(w * 0.85f, h * 0.82f), 1.6f)
            }
            ModeIconType.COMPLEX -> {
                drawCircle(color, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.24f))
                drawRect(color, topLeft = Offset(w * 0.42f, h * 0.40f), size = Size(w * 0.16f, h * 0.44f))
            }
            ModeIconType.BASE_N -> {
                drawRect(color, topLeft = Offset(w * 0.16f, h * 0.20f), size = Size(w * 0.26f, h * 0.60f), style = stroke)
                drawLine(color, Offset(w * 0.62f, h * 0.20f), Offset(w * 0.62f, h * 0.80f), 1.8f)
                drawLine(color, Offset(w * 0.52f, h * 0.26f), Offset(w * 0.62f, h * 0.20f), 1.4f)
            }
            ModeIconType.MATRIX -> {
                drawLine(color, Offset(w * 0.22f, h * 0.16f), Offset(w * 0.12f, h * 0.16f), 1.6f)
                drawLine(color, Offset(w * 0.12f, h * 0.16f), Offset(w * 0.12f, h * 0.84f), 1.6f)
                drawLine(color, Offset(w * 0.12f, h * 0.84f), Offset(w * 0.22f, h * 0.84f), 1.6f)
                drawLine(color, Offset(w * 0.78f, h * 0.16f), Offset(w * 0.88f, h * 0.16f), 1.6f)
                drawLine(color, Offset(w * 0.88f, h * 0.16f), Offset(w * 0.88f, h * 0.84f), 1.6f)
                drawLine(color, Offset(w * 0.88f, h * 0.84f), Offset(w * 0.78f, h * 0.84f), 1.6f)
                drawCircle(color, w * 0.08f, Offset(w * 0.36f, h * 0.36f))
                drawCircle(color, w * 0.08f, Offset(w * 0.64f, h * 0.36f))
                drawCircle(color, w * 0.08f, Offset(w * 0.36f, h * 0.66f))
                drawCircle(color, w * 0.08f, Offset(w * 0.64f, h * 0.66f))
            }
            ModeIconType.VECTOR -> {
                drawLine(color, Offset(w * 0.15f, h * 0.78f), Offset(w * 0.82f, h * 0.22f), 1.8f)
                drawLine(color, Offset(w * 0.82f, h * 0.22f), Offset(w * 0.56f, h * 0.22f), 1.6f)
                drawLine(color, Offset(w * 0.82f, h * 0.22f), Offset(w * 0.82f, h * 0.48f), 1.6f)
            }
            ModeIconType.STATISTICS -> {
                drawRect(color, Offset(w * 0.12f, h * 0.54f), Size(w * 0.18f, h * 0.32f))
                drawRect(color, Offset(w * 0.41f, h * 0.20f), Size(w * 0.18f, h * 0.66f))
                drawRect(color, Offset(w * 0.70f, h * 0.38f), Size(w * 0.18f, h * 0.48f))
            }
            ModeIconType.DISTRIBUTION -> {
                val p = Path().apply {
                    moveTo(w * 0.08f, h * 0.82f)
                    cubicTo(w * 0.32f, h * 0.82f, w * 0.36f, h * 0.18f, w * 0.50f, h * 0.18f)
                    cubicTo(w * 0.64f, h * 0.18f, w * 0.68f, h * 0.82f, w * 0.92f, h * 0.82f)
                }
                drawPath(p, color = color, style = stroke)
                drawLine(color, Offset(w * 0.06f, h * 0.82f), Offset(w * 0.94f, h * 0.82f), 1.2f)
            }
            ModeIconType.TABLE -> {
                drawRect(color, Offset(w * 0.12f, h * 0.16f), Size(w * 0.76f, h * 0.68f), style = stroke)
                drawLine(color, Offset(w * 0.12f, h * 0.40f), Offset(w * 0.88f, h * 0.40f), 1.3f)
                drawLine(color, Offset(w * 0.12f, h * 0.62f), Offset(w * 0.88f, h * 0.62f), 1.3f)
                drawLine(color, Offset(w * 0.48f, h * 0.16f), Offset(w * 0.48f, h * 0.84f), 1.3f)
            }
            ModeIconType.EQUATION -> {
                drawLine(color, Offset(w * 0.12f, h * 0.32f), Offset(w * 0.40f, h * 0.68f), 1.7f)
                drawLine(color, Offset(w * 0.40f, h * 0.32f), Offset(w * 0.12f, h * 0.68f), 1.7f)
                drawLine(color, Offset(w * 0.52f, h * 0.42f), Offset(w * 0.88f, h * 0.42f), 1.6f)
                drawLine(color, Offset(w * 0.52f, h * 0.58f), Offset(w * 0.88f, h * 0.58f), 1.6f)
            }
            ModeIconType.INEQUALITY -> {
                val p = Path().apply {
                    moveTo(w * 0.25f, h * 0.22f)
                    lineTo(w * 0.75f, h * 0.48f)
                    lineTo(w * 0.25f, h * 0.72f)
                }
                drawPath(p, color = color, style = stroke)
                drawLine(color, Offset(w * 0.24f, h * 0.84f), Offset(w * 0.76f, h * 0.84f), 1.6f)
            }
            ModeIconType.VERIFY -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.54f)
                    lineTo(w * 0.40f, h * 0.78f)
                    lineTo(w * 0.84f, h * 0.24f)
                }
                drawPath(p, color = color, style = Stroke(width = 2.0f))
            }
            ModeIconType.RATIO -> {
                drawCircle(color, w * 0.08f, Offset(w * 0.36f, h * 0.34f))
                drawCircle(color, w * 0.08f, Offset(w * 0.36f, h * 0.66f))
                drawLine(color, Offset(w * 0.56f, h * 0.42f), Offset(w * 0.86f, h * 0.42f), 1.5f)
                drawLine(color, Offset(w * 0.56f, h * 0.58f), Offset(w * 0.86f, h * 0.58f), 1.5f)
            }
        }
    }
}

@Composable
private fun SetupMenuViewport(
    state: CalculatorState,
    menu: ScreenOverlay.SetupMenu,
    ink: Color,
) {
    val lang = state.settings.language
    val active = menu.activeSubMenu
    if (active != null) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = active.label(lang),
                color = ink,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.testTag("lcd_setup_sub_title"),
            )
            val options = setupOptionsFor(active, lang)
            options.forEachIndexed { idx, optionText ->
                Text(
                    text = "${idx + 1}: $optionText",
                    color = ink,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        val items = SetupItem.itemsOnPage(menu.page)
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            items.forEachIndexed { rowIdx, item ->
                val selected = rowIdx == menu.selectedRow
                val bg = if (selected) ink else Color.Transparent
                val fg = if (selected) Calc580Colors.LcdBackground else ink
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bg, RoundedCornerShape(2.dp))
                        .padding(horizontal = 3.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = "${item.indexLabel}: ${item.label(lang)}",
                        color = fg,
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun setupOptionsFor(item: SetupItem, lang: Language): List<String> =
    when (item) {
        SetupItem.INPUT_OUTPUT -> listOf("MathI/MathO", "MathI/DecimalO", "LineI/LineO", "LineI/DecimalO")
        SetupItem.ANGLE_UNIT -> if (lang == Language.VI) listOf("Độ (DEG)", "Radian (RAD)", "Grad (GRA)") else listOf("Degree", "Radian", "Gradian")
        SetupItem.NUMBER_FORMAT -> listOf("Fix", "Sci", "Norm 1", "Norm 2")
        SetupItem.ENGINEER_SYMBOL -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
        SetupItem.FRACTION_RESULT -> listOf("ab/c", "d/c")
        SetupItem.COMPLEX_FORMAT -> listOf("a+bi", "r∠θ")
        SetupItem.STAT_FREQUENCY -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
        SetupItem.DIGIT_SEPARATOR -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
        SetupItem.DECIMAL_MARK -> if (lang == Language.VI) listOf("Dấu chấm (.)", "Dấu phẩy (,)") else listOf("Dot (.)", "Comma (,)")
        SetupItem.EQUATION_COMPLEX -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
        SetupItem.LANGUAGE -> listOf("Tiếng Việt", "English")
        SetupItem.CONTRAST -> if (lang == Language.VI) listOf("Nhẹ", "Chuẩn", "Đậm") else listOf("Light", "Normal", "Dark")
        SetupItem.HAPTICS -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
        SetupItem.KEYPAD_SIZE -> if (lang == Language.VI) listOf("Tiêu chuẩn", "Phóng to") else listOf("Standard", "Enlarged")
        SetupItem.KEY_SOUND -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
        SetupItem.KEEP_AWAKE -> if (lang == Language.VI) listOf("Bật", "Tắt") else listOf("On", "Off")
    }

@Composable
private fun SelectionListViewport(
    list: ScreenOverlay.SelectionList,
    language: Language,
    ink: Color,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = list.title(language),
            color = ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.testTag("lcd_selection_title"),
        )
        list.items.forEachIndexed { rowIdx, item ->
            val selected = rowIdx == list.selectedRow
            val bg = if (selected) ink else Color.Transparent
            val fg = if (selected) Calc580Colors.LcdBackground else ink
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg, RoundedCornerShape(2.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "${item.indexLabel}: ${item.label(language)}",
                    color = fg,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DataEntryGridViewport(
    grid: ScreenOverlay.DataEntryGrid,
    language: Language,
    ink: Color,
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = grid.title(language),
            color = ink,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            grid.headers.forEach { header ->
                Text(
                    text = header,
                    color = ink,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        grid.rows.take(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                row.forEach { cell ->
                    Text(
                        text = cell,
                        color = ink.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun OptnMenuViewport(
    state: CalculatorState,
    menu: ScreenOverlay.OptnMenu,
    ink: Color,
) {
    val lang = state.settings.language
    val items = state.mode.descriptor.optnItems.drop(menu.page * 4).take(4)
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = "OPTN • ${state.mode.descriptor.shortBadge}",
            color = ink,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
        items.forEachIndexed { rowIdx, item ->
            val selected = rowIdx == menu.selectedRow
            val bg = if (selected) ink else Color.Transparent
            val fg = if (selected) Calc580Colors.LcdBackground else ink
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg, RoundedCornerShape(2.dp))
                    .padding(horizontal = 3.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "${item.indexLabel}: ${item.label(lang)}",
                    color = fg,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ErrorViewport(
    error: com.calc580.core.errors.CalculatorError,
    language: Language,
    ink: Color,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = error.title(language),
            color = ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            text = error.detail(language),
            color = ink.copy(alpha = 0.8f),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            text = if (error.supportsGoto) {
                "[AC] : Cancel   [◀][▶] : Goto"
            } else {
                "[AC] : Cancel"
            },
            color = ink,
            fontSize = 9.5.sp,
            fontFamily = FontFamily.Monospace,
        )
    }
}
