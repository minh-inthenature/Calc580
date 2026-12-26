package com.calc580.modes.table

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val TableModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.TABLE,
    nameEn = "Table",
    nameVi = "Bảng giá trị",
    shortBadge = "TABLE",
    iconType = ModeIconType.TABLE,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "f(x) / g(x) Range", "Phạm vi f(x), g(x)", "Phase 3", verified = false),
        OptnMenuItem("2", "Spreadsheet Info (UNVERIFIED)", "Thông tin bảng", "Phase 3", verified = false),
    ),
)
