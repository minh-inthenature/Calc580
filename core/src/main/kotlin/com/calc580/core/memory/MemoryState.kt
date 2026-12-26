package com.calc580.core.memory

import com.calc580.core.math.ExactArithmetic
import com.calc580.core.math.MathNumber

/**
 * Variable slots available on the fx-580VN X ClassWiz.
 */
enum class MemorySlot(val symbol: String) {
    A("A"),
    B("B"),
    C("C"),
    D("D"),
    E("E"),
    F("F"),
    X("x"),
    Y("y"),
    Z("z"),
    M("M"),
    ANS("Ans"),
    PRE_ANS("PreAns"),
}

/**
 * Immutable memory store holding exact MathNumber values across all variables, M, Ans, and PreAns.
 * Survival policy (matching fx-580VN X):
 * - AC, ON, PowerOff, Setup Reset: preserve all values.
 * - Mode switch away from CALCULATE: clears PreAns.
 * - Memory Reset / Initialize All: clears all values.
 */
data class MemoryState(
    val values: Map<MemorySlot, MathNumber> = emptyMap(),
    val lastStoredSlot: MemorySlot? = null,
) {
    val independentMemoryNonZero: Boolean
        get() = !valueOf(MemorySlot.M).isZero()

    val assignedSlots: Set<MemorySlot>
        get() = values.keys

    fun valueOf(slot: MemorySlot): MathNumber = values[slot] ?: MathNumber.Rational.ZERO

    fun store(slot: MemorySlot, value: MathNumber): MemoryState = copy(
        values = values + (slot to value),
        lastStoredSlot = slot,
    )

    fun markStored(slot: MemorySlot): MemoryState =
        store(slot, if (slot == MemorySlot.M) MathNumber.Rational.ONE else valueOf(slot))

    fun addToIndependent(delta: MathNumber): MemoryState {
        val next = ExactArithmetic.add(valueOf(MemorySlot.M), delta)
        return store(MemorySlot.M, next)
    }

    fun subFromIndependent(delta: MathNumber): MemoryState {
        val next = ExactArithmetic.sub(valueOf(MemorySlot.M), delta)
        return store(MemorySlot.M, next)
    }

    fun recordAnswer(ans: MathNumber): MemoryState {
        val previous = valueOf(MemorySlot.ANS)
        return copy(
            values = values + (MemorySlot.PRE_ANS to previous) + (MemorySlot.ANS to ans),
        )
    }

    fun clearPreAns(): MemoryState = copy(values = values - MemorySlot.PRE_ANS)

    fun clearAll(): MemoryState = MemoryState()
}
