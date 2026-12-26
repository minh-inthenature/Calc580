package com.calc580.modes.statistics

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val StatisticsModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.STATISTICS,
    nameEn = "Statistics",
    nameVi = "Thống kê",
    shortBadge = "STAT",
    iconType = ModeIconType.STATISTICS,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Select Type", "Chọn loại thống kê", "Phase 3", verified = true),
        OptnMenuItem("2", "Data", "Dữ liệu", "Phase 3", verified = true),
        OptnMenuItem("3", "1-Variable / 2-Variable", "Tính toán 1/2 biến", "Phase 3", verified = true),
        OptnMenuItem("4", "Summation / MinMax", "Tổng / Cực trị", "Phase 3", verified = false),
    ),
)
