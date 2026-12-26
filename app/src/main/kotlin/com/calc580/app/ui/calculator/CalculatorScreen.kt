package com.calc580.app.ui.calculator

import android.view.SoundEffectConstants
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calc580.app.ui.components.CalculatorChassis
import com.calc580.app.ui.settings.SettingsSheet
import com.calc580.calculator.keyboard.KeyId
import com.calc580.core.settings.Language
import com.calc580.core.state.CalculatorState

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CalculatorScreenContent(
        state = state,
        onKeyPressed = viewModel::onKeyPressed,
        onContrastChanged = viewModel::onContrastChanged,
        onHapticsChanged = viewModel::onHapticsChanged,
        onKeySoundChanged = viewModel::onKeySoundChanged,
        onKeepAwakeChanged = viewModel::onKeepAwakeChanged,
        onLanguageChanged = viewModel::onLanguageChanged,
        onEnlargedKeypadChanged = viewModel::onEnlargedKeypadChanged,
        onExportHistoryText = viewModel::exportHistoryText,
        modifier = modifier,
    )
}

@Composable
fun CalculatorScreenContent(
    state: CalculatorState,
    onKeyPressed: (KeyId) -> Unit,
    onContrastChanged: (Float) -> Unit,
    onHapticsChanged: (Boolean) -> Unit,
    onLanguageChanged: (Language) -> Unit,
    onKeySoundChanged: (Boolean) -> Unit = {},
    onKeepAwakeChanged: (Boolean) -> Unit = {},
    onEnlargedKeypadChanged: (Boolean) -> Unit = {},
    onExportHistoryText: () -> String = { "" },
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val clipboard = LocalClipboardManager.current
    var showSettings by remember { mutableStateOf(false) }

    DisposableEffect(state.settings.keepScreenAwake, view) {
        view.keepScreenOn = state.settings.keepScreenAwake
        onDispose { view.keepScreenOn = false }
    }

    CalculatorChassis(
        state = state,
        onKeyPressed = { keyId ->
            if (state.settings.hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (state.settings.keySoundEnabled) {
                view.playSoundEffect(SoundEffectConstants.CLICK)
            }
            onKeyPressed(keyId)
        },
        onOpenSettings = { showSettings = true },
        modifier = modifier.safeDrawingPadding(),
    )

    if (showSettings) {
        SettingsSheet(
            settings = state.settings,
            hasResult = state.resultPreview != null,
            hasHistory = state.history.isNotEmpty(),
            onContrastChanged = onContrastChanged,
            onHapticsChanged = onHapticsChanged,
            onKeySoundChanged = onKeySoundChanged,
            onKeepAwakeChanged = onKeepAwakeChanged,
            onLanguageChanged = onLanguageChanged,
            onEnlargedKeypadChanged = onEnlargedKeypadChanged,
            onCopyResult = {
                state.resultPreview?.let { clipboard.setText(AnnotatedString(it)) }
                showSettings = false
            },
            onExportHistory = {
                val exported = onExportHistoryText()
                if (exported.isNotBlank()) clipboard.setText(AnnotatedString(exported))
                showSettings = false
            },
            onDismiss = { showSettings = false },
        )
    }
}
