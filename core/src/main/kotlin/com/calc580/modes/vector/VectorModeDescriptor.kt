package com.calc580.modes.vector

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val VectorModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.VECTOR,
    nameEn = "Vector",
    nameVi = "Véc-tơ",
    shortBadge = "VCT",
    iconType = ModeIconType.VECTOR,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Define Vector", "Tạo véc-tơ", "Phase 3", verified = true),
        OptnMenuItem("2", "Edit Vector", "Sửa véc-tơ", "Phase 3", verified = true),
        OptnMenuItem("3", "Vector Calc", "Tính toán véc-tơ", "Phase 3", verified = true),
        OptnMenuItem("4", "Dot / Angle / Unit", "Tích vô hướng / Góc", "Phase 3", verified = false),
    ),
)
