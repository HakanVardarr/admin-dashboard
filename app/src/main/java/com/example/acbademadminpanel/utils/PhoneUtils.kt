package com.example.acbademadminpanel.util

object PhoneUtils {

    fun normalize(phone: String): String {
        return phone.filter { it.isDigit() }
    }

    fun similarity(a: String, b: String): Double {
        val n1 = normalize(a)
        val n2 = normalize(b)
        if (n1.isEmpty() || n2.isEmpty()) return 0.0

        val tail1 = n1.takeLast(10)
        val tail2 = n2.takeLast(10)

        return if (tail1 == tail2) 1.0 else 0.0
    }
}