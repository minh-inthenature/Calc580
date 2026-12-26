package com.calc580.modes.verify

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val VerifyModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.VERIFY,
    nameEn = "Verify",
    nameVi = "Kiểm chứng",
    shortBadge = "VERIF",
    iconType = ModeIconType.VERIFY,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "= (Equal)", "= (Bằng)", "Phase 3", verified = true),
        OptnMenuItem("2", "≠ (Not Equal)", "≠ (Khác)", "Phase 3", verified = true),
        OptnMenuItem("3", "> / < / ≥ / ≤", "So sánh > < ≥ ≤", "Phase 3", verified = true),
    ),
)
