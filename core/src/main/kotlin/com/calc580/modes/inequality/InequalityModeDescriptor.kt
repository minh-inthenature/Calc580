package com.calc580.modes.inequality

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val InequalityModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.INEQUALITY,
    nameEn = "Inequality",
    nameVi = "Bất phương trình",
    shortBadge = "INEQ",
    iconType = ModeIconType.INEQUALITY,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Degree 2", "Bậc 2", "Phase 3", verified = true),
        OptnMenuItem("2", "Degree 3", "Bậc 3", "Phase 3", verified = true),
        OptnMenuItem("3", "Degree 4", "Bậc 4", "Phase 3", verified = true),
    ),
)
