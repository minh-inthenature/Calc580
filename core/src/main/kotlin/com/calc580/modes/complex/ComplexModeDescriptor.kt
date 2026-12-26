package com.calc580.modes.complex

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val ComplexModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.COMPLEX,
    nameEn = "Complex",
    nameVi = "Số phức",
    shortBadge = "CMPLX",
    iconType = ModeIconType.COMPLEX,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Argument", "Acgumen (arg)", "Phase 3", verified = true),
        OptnMenuItem("2", "Conjugate", "Số phức liên hợp", "Phase 3", verified = true),
        OptnMenuItem("3", "Real Part", "Phần thực", "Phase 3", verified = true),
        OptnMenuItem("4", "Imaginary Part", "Phần ảo", "Phase 3", verified = true),
    ),
)
