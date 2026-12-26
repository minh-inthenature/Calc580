package com.calc580.calculator.editor

/**
 * 2D natural textbook expression tree editable with a structural cursor.
 */
data class MathSequence(
    val items: List<MathItem> = emptyList(),
) {
    val isEmpty: Boolean get() = items.isEmpty()

    fun toPlainText(): String = items.joinToString("") { it.toPlainText() }
}

sealed interface MathItem {
    val slots: List<MathSequence>
    val slotCount: Int get() = slots.size

    fun withSlot(slotIndex: Int, value: MathSequence): MathItem
    fun toPlainText(): String

    data class SymbolItem(val text: String) : MathItem {
        override val slots: List<MathSequence> = emptyList()
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = this
        override fun toPlainText(): String = text
    }

    data class FractionItem(
        val numerator: MathSequence = MathSequence(),
        val denominator: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(numerator, denominator)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem =
            if (slotIndex == 0) copy(numerator = value) else copy(denominator = value)
        override fun toPlainText(): String = "(${numerator.toPlainText()})/(${denominator.toPlainText()})"
    }

    data class MixedFractionItem(
        val whole: MathSequence = MathSequence(),
        val numerator: MathSequence = MathSequence(),
        val denominator: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(whole, numerator, denominator)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = when (slotIndex) {
            0 -> copy(whole = value)
            1 -> copy(numerator = value)
            else -> copy(denominator = value)
        }
        override fun toPlainText(): String = "(${whole.toPlainText()}+${numerator.toPlainText()}/${denominator.toPlainText()})"
    }

    data class SqrtItem(
        val radicand: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(radicand)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = copy(radicand = value)
        override fun toPlainText(): String = "√(${radicand.toPlainText()})"
    }

    data class NthRootItem(
        val index: MathSequence = MathSequence(),
        val radicand: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(index, radicand)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem =
            if (slotIndex == 0) copy(index = value) else copy(radicand = value)
        override fun toPlainText(): String = "ⁿ√(${index.toPlainText()},${radicand.toPlainText()})"
    }

    data class PowerItem(
        val base: MathSequence = MathSequence(),
        val exponent: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(base, exponent)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem =
            if (slotIndex == 0) copy(base = value) else copy(exponent = value)
        override fun toPlainText(): String = "(${base.toPlainText()})^(${exponent.toPlainText()})"
    }

    data class LogBaseItem(
        val base: MathSequence = MathSequence(),
        val argument: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(base, argument)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem =
            if (slotIndex == 0) copy(base = value) else copy(argument = value)
        override fun toPlainText(): String = "log(${base.toPlainText()},${argument.toPlainText()})"
    }

    data class AbsItem(
        val inner: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(inner)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = copy(inner = value)
        override fun toPlainText(): String = "Abs(${inner.toPlainText()})"
    }

    data class IntegralItem(
        val integrand: MathSequence = MathSequence(),
        val lower: MathSequence = MathSequence(),
        val upper: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(integrand, lower, upper)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = when (slotIndex) {
            0 -> copy(integrand = value)
            1 -> copy(lower = value)
            else -> copy(upper = value)
        }
        override fun toPlainText(): String = "∫(${integrand.toPlainText()},${lower.toPlainText()},${upper.toPlainText()})"
    }

    data class DerivativeItem(
        val body: MathSequence = MathSequence(),
        val atX: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(body, atX)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem =
            if (slotIndex == 0) copy(body = value) else copy(atX = value)
        override fun toPlainText(): String = "d/dx(${body.toPlainText()},${atX.toPlainText()})"
    }

    data class SummationItem(
        val body: MathSequence = MathSequence(),
        val lower: MathSequence = MathSequence(),
        val upper: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(body, lower, upper)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = when (slotIndex) {
            0 -> copy(body = value)
            1 -> copy(lower = value)
            else -> copy(upper = value)
        }
        override fun toPlainText(): String = "Σ(${body.toPlainText()},${lower.toPlainText()},${upper.toPlainText()})"
    }

    data class ProductItem(
        val body: MathSequence = MathSequence(),
        val lower: MathSequence = MathSequence(),
        val upper: MathSequence = MathSequence(),
    ) : MathItem {
        override val slots: List<MathSequence> get() = listOf(body, lower, upper)
        override fun withSlot(slotIndex: Int, value: MathSequence): MathItem = when (slotIndex) {
            0 -> copy(body = value)
            1 -> copy(lower = value)
            else -> copy(upper = value)
        }
        override fun toPlainText(): String = "Π(${body.toPlainText()},${lower.toPlainText()},${upper.toPlainText()})"
    }
}

data class CursorPathStep(
    val itemIndex: Int,
    val slotIndex: Int,
)

data class StructuralCursor(
    val path: List<CursorPathStep> = emptyList(),
    val offset: Int = 0,
) {
    val isAtRoot: Boolean get() = path.isEmpty()
}

data class EditorSnapshot(
    val root: MathSequence,
    val cursor: StructuralCursor,
)
