package com.calc580.modes.matrix

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val MatrixModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.MATRIX,
    nameEn = "Matrix",
    nameVi = "Ma trận",
    shortBadge = "MAT",
    iconType = ModeIconType.MATRIX,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Define Matrix", "Tạo ma trận", "Phase 3", verified = true),
        OptnMenuItem("2", "Edit Matrix", "Sửa ma trận", "Phase 3", verified = true),
        OptnMenuItem("3", "Matrix Calc", "Tính toán ma trận", "Phase 3", verified = true),
        OptnMenuItem("4", "MatA..MatD / Det / Trn", "MatA..MatD / Định thức", "Phase 3", verified = false),
    ),
)
