package com.calc580

import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber.ComplexValue
import com.calc580.core.settings.AngleUnit
import com.calc580.modes.basen.BaseNEngine
import com.calc580.modes.basen.NumberBase
import com.calc580.modes.complex.ComplexEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

class ComplexAndBaseNTest {

    @Test fun complexArithmeticSuite() {
        val a = ComplexValue(3.0, 4.0)
        val b = ComplexValue(1.0, -2.0)
        assertEquals(ComplexValue(4.0, 2.0), ComplexEngine.add(a, b))
        assertEquals(ComplexValue(2.0, 6.0), ComplexEngine.sub(a, b))
        assertEquals(ComplexValue(11.0, -2.0), ComplexEngine.mul(a, b))
        val q = ComplexEngine.div(a, b)
        assertEquals(-1.0, q.real, 1e-12)
        assertEquals(2.0, q.imag, 1e-12)
        assertEquals(ComplexValue(3.0, -4.0), ComplexEngine.conjugate(a))
        assertEquals(5.0, ComplexEngine.magnitude(a), 1e-12)
        assertEquals(53.130102354, ComplexEngine.argument(a, AngleUnit.DEG), 1e-8)
        assertEquals(3.0, ComplexEngine.realPart(a), 1e-12)
        assertEquals(4.0, ComplexEngine.imagPart(a), 1e-12)
    }

    @Test fun complexPowersRootsAndPolar() {
        val i = ComplexValue(0.0, 1.0)
        assertEquals(ComplexValue(-1.0, 0.0), ComplexEngine.powInt(i, 2))
        assertEquals(ComplexValue(0.0, -1.0), ComplexEngine.powInt(i, 3))
        assertEquals(ComplexValue(1.0, 0.0), ComplexEngine.powInt(i, 4))
        assertEquals(ComplexValue(1.0, 0.0), ComplexEngine.powInt(i, 0))

        val sqrtNeg1 = ComplexEngine.sqrtPrincipal(ComplexValue(-1.0, 0.0))
        assertEquals(0.0, sqrtNeg1.real, 1e-12)
        assertEquals(1.0, sqrtNeg1.imag, 1e-12)

        val rect = ComplexEngine.fromPolar(2.0, 60.0, AngleUnit.DEG)
        assertEquals(1.0, rect.real, 1e-12)
        assertEquals(kotlin.math.sqrt(3.0), rect.imag, 1e-12)

        val (r, theta) = ComplexEngine.toPolar(rect, AngleUnit.DEG)
        assertEquals(2.0, r, 1e-12)
        assertEquals(60.0, theta, 1e-10)

        assertThrows(CalculatorException::class.java) { ComplexEngine.div(i, ComplexValue(0.0, 0.0)) }
        assertThrows(CalculatorException::class.java) { ComplexEngine.argument(ComplexValue(0.0, 0.0)) }
    }

    @Test fun baseNBitwiseAndSignedLogic() {
        assertEquals(0b1000, BaseNEngine.and(0b1100, 0b1010))
        assertEquals(0b1110, BaseNEngine.or(0b1100, 0b1010))
        assertEquals(0b0110, BaseNEngine.xor(0b1100, 0b1010))
        assertEquals(0b0110.inv(), BaseNEngine.xnor(0b1100, 0b1010))
        assertEquals(-1, BaseNEngine.not(0))
        assertEquals(-42, BaseNEngine.neg(42))
        assertEquals("FFFFFFFF", BaseNEngine.format(-1, NumberBase.HEX))
        assertEquals("80000000", BaseNEngine.format(Int.MIN_VALUE, NumberBase.HEX))
        assertEquals("7FFFFFFF", BaseNEngine.format(Int.MAX_VALUE, NumberBase.HEX))
        assertEquals(Int.MAX_VALUE, BaseNEngine.parse("7FFFFFFF", NumberBase.HEX))
        assertEquals(Int.MIN_VALUE, BaseNEngine.parse("80000000", NumberBase.HEX))
        assertThrows(CalculatorException::class.java) { BaseNEngine.parse("2", NumberBase.BIN) }
        assertThrows(CalculatorException::class.java) { BaseNEngine.parse("8", NumberBase.OCT) }
        assertThrows(CalculatorException::class.java) { BaseNEngine.parse("G", NumberBase.HEX) }
        assertThrows(CalculatorException::class.java) { BaseNEngine.add(Int.MAX_VALUE, 1) }
        assertThrows(CalculatorException::class.java) { BaseNEngine.div(10, 0) }
    }
}

@RunWith(Parameterized::class)
class BaseNConversionParameterizedTest(
    private val decValue: Int,
) {
    @Test fun decHexBinOctRoundTrip() {
        val decStr = BaseNEngine.format(decValue, NumberBase.DEC)
        val hexStr = BaseNEngine.convert(decStr, NumberBase.DEC, NumberBase.HEX)
        val binStr = BaseNEngine.convert(hexStr, NumberBase.HEX, NumberBase.BIN)
        val octStr = BaseNEngine.convert(binStr, NumberBase.BIN, NumberBase.OCT)
        val back = BaseNEngine.parse(octStr, NumberBase.OCT)
        assertEquals(decValue, back)
    }

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "BaseN roundtrip {0}")
        fun data(): List<Int> = listOf(
            0, 1, 2, 3, 5, 7, 8, 9, 10, 15, 16, 31, 32, 63, 64, 100, 127, 128, 255, 256,
            511, 512, 1000, 1023, 1024, 4095, 4096, 32767, 65535, 65536, 100000, 1048575,
            16777215, 100000000, Int.MAX_VALUE,
            -1, -2, -7, -8, -15, -16, -32, -64, -100, -127, -128, -255, -256, -1024, -32768,
            -65536, -100000, -16777216, Int.MIN_VALUE + 1, Int.MIN_VALUE,
        )
    }
}
