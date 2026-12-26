package com.calc580.app.ui.calculator

/**
 * Centralized proportional layout calculator anchored to the physical reference dimensions:
 * Height = 165.5 mm, Width = 77.0 mm, Thickness = 13.8 mm (H/W ratio ≈ 2.14935).
 *
 * Pure Kotlin (unit-testable on the JVM without Android dependencies).
 */
data class CalculatorGeometrySpec(
    val bodyWidthDp: Float,
    val bodyHeightDp: Float,
    val horizontalPaddingDp: Float,
    val verticalPaddingDp: Float,
    val headerHeightDp: Float,
    val lcdHeightDp: Float,
    val controlKeyHeightDp: Float,
    val sciKeyHeightDp: Float,
    val numKeyHeightDp: Float,
    val legendHeightDp: Float,
    val dpadWidthDp: Float,
    val dpadHeightDp: Float,
    val rowGapDp: Float,
    val sectionGapDp: Float,
    val controlLabelSp: Float,
    val sciLabelSp: Float,
    val numLabelSp: Float,
    val legendSp: Float,
    val lcdExprSp: Float,
    val isLandscape: Boolean,
) {
    /**
     * Exact sum of vertical children inside the chassis padding, used by layout invariant tests.
     */
    val estimatedContentHeightDp: Float
        get() {
            val topClusterHeight = (legendHeightDp + controlKeyHeightDp) * 2f + rowGapDp
            val sciHeight = (legendHeightDp + sciKeyHeightDp) * 3f + rowGapDp * 2f
            val numHeight = (legendHeightDp + numKeyHeightDp) * 4f + rowGapDp * 3f
            return verticalPaddingDp * 2f +
                headerHeightDp +
                lcdHeightDp +
                maxOf(topClusterHeight, dpadHeightDp) +
                sciHeight +
                numHeight +
                sectionGapDp * 4f
        }
}

object CalculatorGeometry {
    const val REF_HEIGHT_MM = 165.5f
    const val REF_WIDTH_MM = 77.0f
    const val REF_THICKNESS_MM = 13.8f
    const val REF_ASPECT_RATIO = REF_HEIGHT_MM / REF_WIDTH_MM // ~2.14935f

    const val LCD_LOGICAL_WIDTH = 192
    const val LCD_LOGICAL_HEIGHT = 63

    fun compute(
        availableWidthDp: Float,
        availableHeightDp: Float,
        enlargedKeypad: Boolean = false,
    ): CalculatorGeometrySpec {
        val safeW = availableWidthDp.coerceAtLeast(280f)
        val safeH = availableHeightDp.coerceAtLeast(360f)
        val isLandscape = safeW > safeH

        val outerMarginX = if (isLandscape) 12f else 6f
        val outerMarginY = if (isLandscape) 6f else 4f
        val maxBodyW = (safeW - outerMarginX * 2f).coerceAtLeast(260f)
        val maxBodyH = (safeH - outerMarginY * 2f).coerceAtLeast(350f)

        // Preserve ~2.149 portrait ratio while allowing wider fill on compact/enlarged phones
        val targetWFromRatio = maxBodyH / REF_ASPECT_RATIO
        val bodyWidth = when {
            isLandscape -> minOf(maxBodyW * 0.56f, maxOf(targetWFromRatio * 1.15f, 300f), 460f)
            enlargedKeypad -> minOf(maxBodyW, 500f)
            else -> minOf(maxBodyW, maxOf(targetWFromRatio, minOf(maxBodyW, 380f)), 480f)
        }
        val bodyHeight = maxBodyH

        val padX = (bodyWidth * 0.036f).coerceIn(8f, 18f)
        val padY = (bodyHeight * 0.012f).coerceIn(4f, 14f)
        val innerH = (bodyHeight - padY * 2f).coerceAtLeast(320f)

        // Normalized vertical fractions summing to ~0.985 so nothing clips on any aspect ratio
        val headerH = innerH * 0.064f
        val lcdH = innerH * (if (enlargedKeypad) 0.165f else 0.185f)
        val sectionGap = innerH * 0.008f
        val rowGap = innerH * 0.0045f

        val legendH = (innerH * 0.0155f).coerceIn(7.5f, 13.5f)
        val remainingKeyBudget = (innerH - headerH - lcdH - sectionGap * 4f - rowGap * 6f - legendH * 9f)
            .coerceAtLeast(200f)

        // 2 control rows + 3 scientific rows + 4 numeric rows weighted proportionally
        val controlWeight = 0.88f
        val sciWeight = if (enlargedKeypad) 1.02f else 0.96f
        val numWeight = if (enlargedKeypad) 1.24f else 1.22f
        val totalWeight = 2f * controlWeight + 3f * sciWeight + 4f * numWeight

        val unit = remainingKeyBudget / totalWeight
        val controlKeyH = unit * controlWeight
        val sciKeyH = unit * sciWeight
        val numKeyH = unit * numWeight

        val topClusterH = (legendH + controlKeyH) * 2f + rowGap
        val dpadH = (topClusterH * 0.96f).coerceIn(44f, 92f)
        val dpadW = (dpadH * 1.18f).coerceAtMost((bodyWidth - padX * 2f) * 0.34f)

        val scaleFactor = (bodyWidth / 360f).coerceIn(0.82f, 1.30f)

        return CalculatorGeometrySpec(
            bodyWidthDp = bodyWidth,
            bodyHeightDp = bodyHeight,
            horizontalPaddingDp = padX,
            verticalPaddingDp = padY,
            headerHeightDp = headerH,
            lcdHeightDp = lcdH,
            controlKeyHeightDp = controlKeyH,
            sciKeyHeightDp = sciKeyH,
            numKeyHeightDp = numKeyH,
            legendHeightDp = legendH,
            dpadWidthDp = dpadW,
            dpadHeightDp = dpadH,
            rowGapDp = rowGap,
            sectionGapDp = sectionGap,
            controlLabelSp = (8.8f * scaleFactor).coerceIn(7.2f, 12f),
            sciLabelSp = (10.0f * scaleFactor).coerceIn(8.0f, 13.5f),
            numLabelSp = (15.5f * scaleFactor).coerceIn(12.0f, 21f),
            legendSp = (6.9f * scaleFactor).coerceIn(5.8f, 9.5f),
            lcdExprSp = (19.0f * scaleFactor).coerceIn(14.0f, 26f),
            isLandscape = isLandscape,
        )
    }
}
