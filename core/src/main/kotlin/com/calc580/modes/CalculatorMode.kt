package com.calc580.modes

import com.calc580.core.settings.Language
import com.calc580.modes.basen.BaseNModeDescriptor
import com.calc580.modes.calculate.CalculateModeDescriptor
import com.calc580.modes.complex.ComplexModeDescriptor
import com.calc580.modes.distribution.DistributionModeDescriptor
import com.calc580.modes.equation.EquationModeDescriptor
import com.calc580.modes.inequality.InequalityModeDescriptor
import com.calc580.modes.matrix.MatrixModeDescriptor
import com.calc580.modes.ratio.RatioModeDescriptor
import com.calc580.modes.statistics.StatisticsModeDescriptor
import com.calc580.modes.table.TableModeDescriptor
import com.calc580.modes.vector.VectorModeDescriptor
import com.calc580.modes.verify.VerifyModeDescriptor

/**
 * All 12 Casio fx-580VN X ClassWiz modes in official MENU order (1..9, A, B, C).
 */
enum class CalculatorMode(
    val shortcutCode: String,
    val gridIndex: Int,
) {
    CALCULATE("1", 0),
    COMPLEX("2", 1),
    BASE_N("3", 2),
    MATRIX("4", 3),
    VECTOR("5", 4),
    STATISTICS("6", 5),
    DISTRIBUTION("7", 6),
    TABLE("8", 7),
    EQUATION("9", 8),
    INEQUALITY("A", 9),
    VERIFY("B", 10),
    RATIO("C", 11);

    val descriptor: ModeDescriptor
        get() = when (this) {
            CALCULATE -> CalculateModeDescriptor
            COMPLEX -> ComplexModeDescriptor
            BASE_N -> BaseNModeDescriptor
            MATRIX -> MatrixModeDescriptor
            VECTOR -> VectorModeDescriptor
            STATISTICS -> StatisticsModeDescriptor
            DISTRIBUTION -> DistributionModeDescriptor
            TABLE -> TableModeDescriptor
            EQUATION -> EquationModeDescriptor
            INEQUALITY -> InequalityModeDescriptor
            VERIFY -> VerifyModeDescriptor
            RATIO -> RatioModeDescriptor
        }

    fun title(language: Language): String = descriptor.title(language)

    companion object {
        fun fromShortcut(code: String): CalculatorMode? =
            entries.firstOrNull { it.shortcutCode.equals(code, ignoreCase = true) }

        fun fromGridIndex(index: Int): CalculatorMode =
            entries.getOrElse(index.coerceIn(0, entries.lastIndex)) { CALCULATE }
    }
}

data class OptnMenuItem(
    val indexLabel: String,
    val labelEn: String,
    val labelVi: String,
    val targetPhase: String = "Phase 2/3",
    val verified: Boolean = false,
) {
    fun label(language: Language): String = if (language == Language.VI) labelVi else labelEn
}

data class ModeDescriptor(
    val mode: CalculatorMode,
    val nameEn: String,
    val nameVi: String,
    val shortBadge: String,
    val iconType: ModeIconType,
    val optnItems: List<OptnMenuItem>,
    val implementationPhase: String,
) {
    fun title(language: Language): String = if (language == Language.VI) nameVi else nameEn
}

enum class ModeIconType {
    CALCULATE,
    COMPLEX,
    BASE_N,
    MATRIX,
    VECTOR,
    STATISTICS,
    DISTRIBUTION,
    TABLE,
    EQUATION,
    INEQUALITY,
    VERIFY,
    RATIO,
}
