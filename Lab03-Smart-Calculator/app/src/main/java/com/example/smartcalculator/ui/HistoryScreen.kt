package com.example.smartcalculator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcalculator.model.Calculation

/** Task 7: các kiểu sắp xếp lịch sử. */
private enum class SortMode(val label: String) {
    NEWEST("Mới nhất"), OLDEST("Cũ nhất"), RESULT_DESC("KQ ↓"), RESULT_ASC("KQ ↑");
    fun next() = entries[(ordinal + 1) % entries.size]
}

@Composable
fun HistoryScreen(
    vm: CalculatorViewModel,
    onBack: () -> Unit,
    onOpenDetail: (Long) -> Unit,
) {
    val c = Casio.colors
    var query by rememberSaveable { mutableStateOf("") }
    var sortName by rememberSaveable { mutableStateOf(SortMode.NEWEST.name) }
    val sort = SortMode.valueOf(sortName)
    var pendingDelete by remember { mutableStateOf<Calculation?>(null) }
    var confirmClearAll by remember { mutableStateOf(false) }

    val all = vm.history
    // Task 7: tìm kiếm / lọc + sắp xếp
    val q = query.trim()
    val shown = all
        .filter { it -> q.isEmpty() || it.fullText().contains(q, true) || it.operation.label.contains(q, true) }
        .let { list ->
            when (sort) {
                SortMode.NEWEST -> list.sortedByDescending { it.timestamp }
                SortMode.OLDEST -> list.sortedBy { it.timestamp }
                SortMode.RESULT_DESC -> list.sortedByDescending { it.result }
                SortMode.RESULT_ASC -> list.sortedBy { it.result }
            }
        }

    Scaffold(
        containerColor = c.body,
        topBar = { CasioTopBar("CALCULATION HISTORY", "${all.size} BẢN GHI · CUSTOM LIST", onBack = onBack) },
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Task 7: thống kê hiển thị trên LCD
            LcdDisplay(
                expression = if (shown.isEmpty()) "NO DATA"
                else "MAX ${formatNumber(shown.maxOf { it.result })}  MIN ${formatNumber(shown.minOf { it.result })}",
                value = if (shown.isEmpty()) "0" else "Σ " + formatNumber(shown.sumOf { it.result }),
                isError = false,
                leftIndicator = "STAT",
                rightIndicator = "${shown.size}/${all.size} REC",
                valueSize = 30.sp,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                CasioField(query, { query = it }, "Tìm kiếm (25, ×, Chia…)", Modifier.weight(1f), androidx.compose.ui.text.input.ImeAction.Search)
                CasioKey(
                    text = sort.label,
                    onClick = { sortName = sort.next().name },
                    style = KeyStyle.DARK,
                    fontSize = 14.sp,
                    height = 56.dp,
                )
            }

            SectionLabel("DANH SÁCH TÙY CHỈNH", trailing = "Giữ để xóa")

            // Danh sách tùy chỉnh – mỗi item có key ổn định = id
            if (shown.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        if (all.isEmpty()) "— LỊCH SỬ TRỐNG —" else "— KHÔNG CÓ KẾT QUẢ —",
                        fontFamily = Mono, color = c.textSecondary,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(shown, key = { it.id }) { item ->
                        CalculationRow(
                            item = item,
                            onClick = { onOpenDetail(item.id) },
                            onLongClick = { pendingDelete = item },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }

            CasioKey(
                text = "Clear History",
                onClick = { confirmClearAll = true },
                enabled = all.isNotEmpty(),
                style = KeyStyle.DANGER,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    // Nhấn giữ -> xác nhận xóa 1 phần tử
    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Xóa phép tính?") },
            text = { Text(item.fullText(), fontFamily = Mono) },
            confirmButton = {
                TextButton(onClick = { vm.delete(item.id); pendingDelete = null }) {
                    Text("Xóa", color = c.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Hủy") } },
        )
    }

    // Clear History -> xác nhận xóa tất cả
    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            title = { Text("Xóa toàn bộ lịch sử?") },
            text = { Text("Tất cả ${all.size} phép tính sẽ bị xóa và không thể khôi phục.") },
            confirmButton = {
                TextButton(onClick = { vm.clearAll(); confirmClearAll = false }) {
                    Text("Xóa tất cả", color = c.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { confirmClearAll = false }) { Text("Hủy") } },
        )
    }
}
