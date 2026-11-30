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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sour.lumaduo.duo.DuoRemoteRepository
import com.sour.lumaduo.ui.luma.LocalDuoFocusMemory
import com.sour.lumaduo.ui.luma.LumaColors
import com.sour.lumaduo.ui.luma.LumaShapes
import com.sour.lumaduo.ui.luma.LumaType
import kotlinx.coroutines.delay

/**
 * Full-page EasyTier editor. Like [AddHostPage] it owns the controller selection
 * instead of depending on overlay focus, while every row remains touch-clickable.
 */
@Composable
fun DuoRemoteConfigEditorPage(
    config: DuoRemoteRepository.Config,
    onRequestKeyboard: (DuoKeyboardRequest) -> Unit,
    onSave: (DuoRemoteRepository.Config) -> Unit,
    onDismiss: () -> Unit,
) {
    var networkName by rememberSaveable { mutableStateOf(config.networkName) }
    var secret by rememberSaveable { mutableStateOf(config.secret) }
    var ipv4 by rememberSaveable { mutableStateOf(config.ipv4) }
    var peers by rememberSaveable { mutableStateOf(config.peers) }
    var listeners by rememberSaveable { mutableStateOf(config.listeners) }
    var revealSecret by rememberSaveable { mutableStateOf(false) }
    var selection by remember { mutableStateOf(0) }
    val pageFocus = remember { FocusRequester() }
    val memory = LocalDuoFocusMemory.current

    fun save() {
        onSave(
            config.copy(
                networkName = networkName.trim(),
                secret = secret,
                ipv4 = ipv4.trim(),
                peers = peers.trim(),
                listeners = listeners.trim(),
            ),
        )
    }

    fun activate(index: Int) {
        when (index) {
            0, 7 -> onDismiss()
            1 -> onRequestKeyboard(
                DuoKeyboardRequest("网络名", networkName) { networkName = it },
            )
            2 -> revealSecret = !revealSecret
            3 -> onRequestKeyboard(
                DuoKeyboardRequest("网络密钥", secret) { secret = it },
            )
            4 -> onRequestKeyboard(
                DuoKeyboardRequest("虚拟 IPv4", ipv4) { ipv4 = it },
            )
            5 -> onRequestKeyboard(
                DuoKeyboardRequest("Peer", peers, singleLine = false) { peers = it },
            )
            6 -> onRequestKeyboard(
                DuoKeyboardRequest("监听", listeners, singleLine = false) { listeners = it },
            )
            8 -> save()
        }
    }

    fun handle(event: KeyEvent): Boolean = when (event.key) {
        Key.DirectionUp -> {
            selection = (selection - 1).coerceAtLeast(0)
            true
        }
        Key.DirectionDown -> {
            selection = (selection + 1).coerceAtMost(8)
            true
        }
        Key.ButtonA, Key.DirectionCenter, Key.Enter -> {
            activate(selection)
            true
        }
        Key.ButtonB -> {
            onDismiss()
            true
        }
        else -> false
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("编辑 EasyTier 配置", style = LumaType.titleM, color = LumaColors.Text)
                Spacer(Modifier.weight(1f))
                DuoControllerButton(
                    "返回",
                    selected = selection == 0,
                    onClick = { onDismiss() },
                    modifier = Modifier.width(100.dp).height(40.dp),
                )
            }
            Text(
                "保存后若 EasyTier 正在运行会重启实例。密钥不会写入日志。",
                style = LumaType.micro,
                color = LumaColors.Tertiary,
            )
            Spacer(Modifier.height(10.dp))
            ConfigRow(
                label = "网络名",
                value = networkName,
                inputSelected = selection == 1,
                onInput = {
                    selection = 1
                    activate(1)
                },
            )
            Spacer(Modifier.height(6.dp))
            ConfigRow(
                label = "网络密钥${if (revealSecret) "" else " · 已遮罩"}",
                value = if (revealSecret) secret else "••••••••",
                inputSelected = selection == 3,
                onInput = {
                    selection = 3
                    activate(3)
                },
                trailing = {
                    DuoControllerButton(
                        if (revealSecret) "隐藏" else "显示",
                        selected = selection == 2,
                        onClick = {
                            selection = 2
                            revealSecret = !revealSecret
                        },
                        modifier = Modifier.width(80.dp).height(40.dp),
                    )
                },
            )
            Spacer(Modifier.height(6.dp))
            ConfigRow(
                label = "虚拟 IPv4",
                value = ipv4,
                inputSelected = selection == 4,
                onInput = {
                    selection = 4
                    activate(4)
                },
            )
            Spacer(Modifier.height(6.dp))
            ConfigRow(
                label = "Peer（每行一个）",
                value = peers,
                inputSelected = selection == 5,
                onInput = {
                    selection = 5
                    activate(5)
                },
            )
            Spacer(Modifier.height(6.dp))
            ConfigRow(
                label = "监听（逗号分隔）",
                value = listeners,
                inputSelected = selection == 6,
                onInput = {
                    selection = 6
                    activate(6)
                },
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DuoControllerButton(
                    "取消",
                    selected = selection == 7,
                    onClick = { onDismiss() },
                    modifier = Modifier.weight(1f).height(44.dp),
                )
                DuoControllerButton(
                    "保存",
                    selected = selection == 8,
                    accent = true,
                    onClick = { save() },
                    modifier = Modifier.weight(1f).height(44.dp),
                )
            }
        }
    }
}

@Composable
private fun ConfigRow(
    label: String,
    value: String,
    inputSelected: Boolean,
    onInput: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Column {
        Text(label, style = LumaType.micro, color = LumaColors.Tertiary)
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .weight(1f)
                    .clip(LumaShapes.control)
                    .background(LumaColors.Surface1)
                    .border(1.dp, LumaColors.Outline, LumaShapes.control)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    value.ifEmpty { " " },
                    style = LumaType.bodyM.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                    ),
                    color = LumaColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(6.dp))
                trailing()
            }
            Spacer(Modifier.width(6.dp))
            DuoControllerButton(
                "输入",
                selected = inputSelected,
                onClick = onInput,
                modifier = Modifier.width(80.dp).height(40.dp),
            )
        }
    }
}
