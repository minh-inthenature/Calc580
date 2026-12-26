package com.calc580.calculator.editor

/**
 * Immutable 2D Natural Textbook Expression Editor supporting nested templates,
 * structural cursor navigation (Left/Right/Up/Down), intelligent deletion,
 * overwrite (INS) mode, and undo stack.
 */
data class NaturalMathEditor(
    val root: MathSequence = MathSequence(),
    val cursor: StructuralCursor = StructuralCursor(),
    val insertMode: Boolean = false,
    val undoStack: List<EditorSnapshot> = emptyList(),
) {
    val isEmpty: Boolean get() = root.isEmpty

    val canMoveLeft: Boolean
        get() = cursor.offset > 0 || cursor.path.isNotEmpty()

    val canMoveRight: Boolean
        get() {
            val seq = sequenceAt(root, cursor.path)
            return cursor.offset < seq.items.size || cursor.path.isNotEmpty()
        }

    fun toPlainText(): String = root.toPlainText()

    private fun pushUndo(): List<EditorSnapshot> {
        val snap = EditorSnapshot(root, cursor)
        return (undoStack + snap).takeLast(32)
    }

    fun insertSymbol(text: String): NaturalMathEditor {
        val seq = sequenceAt(root, cursor.path)
        val safeOff = cursor.offset.coerceIn(0, seq.items.size)
        val list = seq.items.toMutableList()
        val sym = MathItem.SymbolItem(text)
        if (insertMode && safeOff < list.size) {
            list[safeOff] = sym
        } else {
            list.add(safeOff, sym)
        }
        val newRoot = updateSequenceAt(root, cursor.path, MathSequence(list))
        return copy(
            root = newRoot,
            cursor = cursor.copy(offset = safeOff + 1),
            undoStack = pushUndo(),
        )
    }

    fun insertTemplate(item: MathItem, initialSlot: Int = 0): NaturalMathEditor {
        val seq = sequenceAt(root, cursor.path)
        val safeOff = cursor.offset.coerceIn(0, seq.items.size)
        val list = seq.items.toMutableList()
        list.add(safeOff, item)
        val newRoot = updateSequenceAt(root, cursor.path, MathSequence(list))
        return if (item.slotCount > 0) {
            val targetSlot = initialSlot.coerceIn(0, item.slotCount - 1)
            copy(
                root = newRoot,
                cursor = StructuralCursor(
                    path = cursor.path + CursorPathStep(safeOff, targetSlot),
                    offset = 0,
                ),
                undoStack = pushUndo(),
            )
        } else {
            copy(root = newRoot, cursor = cursor.copy(offset = safeOff + 1), undoStack = pushUndo())
        }
    }

    fun insertFraction(): NaturalMathEditor {
        // Grab preceding contiguous digits/symbols as numerator if any?
        val seq = sequenceAt(root, cursor.path)
        val safeOff = cursor.offset.coerceIn(0, seq.items.size)
        val numItems = mutableListOf<MathItem>()
        var start = safeOff
        while (start > 0) {
            val prev = seq.items[start - 1]
            if (prev is MathItem.SymbolItem && prev.text.all { it.isDigit() || it == '.' }) {
                numItems.add(0, prev)
                start--
            } else {
                break
            }
        }
        val list = seq.items.toMutableList()
        repeat(numItems.size) { list.removeAt(start) }
        val frac = MathItem.FractionItem(numerator = MathSequence(numItems), denominator = MathSequence())
        list.add(start, frac)
        val newRoot = updateSequenceAt(root, cursor.path, MathSequence(list))
        val targetSlot = if (numItems.isNotEmpty()) 1 else 0
        return copy(
            root = newRoot,
            cursor = StructuralCursor(path = cursor.path + CursorPathStep(start, targetSlot), offset = 0),
            undoStack = pushUndo(),
        )
    }

    fun insertMixedFraction(): NaturalMathEditor =
        insertTemplate(MathItem.MixedFractionItem(), initialSlot = 0)

    fun insertSqrt(): NaturalMathEditor =
        insertTemplate(MathItem.SqrtItem(), initialSlot = 0)

    fun insertNthRoot(): NaturalMathEditor =
        insertTemplate(MathItem.NthRootItem(), initialSlot = 0)

    fun insertPower(): NaturalMathEditor {
        val seq = sequenceAt(root, cursor.path)
        val safeOff = cursor.offset.coerceIn(0, seq.items.size)
        // Grab previous atom as base if available
        return if (safeOff > 0) {
            val prev = seq.items[safeOff - 1]
            val baseItems = mutableListOf<MathItem>()
            var start = safeOff
            if (prev is MathItem.SymbolItem && prev.text.all { it.isDigit() || it == '.' }) {
                while (start > 0) {
                    val p = seq.items[start - 1]
                    if (p is MathItem.SymbolItem && p.text.all { it.isDigit() || it == '.' }) {
                        baseItems.add(0, p)
                        start--
                    } else break
                }
            } else {
                baseItems.add(prev)
                start = safeOff - 1
            }
            val list = seq.items.toMutableList()
            repeat(baseItems.size) { list.removeAt(start) }
            val powItem = MathItem.PowerItem(base = MathSequence(baseItems), exponent = MathSequence())
            list.add(start, powItem)
            val newRoot = updateSequenceAt(root, cursor.path, MathSequence(list))
            copy(
                root = newRoot,
                cursor = StructuralCursor(path = cursor.path + CursorPathStep(start, 1), offset = 0),
                undoStack = pushUndo(),
            )
        } else {
            insertTemplate(MathItem.PowerItem(), initialSlot = 0)
        }
    }

    fun insertLogBase(): NaturalMathEditor = insertTemplate(MathItem.LogBaseItem(), initialSlot = 0)
    fun insertAbs(): NaturalMathEditor = insertTemplate(MathItem.AbsItem(), initialSlot = 0)
    fun insertIntegral(): NaturalMathEditor = insertTemplate(MathItem.IntegralItem(), initialSlot = 0)
    fun insertDerivative(): NaturalMathEditor = insertTemplate(MathItem.DerivativeItem(), initialSlot = 0)
    fun insertSummation(): NaturalMathEditor = insertTemplate(MathItem.SummationItem(), initialSlot = 0)
    fun insertProduct(): NaturalMathEditor = insertTemplate(MathItem.ProductItem(), initialSlot = 0)

    fun moveLeft(): NaturalMathEditor {
        val seq = sequenceAt(root, cursor.path)
        if (cursor.offset > 0) {
            val prevIdx = cursor.offset - 1
            val prevItem = seq.items[prevIdx]
            return if (prevItem.slotCount > 0) {
                val lastSlot = prevItem.slotCount - 1
                copy(
                    cursor = StructuralCursor(
                        path = cursor.path + CursorPathStep(prevIdx, lastSlot),
                        offset = prevItem.slots[lastSlot].items.size,
                    ),
                )
            } else {
                copy(cursor = cursor.copy(offset = prevIdx))
            }
        }
        // At start of slot: step to previous slot or exit template left
        if (cursor.path.isNotEmpty()) {
            val lastStep = cursor.path.last()
            val parentPath = cursor.path.dropLast(1)
            val parentItem = sequenceAt(root, parentPath).items[lastStep.itemIndex]
            return if (lastStep.slotIndex > 0) {
                val prevSlot = lastStep.slotIndex - 1
                copy(
                    cursor = StructuralCursor(
                        path = parentPath + CursorPathStep(lastStep.itemIndex, prevSlot),
                        offset = parentItem.slots[prevSlot].items.size,
                    ),
                )
            } else {
                copy(cursor = StructuralCursor(path = parentPath, offset = lastStep.itemIndex))
            }
        }
        return this
    }

    fun moveRight(): NaturalMathEditor {
        val seq = sequenceAt(root, cursor.path)
        if (cursor.offset < seq.items.size) {
            val nextItem = seq.items[cursor.offset]
            return if (nextItem.slotCount > 0) {
                copy(
                    cursor = StructuralCursor(
                        path = cursor.path + CursorPathStep(cursor.offset, 0),
                        offset = 0,
                    ),
                )
            } else {
                copy(cursor = cursor.copy(offset = cursor.offset + 1))
            }
        }
        // At end of slot: move to next slot or exit template right
        if (cursor.path.isNotEmpty()) {
            val lastStep = cursor.path.last()
            val parentPath = cursor.path.dropLast(1)
            val parentItem = sequenceAt(root, parentPath).items[lastStep.itemIndex]
            return if (lastStep.slotIndex < parentItem.slotCount - 1) {
                val nextSlot = lastStep.slotIndex + 1
                copy(
                    cursor = StructuralCursor(
                        path = parentPath + CursorPathStep(lastStep.itemIndex, nextSlot),
                        offset = 0,
                    ),
                )
            } else {
                copy(cursor = StructuralCursor(path = parentPath, offset = lastStep.itemIndex + 1))
            }
        }
        return this
    }

    fun moveUp(): NaturalMathEditor? {
        if (cursor.path.isEmpty()) return null
        val lastStep = cursor.path.last()
        val parentPath = cursor.path.dropLast(1)
        val parentItem = sequenceAt(root, parentPath).items[lastStep.itemIndex]
        val targetSlot: Int? = when (parentItem) {
            is MathItem.FractionItem -> if (lastStep.slotIndex == 1) 0 else null
            is MathItem.MixedFractionItem -> if (lastStep.slotIndex == 2) 1 else null
            is MathItem.IntegralItem, is MathItem.SummationItem, is MathItem.ProductItem ->
                if (lastStep.slotIndex == 1) 2 else if (lastStep.slotIndex == 0) 2 else null
            is MathItem.PowerItem -> if (lastStep.slotIndex == 0) 1 else null
            is MathItem.LogBaseItem -> if (lastStep.slotIndex == 0) 1 else null
            else -> null
        }
        return targetSlot?.let {
            copy(
                cursor = StructuralCursor(
                    path = parentPath + CursorPathStep(lastStep.itemIndex, it),
                    offset = parentItem.slots[it].items.size.coerceAtMost(cursor.offset),
                ),
            )
        }
    }

    fun moveDown(): NaturalMathEditor? {
        if (cursor.path.isEmpty()) return null
        val lastStep = cursor.path.last()
        val parentPath = cursor.path.dropLast(1)
        val parentItem = sequenceAt(root, parentPath).items[lastStep.itemIndex]
        val targetSlot: Int? = when (parentItem) {
            is MathItem.FractionItem -> if (lastStep.slotIndex == 0) 1 else null
            is MathItem.MixedFractionItem -> if (lastStep.slotIndex == 1) 2 else null
            is MathItem.IntegralItem, is MathItem.SummationItem, is MathItem.ProductItem ->
                if (lastStep.slotIndex == 2) 1 else null
            is MathItem.PowerItem -> if (lastStep.slotIndex == 1) 0 else null
            is MathItem.LogBaseItem -> if (lastStep.slotIndex == 1) 0 else null
            else -> null
        }
        return targetSlot?.let {
            copy(
                cursor = StructuralCursor(
                    path = parentPath + CursorPathStep(lastStep.itemIndex, it),
                    offset = parentItem.slots[it].items.size.coerceAtMost(cursor.offset),
                ),
            )
        }
    }

    fun deleteBackward(): NaturalMathEditor {
        val seq = sequenceAt(root, cursor.path)
        if (cursor.offset > 0) {
            val prevIdx = cursor.offset - 1
            val prev = seq.items[prevIdx]
            // Intelligent deletion: if previous item is a template with content, enter it instead of wiping
            if (prev.slotCount > 0 && prev.slots.any { !it.isEmpty }) {
                val lastSlot = prev.slotCount - 1
                return copy(
                    cursor = StructuralCursor(
                        path = cursor.path + CursorPathStep(prevIdx, lastSlot),
                        offset = prev.slots[lastSlot].items.size,
                    ),
                )
            }
            val list = seq.items.toMutableList()
            list.removeAt(prevIdx)
            val newRoot = updateSequenceAt(root, cursor.path, MathSequence(list))
            return copy(
                root = newRoot,
                cursor = cursor.copy(offset = prevIdx),
                undoStack = pushUndo(),
            )
        }
        // At start of a slot: unwrap template if empty or merge non-empty slot upward
        if (cursor.path.isNotEmpty()) {
            val lastStep = cursor.path.last()
            val parentPath = cursor.path.dropLast(1)
            val parentSeq = sequenceAt(root, parentPath)
            val parentItem = parentSeq.items[lastStep.itemIndex]
            val list = parentSeq.items.toMutableList()
            list.removeAt(lastStep.itemIndex)
            val kept = parentItem.slots.firstOrNull { !it.isEmpty }?.items.orEmpty()
            list.addAll(lastStep.itemIndex, kept)
            val newRoot = updateSequenceAt(root, parentPath, MathSequence(list))
            return copy(
                root = newRoot,
                cursor = StructuralCursor(path = parentPath, offset = lastStep.itemIndex + kept.size),
                undoStack = pushUndo(),
            )
        }
        return this
    }

    fun toggleInsertMode(): NaturalMathEditor = copy(insertMode = !insertMode)

    fun undo(): NaturalMathEditor {
        if (undoStack.isEmpty()) return this
        val last = undoStack.last()
        return copy(
            root = last.root,
            cursor = last.cursor,
            undoStack = undoStack.dropLast(1),
        )
    }

    fun clear(): NaturalMathEditor = NaturalMathEditor(undoStack = pushUndo())

    companion object {
        fun sequenceAt(root: MathSequence, path: List<CursorPathStep>): MathSequence {
            var cur = root
            for (step in path) {
                val item = cur.items.getOrNull(step.itemIndex) ?: return cur
                cur = item.slots.getOrNull(step.slotIndex) ?: return cur
            }
            return cur
        }

        fun updateSequenceAt(
            root: MathSequence,
            path: List<CursorPathStep>,
            replacement: MathSequence,
        ): MathSequence {
            if (path.isEmpty()) return replacement
            val step = path.first()
            val list = root.items.toMutableList()
            if (step.itemIndex !in list.indices) return root
            val item = list[step.itemIndex]
            val updatedChild = updateSequenceAt(item.slots[step.slotIndex], path.drop(1), replacement)
            list[step.itemIndex] = item.withSlot(step.slotIndex, updatedChild)
            return MathSequence(list)
        }

        fun fromPlainString(text: String): NaturalMathEditor {
            val items = text.map { MathItem.SymbolItem(it.toString()) }
            return NaturalMathEditor(
                root = MathSequence(items),
                cursor = StructuralCursor(offset = items.size),
            )
        }
    }
}
