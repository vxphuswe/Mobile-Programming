package com.example.smartcalculator.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.example.smartcalculator.model.Calculation
import java.math.BigDecimal
import java.math.MathContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

/** Định dạng số để hiển thị: 40.0 -> "40", 2.5 -> "2.5", 1/3 -> "0.333333333333". */
fun formatNumber(x: Double): String {
    if (x == 0.0) return "0" // gộp cả -0.0
    if (x == round(x) && abs(x) < 1e15) return x.toLong().toString()
    val bd = BigDecimal(x).round(MathContext(12)).stripTrailingZeros()
    return if (abs(x) >= 1e15 || abs(x) < 1e-6) bd.toString() else bd.toPlainString()
}

/** Số âm ở vế phải được đặt trong ngoặc: 10 − (−5). */
private fun operand(x: Double) = if (x < 0) "(${formatNumber(x)})" else formatNumber(x)

fun Calculation.expression(): String =
    "${formatNumber(numberA)} ${operation.symbol} ${operand(numberB)}"

fun Calculation.fullText(): String = "${expression()} = ${formatNumber(result)}"

fun formatTime(ts: Long): String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ts))

fun formatDateTime(ts: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date(ts))

/** Implicit Intent: chia sẻ văn bản qua ACTION_SEND + chooser. */
fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Smart Calculator")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(Intent.createChooser(send, "Chia sẻ kết quả"))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Không có ứng dụng nào để chia sẻ", Toast.LENGTH_SHORT).show()
    }
}

/** Implicit Intent: mở trang tài liệu bằng ACTION_VIEW. */
fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Không tìm thấy trình duyệt để mở tài liệu", Toast.LENGTH_SHORT).show()
    }
}

/** Nút quay lại dùng ký tự, không cần thư viện icon. */
@Composable
fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) { Text("←", fontSize = 24.sp) }
}
