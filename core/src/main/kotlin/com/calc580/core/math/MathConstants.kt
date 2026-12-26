package com.calc580.core.math

import java.math.BigDecimal

data class ScientificConstant(
    val code: String,
    val symbol: String,
    val nameEn: String,
    val nameVi: String,
    val value: Double,
    val unit: String,
    val category: String,
)

data class UnitConversion(
    val code: String,
    val label: String,
    val factor: Double,
    val offset: Double = 0.0,
    val inverse: Boolean = false,
) {
    fun convert(x: Double): Double = when {
        offset != 0.0 && !inverse -> x * factor + offset
        offset != 0.0 && inverse -> (x - offset) / factor
        else -> x * factor
    }
}

/**
 * High-precision fundamental constants and reference scientific constants/conversions.
 * Reference values follow CODATA values documented for fx-580VN X compatibility (UNVERIFIED minor last-digit revisions).
 */
object MathConstants {
    val PI_BD = BigDecimal("3.1415926535897932384626433832795")
    val E_BD = BigDecimal("2.7182818284590452353602874713527")

    val scientificConstants: List<ScientificConstant> = listOf(
        ScientificConstant("c0", "c₀", "Speed of light", "Tốc độ ánh sáng", 299792458.0, "m/s", "Universal"),
        ScientificConstant("g", "g", "Standard gravity", "Gia tốc trọng trường", 9.80665, "m/s²", "Universal"),
        ScientificConstant("h", "h", "Planck constant", "Hằng số Planck", 6.62607004e-34, "J·s", "Universal"),
        ScientificConstant("G", "G", "Gravitational constant", "Hằng số hấp dẫn", 6.67408e-11, "m³/(kg·s²)", "Universal"),
        ScientificConstant("NA", "N_A", "Avogadro constant", "Hằng số Avogadro", 6.022140857e23, "mol⁻¹", "Physico-Chem"),
        ScientificConstant("k", "k", "Boltzmann constant", "Hằng số Boltzmann", 1.38064852e-23, "J/K", "Physico-Chem"),
        ScientificConstant("R", "R", "Molar gas constant", "Hằng số khí lý tưởng", 8.3144598, "J/(mol·K)", "Physico-Chem"),
        ScientificConstant("qe", "e", "Elementary charge", "Điện tích nguyên tố", 1.6021766208e-19, "C", "Electromagnetic"),
        ScientificConstant("me", "m_e", "Electron mass", "Khối lượng electron", 9.10938356e-31, "kg", "Atomic"),
        ScientificConstant("mp", "m_p", "Proton mass", "Khối lượng proton", 1.672621898e-27, "kg", "Atomic"),
        ScientificConstant("mn", "m_n", "Neutron mass", "Khối lượng neutron", 1.674927471e-27, "kg", "Atomic"),
        ScientificConstant("eps0", "ε₀", "Vacuum permittivity", "Hằng số điện môi chân không", 8.854187817e-12, "F/m", "Electromagnetic"),
        ScientificConstant("mu0", "μ₀", "Vacuum permeability", "Độ từ thẩm chân không", 1.2566370614e-6, "N/A²", "Electromagnetic"),
        ScientificConstant("F", "F", "Faraday constant", "Hằng số Faraday", 96485.33289, "C/mol", "Physico-Chem"),
        ScientificConstant("sigma", "σ", "Stefan-Boltzmann", "Stefan-Boltzmann", 5.670367e-8, "W/(m²·K⁴)", "Physico-Chem"),
        ScientificConstant("atm", "atm", "Standard atmosphere", "Áp suất khí quyển chuẩn", 101325.0, "Pa", "Physico-Chem"),
    )

    val unitConversions: List<UnitConversion> = listOf(
        UnitConversion("in->cm", "in▶cm", 2.54),
        UnitConversion("cm->in", "cm▶in", 1.0 / 2.54),
        UnitConversion("ft->m", "ft▶m", 0.3048),
        UnitConversion("m->ft", "m▶ft", 1.0 / 0.3048),
        UnitConversion("mile->km", "mile▶km", 1.609344),
        UnitConversion("km->mile", "km▶mile", 1.0 / 1.609344),
        UnitConversion("lb->kg", "lb▶kg", 0.45359237),
        UnitConversion("kg->lb", "kg▶lb", 1.0 / 0.45359237),
        UnitConversion("km/h->m/s", "km/h▶m/s", 1.0 / 3.6),
        UnitConversion("m/s->km/h", "m/s▶km/h", 3.6),
        UnitConversion("cal->J", "cal▶J", 4.1858),
        UnitConversion("J->cal", "J▶cal", 1.0 / 4.1858),
        UnitConversion("atm->Pa", "atm▶Pa", 101325.0),
        UnitConversion("Pa->atm", "Pa▶atm", 1.0 / 101325.0),
        UnitConversion("C->F", "°C▶°F", 1.8, offset = 32.0, inverse = false),
        UnitConversion("F->C", "°F▶°C", 1.8, offset = 32.0, inverse = true),
    )

    fun constantBySymbolOrCode(key: String): ScientificConstant? =
        scientificConstants.firstOrNull { it.code.equals(key, ignoreCase = true) || it.symbol == key }
}
