package com.example.smartcalculator.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.smartcalculator.model.Calculation
import com.example.smartcalculator.model.Operation
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.pow

/** Kết quả của một lần bấm Calculate. */
sealed interface CalcResult {
    data class Success(val item: Calculation) : CalcResult
    data class Error(val message: String) : CalcResult
}

/**
 * Shared ViewModel – nguồn dữ liệu DUY NHẤT (single source of truth) cho lịch sử.
 * Được tạo một lần ở cấp Activity và truyền cho cả 3 màn hình,
 * nên xóa ở Detail thì danh sách ở Calculator và History cùng cập nhật.
 */
class CalculatorViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = app.getSharedPreferences("smart_calculator", Context.MODE_PRIVATE)

    // Danh sách quan sát được: thay đổi -> LazyColumn tự vẽ lại (mới nhất ở đầu)
    private val _history = mutableStateListOf<Calculation>()
    val history: List<Calculation> get() = _history

    /** Phép tính cần "dùng lại" – màn Calculator đọc rồi điền vào ô nhập. */
    var reuseRequest by mutableStateOf<Calculation?>(null)
        private set

    /** null = theo hệ thống, true = tối, false = sáng (Task 7). */
    var darkMode by mutableStateOf<Boolean?>(null)
        private set

    private var lastId = 0L

    init {
        loadHistory()
        darkMode = if (prefs.contains("dark")) prefs.getBoolean("dark", false) else null
    }

    fun calculate(firstText: String, secondText: String, op: Operation?): CalcResult {
        val x = parse(firstText) ?: return CalcResult.Error(inputError(firstText, "thứ nhất"))
        val y = parse(secondText) ?: return CalcResult.Error(inputError(secondText, "thứ hai"))
        if (op == null) return CalcResult.Error("Vui lòng chọn phép toán")
        if ((op == Operation.DIVIDE || op == Operation.MODULO) && y == 0.0) {
            return CalcResult.Error("Không thể chia cho 0")
        }
        val result = when (op) {
            Operation.ADD -> x + y
            Operation.SUBTRACT -> x - y
            Operation.MULTIPLY -> x * y
            Operation.DIVIDE -> x / y
            Operation.POWER -> x.pow(y)
            Operation.MODULO -> x % y
        }
        if (!result.isFinite()) {
            return CalcResult.Error("Kết quả không hợp lệ (quá lớn hoặc không xác định)")
        }
        val item = Calculation(nextId(), x, y, op, result, System.currentTimeMillis())
        _history.add(0, item)          // thêm vào đầu, không ghi đè bản ghi cũ
        saveHistory()
        return CalcResult.Success(item)
    }

    fun find(id: Long): Calculation? = _history.firstOrNull { it.id == id }

    fun delete(id: Long) {
        _history.removeAll { it.id == id }
        saveHistory()
    }

    fun clearAll() {
        _history.clear()
        saveHistory()
    }

    /** Reuse: chỉ điền lại ô nhập, KHÔNG thêm bản ghi cho tới khi bấm Calculate. */
    fun requestReuse(item: Calculation) { reuseRequest = item }
    fun consumeReuse() { reuseRequest = null }

    fun toggleDark(currentlyDark: Boolean) {
        darkMode = !currentlyDark
        prefs.edit().putBoolean("dark", !currentlyDark).apply()
    }

    // ---------------------------------------------------------------- helpers

    /** Chuyển chuỗi thành số bằng toDoubleOrNull; trả null nếu rỗng / sai / không hữu hạn. */
    private fun parse(text: String): Double? {
        val v = text.trim().replace(',', '.').toDoubleOrNull()
        return if (v != null && v.isFinite()) v else null
    }

    private fun inputError(text: String, name: String): String =
        if (text.isBlank()) "Vui lòng nhập số $name" else "Số $name không hợp lệ: \"$text\""

    private fun nextId(): Long {
        lastId = max(System.currentTimeMillis(), lastId + 1)
        return lastId
    }

    /** Task 7: lưu lịch sử lâu dài bằng SharedPreferences (JSON). */
    private fun saveHistory() {
        val arr = JSONArray()
        _history.forEach {
            arr.put(JSONObject().apply {
                put("id", it.id); put("a", it.numberA); put("b", it.numberB)
                put("op", it.operation.name); put("r", it.result); put("t", it.timestamp)
            })
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    private fun loadHistory() {
        val json = prefs.getString("history", null) ?: return
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                _history.add(
                    Calculation(
                        id = o.getLong("id"),
                        numberA = o.getDouble("a"),
                        numberB = o.getDouble("b"),
                        operation = Operation.valueOf(o.getString("op")),
                        result = o.getDouble("r"),
                        timestamp = o.getLong("t"),
                    )
                )
            }
            lastId = _history.maxOfOrNull { it.id } ?: 0L
        } catch (e: Exception) {
            _history.clear()
        }
    }
}
