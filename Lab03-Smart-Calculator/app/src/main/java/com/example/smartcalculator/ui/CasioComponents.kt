@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.smartcalculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Mono = FontFamily.Monospace

enum class KeyStyle { LIGHT, DARK, ACCENT, DANGER }

/** Phím kiểu Casio – vẫn là Material3 Button (đúng yêu cầu Task 1), chỉ đổi kiểu dáng. */
@Composable
fun CasioKey(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.DARK,
    selected: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    fontSize: TextUnit = 20.sp,
) {
    val c = Casio.colors
    // Hiệu ứng nhấn phím: thu nhỏ nhẹ + rung phản hồi -> cảm giác bấm phím thật
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 900f),
        label = "keyScale",
    )
    val haptic = LocalHapticFeedback.current
    val (bg, fg) = when (style) {
        KeyStyle.LIGHT -> c.keyLight to c.keyLightText
        KeyStyle.DARK -> c.keyDark to c.keyDarkText
        KeyStyle.ACCENT -> c.accent to c.accentText
        KeyStyle.DANGER -> c.danger to c.dangerText
    }
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .height(height)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg, contentColor = fg,
            disabledContainerColor = bg.copy(alpha = 0.35f), disabledContentColor = fg.copy(alpha = 0.5f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 0.dp),
        border = if (selected) BorderStroke(3.dp, c.shift) else null,
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Text(text, fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** Phím có nhãn nhỏ phía trên (giống nhãn SHIFT/ALPHA trên máy Casio). */
@Composable
fun LabeledKey(
    label: String,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.DARK,
    selected: Boolean = false,
    labelColor: Color = Casio.colors.shift,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = labelColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(3.dp))
        CasioKey(text, onClick, Modifier.fillMaxWidth(), style = style, selected = selected, fontSize = 22.sp)
    }
}

/** Màn hình LCD: dòng biểu thức + kết quả lớn căn phải, có hiệu ứng khi giá trị đổi. */
@Composable
fun LcdDisplay(
    expression: String,
    value: String,
    isError: Boolean,
    leftIndicator: String,
    rightIndicator: String,
    modifier: Modifier = Modifier,
    valueSize: TextUnit = 40.sp,
    showCursor: Boolean = false,
) {
    val c = Casio.colors
    val shape = RoundedCornerShape(16.dp)
    // con trỏ nhấp nháy như màn hình máy tính thật
    val blink by rememberInfiniteTransition(label = "cursor").animateFloat(
        initialValue = 1f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(550, easing = LinearEasing), RepeatMode.Reverse),
        label = "blink",
    )
    Box(
        modifier
            .fillMaxWidth()
            .border(4.dp, c.lcdFrame, shape)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(c.lcd, c.lcdDeep)))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(leftIndicator, fontFamily = Mono, fontSize = 11.sp, color = c.lcdDim, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text(rightIndicator, fontFamily = Mono, fontSize = 11.sp, color = c.lcdDim, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    expression.ifEmpty { " " },
                    fontFamily = Mono, fontSize = 20.sp, color = c.lcdText,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (showCursor) {
                    Text("▌", fontFamily = Mono, fontSize = 18.sp, color = c.lcdText, modifier = Modifier.alpha(blink))
                }
            }
            AnimatedContent(
                targetState = value to isError,
                transitionSpec = {
                    (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
                },
                label = "lcd",
            ) { (v, err) ->
                val size = when {
                    err -> 18.sp
                    v.length > 14 -> 26.sp
                    v.length > 10 -> 32.sp
                    else -> valueSize
                }
                Text(
                    v,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    fontFamily = Mono, fontSize = size, fontWeight = FontWeight.Bold,
                    color = if (err) c.lcdError else c.lcdText,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Ô nhập số – vẫn là OutlinedTextField (đúng yêu cầu Task 1), chữ kiểu màn hình máy tính. */
@Composable
fun CasioField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Decimal,
) {
    val c = Casio.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        textStyle = TextStyle(fontFamily = Mono, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = c.textPrimary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction?.invoke() },
            onDone = { onImeAction?.invoke() },
            onSearch = { onImeAction?.invoke() },
        ),
        trailingIcon = if (value.isNotEmpty()) {
            { IconButton(onClick = { onValueChange("") }) { Text("✕", color = c.textSecondary, fontSize = 16.sp) } }
        } else null,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.accent, unfocusedBorderColor = c.keyDark,
            focusedLabelColor = c.accent, unfocusedLabelColor = c.textSecondary,
            focusedContainerColor = c.panel, unfocusedContainerColor = c.panel,
            cursorColor = c.accent,
        ),
    )
}

/** Thanh tiêu đề cùng màu thân máy. */
@Composable
fun CasioTopBar(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = Casio.colors
    TopAppBar(
        title = {
            Column {
                Text(title, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp, fontSize = 20.sp)
                Text(subtitle, fontSize = 11.sp, color = c.shift, letterSpacing = 1.sp, fontWeight = FontWeight.Bold)
            }
        },
        navigationIcon = { if (onBack != null) BackButton(onBack) },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = c.body,
            titleContentColor = c.textPrimary,
            navigationIconContentColor = c.textPrimary,
            actionIconContentColor = c.textPrimary,
        ),
    )
}

/** Tiêu đề nhỏ cho từng khu vực. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, trailing: String? = null) {
    val c = Casio.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(14.dp).clip(RoundedCornerShape(2.dp)).background(c.shift))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
            color = c.textSecondary, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Text(trailing, fontSize = 12.sp, fontFamily = Mono, color = c.textSecondary)
        }
    }
}

/** Ô ký hiệu phép toán bo góc (dùng trong danh sách). */
@Composable
fun OpBadge(symbol: String, color: Color, size: Dp = 44.dp) {
    Box(
        Modifier
            .width(size).height(size)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.5.dp, color.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black)
    }
}

/** Hàng 2 phím đều nhau. */
@Composable
fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), content = content)
}
