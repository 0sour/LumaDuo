// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.sour.lumaduo.duo.DuoRemoteController
import com.sour.lumaduo.duo.DuoRemoteRepository
import com.sour.lumaduo.ui.luma.DuoKeys
import com.sour.lumaduo.ui.luma.LumaColors
import com.sour.lumaduo.ui.luma.LumaFocusable
import com.sour.lumaduo.ui.luma.LumaShapes
import com.sour.lumaduo.ui.luma.LumaType
import kotlinx.coroutines.delay

@Composable
fun DuoRemotePage(
    snapshot: DuoRemoteRepository.Snapshot,
    runtime: DuoRemoteController.State,
    onStartStop: () -> Unit,
    onEditConfig: () -> Unit,
    onAdvanced: () -> Unit,
    onCopyPcConfig: () -> Unit,
    onShowQr: () -> Unit,
    onAddManualHost: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val running = runtime.phase == DuoRemoteController.Phase.STARTING ||
        runtime.phase == DuoRemoteController.Phase.CONNECTED
    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            RemoteConfigCard(
                snapshot = snapshot,
                runtime = runtime,
                running = running,
                onStartStop = onStartStop,
                onEdit = onEditConfig,
                onAdvanced = onAdvanced,
                onCopyPcConfig = onCopyPcConfig,
                onShowQr = onShowQr,
                modifier = Modifier.weight(1.25f).fillMaxSize(),
            )
            RemoteStatusCard(
                runtime = runtime,
                running = running,
                modifier = Modifier.weight(1f).fillMaxSize(),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(LumaShapes.card)
                .background(LumaColors.Surface1)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("手动添加主机", style = LumaType.bodyM, color = LumaColors.Text)
                Text(
                    "主机虚拟 IP · 可与局域网地址不同",
                    style = LumaType.micro,
                    color = LumaColors.Tertiary,
                )
            }
            LumaFocusable(
                onClick = onAddManualHost,
                modifier = Modifier.width(140.dp).height(38.dp),
                cornerRadius = 8.dp,
            ) { focused ->
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(LumaShapes.control)
                        .background(if (focused) LumaColors.Surface3 else LumaColors.Surface2)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(snapshot.hostIp, style = LumaType.bodyM, color = LumaColors.Secondary)
                }
            }
            Spacer(Modifier.width(6.dp))
            DuoTextButton(
                text = "添加",
                onClick = onAddManualHost,
                accent = true,
                modifier = Modifier.width(70.dp),
            )
        }
    }
}

@Composable
private fun RemoteConfigCard(
    snapshot: DuoRemoteRepository.Snapshot,
    runtime: DuoRemoteController.State,
    running: Boolean,
    onStartStop: () -> Unit,
    onEdit: () -> Unit,
    onAdvanced: () -> Unit,
    onCopyPcConfig: () -> Unit,
    onShowQr: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(LumaShapes.card)
            .background(LumaColors.Surface1)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("EasyTier", style = LumaType.titleM, color = LumaColors.Text)
                Text(
                    "Android 内置客户端",
                    style = LumaType.micro,
                    color = LumaColors.Tertiary,
                )
            }
            DuoChip(
                text = when (runtime.phase) {
                    DuoRemoteController.Phase.CONNECTED -> "已连接"
                    DuoRemoteController.Phase.STARTING -> "启动中"
                    DuoRemoteController.Phase.NEED_PERMISSION -> "待授权"
                    DuoRemoteController.Phase.ERROR -> "错误"
                    else -> "未启动"
                },
                tone = when (runtime.phase) {
                    DuoRemoteController.Phase.CONNECTED -> LumaColors.Success
                    DuoRemoteController.Phase.STARTING -> LumaColors.Accent
                    DuoRemoteController.Phase.NEED_PERMISSION -> LumaColors.Warning
                    DuoRemoteController.Phase.ERROR -> LumaColors.Error
                    else -> LumaColors.Secondary
                },
            )
        }
        Spacer(Modifier.height(7.dp))
        RemoteLine("网络名", snapshot.networkName)
        RemoteLine("网络密钥", if (snapshot.hasSecret) "••••••••••••" else "未设置")
        RemoteLine("本机虚拟 IP", runtime.virtualIp ?: "${snapshot.ipv4}/24")
        RemoteLine("Peer", snapshot.peers.firstOrNull()?.let {
            if (snapshot.peers.size > 1) "$it +${snapshot.peers.size - 1}" else it
        } ?: "—")
        RemoteLine("主机虚拟 IP", snapshot.hostIp)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DuoTextButton(
                text = when {
                    running -> "停止 EasyTier"
                    runtime.phase == DuoRemoteController.Phase.NEED_PERMISSION -> "授权 EasyTier"
                    else -> "启动 EasyTier"
                },
                onClick = onStartStop,
                accent = !running,
                modifier = Modifier.weight(1f),
            )
            DuoTextButton("编辑", onClick = onEdit, modifier = Modifier.width(64.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DuoTextButton("复制 PC 配置", onClick = onCopyPcConfig, modifier = Modifier.weight(1f))
            DuoTextButton("二维码", onClick = onShowQr, modifier = Modifier.weight(1f))
            DuoTextButton("高级", onClick = onAdvanced, modifier = Modifier.width(58.dp))
        }
    }
}

@Composable
private fun RemoteStatusCard(
    runtime: DuoRemoteController.State,
    running: Boolean,
    modifier: Modifier = Modifier,
) {
    val tone = when (runtime.phase) {
        DuoRemoteController.Phase.CONNECTED -> LumaColors.Success
        DuoRemoteController.Phase.STARTING -> LumaColors.Accent
        DuoRemoteController.Phase.NEED_PERMISSION -> LumaColors.Warning
        DuoRemoteController.Phase.ERROR -> LumaColors.Error
        else -> LumaColors.Disabled
    }
    val title = when (runtime.phase) {
        DuoRemoteController.Phase.STOPPED -> "未启动"
        DuoRemoteController.Phase.NEED_PERMISSION -> "待授权"
        DuoRemoteController.Phase.STARTING -> "启动中"
        DuoRemoteController.Phase.CONNECTED -> "已连接"
        DuoRemoteController.Phase.ERROR -> "错误"
    }
    val detail = when {
        runtime.error != null -> runtime.error
        runtime.phase == DuoRemoteController.Phase.CONNECTED ->
            runtime.latencyMs?.let { "P2P · $it ms" } ?: "virtual LAN"
        runtime.phase == DuoRemoteController.Phase.STARTING -> "正在加入网络"
        runtime.phase == DuoRemoteController.Phase.NEED_PERMISSION -> "需要 VPN 权限"
        runtime.phase == DuoRemoteController.Phase.ERROR -> "检查配置后重试"
        else -> "等待启动"
    }
    Column(
        modifier
            .clip(LumaShapes.card)
            .background(LumaColors.Surface1)
            .padding(10.dp),
    ) {
        Text("连接状态", style = LumaType.micro, color = LumaColors.Tertiary)
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = LumaType.titleM, color = LumaColors.Text)
                Text(
                    text = detail,
                    style = LumaType.micro,
                    color = if (runtime.error != null) LumaColors.Error else LumaColors.Tertiary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(tone),
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(91.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LumaColors.Surface2)
                .drawBehind {
                    drawLine(
                        color = LumaColors.Accent.copy(alpha = 0.35f),
                        start = Offset(size.width * 0.2f, size.height / 2f),
                        end = Offset(size.width * 0.8f, size.height / 2f),
                        strokeWidth = 1.5f,
                    )
                },
        ) {
            Column(
                Modifier.align(Alignment.CenterStart).padding(start = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(com.sour.lumaduo.R.drawable.duo_ic_gamepad),
                    contentDescription = null,
                    tint = LumaColors.Secondary,
                    modifier = Modifier.size(18.dp),
                )
                Text("本机", style = LumaType.micro, color = LumaColors.Tertiary)
            }
            Column(
                Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LumaColors.Surface2)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("EasyTier", style = LumaType.label, color = LumaColors.Accent)
                Text(
                    if (running) "virtual LAN" else "offline",
                    style = LumaType.micro,
                    color = LumaColors.Tertiary,
                )
            }
            Column(
                Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(com.sour.lumaduo.R.drawable.duo_ic_monitor),
                    contentDescription = null,
                    tint = LumaColors.Secondary,
                    modifier = Modifier.size(18.dp),
                )
                Text("PC", style = LumaType.micro, color = LumaColors.Tertiary)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth()) {
            RemoteStat("节点", if (running) runtime.peers.toString() else "0", Modifier.weight(1f))
            RemoteStat("延迟", runtime.latencyMs?.let { "$it ms" } ?: "—", Modifier.weight(1f))
            // EasyTier's network info has no packet-loss field; never invent 0.0%.
            RemoteStat("丢包", "—", Modifier.weight(1f))
        }
    }
}

@Composable
private fun RemoteStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = LumaType.label, color = LumaColors.Text)
        Text(label, style = LumaType.micro, color = LumaColors.Tertiary)
    }
}

@Composable
private fun RemoteLine(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Text(label, style = LumaType.micro, color = LumaColors.Tertiary, modifier = Modifier.width(62.dp))
        Text(
            value,
            style = LumaType.micro,
            color = LumaColors.Secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DuoQrOverlay(
    content: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val bitmap = remember(content) { runCatching { qrBitmap(content, 640) }.getOrNull() }
    val firstFocus = rememberOverlayInitialFocus()
    DuoOverlay(onDismiss = onDismiss, width = 420.dp) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("PC 配置二维码", style = LumaType.titleM, color = LumaColors.Text)
            Text(
                "在 PC 端 EasyTier 导入；二维码包含网络密钥。",
                style = LumaType.micro,
                color = LumaColors.Tertiary,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .size(224.dp)
                    .clip(LumaShapes.control)
                    .background(Color.White)
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (bitmap != null) {
                    Image(bitmap = bitmap.asImageBitmap(), contentDescription = "PC 配置二维码")
                } else {
                    Text("无法生成二维码", style = LumaType.caption, color = Color.Black)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DuoTextButton(
                    "复制配置",
                    onClick = { copyToClipboard(context, "LumaDuo EasyTier PC", content) },
                    focusRequester = firstFocus,
                    modifier = Modifier.weight(1f),
                )
                DuoTextButton("关闭", onClick = onDismiss, accent = true, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun DuoRemoteAdvanced(
    config: DuoRemoteRepository.Config,
    onSave: (DuoRemoteRepository.Config) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember(config) { mutableStateOf(config) }
    var selection by remember { mutableIntStateOf(0) }
    val focusers = remember { List(12) { FocusRequester() } }

    fun toggle(index: Int) {
        value = when (index) {
            0 -> value.copy(useSmoltcp = !value.useSmoltcp)
            1 -> value.copy(latencyFirst = !value.latencyFirst)
            2 -> value.copy(disableP2p = !value.disableP2p)
            3 -> value.copy(privateMode = !value.privateMode)
            4 -> value.copy(disableIpv6 = !value.disableIpv6)
            5 -> value.copy(enableKcpProxy = !value.enableKcpProxy)
            6 -> value.copy(enableQuicProxy = !value.enableQuicProxy)
            7 -> value.copy(proxyForwardBySystem = !value.proxyForwardBySystem)
            8 -> value.copy(disableEncryption = !value.disableEncryption)
            else -> value
        }
    }

    fun resetDefaults() {
        value = value.copy(
            networkName = "easytier",
            secret = "",
            ipv4 = "10.0.0.1",
            peers = "tcp://public.easytier.top:11010",
            listeners = "tcp://0.0.0.0:11010\nudp://0.0.0.0:11010\nwg://0.0.0.0:11011",
            useSmoltcp = false,
            latencyFirst = false,
            disableP2p = false,
            privateMode = false,
            disableIpv6 = false,
            enableKcpProxy = false,
            disableKcpInput = false,
            enableQuicProxy = false,
            disableQuicInput = false,
            proxyForwardBySystem = false,
            disableEncryption = false,
            disableUdpHolePunching = false,
            disableSymHolePunching = false,
        )
    }

    fun move(delta: Int) {
        selection = (selection + delta).coerceIn(0, focusers.lastIndex)
        runCatching { focusers[selection].requestFocus() }
    }

    fun activate(index: Int) {
        when (index) {
            in 0..8 -> toggle(index)
            9 -> resetDefaults()
            10 -> onDismiss()
            11 -> onSave(value)
        }
    }

    LaunchedEffect(Unit) {
        delay(120)
        runCatching { focusers[0].requestFocus() }
    }

    DuoOverlay(onDismiss = onDismiss, width = 460.dp) {
        Column(
            Modifier.onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionUp -> {
                        move(-1)
                        true
                    }
                    Key.DirectionDown -> {
                        move(1)
                        true
                    }
                    DuoKeys.Confirm, Key.DirectionCenter, Key.Enter -> {
                        activate(selection)
                        true
                    }
                    DuoKeys.Back -> {
                        onDismiss()
                        true
                    }
                    else -> false
                }
            },
        ) {
            Text("EasyTier 高级 flags", style = LumaType.titleM, color = LumaColors.Text)
            Text("默认关闭；不确定时保持默认。", style = LumaType.micro, color = LumaColors.Tertiary)
            Spacer(Modifier.height(8.dp))
            val toggles = listOf(
                "smoltcp" to value.useSmoltcp,
                "延迟优先" to value.latencyFirst,
                "禁用 P2P" to value.disableP2p,
                "私有模式" to value.privateMode,
                "禁用 IPv6" to value.disableIpv6,
                "KCP 代理" to value.enableKcpProxy,
                "QUIC 代理" to value.enableQuicProxy,
                "系统代理转发" to value.proxyForwardBySystem,
                "禁用加密" to value.disableEncryption,
            )
            toggles.forEachIndexed { index, (label, checked) ->
                AdvancedToggle(
                    label = label,
                    checked = checked,
                    focusRequester = focusers[index],
                    onFocused = { selection = index },
                    onToggle = { toggle(index) },
                )
            }
            Spacer(Modifier.height(8.dp))
            DuoTextButton(
                "填入默认值（保存后生效）",
                onClick = ::resetDefaults,
                focusRequester = focusers[9],
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DuoTextButton(
                    "取消",
                    onClick = onDismiss,
                    focusRequester = focusers[10],
                    modifier = Modifier.weight(1f),
                )
                DuoTextButton(
                    "保存",
                    onClick = { onSave(value) },
                    accent = true,
                    focusRequester = focusers[11],
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AdvancedToggle(
    label: String,
    checked: Boolean,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
    onToggle: () -> Unit,
) {
    DuoSettingRow(
        title = label,
        value = if (checked) "开" else "关",
        isSwitch = true,
        switchOn = checked,
        focusRequester = focusRequester,
        onFocused = { if (it) onFocused() },
        onActivate = onToggle,
    )
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    manager?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun qrBitmap(content: String, size: Int): android.graphics.Bitmap {
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
    val pixels = IntArray(size * size)
    for (y in 0 until size) {
        for (x in 0 until size) {
            pixels[y * size + x] = if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        }
    }
    return android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, size, 0, 0, size, size)
    }
}
