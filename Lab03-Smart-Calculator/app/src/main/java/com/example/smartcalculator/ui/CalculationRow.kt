package com.example.smartcalculator.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcalculator.model.Calculation

/**
 * Dòng tùy chỉnh cho danh sách lịch sử:
 * icon phép toán · biểu thức · thời gian · kết quả (hiển thị trên ô LCD nhỏ).
 * Chạm -> xem chi tiết, nhấn giữ -> xác nhận xóa (combinedClickable).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculationRow(
    item: Calculation,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Casio.colors
    val shape = RoundedCornerShape(16.dp)
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = c.panel),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OpBadge(item.operation.symbol, item.operation.color)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.expression(),
                    fontFamily = Mono, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${formatTime(item.timestamp)} · ${item.operation.label.substringAfter("– ")}",
                    fontSize = 12.sp, color = c.textSecondary, maxLines = 1,
                )
            }
            Spacer(Modifier.width(8.dp))
            // kết quả trên "ô LCD" nhỏ
            Text(
                formatNumber(item.result),
                fontFamily = Mono, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = c.lcdText, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .widthIn(max = 140.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.lcd)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}
