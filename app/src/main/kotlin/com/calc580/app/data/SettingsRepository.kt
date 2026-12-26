package com.calc580.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.DecimalMark
import com.calc580.core.settings.FractionResultFormat
import com.calc580.core.settings.InputOutputFormat
import com.calc580.core.settings.Language
import com.calc580.core.settings.NumberFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calc580DataStore: DataStore<Preferences> by preferencesDataStore(name = "calc580_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val IO_FORMAT = stringPreferencesKey("io_format")
        val NUMBER_FORMAT = stringPreferencesKey("number_format")
        val FIX_DIGITS = intPreferencesKey("fix_digits")
        val SCI_DIGITS = intPreferencesKey("sci_digits")
        val FRACTION_FORMAT = stringPreferencesKey("fraction_format")
        val ENGINEER_SYMBOL = booleanPreferencesKey("engineer_symbol")
        val DIGIT_SEPARATOR = booleanPreferencesKey("digit_separator")
        val DECIMAL_MARK = stringPreferencesKey("decimal_mark")
        val LCD_CONTRAST = floatPreferencesKey("lcd_contrast")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val KEY_SOUND_ENABLED = booleanPreferencesKey("key_sound_enabled")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val ENLARGED_KEYPAD = booleanPreferencesKey("enlarged_keypad")
    }

    val settingsFlow: Flow<CalculatorSettings> = context.calc580DataStore.data.map { prefs ->
        CalculatorSettings(
            language = prefs[Keys.LANGUAGE]?.let { runCatching { Language.valueOf(it) }.getOrNull() } ?: Language.VI,
            angleUnit = prefs[Keys.ANGLE_UNIT]?.let { runCatching { AngleUnit.valueOf(it) }.getOrNull() } ?: AngleUnit.DEG,
            ioFormat = prefs[Keys.IO_FORMAT]?.let { runCatching { InputOutputFormat.valueOf(it) }.getOrNull() } ?: InputOutputFormat.MATH_MATH,
            numberFormat = prefs[Keys.NUMBER_FORMAT]?.let { runCatching { NumberFormat.valueOf(it) }.getOrNull() } ?: NumberFormat.NORM1,
            fixDigits = prefs[Keys.FIX_DIGITS] ?: 2,
            sciDigits = prefs[Keys.SCI_DIGITS] ?: 5,
            fractionFormat = prefs[Keys.FRACTION_FORMAT]?.let { runCatching { FractionResultFormat.valueOf(it) }.getOrNull() } ?: FractionResultFormat.IMPROPER,
            engineerSymbol = prefs[Keys.ENGINEER_SYMBOL] ?: false,
            digitSeparator = prefs[Keys.DIGIT_SEPARATOR] ?: false,
            decimalMark = prefs[Keys.DECIMAL_MARK]?.let { runCatching { DecimalMark.valueOf(it) }.getOrNull() } ?: DecimalMark.DOT,
            lcdContrast = (prefs[Keys.LCD_CONTRAST] ?: 0.92f).coerceIn(0.25f, 1.0f),
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            keySoundEnabled = prefs[Keys.KEY_SOUND_ENABLED] ?: false,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: false,
            enlargedKeypad = prefs[Keys.ENLARGED_KEYPAD] ?: false,
        )
    }

    suspend fun save(settings: CalculatorSettings) {
        context.calc580DataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = settings.language.name
            prefs[Keys.ANGLE_UNIT] = settings.angleUnit.name
            prefs[Keys.IO_FORMAT] = settings.ioFormat.name
            prefs[Keys.NUMBER_FORMAT] = settings.numberFormat.name
            prefs[Keys.FIX_DIGITS] = settings.fixDigits
            prefs[Keys.SCI_DIGITS] = settings.sciDigits
            prefs[Keys.FRACTION_FORMAT] = settings.fractionFormat.name
            prefs[Keys.ENGINEER_SYMBOL] = settings.engineerSymbol
            prefs[Keys.DIGIT_SEPARATOR] = settings.digitSeparator
            prefs[Keys.DECIMAL_MARK] = settings.decimalMark.name
            prefs[Keys.LCD_CONTRAST] = settings.normalizedContrast
            prefs[Keys.HAPTIC_ENABLED] = settings.hapticEnabled
            prefs[Keys.KEY_SOUND_ENABLED] = settings.keySoundEnabled
            prefs[Keys.KEEP_SCREEN_AWAKE] = settings.keepScreenAwake
            prefs[Keys.ENLARGED_KEYPAD] = settings.enlargedKeypad
        }
    }
}
