package com.calc580.modes.basen

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val BaseNModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.BASE_N,
    nameEn = "Base-N",
    nameVi = "Hệ đếm cơ số N",
    shortBadge = "BASE",
    iconType = ModeIconType.BASE_N,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "and / or / xor", "Logic and/or/xor", "Phase 3", verified = true),
        OptnMenuItem("2", "xnor / Not / Neg", "Logic xnor/Not/Neg", "Phase 3", verified = true),
        OptnMenuItem("3", "Base Prefix (d/h/b/o)", "Tiền tố cơ số", "Phase 3", verified = true),
    ),
)
