package com.calc580.core.state

import com.calc580.calculator.editor.ExpressionBuffer
import com.calc580.calculator.editor.NaturalMathEditor
import com.calc580.core.errors.CalculatorError
import com.calc580.core.formatting.ResultFormatterImpl
import com.calc580.core.math.MathNumber
import com.calc580.core.memory.MemoryState
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.Language
import com.calc580.modes.CalculatorMode
import com.calc580.modes.basen.NumberBase

enum class ModifierState {
    NONE,
    SHIFT,
    ALPHA,
    STO,
    RCL,
}

enum class SelectionListKind {
    RESET,
    CONSTANTS,
    CONVERSIONS,
}

data class SelectionListItem(
    val indexLabel: String,
    val labelEn: String,
    val labelVi: String,
    val valuePayload: String? = null,
) {
    fun label(language: Language): String = if (language == Language.VI) labelVi else labelEn
}

data class HistoryEntry(
    val expressionText: String,
    val editorSnapshot: NaturalMathEditor,
    val result: MathNumber,
    val formattedResult: String,
)

data class CalcPromptState(
    val isSolve: Boolean,
    val variables: List<String>,
    val currentIndex: Int = 0,
    val inputText: String = "",
    val bindings: Map<String, MathNumber> = emptyMap(),
) {
    val currentVariable: String get() = variables.getOrElse(currentIndex) { "x" }
}

enum class SetupItem(
    val page: Int,
    val row: Int,
    val indexLabel: String,
    val labelEn: String,
    val labelVi: String,
) {
    INPUT_OUTPUT(0, 0, "1", "Input/Output", "Nhập/Xuất"),
    ANGLE_UNIT(0, 1, "2", "Angle Unit", "Đơn vị góc"),
    NUMBER_FORMAT(0, 2, "3", "Number Format", "Định dạng số"),
    ENGINEER_SYMBOL(0, 3, "4", "Engineer Symbol", "Ký hiệu kỹ thuật"),

    FRACTION_RESULT(1, 0, "1", "Fraction Result", "Kết quả phân số"),
    COMPLEX_FORMAT(1, 1, "2", "Complex", "Số phức"),
    STAT_FREQUENCY(1, 2, "3", "Statistics Freq", "Tần số thống kê"),
    LANGUAGE(1, 3, "4", "Language", "Ngôn ngữ"),

    DIGIT_SEPARATOR(2, 0, "1", "Digit Separator", "Phân cách hàng nghìn"),
    DECIMAL_MARK(2, 1, "2", "Decimal Mark", "Dấu thập phân"),
    EQUATION_COMPLEX(2, 2, "3", "Equation Complex", "Nghiệm phức PT"),
    CONTRAST(2, 3, "4", "Contrast", "Độ tương phản"),

    HAPTICS(3, 0, "1", "Haptic Feedback", "Rung phím"),
    KEYPAD_SIZE(3, 1, "2", "Keypad Size", "Cỡ bàn phím"),
    KEY_SOUND(3, 2, "3", "Key Sound", "Âm thanh phím"),
    KEEP_AWAKE(3, 3, "4", "Keep Awake", "Giữ sáng màn hình");

    fun label(language: Language): String = if (language == Language.VI) labelVi else labelEn

    companion object {
        const val TOTAL_PAGES = 4

        fun itemsOnPage(page: Int): List<SetupItem> =
            entries.filter { it.page == page.coerceIn(0, TOTAL_PAGES - 1) }
    }
}

sealed interface ScreenOverlay {
    data object None : ScreenOverlay
    data class ModeMenu(val selectedIndex: Int = 0) : ScreenOverlay
    data class SetupMenu(
        val page: Int = 0,
        val selectedRow: Int = 0,
        val activeSubMenu: SetupItem? = null,
    ) : ScreenOverlay
    data class OptnMenu(val page: Int = 0, val selectedRow: Int = 0) : ScreenOverlay
    data class SelectionList(
        val titleEn: String,
        val titleVi: String,
        val items: List<SelectionListItem>,
        val selectedRow: Int = 0,
        val listKind: SelectionListKind,
    ) : ScreenOverlay {
        fun title(language: Language): String = if (language == Language.VI) titleVi else titleEn
    }
    data class DataEntryGrid(
        val titleEn: String,
        val titleVi: String,
        val headers: List<String>,
        val rows: List<List<String>>,
    ) : ScreenOverlay {
        fun title(language: Language): String = if (language == Language.VI) titleVi else titleEn
    }
    data object PowerOff : ScreenOverlay
    data class ErrorDialog(val error: CalculatorError) : ScreenOverlay
}

data class DisplayIndicators(
    val shift: Boolean,
    val alpha: Boolean,
    val memoryM: Boolean,
    val sto: Boolean,
    val rcl: Boolean,
    val angleUnit: AngleUnit,
    val numberFormatBadge: String?,
    val mathIo: Boolean,
    val complexI: Boolean,
    val hasUp: Boolean,
    val hasDown: Boolean,
    val hasLeft: Boolean,
    val hasRight: Boolean,
    val insertMode: Boolean,
    val modeBadge: String,
)

data class CalculatorState(
    val mode: CalculatorMode = CalculatorMode.CALCULATE,
    val settings: CalculatorSettings = CalculatorSettings(),
    val modifier: ModifierState = ModifierState.NONE,
    val overlay: ScreenOverlay = ScreenOverlay.None,
    val editor: ExpressionBuffer = ExpressionBuffer(),
    val naturalEditor: NaturalMathEditor = NaturalMathEditor(),
    val memory: MemoryState = MemoryState(),
    val baseNBase: NumberBase = NumberBase.DEC,
    val lastResult: MathNumber? = null,
    val forceDecimalDisplay: Boolean = false,
    val engShift: Int = 0,
    val showPrimeFactors: Boolean = false,
    val showDms: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val historyIndex: Int = -1,
    val calcPrompt: CalcPromptState? = null,
    val isEvaluating: Boolean = false,
    val statusNotice: String? = null,
    val historyPreview: String? = null,
    val resultPreview: String? = null,
    val justEvaluated: Boolean = false,
) {
    val formattedLastResult: String?
        get() = lastResult?.let {
            ResultFormatterImpl.format(
                value = it,
                settings = settings,
                forceDecimal = forceDecimalDisplay,
                engShift = engShift,
                showPrimeFactors = showPrimeFactors,
                showDms = showDms,
            )
        }

    val indicators: DisplayIndicators
        get() {
            val hasUp = when (val o = overlay) {
                is ScreenOverlay.SetupMenu -> o.activeSubMenu == null && o.page > 0
                is ScreenOverlay.OptnMenu -> o.page > 0
                is ScreenOverlay.SelectionList -> o.selectedRow > 0
                else -> history.isNotEmpty() && historyIndex != 0
            }
            val hasDown = when (val o = overlay) {
                is ScreenOverlay.SetupMenu -> o.activeSubMenu == null && o.page < SetupItem.TOTAL_PAGES - 1
                is ScreenOverlay.OptnMenu -> (o.page + 1) * 4 < mode.descriptor.optnItems.size
                is ScreenOverlay.SelectionList -> o.selectedRow < o.items.lastIndex
                else -> historyIndex >= 0 && historyIndex < history.lastIndex
            }
            return DisplayIndicators(
                shift = modifier == ModifierState.SHIFT,
                alpha = modifier == ModifierState.ALPHA,
                memoryM = memory.independentMemoryNonZero,
                sto = modifier == ModifierState.STO,
                rcl = modifier == ModifierState.RCL,
                angleUnit = settings.angleUnit,
                numberFormatBadge = settings.numberFormat.badge,
                mathIo = settings.ioFormat.isMathInput,
                complexI = mode == CalculatorMode.COMPLEX,
                hasUp = hasUp,
                hasDown = hasDown,
                hasLeft = overlay is ScreenOverlay.None && (naturalEditor.canMoveLeft || editor.canScrollLeft),
                hasRight = overlay is ScreenOverlay.None && (naturalEditor.canMoveRight || editor.canScrollRight),
                insertMode = naturalEditor.insertMode || editor.insertMode,
                modeBadge = if (mode == CalculatorMode.BASE_N) baseNBase.indicator else mode.descriptor.shortBadge,
            )
        }
}
