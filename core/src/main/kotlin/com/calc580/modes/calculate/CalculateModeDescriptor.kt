package com.calc580.modes.calculate

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val CalculateModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.CALCULATE,
    nameEn = "Calculate",
    nameVi = "Tính toán thường",
    shortBadge = "COMP",
    iconType = ModeIconType.CALCULATE,
    implementationPhase = "Phase 2",
    optnItems = listOf(
        OptnMenuItem("1", "Hyperbolic Func", "Hàm Hyperbolic", "Phase 2", verified = true),
        OptnMenuItem("2", "Angle Unit", "Đơn vị góc", "Phase 2", verified = true),
        OptnMenuItem("3", "Engineer Symbol", "Ký hiệu kỹ thuật", "Phase 2", verified = true),
        OptnMenuItem("4", "Probability (UNVERIFIED pos.)", "Xác suất", "Phase 2", verified = false),
    ),
)
