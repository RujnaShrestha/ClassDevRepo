package com.example.classdev

import junit.framework.TestCase.assertEquals
import org.junit.Test

class CalculatorUnitTest {
    @Test
    fun addTest() {
        val calculator = Calculator()
        val result = calculator.add(5, 5)
        assertEquals(10, result)
    }

    @Test
    fun subtractTest() {
        val calculator = Calculator()
        val result = calculator.subtract(10, 4)
        assertEquals(6, result)
    }

    @Test
    fun multiplyTest() {
        val calculator = Calculator()
        val result = calculator.multiply(4, 3)
        assertEquals(12, result)
    }

    @Test
    fun divideTest() {
        val calculator = Calculator()
        val result = calculator.divide(10.0, 2.0)
        assertEquals(5.0, result)
    }
}
