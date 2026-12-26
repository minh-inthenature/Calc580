package com.calc580.modes.equation

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val EquationModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.EQUATION,
    nameEn = "Equation/Func",
    nameVi = "Phương trình/Hàm",
    shortBadge = "EQN",
    iconType = ModeIconType.EQUATION,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Simul Equation (2-4)", "Hệ PT bậc nhất (2-4 ẩn)", "Phase 3", verified = true),
        OptnMenuItem("2", "Polynomial (2-4)", "PT đa thức (bậc 2-4)", "Phase 3", verified = true),
    ),
)
