package com.calc580

import com.calc580.core.errors.CalculatorError
import com.calc580.core.math.CalculatorException
import com.calc580.core.math.MathNumber.MatrixValue
import com.calc580.core.settings.AngleUnit
import com.calc580.modes.matrix.MatrixEngine
import com.calc580.modes.vector.VectorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MatrixAndVectorTest {

    private fun assertMatrixClose(expected: MatrixValue, actual: MatrixValue, tol: Double = 1e-9) {
        assertEquals(expected.rows, actual.rows)
        assertEquals(expected.cols, actual.cols)
        for (r in 0 until expected.rows) {
            for (c in 0 until expected.cols) {
                assertEquals("($r,$c)", expected.data[r][c], actual.data[r][c], tol)
            }
        }
    }

    @Test fun matrix2x2Operations() {
        val a = MatrixValue(2, 2, listOf(listOf(4.0, 7.0), listOf(2.0, 6.0)))
        val b = MatrixValue(2, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))
        assertEquals(10.0, MatrixEngine.determinant(a), 1e-12)
        assertEquals(10.0, MatrixEngine.trace(a), 1e-12)
        assertMatrixClose(MatrixEngine.identity(2), MatrixEngine.mul(a, MatrixEngine.inverse(a)))
        assertMatrixClose(MatrixValue(2, 2, listOf(listOf(5.0, 9.0), listOf(5.0, 10.0))), MatrixEngine.add(a, b))
        assertMatrixClose(MatrixValue(2, 2, listOf(listOf(3.0, 5.0), listOf(-1.0, 2.0))), MatrixEngine.sub(a, b))
        assertMatrixClose(MatrixValue(2, 2, listOf(listOf(4.0, 2.0), listOf(7.0, 6.0))), MatrixEngine.transpose(a))
        assertMatrixClose(MatrixEngine.scalarMul(2.0, b), MatrixValue(2, 2, listOf(listOf(2.0, 4.0), listOf(6.0, 8.0))))
        assertMatrixClose(MatrixEngine.mul(a, a), MatrixEngine.powInt(a, 2))
        assertMatrixClose(MatrixEngine.identity(2), MatrixEngine.powInt(a, 0))
    }

    @Test fun matrix3x3And4x4DeterminantAndInverse() {
        val m3 = MatrixValue(
            3, 3,
            listOf(listOf(2.0, -1.0, 0.0), listOf(-1.0, 2.0, -1.0), listOf(0.0, -1.0, 2.0)),
        )
        assertEquals(4.0, MatrixEngine.determinant(m3), 1e-12)
        assertMatrixClose(MatrixEngine.identity(3), MatrixEngine.mul(m3, MatrixEngine.inverse(m3)))

        val m4 = MatrixValue(
            4, 4,
            listOf(
                listOf(4.0, 1.0, 0.0, 0.0),
                listOf(1.0, 4.0, 1.0, 0.0),
                listOf(0.0, 1.0, 4.0, 1.0),
                listOf(0.0, 0.0, 1.0, 4.0),
            ),
        )
        assertMatrixClose(MatrixEngine.identity(4), MatrixEngine.mul(m4, MatrixEngine.inverse(m4)))
        assertEquals(209.0, MatrixEngine.determinant(m4), 1e-9)
    }

    @Test fun matrixSingularAndDimensionErrors() {
        val singular = MatrixValue(2, 2, listOf(listOf(1.0, 2.0), listOf(2.0, 4.0)))
        assertEquals(0.0, MatrixEngine.determinant(singular), 1e-12)
        assertEquals(CalculatorError.MathError, assertThrows(CalculatorException::class.java) { MatrixEngine.inverse(singular) }.error)
        val rect = MatrixValue(2, 3, listOf(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0)))
        assertEquals(CalculatorError.DimensionError, assertThrows(CalculatorException::class.java) { MatrixEngine.add(singular, rect) }.error)
        assertEquals(CalculatorError.DimensionError, assertThrows(CalculatorException::class.java) { MatrixEngine.determinant(rect) }.error)
        assertEquals(CalculatorError.DimensionError, assertThrows(CalculatorException::class.java) { MatrixEngine.create(5, 2) }.error)
    }

    @Test fun vector2DAnd3DOperations() {
        val a = VectorEngine.create(1.0, 0.0, 0.0)
        val b = VectorEngine.create(0.0, 1.0, 0.0)
        assertEquals(0.0, VectorEngine.dot(a, b), 1e-12)
        assertEquals(listOf(0.0, 0.0, 1.0), VectorEngine.cross(a, b).components)
        assertEquals(90.0, VectorEngine.angleBetween(a, b, AngleUnit.DEG), 1e-10)
        assertEquals(Math.PI / 2.0, VectorEngine.angleBetween(a, b, AngleUnit.RAD), 1e-10)

        val v = VectorEngine.create(3.0, 4.0)
        assertEquals(5.0, VectorEngine.magnitude(v), 1e-12)
        assertEquals(0.6, VectorEngine.unitVector(v).components[0], 1e-12)
        assertEquals(0.8, VectorEngine.unitVector(v).components[1], 1e-12)
        assertEquals(listOf(6.0, 8.0), VectorEngine.scalarMul(2.0, v).components)
        assertEquals(listOf(4.0, 4.0), VectorEngine.add(v, VectorEngine.create(1.0, 0.0)).components)
        assertEquals(listOf(2.0, 4.0), VectorEngine.sub(v, VectorEngine.create(1.0, 0.0)).components)

        val zero = VectorEngine.create(0.0, 0.0)
        assertThrows(CalculatorException::class.java) { VectorEngine.unitVector(zero) }
        assertThrows(CalculatorException::class.java) { VectorEngine.angleBetween(zero, v) }
        assertThrows(CalculatorException::class.java) { VectorEngine.dot(a, v) }
    }
}
