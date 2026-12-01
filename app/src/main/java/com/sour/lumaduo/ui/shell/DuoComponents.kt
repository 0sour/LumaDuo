// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sour.lumaduo.ui.luma.LocalDuoFocusMemory
import com.sour.lumaduo.ui.luma.LumaColors
import com.sour.lumaduo.ui.luma.LumaFocusable
import com.sour.lumaduo.ui.luma.LumaShapes
import com.sour.lumaduo.ui.luma.LumaType
import com.sour.lumaduo.ui.luma.lumaFocusRing
import kotlinx.coroutines.delay

@Composable
fun DuoSectionHeader(
    title: String,
    meta: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = LumaType.label,
            color = LumaColors.Text,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = meta,
            style = LumaType.micro,
            color = LumaColors.Tertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DuoEmpty(
    title: String,
    detail: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = LumaType.bodyM,
            color = LumaColors.Secondary,
        )
        if (detail != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail,
                style = LumaType.caption,
                color = LumaColors.Tertiary,
            )
        }
        if (action != null) {
            Spacer(Modifier.height(12.dp))
            action()
        }
    }
}

@Composable
fun DuoInfoPanel(
    modifier: Modifier = Modifier,
    title: String,
    rows: List<Pair<String, String>>,
) {
    Column(
        modifier
            .clip(LumaShapes.card)
            .background(LumaColors.Surface1)
            .padding(12.dp),
    ) {
        Text(
            text = title,
            style = LumaType.label,
            color = LumaColors.Text,
        )
        Spacer(Modifier.height(8.dp))
        rows.forEach { (label, value) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Text(
                    text = label,
                    style = LumaType.caption,
                    color = LumaColors.Tertiary,
                    modifier = Modifier.width(52.dp),
                )
                Text(
                    text = value,
                    style = LumaType.caption,
                    color = LumaColors.Secondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * One row in a settings page. The whole row is a single focus target; A opens/adjusts,
 * left/right adjusts values in place, and switches toggle on A.
 */
@Composable
fun DuoSettingRow(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    isSwitch: Boolean = false,
    switchOn: Boolean = false,
    isSubpage: Boolean = false,
    enabled: Boolean = true,
    requiresReconnect: Boolean = false,
    focusRequester: FocusRequester? = null,
    onFocused: ((Boolean) -> Unit)? = null,
    onActivate: (() -> Unit)? = null,
    onAdjust: ((Int) -> Unit)? = null,
) {
    val clickable = enabled && onActivate != null
    LumaFocusable(
        onClick = { onActivate?.invoke() },
        enabled = clickable,
        focusRequester = focusRequester,
        onFocused = onFocused,
        onNavigateKey = { key ->
            if (enabled && onAdjust != null) {
                when (key) {
                    Key.DirectionLeft -> {
                        onAdjust(-1)
                        true
                    }
                    Key.DirectionRight -> {
                        onAdjust(1)
                        true
                    }
                    else -> false
                }
            } else {
                false
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        cornerRadius = 8.dp,
    ) { focused ->
        Row(
            Modifier
                .fillMaxSize()
                .clip(LumaShapes.control)
                .background(if (focused) LumaColors.Surface3 else Color.Transparent)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = LumaType.bodyM,
                        color = if (enabled) LumaColors.Text else LumaColors.Disabled,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (requiresReconnect) {
                        Spacer(Modifier.width(6.dp))
                        DuoChip("重连")
                    }
                }
                if (detail != null) {
                    Text(
                        text = detail,
                        style = LumaType.micro,
                        color = LumaColors.Tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (isSwitch) {
                Switch(
                    checked = switchOn,
                    onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LumaColors.OnAccent,
                        checkedTrackColor = LumaColors.Accent,
                        uncheckedThumbColor = LumaColors.Secondary,
                        uncheckedTrackColor = LumaColors.Surface3,
                        uncheckedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier.size(width = 40.dp, height = 24.dp),
                )
            } else {
                if (onAdjust != null && focused) {
                    Text("‹", style = LumaType.caption, color = LumaColors.Accent)
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = value,
                    style = LumaType.bodyM.copy(fontWeight = FontWeight.Medium),
                    color = if (clickable || onAdjust != null) LumaColors.Accent else LumaColors.Secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (onAdjust != null && focused) {
                    Spacer(Modifier.width(4.dp))
                    Text("›", style = LumaType.caption, color = LumaColors.Accent)
                } else if (isSubpage) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        painter = painterResource(com.sour.lumaduo.R.drawable.duo_ic_chevron_right),
                        contentDescription = null,
                        tint = LumaColors.Tertiary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DuoSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val step = (range.endInclusive - range.start) / (steps + 1).coerceAtLeast(1)
    fun adjust(delta: Float) {
        onValueChange((value + delta).coerceIn(range.start, range.endInclusive))
        onValueChangeFinished?.invoke()
    }
    LumaFocusable(
        onClick = { adjust(step) },
        onNavigateKey = { key ->
            when (key) {
                Key.DirectionLeft -> {
                    adjust(-step)
                    true
                }
                Key.DirectionRight -> {
                    adjust(step)
                    true
                }
                else -> false
            }
        },
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 8.dp,
    ) { focused ->
        Column(
            Modifier
                .fillMaxWidth()
                .background(if (focused) LumaColors.Surface3 else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, style = LumaType.bodyM, color = LumaColors.Text)
                    if (detail != null) {
                        Text(detail, style = LumaType.micro, color = LumaColors.Tertiary)
                    }
                }
                Text(
                    valueLabel,
                    style = LumaType.bodyM.copy(fontWeight = FontWeight.Medium),
                    color = LumaColors.Accent,
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                steps = steps,
                onValueChangeFinished = onValueChangeFinished,
                colors = SliderDefaults.colors(
                    thumbColor = LumaColors.Accent,
                    activeTrackColor = LumaColors.Accent,
                    inactiveTrackColor = LumaColors.Surface3,
                ),
                modifier = Modifier
                    .height(24.dp)
                    .focusProperties { canFocus = false },
            )
        }
    }
}

@Composable
fun DuoChip(text: String, tone: Color = LumaColors.Accent) {
    Text(
        text = text,
        style = LumaType.micro.copy(fontWeight = FontWeight.Medium),
        color = tone,
        modifier = Modifier
            .clip(LumaShapes.chip)
            .background(tone.copy(alpha = 0.12f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun DuoNumericKeypad(
    onKey: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "⌫")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { key ->
                    DuoTextButton(
                        text = key,
                        onClick = { onKey(if (key == "⌫") "back" else key) },
                        modifier = Modifier.weight(1f).height(38.dp),
                    )
                }
            }
        }
    }
}

/**
 * A text field edit request for [DuoTextKeyboardOverlay]. The editor stays composed
 * underneath, so a controller user can return to the form after the keyboard closes.
 */
data class DuoKeyboardRequest(
    val label: String,
    val value: String,
    val singleLine: Boolean = true,
    val onCommit: (String) -> Unit,
)

private enum class DuoKeyboardAction { SHIFT, BACKSPACE, PAGE, SPACE, NEWLINE, CANCEL, DONE }

private data class DuoKeyboardKey(
    val label: String,
    val text: String? = null,
    val action: DuoKeyboardAction? = null,
    val weight: Float = 1f,
    val accent: Boolean = false,
)

private val duoLetterRows = listOf(
    "qwertyuiop".map { DuoKeyboardKey(it.toString(), it.toString()) },
    "asdfghjkl-".map { DuoKeyboardKey(it.toString(), it.toString()) },
    listOf(
        DuoKeyboardKey("⇧", action = DuoKeyboardAction.SHIFT, weight = 1.25f),
    ) + "zxcvbnm.".map { DuoKeyboardKey(it.toString(), it.toString()) } +
        listOf(DuoKeyboardKey("⌫", action = DuoKeyboardAction.BACKSPACE, weight = 1.25f)),
)

private val duoSymbolRows = listOf(
    "1234567890".map { DuoKeyboardKey(it.toString(), it.toString()) },
    listOf(":", "/", "_", "@", "+", "=", ",", ";", "?", "!")
        .map { DuoKeyboardKey(it, it) },
    listOf("-", ".", "#", "%", "&", "*", "(", ")", "[", "]", "{", "}", "~")
        .map { DuoKeyboardKey(it, it) },
)

/**
 * Controller-first ASCII keyboard for shell forms (host address, EasyTier config).
 * It edits a local draft and only commits on 完成, so 取消 never half-applies.
 *
 * The panel keeps focus and this composable runs its own D-pad grid. Letting the
 * global focus search run from the panel can select a page control behind the scrim.
 */
@Composable
fun DuoTextKeyboardOverlay(
    request: DuoKeyboardRequest,
    onDismiss: () -> Unit,
) {
    var draft by remember(request) { mutableStateOf(request.value) }
    var symbols by remember(request) { mutableStateOf(false) }
    var caps by remember(request) { mutableStateOf(false) }
    var row by remember(request) { mutableStateOf(0) }
    var col by remember(request) { mutableStateOf(0) }

    val rows = remember(symbols, request.singleLine) {
        buildList {
            addAll(if (symbols) duoSymbolRows else duoLetterRows)
            add(
                buildList {
                    add(DuoKeyboardKey(if (symbols) "ABC" else "符号", action = DuoKeyboardAction.PAGE, weight = 1.25f))
                    add(DuoKeyboardKey("空格", action = DuoKeyboardAction.SPACE, weight = 3.2f))
                    if (!request.singleLine) {
                        add(DuoKeyboardKey("换行", action = DuoKeyboardAction.NEWLINE, weight = 1.25f))
                    }
                    add(DuoKeyboardKey("⌫", action = DuoKeyboardAction.BACKSPACE, weight = 1.25f))
                },
            )
            add(
                listOf(
                    DuoKeyboardKey("取消", action = DuoKeyboardAction.CANCEL),
                    DuoKeyboardKey("完成", action = DuoKeyboardAction.DONE, accent = true),
                ),
            )
        }
    }

    fun clampSelection() {
        row = row.coerceIn(0, rows.lastIndex)
        col = col.coerceIn(0, rows[row].lastIndex)
    }
    LaunchedEffect(rows) { clampSelection() }

    fun press(key: DuoKeyboardKey) {
        when (key.action) {
            DuoKeyboardAction.SHIFT -> caps = !caps
            DuoKeyboardAction.BACKSPACE -> draft = draft.dropLast(1)
            DuoKeyboardAction.PAGE -> {
                symbols = !symbols
                row = 0
                col = 0
            }
            DuoKeyboardAction.SPACE -> draft += " "
            DuoKeyboardAction.NEWLINE -> if (!request.singleLine) draft += "\n"
            DuoKeyboardAction.CANCEL -> onDismiss()
            DuoKeyboardAction.DONE -> {
                request.onCommit(draft)
                onDismiss()
            }
            null -> key.text?.let { text ->
                draft += if (caps && text.length == 1 && text[0].isLetter()) {
                    text.uppercase()
                } else {
                    text
                }
            }
        }
    }

    fun move(deltaRow: Int, deltaCol: Int) {
        if (deltaRow != 0) {
            row = (row + deltaRow).coerceIn(0, rows.lastIndex)
            col = col.coerceAtMost(rows[row].lastIndex)
        }
        if (deltaCol != 0) {
            col = (col + deltaCol).coerceIn(0, rows[row].lastIndex)
        }
    }

    fun handle(event: KeyEvent): Boolean = when (event.key) {
        Key.DirectionUp -> { move(-1, 0); true }
        Key.DirectionDown -> { move(1, 0); true }
        Key.DirectionLeft -> { move(0, -1); true }
        Key.DirectionRight -> { move(0, 1); true }
        Key.Tab -> {
            if (col == rows[row].lastIndex) {
                row = (row + 1).coerceAtMost(rows.lastIndex)
                col = 0
            } else {
                col += 1
            }
            true
        }
        Key.ButtonA, Key.DirectionCenter, Key.Enter -> {
            press(rows[row][col])
            true
        }
        Key.ButtonB -> {
            onDismiss()
            true
        }
        else -> {
            val code = event.utf16CodePoint
            when {
                code == '\n'.code || code == '\r'.code -> {
                    if (!request.singleLine) draft += "\n"
                    true
                }
                code >= 32 && code != 127 -> {
                    draft += code.toChar()
                    true
                }
                else -> false
            }
        }
    }

    val shown = draft.replace("\n", "⏎ ")
    DuoOverlay(onDismiss = onDismiss, width = 560.dp, onPanelKey = { handle(it) }) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("输入 · ${request.label}", style = LumaType.titleM, color = LumaColors.Text)
                Spacer(Modifier.weight(1f))
                Text(
                    if (symbols) "符号" else if (caps) "大写" else "小写",
                    style = LumaType.micro,
                    color = LumaColors.Accent,
                )
            }
            Text(
                "手柄选择键位，A 输入；⌫ 删除，完成后选“完成”。",
                style = LumaType.micro,
                color = LumaColors.Tertiary,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 32.dp)
                    .clip(LumaShapes.control)
                    .background(LumaColors.Bg)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    shown.ifEmpty { " " },
                    style = LumaType.bodyM.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    ),
                    color = LumaColors.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            rows.forEachIndexed { rowIndex, keys ->
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    keys.forEachIndexed { colIndex, key ->
                        DuoControllerButton(
                            label = key.label,
                            selected = rowIndex == row && colIndex == col,
                            accent = key.accent ||
                                key.action == DuoKeyboardAction.SHIFT && caps,
                            onClick = {
                                row = rowIndex
                                col = colIndex
                                press(key)
                            },
                            modifier = Modifier.weight(key.weight).height(34.dp),
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
            }
        }
    }
}

@Composable
fun DuoControllerButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .clip(LumaShapes.control)
            .background(
                when {
                    !enabled -> LumaColors.Surface1
                    accent -> LumaColors.Accent
                    selected -> LumaColors.Surface3
                    else -> LumaColors.Surface1
                },
            )
            .border(
                1.dp,
                when {
                    selected -> LumaColors.FocusRing
                    accent -> LumaColors.Accent
                    else -> LumaColors.Outline
                },
                LumaShapes.control,
            )
            .lumaFocusRing(10.dp, selected && enabled)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = LumaType.bodyM.copy(fontWeight = FontWeight.Medium),
            color = when {
                !enabled -> LumaColors.Disabled
                accent -> LumaColors.OnAccent
                else -> LumaColors.Text
            },
        )
    }
}

/**
 * Requests focus on the first control of a plain overlay after it is laid out.
 * Overlays that own a custom key grid pass onPanelKey instead.
 */
@Composable
fun rememberOverlayInitialFocus(): FocusRequester {
    val requester = remember { FocusRequester() }
    val view = LocalView.current
    LaunchedEffect(Unit) {
        delay(120)
        // A touch-opened overlay can leave the presentation window without focus;
        // request it before moving focus into the overlay.
        runCatching { view.requestFocus() }
        runCatching { requester.requestFocus() }
        delay(250)
        runCatching { requester.requestFocus() }
    }
    return requester
}

/**
 * In-window modal. We intentionally do not use android.app.Dialog/Popup: the bottom
 * Presentation must keep ownership of its window on display 2.
 */
@Composable
fun DuoOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 420.dp,
    onPanelKey: ((KeyEvent) -> Boolean)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val panelFocus = remember { FocusRequester() }
    val focusMemory = LocalDuoFocusMemory.current
    val restoreFocus = remember { focusMemory?.last }
    val view = LocalView.current

    DisposableEffect(Unit) {
        onDispose {
            val target = restoreFocus ?: return@onDispose
            view.post { runCatching { target.requestFocus() } }
        }
    }

    // Panels with their own key grid keep focus. Plain overlays leave focus to the
    // caller's first-control requester; focusing the panel here can override it.
    LaunchedEffect(Unit) {
        if (onPanelKey != null) {
            withFrameNanos { }
            panelFocus.requestFocus()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onDismiss() })
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .widthIn(max = width)
                .fillMaxWidth(0.92f)
                .heightIn(max = 372.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(LumaColors.Surface2)
                .border(1.dp, LumaColors.Outline, RoundedCornerShape(16.dp))
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    // The owner of the overlay handles its own D-pad grid. Global
                    // moveFocus from the panel can pick a page control behind the
                    // scrim, which is why the panel is a hard focus boundary.
                    onPanelKey?.invoke(event) == true
                }
                .then(
                    if (onPanelKey != null) {
                        Modifier.focusRequester(panelFocus).focusable()
                    } else {
                        Modifier
                    },
                )
                .pointerInput(Unit) {
                    // Consume taps so the scrim underneath does not dismiss the panel.
                    detectTapGestures(onTap = { })
                }
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            content()
        }
    }
}

@Composable
fun DuoConfirmPanel(
    title: String,
    body: String,
    confirmLabel: String,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    danger: Boolean = true,
    cancelFocus: FocusRequester? = null,
) {
    Column {
        Text(title, style = LumaType.titleM, color = LumaColors.Text)
        Spacer(Modifier.height(6.dp))
        Text(body, style = LumaType.caption, color = LumaColors.Secondary)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            DuoTextButton(
                "取消",
                onClick = onCancel,
                focusRequester = cancelFocus,
                modifier = Modifier.weight(1f),
            )
            DuoTextButton(
                confirmLabel,
                onClick = onConfirm,
                modifier = Modifier.weight(1f),
                accent = danger,
                danger = danger,
            )
        }
    }
}

@Composable
fun DuoTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
) {
    LumaFocusable(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(44.dp),
        cornerRadius = 10.dp,
        focusRequester = focusRequester,
    ) { focused ->
        Box(
            Modifier
                .fillMaxSize()
                .clip(LumaShapes.control)
                .background(
                    when {
                        !enabled -> LumaColors.Surface1
                        danger -> LumaColors.Error.copy(alpha = if (focused) 0.22f else 0.12f)
                        accent -> LumaColors.Accent
                        focused -> LumaColors.Surface3
                        else -> LumaColors.Surface1
                    },
                )
                .border(
                    1.dp,
                    when {
                        !enabled -> LumaColors.Outline
                        danger -> LumaColors.Error.copy(alpha = 0.6f)
                        accent -> LumaColors.Accent
                        focused -> LumaColors.FocusRing
                        else -> LumaColors.Outline
                    },
                    LumaShapes.control,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = LumaType.bodyM.copy(fontWeight = FontWeight.Medium),
                color = when {
                    !enabled -> LumaColors.Disabled
                    danger -> LumaColors.Error
                    accent -> LumaColors.OnAccent
                    else -> LumaColors.Text
                },
            )
        }
    }
}
