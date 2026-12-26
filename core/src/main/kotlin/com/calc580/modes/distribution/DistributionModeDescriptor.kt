package com.calc580.modes.distribution

import com.calc580.modes.CalculatorMode
import com.calc580.modes.ModeDescriptor
import com.calc580.modes.ModeIconType
import com.calc580.modes.OptnMenuItem

val DistributionModeDescriptor = ModeDescriptor(
    mode = CalculatorMode.DISTRIBUTION,
    nameEn = "Distribution",
    nameVi = "Phân phối",
    shortBadge = "DIST",
    iconType = ModeIconType.DISTRIBUTION,
    implementationPhase = "Phase 3",
    optnItems = listOf(
        OptnMenuItem("1", "Normal PD / CD", "Phân phối chuẩn PD/CD", "Phase 3", verified = true),
        OptnMenuItem("2", "Inverse Normal", "Phân phối chuẩn ngược", "Phase 3", verified = true),
        OptnMenuItem("3", "Binomial PD / CD", "Phân phối nhị thức", "Phase 3", verified = true),
        OptnMenuItem("4", "Poisson PD / CD", "Phân phối Poisson", "Phase 3", verified = true),
    ),
)
