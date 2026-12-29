package com.example.smartcalculator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcalculator.model.Calculation

@Composable
fun DetailScreen(
    vm: CalculatorViewModel,
    id: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    onReuse: (Calculation) -> Unit,
) {
    val c = Casio.colors
    val item = vm.find(id)          // lấy dữ liệu THẬT theo ID được truyền qua route
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = c.body,
        topBar = { CasioTopBar("CALCULATION DETAILS", "ID $id", onBack = onBack) },
    ) { inner ->
        if (item == null) {
            Column(
                Modifier.padding(inner).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("— PHÉP TÍNH KHÔNG CÒN TỒN TẠI —", fontFamily = Mono, color = c.textSecondary)
                TextButton(onClick = onBack) { Text("Quay lại") }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LcdDisplay(
                expression = item.expression() + " =",
                value = formatNumber(item.result),
                isError = false,
                leftIndicator = "D  ${item.operation.label.substringAfter("– ").uppercase()}",
                rightIndicator = formatTime(item.timestamp),
                valueSize = 48.sp,
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = c.panel),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    InfoRow("Số thứ nhất (A)", formatNumber(item.numberA))
                    HorizontalDivider(color = c.keyDark.copy(alpha = 0.4f))
                    InfoRow("Số thứ hai (B)", formatNumber(item.numberB))
                    HorizontalDivider(color = c.keyDark.copy(alpha = 0.4f))
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Phép toán", color = c.textSecondary, modifier = Modifier.weight(1f))
                        Text(item.operation.label, fontWeight = FontWeight.SemiBold, color = c.textPrimary)
                        Spacer(Modifier.width(10.dp))
                        OpBadge(item.operation.symbol, item.operation.color, size = 34.dp)
                    }
                    HorizontalDivider(color = c.keyDark.copy(alpha = 0.4f))
                    InfoRow("Thời gian", formatDateTime(item.timestamp))
                }
            }

            SectionLabel("THAO TÁC")
            CasioKey("↺  Reuse Calculation", { onReuse(item) }, Modifier.fillMaxWidth(),
                style = KeyStyle.ACCENT, fontSize = 16.sp)
            KeyRow {
                CasioKey(
                    "Share Result",
                    { shareText(context, "${item.fullText()}\n(Smart Calculator – ${formatDateTime(item.timestamp)})") },
                    Modifier.weight(1f), style = KeyStyle.LIGHT, fontSize = 15.sp,
                )
                CasioKey(
                    "Tài liệu ↗",
                    { openUrl(context, item.operation.referenceUrl) },
                    Modifier.weight(1f), style = KeyStyle.DARK, fontSize = 15.sp,
                )
            }
            CasioKey("Delete Calculation", { confirmDelete = true }, Modifier.fillMaxWidth(),
                style = KeyStyle.DANGER, fontSize = 16.sp)
        }

        if (confirmDelete) {
            AlertDialog(
                onDismissRequest = { confirmDelete = false },
                title = { Text("Xóa phép tính?") },
                text = { Text(item.fullText(), fontFamily = Mono) },
                confirmButton = {
                    TextButton(onClick = {
                        confirmDelete = false
                        vm.delete(item.id)   // cập nhật ViewModel chung -> cả 2 danh sách đồng bộ
                        onDeleted()          // popBackStack
                    }) { Text("Xóa", color = c.danger, fontWeight = FontWeight.Bold) }
                },
                dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Hủy") } },
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val c = Casio.colors
    Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = c.textSecondary, modifier = Modifier.weight(1f))
        Text(value, fontFamily = Mono, fontWeight = FontWeight.Bold, color = c.textPrimary, textAlign = TextAlign.End)
    }
}
