package com.calc580.modes.ratio

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.ExactArithmetic
import com.calc580.core.math.MathNumber

enum class RatioForm {
    A_B_EQ_X_D, // A : B = X : D  =>  X = (A * D) / B
    A_B_EQ_C_X, // A : B = C : X  =>  X = (B * C) / A
}

/**
 * Pure Kotlin proportion solver for Mode C (Ratio).
 */
object RatioEngine {

    fun solve(
        form: RatioForm,
        a: MathNumber,
        b: MathNumber,
        third: MathNumber, // D for A:B=X:D, C for A:B=C:X
    ): MathNumber = when (form) {
        RatioForm.A_B_EQ_X_D -> {
            if (b.isZero()) throw CalculatorException(CalculatorError.MathError, message = "Ratio denominator B=0")
            ExactArithmetic.div(ExactArithmetic.mul(a, third), b)
        }
        RatioForm.A_B_EQ_C_X -> {
            if (a.isZero()) throw CalculatorException(CalculatorError.MathError, message = "Ratio denominator A=0")
            ExactArithmetic.div(ExactArithmetic.mul(b, third), a)
        }
    }
}
