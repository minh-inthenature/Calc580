package com.calc580.calculator.navigation

import com.calc580.calculator.editor.DisplayToken
import com.calc580.calculator.editor.NaturalMathCompiler
import com.calc580.calculator.editor.NaturalMathEditor
import com.calc580.calculator.editor.TokenKind
import com.calc580.calculator.keyboard.Fx580KeyboardLayout
import com.calc580.calculator.keyboard.KeyCategory
import com.calc580.calculator.keyboard.KeyId
import com.calc580.core.errors.CalculatorError
import com.calc580.core.formatting.ResultFormatterImpl
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.EvaluationContext
import com.calc580.core.math.ExpressionEvaluator
import com.calc580.core.math.MathConstants
import com.calc580.core.math.MathNumber
import com.calc580.core.memory.MemorySlot
import com.calc580.core.memory.MemoryState
import com.calc580.core.settings.AngleUnit
import com.calc580.core.settings.CalculatorSettings
import com.calc580.core.settings.ComplexResultFormat
import com.calc580.core.settings.DecimalMark
import com.calc580.core.settings.FractionResultFormat
import com.calc580.core.settings.InputOutputFormat
import com.calc580.core.settings.Language
import com.calc580.core.settings.NumberFormat
import com.calc580.core.state.CalcPromptState
import com.calc580.core.state.CalculatorAction
import com.calc580.core.state.CalculatorState
import com.calc580.core.state.HistoryEntry
import com.calc580.core.state.ModifierState
import com.calc580.core.state.ScreenOverlay
import com.calc580.core.state.SelectionListItem
import com.calc580.core.state.SelectionListKind
import com.calc580.core.state.SetupItem
import com.calc580.modes.CalculatorMode
import com.calc580.modes.basen.BaseNEngine
import com.calc580.modes.basen.NumberBase
import com.calc580.modes.verify.VerifyEngine

/**
 * Pure, deterministic state reducer integrating:
 * - Phase 1 hardware keypad, modifiers, menus & power state
 * - Phase 2 2D NaturalMathEditor, exact/numerical evaluation, history, memory, CALC/SOLVE, S⇔D, ENG, FACT, DMS
 * - Phase 3 Mode switches, Base-N live switching, Verify mode evaluation, and full SETUP options.
 */
object CalculatorReducer {

    private const val MODE_GRID_COLS = 4
    private const val MODE_GRID_ROWS = 3

    fun reduce(state: CalculatorState, action: CalculatorAction): CalculatorState =
        when (action) {
            is CalculatorAction.KeyPressed -> handleKey(state, action.keyId)
            is CalculatorAction.SettingsUpdated -> state.copy(settings = action.settings)
            CalculatorAction.DismissError -> if (state.overlay is ScreenOverlay.ErrorDialog) {
                state.copy(overlay = ScreenOverlay.None)
            } else {
                state
            }
            is CalculatorAction.SetContrast -> state.copy(
                settings = state.settings.copy(lcdContrast = action.contrast.coerceIn(0.25f, 1.0f)),
            )
            is CalculatorAction.SetHaptics -> state.copy(
                settings = state.settings.copy(hapticEnabled = action.enabled),
            )
            is CalculatorAction.SetKeySound -> state.copy(
                settings = state.settings.copy(keySoundEnabled = action.enabled),
            )
            is CalculatorAction.SetKeepAwake -> state.copy(
                settings = state.settings.copy(keepScreenAwake = action.enabled),
            )
            is CalculatorAction.SetLanguage -> state.copy(
                settings = state.settings.copy(language = action.language),
                statusNotice = null,
            )
            is CalculatorAction.SetEnlargedKeypad -> state.copy(
                settings = state.settings.copy(enlargedKeypad = action.enabled),
            )
            is CalculatorAction.EvaluationCompleted -> finalizeEvaluation(state, action.result, action.formatted)
            is CalculatorAction.EvaluationFailed -> state.copy(
                isEvaluating = false,
                overlay = ScreenOverlay.ErrorDialog(action.error),
            )
        }

    private fun handleKey(state: CalculatorState, keyId: KeyId): CalculatorState {
        // Power-off only responds to ON
        if (state.overlay is ScreenOverlay.PowerOff) {
            return if (keyId == KeyId.ON) {
                state.copy(
                    overlay = ScreenOverlay.None,
                    modifier = ModifierState.NONE,
                    editor = state.editor.clear(),
                    naturalEditor = NaturalMathEditor(),
                    calcPrompt = null,
                    statusNotice = null,
                )
            } else {
                state
            }
        }

        // ON wakes/resets screen buffer while preserving memory per fx-580VN X rules
        if (keyId == KeyId.ON) {
            return state.copy(
                overlay = ScreenOverlay.None,
                modifier = ModifierState.NONE,
                editor = state.editor.clear(),
                naturalEditor = NaturalMathEditor(),
                calcPrompt = null,
                statusNotice = null,
                resultPreview = null,
                isEvaluating = false,
            )
        }

        // Modifier toggles
        if (keyId == KeyId.SHIFT) {
            val next = if (state.modifier == ModifierState.SHIFT) ModifierState.NONE else ModifierState.SHIFT
            return state.copy(modifier = next)
        }
        if (keyId == KeyId.ALPHA) {
            val next = if (state.modifier == ModifierState.ALPHA) ModifierState.NONE else ModifierState.ALPHA
            return state.copy(modifier = next)
        }

        // Error dialog recovery
        if (state.overlay is ScreenOverlay.ErrorDialog) {
            return when (keyId) {
                KeyId.AC -> state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE)
                KeyId.LEFT, KeyId.RIGHT -> if (state.overlay.error.supportsGoto) {
                    state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE)
                } else {
                    state
                }
                else -> state
            }
        }

        // Global SHIFT+AC -> Power Off
        if (state.modifier == ModifierState.SHIFT && keyId == KeyId.AC) {
            return state.copy(
                overlay = ScreenOverlay.PowerOff,
                modifier = ModifierState.NONE,
                calcPrompt = null,
                statusNotice = null,
                isEvaluating = false,
            )
        }

        // Global MENU / SHIFT+MENU (SETUP)
        if (keyId == KeyId.MENU) {
            return if (state.modifier == ModifierState.SHIFT) {
                state.copy(
                    overlay = ScreenOverlay.SetupMenu(page = 0, selectedRow = 0, activeSubMenu = null),
                    modifier = ModifierState.NONE,
                    statusNotice = null,
                )
            } else {
                state.copy(
                    overlay = ScreenOverlay.ModeMenu(selectedIndex = state.mode.gridIndex),
                    modifier = ModifierState.NONE,
                    statusNotice = null,
                )
            }
        }

        return when (val overlay = state.overlay) {
            is ScreenOverlay.ModeMenu -> handleModeMenuKey(state, overlay, keyId)
            is ScreenOverlay.SetupMenu -> handleSetupMenuKey(state, overlay, keyId)
            is ScreenOverlay.OptnMenu -> handleOptnMenuKey(state, overlay, keyId)
            is ScreenOverlay.SelectionList -> handleSelectionListKey(state, overlay, keyId)
            is ScreenOverlay.DataEntryGrid -> if (keyId == KeyId.AC) state.copy(overlay = ScreenOverlay.None) else state
            ScreenOverlay.None -> handleMainScreenKey(state, keyId)
            ScreenOverlay.PowerOff, is ScreenOverlay.ErrorDialog -> state
        }
    }

    private fun handleModeMenuKey(
        state: CalculatorState,
        menu: ScreenOverlay.ModeMenu,
        keyId: KeyId,
    ): CalculatorState {
        val total = CalculatorMode.entries.size
        val row = menu.selectedIndex / MODE_GRID_COLS
        val col = menu.selectedIndex % MODE_GRID_COLS

        return when (keyId) {
            KeyId.LEFT -> state.copy(overlay = menu.copy(selectedIndex = row * MODE_GRID_COLS + (col - 1 + MODE_GRID_COLS) % MODE_GRID_COLS))
            KeyId.RIGHT -> state.copy(overlay = menu.copy(selectedIndex = row * MODE_GRID_COLS + (col + 1) % MODE_GRID_COLS))
            KeyId.UP -> state.copy(overlay = menu.copy(selectedIndex = ((row - 1 + MODE_GRID_ROWS) % MODE_GRID_ROWS * MODE_GRID_COLS + col) % total))
            KeyId.DOWN -> state.copy(overlay = menu.copy(selectedIndex = ((row + 1) % MODE_GRID_ROWS * MODE_GRID_COLS + col) % total))
            KeyId.EQUALS -> enterMode(state, CalculatorMode.fromGridIndex(menu.selectedIndex))
            KeyId.AC -> state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE)
            else -> {
                val shortcut = Fx580KeyboardLayout.specOf(keyId).menuShortcut
                val chosen = shortcut?.let { CalculatorMode.fromShortcut(it) }
                if (chosen != null) enterMode(state, chosen) else state
            }
        }
    }

    private fun enterMode(state: CalculatorState, mode: CalculatorMode): CalculatorState {
        // fx-580VN X rule: PreAns is cleared when leaving Calculate mode
        val updatedMemory = if (mode != CalculatorMode.CALCULATE) state.memory.clearPreAns() else state.memory
        return state.copy(
            mode = mode,
            memory = updatedMemory,
            overlay = ScreenOverlay.None,
            modifier = ModifierState.NONE,
            editor = state.editor.clear(),
            naturalEditor = NaturalMathEditor(),
            calcPrompt = null,
            resultPreview = null,
            statusNotice = state.settings.text(
                en = mode.descriptor.nameEn,
                vi = mode.descriptor.nameVi,
            ),
        )
    }

    private fun handleSetupMenuKey(
        state: CalculatorState,
        menu: ScreenOverlay.SetupMenu,
        keyId: KeyId,
    ): CalculatorState {
        val active = menu.activeSubMenu
        if (active != null) return handleSetupSubMenuKey(state, menu, active, keyId)

        val pageItems = SetupItem.itemsOnPage(menu.page)
        return when (keyId) {
            KeyId.AC -> state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE)
            KeyId.UP -> {
                if (menu.selectedRow > 0) {
                    state.copy(overlay = menu.copy(selectedRow = menu.selectedRow - 1))
                } else {
                    val prevPage = (menu.page - 1 + SetupItem.TOTAL_PAGES) % SetupItem.TOTAL_PAGES
                    state.copy(overlay = menu.copy(page = prevPage, selectedRow = SetupItem.itemsOnPage(prevPage).lastIndex))
                }
            }
            KeyId.DOWN -> {
                if (menu.selectedRow < pageItems.lastIndex) {
                    state.copy(overlay = menu.copy(selectedRow = menu.selectedRow + 1))
                } else {
                    val nextPage = (menu.page + 1) % SetupItem.TOTAL_PAGES
                    state.copy(overlay = menu.copy(page = nextPage, selectedRow = 0))
                }
            }
            KeyId.EQUALS -> {
                val item = pageItems.getOrNull(menu.selectedRow) ?: return state
                state.copy(overlay = menu.copy(activeSubMenu = item))
            }
            KeyId.DIGIT_1 -> openSetupRowIfPresent(state, menu, 0)
            KeyId.DIGIT_2 -> openSetupRowIfPresent(state, menu, 1)
            KeyId.DIGIT_3 -> openSetupRowIfPresent(state, menu, 2)
            KeyId.DIGIT_4 -> openSetupRowIfPresent(state, menu, 3)
            else -> state
        }
    }

    private fun openSetupRowIfPresent(
        state: CalculatorState,
        menu: ScreenOverlay.SetupMenu,
        row: Int,
    ): CalculatorState {
        val item = SetupItem.itemsOnPage(menu.page).getOrNull(row) ?: return state
        return state.copy(overlay = menu.copy(selectedRow = row, activeSubMenu = item))
    }

    private fun handleSetupSubMenuKey(
        state: CalculatorState,
        menu: ScreenOverlay.SetupMenu,
        item: SetupItem,
        keyId: KeyId,
    ): CalculatorState {
        if (keyId == KeyId.AC) return state.copy(overlay = menu.copy(activeSubMenu = null))
        val digit = when (keyId) {
            KeyId.DIGIT_1 -> 1
            KeyId.DIGIT_2 -> 2
            KeyId.DIGIT_3 -> 3
            KeyId.DIGIT_4 -> 4
            else -> return state
        }
        val s = state.settings
        val updated: CalculatorSettings = when (item) {
            SetupItem.INPUT_OUTPUT -> when (digit) {
                1 -> s.copy(ioFormat = InputOutputFormat.MATH_MATH)
                2 -> s.copy(ioFormat = InputOutputFormat.MATH_DEC)
                3 -> s.copy(ioFormat = InputOutputFormat.LINE_LINE)
                4 -> s.copy(ioFormat = InputOutputFormat.LINE_DEC)
                else -> return state
            }
            SetupItem.ANGLE_UNIT -> when (digit) {
                1 -> s.copy(angleUnit = AngleUnit.DEG)
                2 -> s.copy(angleUnit = AngleUnit.RAD)
                3 -> s.copy(angleUnit = AngleUnit.GRA)
                else -> return state
            }
            SetupItem.NUMBER_FORMAT -> when (digit) {
                1 -> s.copy(numberFormat = NumberFormat.FIX)
                2 -> s.copy(numberFormat = NumberFormat.SCI)
                3 -> s.copy(numberFormat = NumberFormat.NORM1)
                4 -> s.copy(numberFormat = NumberFormat.NORM2)
                else -> return state
            }
            SetupItem.ENGINEER_SYMBOL -> when (digit) {
                1 -> s.copy(engineerSymbol = true)
                2 -> s.copy(engineerSymbol = false)
                else -> return state
            }
            SetupItem.FRACTION_RESULT -> when (digit) {
                1 -> s.copy(fractionFormat = FractionResultFormat.MIXED)
                2 -> s.copy(fractionFormat = FractionResultFormat.IMPROPER)
                else -> return state
            }
            SetupItem.COMPLEX_FORMAT -> when (digit) {
                1 -> s.copy(complexFormat = ComplexResultFormat.RECTANGULAR)
                2 -> s.copy(complexFormat = ComplexResultFormat.POLAR)
                else -> return state
            }
            SetupItem.STAT_FREQUENCY -> when (digit) {
                1 -> s.copy(statFrequencyEnabled = true)
                2 -> s.copy(statFrequencyEnabled = false)
                else -> return state
            }
            SetupItem.LANGUAGE -> when (digit) {
                1 -> s.copy(language = Language.VI)
                2 -> s.copy(language = Language.EN)
                else -> return state
            }
            SetupItem.DIGIT_SEPARATOR -> when (digit) {
                1 -> s.copy(digitSeparator = true)
                2 -> s.copy(digitSeparator = false)
                else -> return state
            }
            SetupItem.DECIMAL_MARK -> when (digit) {
                1 -> s.copy(decimalMark = DecimalMark.DOT)
                2 -> s.copy(decimalMark = DecimalMark.COMMA)
                else -> return state
            }
            SetupItem.EQUATION_COMPLEX -> when (digit) {
                1 -> s.copy(equationComplexRoots = true)
                2 -> s.copy(equationComplexRoots = false)
                else -> return state
            }
            SetupItem.CONTRAST -> when (digit) {
                1 -> s.copy(lcdContrast = 0.55f)
                2 -> s.copy(lcdContrast = 0.78f)
                3 -> s.copy(lcdContrast = 0.95f)
                else -> return state
            }
            SetupItem.HAPTICS -> when (digit) {
                1 -> s.copy(hapticEnabled = true)
                2 -> s.copy(hapticEnabled = false)
                else -> return state
            }
            SetupItem.KEYPAD_SIZE -> when (digit) {
                1 -> s.copy(enlargedKeypad = false)
                2 -> s.copy(enlargedKeypad = true)
                else -> return state
            }
            SetupItem.KEY_SOUND -> when (digit) {
                1 -> s.copy(keySoundEnabled = true)
                2 -> s.copy(keySoundEnabled = false)
                else -> return state
            }
            SetupItem.KEEP_AWAKE -> when (digit) {
                1 -> s.copy(keepScreenAwake = true)
                2 -> s.copy(keepScreenAwake = false)
                else -> return state
            }
        }
        val refreshed = state.lastResult?.let {
            ResultFormatterImpl.format(it, updated, state.forceDecimalDisplay, state.engShift, state.showPrimeFactors, state.showDms)
        }
        return state.copy(
            settings = updated,
            overlay = ScreenOverlay.None,
            modifier = ModifierState.NONE,
            resultPreview = refreshed,
            statusNotice = updated.text("Settings updated", "Đã cập nhật cài đặt"),
        )
    }

    private fun handleOptnMenuKey(
        state: CalculatorState,
        menu: ScreenOverlay.OptnMenu,
        keyId: KeyId,
    ): CalculatorState {
        val items = state.mode.descriptor.optnItems
        val pageCount = ((items.size - 1).coerceAtLeast(0) / 4) + 1
        val pageItems = items.drop(menu.page * 4).take(4)

        return when (keyId) {
            KeyId.AC, KeyId.OPTN -> state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE)
            KeyId.UP -> {
                if (menu.selectedRow > 0) {
                    state.copy(overlay = menu.copy(selectedRow = menu.selectedRow - 1))
                } else {
                    val prevPage = (menu.page - 1 + pageCount) % pageCount
                    state.copy(overlay = menu.copy(page = prevPage, selectedRow = items.drop(prevPage * 4).take(4).lastIndex.coerceAtLeast(0)))
                }
            }
            KeyId.DOWN -> {
                if (menu.selectedRow < pageItems.lastIndex) {
                    state.copy(overlay = menu.copy(selectedRow = menu.selectedRow + 1))
                } else {
                    state.copy(overlay = menu.copy(page = (menu.page + 1) % pageCount, selectedRow = 0))
                }
            }
            KeyId.EQUALS -> selectOptnItem(state, pageItems.getOrNull(menu.selectedRow))
            KeyId.DIGIT_1 -> selectOptnItem(state, pageItems.getOrNull(0))
            KeyId.DIGIT_2 -> selectOptnItem(state, pageItems.getOrNull(1))
            KeyId.DIGIT_3 -> selectOptnItem(state, pageItems.getOrNull(2))
            KeyId.DIGIT_4 -> selectOptnItem(state, pageItems.getOrNull(3))
            else -> state
        }
    }

    private fun selectOptnItem(state: CalculatorState, item: com.calc580.modes.OptnMenuItem?): CalculatorState {
        if (item == null) return state
        return state.copy(
            overlay = ScreenOverlay.None,
            modifier = ModifierState.NONE,
            statusNotice = "${item.label(state.settings.language)}",
        )
    }

    private fun handleSelectionListKey(
        state: CalculatorState,
        list: ScreenOverlay.SelectionList,
        keyId: KeyId,
    ): CalculatorState =
        when (keyId) {
            KeyId.AC -> state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE)
            KeyId.UP -> state.copy(overlay = list.copy(selectedRow = (list.selectedRow - 1 + list.items.size) % list.items.size))
            KeyId.DOWN -> state.copy(overlay = list.copy(selectedRow = (list.selectedRow + 1) % list.items.size))
            KeyId.EQUALS -> applySelectionListChoice(state, list, list.selectedRow)
            KeyId.DIGIT_1 -> applySelectionListChoice(state, list, 0)
            KeyId.DIGIT_2 -> applySelectionListChoice(state, list, 1)
            KeyId.DIGIT_3 -> applySelectionListChoice(state, list, 2)
            KeyId.DIGIT_4 -> applySelectionListChoice(state, list, 3)
            else -> state
        }

    private fun applySelectionListChoice(
        state: CalculatorState,
        list: ScreenOverlay.SelectionList,
        index: Int,
    ): CalculatorState {
        val chosen = list.items.getOrNull(index) ?: return state
        return when (list.listKind) {
            SelectionListKind.RESET -> when (index) {
                0 -> state.copy(
                    settings = CalculatorSettings(language = state.settings.language),
                    overlay = ScreenOverlay.None,
                    modifier = ModifierState.NONE,
                    statusNotice = state.settings.text("Setup Data reset", "Đã đặt lại cài đặt"),
                )
                1 -> state.copy(
                    memory = MemoryState(),
                    overlay = ScreenOverlay.None,
                    modifier = ModifierState.NONE,
                    statusNotice = state.settings.text("Memory cleared", "Đã xóa bộ nhớ"),
                )
                2 -> state.copy(
                    mode = CalculatorMode.CALCULATE,
                    settings = CalculatorSettings(language = state.settings.language),
                    memory = MemoryState(),
                    editor = state.editor.clear(),
                    naturalEditor = NaturalMathEditor(),
                    lastResult = null,
                    history = emptyList(),
                    historyIndex = -1,
                    historyPreview = null,
                    resultPreview = null,
                    overlay = ScreenOverlay.None,
                    modifier = ModifierState.NONE,
                    statusNotice = state.settings.text("Initialized All", "Đã khởi tạo lại máy"),
                )
                else -> state
            }
            SelectionListKind.CONSTANTS -> {
                val payload = chosen.valuePayload ?: return state.copy(overlay = ScreenOverlay.None)
                insertSymbolAndSync(state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE), payload, TokenKind.CONSTANT)
            }
            SelectionListKind.CONVERSIONS -> {
                val conv = MathConstants.unitConversions.getOrNull(index) ?: return state.copy(overlay = ScreenOverlay.None)
                val baseVal = state.lastResult?.toDouble()
                if (baseVal != null) {
                    val converted = MathNumber.Decimal.ofDouble(conv.convert(baseVal))
                    finalizeEvaluation(state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE), converted, ResultFormatterImpl.format(converted, state.settings, forceDecimal = true))
                } else {
                    state.copy(overlay = ScreenOverlay.None, modifier = ModifierState.NONE, statusNotice = conv.label)
                }
            }
        }
    }

    private fun handleMainScreenKey(state: CalculatorState, keyId: KeyId): CalculatorState {
        val spec = Fx580KeyboardLayout.specOf(keyId)

        // Handle active CALC / SOLVE interactive variable prompt
        val prompt = state.calcPrompt
        if (prompt != null) {
            return handleCalcPromptKey(state, prompt, keyId)
        }

        // Complete pending STO / RCL
        if (state.modifier == ModifierState.STO || state.modifier == ModifierState.RCL) {
            val slot = spec.memorySlot
            return if (slot != null) {
                if (state.modifier == ModifierState.STO) {
                    val valueToStore = state.lastResult ?: try {
                        if (!state.naturalEditor.isEmpty) {
                            ExpressionEvaluator.evaluate(
                                NaturalMathCompiler.compile(state.naturalEditor.root),
                                EvaluationContext(settings = state.settings, memory = state.memory),
                            )
                        } else {
                            state.memory.valueOf(MemorySlot.ANS)
                        }
                    } catch (_: CalculatorException) {
                        state.memory.valueOf(MemorySlot.ANS)
                    }
                    val nextMem = state.memory.store(slot, valueToStore)
                    state.copy(
                        modifier = ModifierState.NONE,
                        memory = nextMem,
                        statusNotice = "${ResultFormatterImpl.format(valueToStore, state.settings)} → ${slot.symbol}",
                    )
                } else {
                    val recalled = state.memory.valueOf(slot)
                    insertSymbolAndSync(
                        state.copy(
                            modifier = ModifierState.NONE,
                            lastResult = recalled,
                            resultPreview = ResultFormatterImpl.format(recalled, state.settings),
                        ),
                        slot.symbol,
                        TokenKind.VARIABLE,
                    )
                }
            } else {
                state.copy(modifier = ModifierState.NONE)
            }
        }

        // Base-N mode quick radix switch keys (x²=DEC, x^□=HEX, log□=BIN, ln=OCT)
        if (state.mode == CalculatorMode.BASE_N && state.modifier == ModifierState.NONE) {
            val nextBase = when (keyId) {
                KeyId.X_SQ -> NumberBase.DEC
                KeyId.X_POW -> NumberBase.HEX
                KeyId.LOG_BASE -> NumberBase.BIN
                KeyId.LN -> NumberBase.OCT
                else -> null
            }
            if (nextBase != null) {
                val converted = try {
                    val raw = state.resultPreview ?: state.naturalEditor.toPlainText()
                    if (raw.isNotBlank()) BaseNEngine.convert(raw, state.baseNBase, nextBase) else null
                } catch (_: CalculatorException) {
                    null
                }
                return state.copy(
                    baseNBase = nextBase,
                    resultPreview = converted ?: state.resultPreview,
                    statusNotice = nextBase.indicator,
                )
            }
        }

        return when (keyId) {
            KeyId.OPTN -> state.copy(overlay = ScreenOverlay.OptnMenu(), modifier = ModifierState.NONE, statusNotice = null)
            KeyId.STO -> state.copy(modifier = if (state.modifier == ModifierState.SHIFT) ModifierState.RCL else ModifierState.STO)
            KeyId.LEFT -> state.copy(
                editor = state.editor.moveLeft(),
                naturalEditor = state.naturalEditor.moveLeft(),
                modifier = ModifierState.NONE,
            )
            KeyId.RIGHT -> state.copy(
                editor = state.editor.moveRight(),
                naturalEditor = state.naturalEditor.moveRight(),
                modifier = ModifierState.NONE,
            )
            KeyId.UP -> {
                val moved = state.naturalEditor.moveUp()
                if (moved != null) {
                    state.copy(naturalEditor = moved, modifier = ModifierState.NONE)
                } else {
                    replayHistory(state, older = true)
                }
            }
            KeyId.DOWN -> {
                val moved = state.naturalEditor.moveDown()
                if (moved != null) {
                    state.copy(naturalEditor = moved, modifier = ModifierState.NONE)
                } else {
                    replayHistory(state, older = false)
                }
            }
            KeyId.DEL -> {
                if (state.modifier == ModifierState.SHIFT) {
                    state.copy(
                        editor = state.editor.toggleInsertMode(),
                        naturalEditor = state.naturalEditor.toggleInsertMode(),
                        modifier = ModifierState.NONE,
                    )
                } else {
                    state.copy(
                        editor = state.editor.deleteBackward(),
                        naturalEditor = state.naturalEditor.deleteBackward(),
                        modifier = ModifierState.NONE,
                        justEvaluated = false,
                        statusNotice = null,
                    )
                }
            }
            KeyId.AC -> state.copy(
                editor = state.editor.clear(),
                naturalEditor = NaturalMathEditor(),
                modifier = ModifierState.NONE,
                resultPreview = null,
                forceDecimalDisplay = false,
                engShift = 0,
                showPrimeFactors = false,
                showDms = false,
                historyIndex = -1,
                calcPrompt = null,
                statusNotice = null,
                isEvaluating = false,
            )
            KeyId.S_TO_D -> {
                val last = state.lastResult ?: return state.copy(modifier = ModifierState.NONE)
                val nextForce = !state.forceDecimalDisplay
                state.copy(
                    modifier = ModifierState.NONE,
                    forceDecimalDisplay = nextForce,
                    engShift = 0,
                    showPrimeFactors = false,
                    showDms = false,
                    resultPreview = ResultFormatterImpl.format(last, state.settings, forceDecimal = nextForce),
                )
            }
            KeyId.ENG -> {
                val last = state.lastResult ?: return state.copy(modifier = ModifierState.NONE)
                val nextShift = if (state.modifier == ModifierState.SHIFT) state.engShift - 1 else state.engShift + 1
                state.copy(
                    modifier = ModifierState.NONE,
                    engShift = nextShift,
                    forceDecimalDisplay = true,
                    resultPreview = ResultFormatterImpl.format(last, state.settings, forceDecimal = true, engShift = nextShift),
                )
            }
            KeyId.DMS -> {
                if (state.modifier == ModifierState.SHIFT && state.lastResult != null) {
                    // FACT prime factorization toggle
                    val nextFact = !state.showPrimeFactors
                    state.copy(
                        modifier = ModifierState.NONE,
                        showPrimeFactors = nextFact,
                        resultPreview = ResultFormatterImpl.format(state.lastResult, state.settings, showPrimeFactors = nextFact),
                    )
                } else if (state.naturalEditor.isEmpty && state.lastResult != null) {
                    val nextDms = !state.showDms
                    state.copy(
                        modifier = ModifierState.NONE,
                        showDms = nextDms,
                        resultPreview = ResultFormatterImpl.format(state.lastResult, state.settings, showDms = nextDms),
                    )
                } else {
                    insertSymbolAndSync(state, "°", TokenKind.SYMBOL)
                }
            }
            KeyId.CALC -> {
                val isSolve = state.modifier == ModifierState.SHIFT
                if (state.naturalEditor.isEmpty) {
                    return state.copy(modifier = ModifierState.NONE, statusNotice = if (isSolve) "SOLVE: Enter eq" else "CALC: Enter expr")
                }
                val vars = try {
                    ExpressionEvaluator.collectVariables(NaturalMathCompiler.compile(state.naturalEditor.root)).toList()
                } catch (_: CalculatorException) {
                    listOf("x")
                }.ifEmpty { listOf("x") }
                state.copy(
                    modifier = ModifierState.NONE,
                    calcPrompt = CalcPromptState(isSolve = isSolve, variables = vars),
                    statusNotice = if (isSolve) "SOLVE ${vars.first()}?" else "${vars.first()}?",
                )
            }
            KeyId.M_PLUS -> {
                if (state.modifier == ModifierState.ALPHA) {
                    insertSymbolAndSync(state, "M", TokenKind.VARIABLE)
                } else {
                    val currentVal = state.lastResult ?: evaluateCurrentOrNull(state) ?: MathNumber.Rational.ZERO
                    val isSub = state.modifier == ModifierState.SHIFT
                    val nextMem = if (isSub) state.memory.subFromIndependent(currentVal) else state.memory.addToIndependent(currentVal)
                    state.copy(
                        modifier = ModifierState.NONE,
                        memory = nextMem,
                        statusNotice = "${if (isSub) "M-" else "M+"} (${ResultFormatterImpl.format(nextMem.valueOf(MemorySlot.M), state.settings)})",
                    )
                }
            }
            KeyId.DIGIT_7 -> if (state.modifier == ModifierState.SHIFT) openConstantsList(state) else insertSymbolAndSync(state, "7", TokenKind.DIGIT)
            KeyId.DIGIT_8 -> if (state.modifier == ModifierState.SHIFT) openConversionsList(state) else insertSymbolAndSync(state, "8", TokenKind.DIGIT)
            KeyId.DIGIT_9 -> if (state.modifier == ModifierState.SHIFT) openResetList(state) else insertSymbolAndSync(state, "9", TokenKind.DIGIT)
            KeyId.FRAC -> if (state.settings.ioFormat.isMathInput) {
                if (state.modifier == ModifierState.SHIFT) {
                    state.copy(naturalEditor = state.naturalEditor.insertMixedFraction(), editor = state.editor.insert(DisplayToken("ab/c", TokenKind.SYMBOL)), modifier = ModifierState.NONE)
                } else {
                    state.copy(naturalEditor = state.naturalEditor.insertFraction(), editor = state.editor.insert(DisplayToken("⁄", TokenKind.OPERATOR)), modifier = ModifierState.NONE)
                }
            } else {
                insertSymbolAndSync(state, "/", TokenKind.OPERATOR)
            }
            KeyId.SQRT -> if (state.settings.ioFormat.isMathInput && state.modifier == ModifierState.NONE) {
                state.copy(naturalEditor = state.naturalEditor.insertSqrt(), editor = state.editor.insert(DisplayToken("√(", TokenKind.FUNCTION)), modifier = ModifierState.NONE)
            } else {
                val tok = if (state.modifier == ModifierState.SHIFT) "∛(" else "√("
                insertSymbolAndSync(state, tok, TokenKind.FUNCTION)
            }
            KeyId.X_POW -> if (state.settings.ioFormat.isMathInput) {
                if (state.modifier == ModifierState.SHIFT) {
                    state.copy(naturalEditor = state.naturalEditor.insertNthRoot(), editor = state.editor.insert(DisplayToken("ⁿ√(", TokenKind.FUNCTION)), modifier = ModifierState.NONE)
                } else {
                    state.copy(naturalEditor = state.naturalEditor.insertPower(), editor = state.editor.insert(DisplayToken("^(", TokenKind.OPERATOR)), modifier = ModifierState.NONE)
                }
            } else {
                insertSymbolAndSync(state, "^(", TokenKind.OPERATOR)
            }
            KeyId.LOG_BASE -> if (state.settings.ioFormat.isMathInput && state.modifier == ModifierState.NONE) {
                state.copy(naturalEditor = state.naturalEditor.insertLogBase(), editor = state.editor.insert(DisplayToken("log(", TokenKind.FUNCTION)), modifier = ModifierState.NONE)
            } else {
                val tok = if (state.modifier == ModifierState.SHIFT) "10^(" else "log("
                insertSymbolAndSync(state, tok, TokenKind.FUNCTION)
            }
            KeyId.INTEGRAL -> if (state.settings.ioFormat.isMathInput && state.modifier == ModifierState.NONE) {
                state.copy(naturalEditor = state.naturalEditor.insertIntegral(), editor = state.editor.insert(DisplayToken("∫(", TokenKind.FUNCTION)), modifier = ModifierState.NONE)
            } else if (state.settings.ioFormat.isMathInput && state.modifier == ModifierState.SHIFT) {
                state.copy(naturalEditor = state.naturalEditor.insertDerivative(), editor = state.editor.insert(DisplayToken("d/dx(", TokenKind.FUNCTION)), modifier = ModifierState.NONE)
            } else {
                val tok = if (state.modifier == ModifierState.ALPHA) ":" else "∫("
                insertSymbolAndSync(state, tok, TokenKind.SYMBOL)
            }
            KeyId.EQUALS -> evaluateSynchronously(state)
            else -> {
                val tokenText = when (state.modifier) {
                    ModifierState.SHIFT -> spec.shiftToken ?: spec.primaryToken
                    ModifierState.ALPHA -> spec.alphaToken ?: spec.primaryToken
                    else -> spec.primaryToken
                }
                if (tokenText != null) {
                    val kind = classifyToken(spec.category, state.modifier, tokenText)
                    insertSymbolAndSync(state, tokenText, kind)
                } else {
                    state.copy(modifier = ModifierState.NONE)
                }
            }
        }
    }

    private fun handleCalcPromptKey(state: CalculatorState, prompt: CalcPromptState, keyId: KeyId): CalculatorState {
        return when (keyId) {
            KeyId.AC -> state.copy(calcPrompt = null, statusNotice = null)
            KeyId.DEL -> state.copy(calcPrompt = prompt.copy(inputText = prompt.inputText.dropLast(1)))
            KeyId.EQUALS -> {
                val entered = if (prompt.inputText.isBlank()) {
                    MathNumber.Rational.ZERO
                } else {
                    try {
                        ExpressionEvaluator.evaluate(
                            com.calc580.core.parser.PrattParser.parse(prompt.inputText),
                            EvaluationContext(settings = state.settings, memory = state.memory),
                        )
                    } catch (e: CalculatorException) {
                        return state.copy(calcPrompt = null, overlay = ScreenOverlay.ErrorDialog(e.error))
                    }
                }
                val nextBindings = prompt.bindings + (prompt.currentVariable to entered)
                if (prompt.isSolve) {
                    return try {
                        val ast = NaturalMathCompiler.compile(state.naturalEditor.root)
                        val root = ExpressionEvaluator.solveEquation(
                            equation = ast,
                            initialGuess = entered.toDouble(),
                            variableName = prompt.currentVariable,
                            context = EvaluationContext(settings = state.settings, memory = state.memory, localBindings = nextBindings),
                        )
                        val formatted = "${prompt.currentVariable}=${ResultFormatterImpl.format(root, state.settings, forceDecimal = true)}"
                        finalizeEvaluation(state.copy(calcPrompt = null), root, formatted)
                    } catch (e: CalculatorException) {
                        state.copy(calcPrompt = null, overlay = ScreenOverlay.ErrorDialog(e.error))
                    }
                } else if (prompt.currentIndex < prompt.variables.lastIndex) {
                    val nextIdx = prompt.currentIndex + 1
                    state.copy(
                        calcPrompt = prompt.copy(currentIndex = nextIdx, inputText = "", bindings = nextBindings),
                        statusNotice = "${prompt.variables[nextIdx]}?",
                    )
                } else {
                    try {
                        val ast = NaturalMathCompiler.compile(state.naturalEditor.root)
                        val res = ExpressionEvaluator.evaluate(
                            ast,
                            EvaluationContext(settings = state.settings, memory = state.memory, localBindings = nextBindings),
                        )
                        finalizeEvaluation(state.copy(calcPrompt = null), res, ResultFormatterImpl.format(res, state.settings))
                    } catch (e: CalculatorException) {
                        state.copy(calcPrompt = null, overlay = ScreenOverlay.ErrorDialog(e.error))
                    }
                }
            }
            else -> {
                val spec = Fx580KeyboardLayout.specOf(keyId)
                val txt = spec.primaryToken ?: return state
                state.copy(
                    calcPrompt = prompt.copy(inputText = prompt.inputText + txt),
                    statusNotice = "${prompt.currentVariable}? ${prompt.inputText + txt}",
                )
            }
        }
    }

    fun evaluateSynchronously(state: CalculatorState): CalculatorState {
        if (state.naturalEditor.isEmpty) {
            return state.copy(modifier = ModifierState.NONE)
        }
        return try {
            val result: MathNumber = when (state.mode) {
                CalculatorMode.VERIFY -> {
                    val ok = VerifyEngine.verifyExpression(state.naturalEditor.toPlainText(), state.settings)
                    MathNumber.BooleanResult(ok)
                }
                CalculatorMode.BASE_N -> {
                    val parsed = BaseNEngine.parse(state.naturalEditor.toPlainText(), state.baseNBase)
                    val formatted = BaseNEngine.format(parsed, state.baseNBase)
                    return state.copy(
                        modifier = ModifierState.NONE,
                        lastResult = MathNumber.Rational.of(parsed.toLong()),
                        resultPreview = formatted,
                        historyPreview = state.naturalEditor.toPlainText(),
                        statusNotice = state.baseNBase.indicator,
                    )
                }
                else -> {
                    val ast = NaturalMathCompiler.compile(state.naturalEditor.root)
                    ExpressionEvaluator.evaluate(
                        ast,
                        EvaluationContext(settings = state.settings, memory = state.memory),
                    )
                }
            }
            val forceDec = state.settings.ioFormat == InputOutputFormat.MATH_DEC || state.settings.ioFormat == InputOutputFormat.LINE_DEC
            val formatted = ResultFormatterImpl.format(result, state.settings, forceDecimal = forceDec)
            finalizeEvaluation(state, result, formatted)
        } catch (e: CalculatorException) {
            state.copy(
                modifier = ModifierState.NONE,
                isEvaluating = false,
                overlay = ScreenOverlay.ErrorDialog(e.error),
            )
        }
    }

    private fun finalizeEvaluation(state: CalculatorState, result: MathNumber, formatted: String): CalculatorState {
        val exprText = state.naturalEditor.toPlainText()
        val entry = HistoryEntry(
            expressionText = exprText,
            editorSnapshot = state.naturalEditor,
            result = result,
            formattedResult = formatted,
        )
        val newHistory = (state.history + entry).takeLast(30)
        return state.copy(
            modifier = ModifierState.NONE,
            memory = state.memory.recordAnswer(result),
            lastResult = result,
            history = newHistory,
            historyIndex = -1,
            historyPreview = exprText.ifBlank { state.historyPreview },
            resultPreview = formatted,
            forceDecimalDisplay = state.settings.ioFormat == InputOutputFormat.MATH_DEC || state.settings.ioFormat == InputOutputFormat.LINE_DEC,
            engShift = 0,
            showPrimeFactors = false,
            showDms = false,
            isEvaluating = false,
            justEvaluated = true,
            statusNotice = null,
        )
    }

    private fun evaluateCurrentOrNull(state: CalculatorState): MathNumber? = try {
        if (state.naturalEditor.isEmpty) null
        else ExpressionEvaluator.evaluate(
            NaturalMathCompiler.compile(state.naturalEditor.root),
            EvaluationContext(settings = state.settings, memory = state.memory),
        )
    } catch (_: CalculatorException) {
        null
    }

    private fun replayHistory(state: CalculatorState, older: Boolean): CalculatorState {
        if (state.history.isEmpty()) return state.copy(modifier = ModifierState.NONE)
        val nextIdx = if (older) {
            if (state.historyIndex < 0) state.history.lastIndex else (state.historyIndex - 1).coerceAtLeast(0)
        } else {
            if (state.historyIndex < 0) return state.copy(modifier = ModifierState.NONE)
            (state.historyIndex + 1).coerceAtMost(state.history.lastIndex)
        }
        val entry = state.history[nextIdx]
        return state.copy(
            modifier = ModifierState.NONE,
            historyIndex = nextIdx,
            naturalEditor = entry.editorSnapshot,
            resultPreview = entry.formattedResult,
            lastResult = entry.result,
            historyPreview = entry.expressionText,
        )
    }

    private fun openConstantsList(state: CalculatorState): CalculatorState = state.copy(
        modifier = ModifierState.NONE,
        overlay = ScreenOverlay.SelectionList(
            titleEn = "Scientific Constants",
            titleVi = "Hằng số khoa học",
            items = MathConstants.scientificConstants.take(12).mapIndexed { i, c ->
                SelectionListItem("${i + 1}", "${c.symbol} (${c.nameEn})", "${c.symbol} (${c.nameVi})", valuePayload = c.value.toString())
            },
            listKind = SelectionListKind.CONSTANTS,
        ),
    )

    private fun openConversionsList(state: CalculatorState): CalculatorState = state.copy(
        modifier = ModifierState.NONE,
        overlay = ScreenOverlay.SelectionList(
            titleEn = "Unit Conversions",
            titleVi = "Chuyển đổi đơn vị",
            items = MathConstants.unitConversions.take(12).mapIndexed { i, c ->
                SelectionListItem("${i + 1}", c.label, c.label)
            },
            listKind = SelectionListKind.CONVERSIONS,
        ),
    )

    private fun openResetList(state: CalculatorState): CalculatorState = state.copy(
        modifier = ModifierState.NONE,
        overlay = ScreenOverlay.SelectionList(
            titleEn = "Reset",
            titleVi = "Đặt lại (Reset)",
            items = listOf(
                SelectionListItem("1", "Setup Data", "Dữ liệu cài đặt"),
                SelectionListItem("2", "Memory", "Bộ nhớ"),
                SelectionListItem("3", "Initialize All", "Khởi tạo tất cả"),
            ),
            listKind = SelectionListKind.RESET,
        ),
    )

    private fun insertSymbolAndSync(state: CalculatorState, text: String, kind: TokenKind): CalculatorState {
        // Real ClassWiz behavior: after pressing '=', typing a fresh digit/constant/var/function starts a new expression,
        // while typing an operator continues using Ans.
        val isContinuationOp = kind == TokenKind.OPERATOR || text.trim() == "nPr" || text.trim() == "nCr"
        val baseNat = if (state.justEvaluated) {
            if (isContinuationOp) NaturalMathEditor().insertSymbol("Ans") else NaturalMathEditor()
        } else {
            state.naturalEditor
        }
        val baseEd = if (state.justEvaluated) {
            if (isContinuationOp) state.editor.clear().insert(DisplayToken("Ans", TokenKind.VARIABLE)) else state.editor.clear()
        } else {
            state.editor
        }
        return state.copy(
            editor = baseEd.insert(DisplayToken(text, kind)),
            naturalEditor = baseNat.insertSymbol(text),
            modifier = ModifierState.NONE,
            statusNotice = null,
            resultPreview = null,
            forceDecimalDisplay = false,
            engShift = 0,
            showPrimeFactors = false,
            showDms = false,
            justEvaluated = false,
        )
    }

    private fun classifyToken(category: KeyCategory, modifier: ModifierState, text: String): TokenKind =
        when {
            modifier == ModifierState.ALPHA && text.length == 1 && text[0].isLetter() -> TokenKind.VARIABLE
            category == KeyCategory.NUMERIC && text.all { it.isDigit() || it == '.' } -> TokenKind.DIGIT
            category == KeyCategory.OPERATOR -> TokenKind.OPERATOR
            text == "(" || text == ")" -> TokenKind.PAREN
            text == "π" || text == "e" || text == "i" -> TokenKind.CONSTANT
            text.endsWith("(") -> TokenKind.FUNCTION
            else -> TokenKind.SYMBOL
        }
}
