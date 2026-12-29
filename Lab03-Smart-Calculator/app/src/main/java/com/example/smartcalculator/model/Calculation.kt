package com.example.smartcalculator.model

import androidx.compose.ui.graphics.Color

/** Các phép toán được hỗ trợ (danh sách cố định – dùng cho danh sách tĩnh). */
enum class Operation(
    val symbol: String,
    val label: String,
    val example: String,
    val color: Color,
    val referenceUrl: String,
) {
    ADD("+", "Cộng – Addition", "25 + 15 = 40", Color(0xFF5CC46A),
        "https://en.wikipedia.org/wiki/Addition"),
    SUBTRACT("−", "Trừ – Subtraction", "25 − 15 = 10", Color(0xFF4FA3F7),
        "https://en.wikipedia.org/wiki/Subtraction"),
    MULTIPLY("×", "Nhân – Multiplication", "25 × 15 = 375", Color(0xFFB57BEA),
        "https://en.wikipedia.org/wiki/Multiplication"),
    DIVIDE("÷", "Chia – Division", "25 ÷ 5 = 5", Color(0xFFFF9F43),
        "https://en.wikipedia.org/wiki/Division_(mathematics)"),

    // Task 7 – chức năng mở rộng
    POWER("^", "Lũy thừa – Power", "2 ^ 10 = 1024", Color(0xFFF06292),
        "https://en.wikipedia.org/wiki/Exponentiation"),
    MODULO("%", "Chia dư – Modulo", "17 % 5 = 2", Color(0xFF26C6DA),
        "https://en.wikipedia.org/wiki/Modulo"),
}

/**
 * Một phép tính trong lịch sử.
 * Lưu số dưới dạng Double, chỉ định dạng khi hiển thị.
 */
data class Calculation(
    val id: Long,
    val numberA: Double,
    val numberB: Double,
    val operation: Operation,
    val result: Double,
    val timestamp: Long,
)
