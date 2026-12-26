package com.calc580.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.calc580.app.ui.calculator.CalculatorScreenContent
import com.calc580.app.ui.theme.Calc580Theme
import com.calc580.calculator.navigation.CalculatorReducer
import com.calc580.core.state.CalculatorAction
import com.calc580.core.state.CalculatorState
import com.calc580.core.state.ScreenOverlay
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CalculatorScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun keypadShiftAndMenuRespondToClicks() {
        var currentState by mutableStateOf(CalculatorState())
        composeRule.setContent {
            Calc580Theme {
                CalculatorScreenContent(
                    state = currentState,
                    onKeyPressed = { key ->
                        currentState = CalculatorReducer.reduce(currentState, CalculatorAction.KeyPressed(key))
                    },
                    onContrastChanged = {},
                    onHapticsChanged = {},
                    onLanguageChanged = {},
                )
            }
        }

        composeRule.onNodeWithTag("lcd_display").assertIsDisplayed()
        composeRule.onNodeWithTag("key_SHIFT").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("ind_S").assertIsDisplayed()
        composeRule.onNodeWithTag("key_MENU").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(currentState.overlay is ScreenOverlay.SetupMenu)
        composeRule.onNodeWithTag("key_AC").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("key_MENU").performClick()
        composeRule.waitForIdle()
        assertTrue(currentState.overlay is ScreenOverlay.ModeMenu)
        composeRule.onNodeWithTag("lcd_menu_title").assertIsDisplayed()
    }
}
