package com.example.smartcalculator.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartcalculator.model.Operation
import kotlinx.coroutines.launch

/** Nhãn nhỏ phía trên mỗi phím phép toán (phong cách Casio). */
private val OP_LABEL = mapOf(
    Operation.ADD to "ADD", Operation.SUBTRACT to "SUB", Operation.MULTIPLY to "MUL",
    Operation.DIVIDE to "DIV", Operation.POWER to "POW", Operation.MODULO to "MOD",
)

@Composable
fun CalculatorScreen(
    vm: CalculatorViewModel,
    onOpenHistory: () -> Unit,
    onOpenOperations: () -> Unit,
    onOpenDetail: (Long) -> Unit,
) {
    val c = Casio.colors

    // Ô nhập giữ được khi xoay màn hình / chuyển màn hình nhờ rememberSaveable
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    var opName by rememberSaveable { mutableStateOf(Operation.ADD.name) }
    var resultText by rememberSaveable { mutableStateOf<String?>(null) }
    var resultExpr by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val op = Operation.valueOf(opName)

    val focus = LocalFocusManager.current
    val secondFocus = remember { FocusRequester() }
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dark = vm.darkMode ?: true

    // Reuse từ màn Detail: điền lại ô nhập + phép toán, chưa thêm bản ghi
    val reuse = vm.reuseRequest
    LaunchedEffect(reuse) {
        if (reuse != null) {
            first = formatNumber(reuse.numberA)
            second = formatNumber(reuse.numberB)
            opName = reuse.operation.name
            resultText = null; resultExpr = null; error = null
            vm.consumeReuse()
            snackbar.showSnackbar("Đã điền lại ${reuse.expression()} – bấm Calculate để tính")
        }
    }

    fun doCalculate() {
        focus.clearFocus()
        when (val r = vm.calculate(first, second, op)) {
            is CalcResult.Success -> {
                resultText = formatNumber(r.item.result)
                resultExpr = r.item.expression() + " ="
                error = null
            }
            is CalcResult.Error -> {
                error = r.message
                resultText = null; resultExpr = null
            }
        }
    }

    // Dòng biểu thức trên LCD: xem trước khi đang nhập
    val preview = resultExpr ?: "${first.ifBlank { "A" }} ${op.symbol} ${second.ifBlank { "B" }}"

    Scaffold(
        containerColor = c.body,
        topBar = {
            CasioTopBar(
                title = "SMART CALC",
                subtitle = "fx-COMPOSE · CALCULATOR",
                actions = {
                    TextButton(onClick = onOpenOperations) {
                        Text("Phép toán", color = c.alpha, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { vm.toggleDark(dark) }) {
                        Text(if (dark) "☀" else "☾", fontSize = 22.sp, color = c.textPrimary)
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // ---------- Màn hình LCD ----------
            LcdDisplay(
                expression = if (error != null) "MATH ERROR" else preview,
                value = error ?: resultText ?: "0",
                isError = error != null,
                leftIndicator = "D  ${op.label.substringAfter("– ").uppercase()}",
                rightIndicator = "${vm.history.size} REC",
                showCursor = resultText == null && error == null,
                // Nhấn giữ màn hình LCD để sao chép kết quả
                modifier = Modifier.pointerInput(resultText, resultExpr) {
                    detectTapGestures(onLongPress = {
                        val r = resultText ?: return@detectTapGestures
                        clipboard.setText(AnnotatedString(r))
                        scope.launch { snackbar.showSnackbar("Đã sao chép kết quả: $r") }
                    })
                },
            )

            // ---------- Ô nhập ----------
            Row(verticalAlignment = Alignment.CenterVertically) {
                CasioField(
                    first, { first = it; error = null }, "Số A", Modifier.weight(1f),
                    imeAction = ImeAction.Next,
                    onImeAction = { secondFocus.requestFocus() },   // Enter -> sang ô B
                )
                // Đổi chỗ A ⇄ B
                IconButton(
                    onClick = { val t = first; first = second; second = t; resultText = null; resultExpr = null; error = null },
                    modifier = Modifier.size(40.dp),
                ) { Text("⇄", fontSize = 20.sp, color = c.alpha, fontWeight = FontWeight.Bold) }
                CasioField(
                    second, { second = it; error = null }, "Số B",
                    Modifier.weight(1f).focusRequester(secondFocus),
                    imeAction = ImeAction.Done,
                    onImeAction = { doCalculate() },               // Enter ở ô B -> tính luôn
                )
            }

            // ---------- Phím phép toán (2 hàng × 3) ----------
            Operation.entries.chunked(3).forEach { rowOps ->
                KeyRow {
                    rowOps.forEach { o ->
                        val basic = o.ordinal < 4
                        LabeledKey(
                            label = OP_LABEL.getValue(o),
                            text = o.symbol,
                            onClick = { opName = o.name },
                            style = if (basic) KeyStyle.LIGHT else KeyStyle.DARK,
                            selected = o == op,
                            labelColor = if (basic) c.shift else c.alpha,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // ---------- AC (Reset) + = (Calculate) ----------
            KeyRow {
                CasioKey(
                    text = "AC · Reset",
                    onClick = {
                        // Reset chỉ xóa dữ liệu nhập và kết quả, GIỮ lịch sử
                        first = ""; second = ""; opName = Operation.ADD.name
                        resultText = null; resultExpr = null; error = null
                        focus.clearFocus()
                        scope.launch { snackbar.showSnackbar("Đã đặt lại – lịch sử vẫn được giữ") }
                    },
                    style = KeyStyle.DANGER,
                    fontSize = 16.sp,
                    height = 56.dp,
                    modifier = Modifier.weight(1f),
                )
                CasioKey(
                    text = "=  Calculate",
                    onClick = { doCalculate() },
                    style = KeyStyle.ACCENT,
                    fontSize = 18.sp,
                    height = 56.dp,
                    modifier = Modifier.weight(1.6f),
                )
            }

            // ---------- Danh sách động: phép tính gần đây ----------
            SectionLabel("PHÉP TÍNH GẦN ĐÂY", trailing = "${vm.history.size} bản ghi")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = c.panel),
                modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
                if (vm.history.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("— CHƯA CÓ PHÉP TÍNH —", fontFamily = Mono, color = c.textSecondary, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                        items(vm.history, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .animateItem()
                                    .fillMaxWidth()
                                    .clickable { onOpenDetail(item.id) } // mở Detail trực tiếp
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    item.operation.symbol, color = item.operation.color,
                                    fontWeight = FontWeight.Black, fontSize = 16.sp,
                                    modifier = Modifier.padding(end = 10.dp),
                                )
                                Text(
                                    item.expression(), fontFamily = Mono, color = c.textPrimary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "= ${formatNumber(item.result)}", fontFamily = Mono,
                                    fontWeight = FontWeight.Bold, color = c.accent, maxLines = 1,
                                )
                            }
                            HorizontalDivider(color = c.keyDark.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            // ---------- View History ----------
            CasioKey(
                text = "View History  →",
                onClick = onOpenHistory,
                style = KeyStyle.DARK,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
