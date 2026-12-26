package com.calc580.app.ui.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.calc580.app.data.SettingsRepository
import com.calc580.calculator.keyboard.KeyId
import com.calc580.calculator.navigation.CalculatorReducer
import com.calc580.core.settings.Language
import com.calc580.core.state.CalculatorAction
import com.calc580.core.state.CalculatorState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.applicationContext)

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    private var evalJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { savedSettings ->
                _state.update { current ->
                    CalculatorReducer.reduce(current, CalculatorAction.SettingsUpdated(savedSettings))
                }
            }
        }
    }

    fun onKeyPressed(keyId: KeyId) {
        // Cancel any ongoing background numerical evaluation on new key press (e.g., AC)
        evalJob?.cancel()
        val prev = _state.value
        val previousSettings = prev.settings
        val shouldEvalAsync = keyId == KeyId.EQUALS &&
            prev.overlay is com.calc580.core.state.ScreenOverlay.None &&
            prev.calcPrompt == null &&
            prev.mode == com.calc580.modes.CalculatorMode.CALCULATE &&
            !prev.naturalEditor.isEmpty

        if (shouldEvalAsync) {
            _state.value = prev.copy(isEvaluating = true, modifier = com.calc580.core.state.ModifierState.NONE)
            evalJob = viewModelScope.launch {
                val computed = withContext(Dispatchers.Default) {
                    CalculatorReducer.evaluateSynchronously(prev)
                }
                _state.value = computed
            }
            return
        }

        val updated = CalculatorReducer.reduce(prev, CalculatorAction.KeyPressed(keyId))
        _state.value = updated
        if (updated.settings != previousSettings) {
            viewModelScope.launch { settingsRepository.save(updated.settings) }
        }
    }

    fun onKeySoundChanged(enabled: Boolean) {
        val updated = CalculatorReducer.reduce(_state.value, CalculatorAction.SetKeySound(enabled))
        _state.value = updated
        viewModelScope.launch { settingsRepository.save(updated.settings) }
    }

    fun onKeepAwakeChanged(enabled: Boolean) {
        val updated = CalculatorReducer.reduce(_state.value, CalculatorAction.SetKeepAwake(enabled))
        _state.value = updated
        viewModelScope.launch { settingsRepository.save(updated.settings) }
    }

    fun exportHistoryText(): String =
        _state.value.history.joinToString("\n") { "${it.expressionText} = ${it.formattedResult}" }

    fun onContrastChanged(contrast: Float) {
        val updated = CalculatorReducer.reduce(_state.value, CalculatorAction.SetContrast(contrast))
        _state.value = updated
        viewModelScope.launch { settingsRepository.save(updated.settings) }
    }

    fun onHapticsChanged(enabled: Boolean) {
        val updated = CalculatorReducer.reduce(_state.value, CalculatorAction.SetHaptics(enabled))
        _state.value = updated
        viewModelScope.launch { settingsRepository.save(updated.settings) }
    }

    fun onLanguageChanged(language: Language) {
        val updated = CalculatorReducer.reduce(_state.value, CalculatorAction.SetLanguage(language))
        _state.value = updated
        viewModelScope.launch { settingsRepository.save(updated.settings) }
    }

    fun onEnlargedKeypadChanged(enabled: Boolean) {
        val updated = CalculatorReducer.reduce(_state.value, CalculatorAction.SetEnlargedKeypad(enabled))
        _state.value = updated
        viewModelScope.launch { settingsRepository.save(updated.settings) }
    }

    fun onResetError() {
        _state.update { CalculatorReducer.reduce(it, CalculatorAction.DismissError) }
    }
}
