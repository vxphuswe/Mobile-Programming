package com.example.smartcalculator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcalculator.model.Operation

/** Danh sách TĨNH: LazyColumn với danh sách cố định các phép toán được hỗ trợ. */
private val SUPPORTED_OPERATIONS: List<Operation> = Operation.entries.toList()

@Composable
fun OperationsScreen(onBack: () -> Unit) {
    val c = Casio.colors
    Scaffold(
        containerColor = c.body,
        topBar = { CasioTopBar("SUPPORTED OPERATIONS", "STATIC LIST · LAZYCOLUMN", onBack = onBack) },
    ) { inner ->
        LazyColumn(
            modifier = Modifier.padding(inner).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(SUPPORTED_OPERATIONS, key = { it.name }) { op ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = c.panel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        OpBadge(op.symbol, op.color)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(op.label, fontWeight = FontWeight.SemiBold, color = c.textPrimary, fontSize = 16.sp)
                            Text(
                                if (op.ordinal < 4) "Phép toán cơ bản" else "Mở rộng (Task 7)",
                                fontSize = 12.sp, color = if (op.ordinal < 4) c.shift else c.alpha,
                            )
                        }
                        Text(op.example, fontFamily = Mono, color = c.textSecondary, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
