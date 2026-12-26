package com.calc580.core.state

import com.calc580.calculator.keyboard.KeyId
import com.calc580.core.math.MathNumber
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.Language

sealed interface CalculatorAction {
    data class KeyPressed(val keyId: KeyId) : CalculatorAction
    data class SettingsUpdated(val settings: CalculatorSettings) : CalculatorAction
    data object DismissError : CalculatorAction
    data class SetContrast(val contrast: Float) : CalculatorAction
    data class SetHaptics(val enabled: Boolean) : CalculatorAction
    data class SetKeySound(val enabled: Boolean) : CalculatorAction
    data class SetKeepAwake(val enabled: Boolean) : CalculatorAction
    data class SetLanguage(val language: Language) : CalculatorAction
    data class SetEnlargedKeypad(val enabled: Boolean) : CalculatorAction
    data class EvaluationCompleted(val result: MathNumber, val formatted: String) : CalculatorAction
    data class EvaluationFailed(val error: com.calc580.core.errors.CalculatorError) : CalculatorAction
}
