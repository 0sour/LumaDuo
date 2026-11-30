// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sour.lumaduo.ui.luma.LocalDuoFocusMemory
import com.sour.lumaduo.ui.luma.LumaColors
import com.sour.lumaduo.ui.luma.LumaShapes
import com.sour.lumaduo.ui.luma.LumaType
import kotlinx.coroutines.delay

private val addHostKeypad = listOf(
    "1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "⌫",
)

/**
 * Full-page add-host form. It owns the D-pad grid instead of relying on Compose
 * focus traversal: overlay children cannot be focused reliably on the bottom
 * Presentation, and a page-level grid cannot leak to the page behind it.
 */
@Composable
fun AddHostPage(
    address: String,
    port: String,
    error: String?,
    busy: Boolean,
    onAddress: (String) -> Unit,
    onPort: (String) -> Unit,
    onRequestKeyboard: (DuoKeyboardRequest) -> Unit,
    onCancel: () -> Unit,
    onSubmit: () -> Unit,
) {
    val pageFocus = remember { FocusRequester() }
    val memory = LocalDuoFocusMemory.current
    var target by remember { mutableStateOf("address") }
    var row by remember { mutableStateOf(0) }
    var col by remember { mutableStateOf(0) }
    val rowSizes = remember { intArrayOf(3, 3, 3, 3, 3, 2) }

    fun clampSelection() {
        row = row.coerceIn(0, rowSizes.lastIndex)
        col = col.coerceIn(0, rowSizes[row] - 1)
    }

    fun applyKey(key: String) {
        if (target == "port") {
            if (key == "⌫") {
                onPort(port.dropLast(1))
            } else if (key.all(Char::isDigit)) {
                onPort((port + key).take(5))
            }
        } else {
            if (key == "⌫") {
                onAddress(address.dropLast(1))
            } else {
                onAddress((address + key).take(48))
            }
        }
    }

    fun activate(activeRow: Int, activeCol: Int) {
        when (activeRow) {
            0 -> when (activeCol) {
                0 -> target = "address"
                1 -> target = "port"
                else -> onRequestKeyboard(
                    DuoKeyboardRequest("主机地址", address) { onAddress(it) },
                )
            }
            in 1..4 -> applyKey(addHostKeypad[(activeRow - 1) * 3 + activeCol])
            else -> when (activeCol) {
                0 -> onCancel()
                1 -> if (!busy && address.isNotBlank()) onSubmit()
            }
        }
    }

    fun move(deltaRow: Int, deltaCol: Int) {
        if (deltaRow != 0) {
            row = (row + deltaRow).coerceIn(0, rowSizes.lastIndex)
            col = col.coerceAtMost(rowSizes[row] - 1)
        }
        if (deltaCol != 0) {
            col = (col + deltaCol).coerceIn(0, rowSizes[row] - 1)
        }
    }

    fun handle(event: KeyEvent): Boolean = when (event.key) {
        Key.DirectionUp -> { move(-1, 0); true }
        Key.DirectionDown -> { move(1, 0); true }
        Key.DirectionLeft -> { move(0, -1); true }
        Key.DirectionRight -> { move(0, 1); true }
        Key.ButtonA, Key.DirectionCenter, Key.Enter -> {
            activate(row, col)
            true
        }
        Key.ButtonB -> {
            onCancel()
            true
        }
        else -> {
            val code = event.utf16CodePoint
            if (code >= 32 && code != 127) {
                applyKey(code.toChar().toString())
                true
            } else {
                false
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(120)
        memory?.last = pageFocus
        pageFocus.requestFocus()
    }

    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(pageFocus)
            .onPreviewKeyEvent { event ->
                event.type == KeyEventType.KeyDown && handle(event)
            }
            .focusable(),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text("添加主机", style = LumaType.titleM, color = LumaColors.Text)
            Text(
                "输入 PC 的局域网地址或 EasyTier 虚拟 IP。",
                style = LumaType.micro,
                color = LumaColors.Tertiary,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("IP / 主机名", style = LumaType.micro, color = LumaColors.Tertiary)
                    AddHostValue(address)
                }
                Column(Modifier.width(120.dp)) {
                    Text("端口", style = LumaType.micro, color = LumaColors.Tertiary)
                    AddHostValue(port)
                }
            }
            if (error != null) {
                Spacer(Modifier.height(6.dp))
                Text(error, style = LumaType.micro, color = LumaColors.Error)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DuoControllerButton(
                    "输入 IP",
                    selected = row == 0 && col == 0,
                    accent = target == "address",
                    onClick = { row = 0; col = 0; target = "address" },
                    modifier = Modifier.weight(1f).height(40.dp),
                )
                DuoControllerButton(
                    "端口",
                    selected = row == 0 && col == 1,
                    accent = target == "port",
                    onClick = { row = 0; col = 1; target = "port" },
                    modifier = Modifier.weight(1f).height(40.dp),
                )
                DuoControllerButton(
                    "全键盘",
                    selected = row == 0 && col == 2,
                    onClick = {
                        row = 0
                        col = 2
                        onRequestKeyboard(
                            DuoKeyboardRequest("主机地址", address) { onAddress(it) },
                        )
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            addHostKeypad.chunked(3).forEachIndexed { index, keys ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    keys.forEachIndexed { keyCol, key ->
                        DuoControllerButton(
                            key,
                            selected = row == index + 1 && col == keyCol,
                            onClick = {
                                row = index + 1
                                col = keyCol
                                applyKey(key)
                            },
                            modifier = Modifier.weight(1f).height(38.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DuoControllerButton(
                    "取消",
                    selected = row == 5 && col == 0,
                    enabled = !busy,
                    onClick = {
                        row = 5
                        col = 0
                        onCancel()
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                )
                DuoControllerButton(
                    if (busy) "连接中…" else "添加并检测",
                    selected = row == 5 && col == 1,
                    accent = true,
                    enabled = !busy && address.isNotBlank(),
                    onClick = {
                        row = 5
                        col = 1
                        if (!busy && address.isNotBlank()) onSubmit()
                    },
                    modifier = Modifier.weight(1f).height(40.dp),
                )
            }
        }
    }
}

@Composable
private fun AddHostValue(value: String) {
    Text(
        value.ifEmpty { " " },
        style = LumaType.bodyM.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
        color = LumaColors.Text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 3.dp)
            .clip(LumaShapes.control)
            .background(LumaColors.Surface1)
            .border(1.dp, LumaColors.Outline, LumaShapes.control)
            .padding(horizontal = 10.dp, vertical = 9.dp),
    )
}
