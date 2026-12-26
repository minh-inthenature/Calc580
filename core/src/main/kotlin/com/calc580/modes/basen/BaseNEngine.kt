package com.calc580.modes.basen

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException

enum class NumberBase(val radix: Int, val indicator: String, val validDigits: String) {
    DEC(10, "Dec", "0123456789"),
    HEX(16, "Hex", "0123456789ABCDEF"),
    BIN(2, "Bin", "01"),
    OCT(8, "Oct", "01234567"),
}

/**
 * Pure Kotlin 32-bit signed two's complement Base-N engine for Mode 3 (Base-N).
 * Matches Casio fx-580VN X 32-bit integer range:
 *   DEC: -2147483648 .. 2147483647
 *   HEX: 80000000 .. 7FFFFFFF
 *   OCT: 20000000000 .. 17777777777
 *   BIN: 10000000000000000000000000000000 .. 01111111111111111111111111111111
 */
object BaseNEngine {

    fun parse(input: String, base: NumberBase): Int {
        val clean = input.trim().uppercase().removePrefix("−").removePrefix("-")
        val isNeg = input.trim().startsWith("-") || input.trim().startsWith("−")
        if (clean.isEmpty()) throw CalculatorException(CalculatorError.SyntaxError)
        if (!clean.all { it in base.validDigits }) {
            throw CalculatorException(CalculatorError.SyntaxError, message = "Invalid digit for ${base.indicator}")
        }
        return try {
            if (base == NumberBase.DEC) {
                val signed = if (isNeg) "-$clean" else clean
                signed.toLong().also {
                    if (it < Int.MIN_VALUE || it > Int.MAX_VALUE) {
                        throw CalculatorException(CalculatorError.MathError, message = "DEC range overflow")
                    }
                }.toInt()
            } else {
                val unsigned = java.lang.Long.parseUnsignedLong(clean, base.radix)
                if (unsigned > 0xFFFFFFFFL) {
                    throw CalculatorException(CalculatorError.MathError, message = "${base.indicator} range overflow")
                }
                val bits = unsigned.toInt()
                if (isNeg) -bits else bits
            }
        } catch (e: NumberFormatException) {
            throw CalculatorException(CalculatorError.MathError, message = "Base-N overflow")
        }
    }

    fun format(value: Int, base: NumberBase): String = when (base) {
        NumberBase.DEC -> value.toString()
        NumberBase.HEX -> Integer.toHexString(value).uppercase()
        NumberBase.BIN -> Integer.toBinaryString(value)
        NumberBase.OCT -> Integer.toOctalString(value)
    }

    fun convert(input: String, from: NumberBase, to: NumberBase): String =
        format(parse(input, from), to)

    fun add(a: Int, b: Int): Int {
        val sum = a.toLong() + b.toLong()
        if (sum < Int.MIN_VALUE || sum > Int.MAX_VALUE) throw CalculatorException(CalculatorError.MathError)
        return sum.toInt()
    }

    fun sub(a: Int, b: Int): Int {
        val diff = a.toLong() - b.toLong()
        if (diff < Int.MIN_VALUE || diff > Int.MAX_VALUE) throw CalculatorException(CalculatorError.MathError)
        return diff.toInt()
    }

    fun mul(a: Int, b: Int): Int {
        val prod = a.toLong() * b.toLong()
        if (prod < Int.MIN_VALUE || prod > Int.MAX_VALUE) throw CalculatorException(CalculatorError.MathError)
        return prod.toInt()
    }

    fun div(a: Int, b: Int): Int {
        if (b == 0) throw CalculatorException(CalculatorError.MathError)
        if (a == Int.MIN_VALUE && b == -1) throw CalculatorException(CalculatorError.MathError)
        return a / b
    }

    fun and(a: Int, b: Int): Int = a and b
    fun or(a: Int, b: Int): Int = a or b
    fun xor(a: Int, b: Int): Int = a xor b
    fun xnor(a: Int, b: Int): Int = (a xor b).inv()
    fun not(a: Int): Int = a.inv()
    fun neg(a: Int): Int = -a
}
