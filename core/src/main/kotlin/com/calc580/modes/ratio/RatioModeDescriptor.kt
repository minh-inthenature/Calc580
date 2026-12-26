package com.calc580.modes.ratio

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val RatioModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.RATIO,
    nameEn = "Ratio",
    nameVi = "Tỉ lệ thức",
    shortBadge = "RATIO",
    iconType = ModeIconType.RATIO,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "A:B = X:D", "A:B = X:D", "Phase 3", verified = true),
        OptnMenuItem("2", "A:B = C:X", "A:B = C:X", "Phase 3", verified = true),
    ),
)
