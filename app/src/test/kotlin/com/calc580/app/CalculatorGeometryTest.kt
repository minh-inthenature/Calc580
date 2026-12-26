package com.calc580.app

import com.calc580.app.ui.calculator.CalculatorGeometry
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorGeometryTest {

    private val viewports = listOf(
        320f to 640f,
        360f to 800f,
        393f to 873f,
        412f to 915f,
        480f to 960f,
        800f to 1280f, // tablet portrait
        915f to 412f,  // landscape
    )

    @Test
    fun standardGeometryFitsAllTargetViewportsWithoutOverflow() {
        viewports.forEach { (w, h) ->
            val g = CalculatorGeometry.compute(w, h, enlargedKeypad = false)
            assertTrue(
                "Overflow width at ${w}x$h: ${g.bodyWidthDp} > $w",
                g.bodyWidthDp <= w,
            )
            assertTrue(
                "Overflow height at ${w}x$h: ${g.estimatedContentHeightDp} > ${g.bodyHeightDp}",
                g.estimatedContentHeightDp <= g.bodyHeightDp + 1f,
            )
            assertTrue(
                "Tiny key height at ${w}x$h: ${g.numKeyHeightDp}",
                g.numKeyHeightDp >= 18f,
            )
        }
    }

    @Test
    fun enlargedKeypadModeFitsAllTargetViewportsWithoutOverflow() {
        viewports.forEach { (w, h) ->
            val g = CalculatorGeometry.compute(w, h, enlargedKeypad = true)
            assertTrue(
                "Enlarged overflow at ${w}x$h: ${g.estimatedContentHeightDp} > ${g.bodyHeightDp}",
                g.estimatedContentHeightDp <= g.bodyHeightDp + 1f,
            )
        }
    }
}
