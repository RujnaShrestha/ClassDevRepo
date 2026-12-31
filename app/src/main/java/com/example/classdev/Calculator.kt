package com.example.classdev

class Calculator {
    fun add(a: Int, b: Int): Int {
        return a + b
    }

    fun subtract(a: Int, b: Int): Int {
        return a - b
    }

    fun multiply(a: Int, b: Int): Int {
        return a * b
    }

    fun divide(a: Double, b: Double): Double {
        if (b == 0.0) return 0.0
        return a / b
    }
}
