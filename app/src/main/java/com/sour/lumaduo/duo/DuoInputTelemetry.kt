// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.duo

import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Low-cost local telemetry for the controller diagnostics page. Frames are only
 * collected while the page is visible; nothing is logged or sent off-device.
 */
object DuoInputTelemetry {
    data class Snapshot(
        val deviceName: String = "",
        val deviceId: Int = -1,
        val axes: Map<Int, Float> = emptyMap(),
        val keys: Set<Int> = emptySet(),
        val updatedAtMs: Long = 0L,
    )

    private val _active = MutableStateFlow(false)
    val active: StateFlow<Boolean> = _active.asStateFlow()

    private val _snapshot = MutableStateFlow(Snapshot())
    val snapshot: StateFlow<Snapshot> = _snapshot.asStateFlow()

    private val pressedKeys = linkedSetOf<Int>()

    fun setActive(active: Boolean) {
        _active.value = active
        if (!active) {
            pressedKeys.clear()
            _snapshot.value = Snapshot()
        }
    }

    fun onMotion(event: MotionEvent) {
        if (!_active.value) return
        if (!event.isFromSource(InputDevice.SOURCE_JOYSTICK) &&
            !event.isFromSource(InputDevice.SOURCE_GAMEPAD)
        ) {
            return
        }
        val device = event.device ?: return
        val axes = intArrayOf(
            MotionEvent.AXIS_X,
            MotionEvent.AXIS_Y,
            MotionEvent.AXIS_Z,
            MotionEvent.AXIS_RZ,
            MotionEvent.AXIS_RX,
            MotionEvent.AXIS_RY,
            MotionEvent.AXIS_HAT_X,
            MotionEvent.AXIS_HAT_Y,
        ).filter { axis ->
            device.getMotionRange(axis, InputDevice.SOURCE_JOYSTICK) != null
        }.associateWith { axis -> event.getAxisValue(axis) }
        if (axes.isEmpty()) return
        _snapshot.value = _snapshot.value.copy(
            deviceName = device.name,
            deviceId = device.id,
            axes = axes,
            updatedAtMs = SystemClock.uptimeMillis(),
        )
    }

    fun onKey(event: KeyEvent) {
        if (!_active.value) return
        if (!event.isFromSource(InputDevice.SOURCE_GAMEPAD)) return
        if (event.action == KeyEvent.ACTION_DOWN) {
            pressedKeys.add(event.keyCode)
        } else if (event.action == KeyEvent.ACTION_UP) {
            pressedKeys.remove(event.keyCode)
        }
        _snapshot.value = _snapshot.value.copy(
            deviceName = event.device?.name ?: _snapshot.value.deviceName,
            deviceId = event.device?.id ?: _snapshot.value.deviceId,
            keys = pressedKeys.toSet(),
            updatedAtMs = SystemClock.uptimeMillis(),
        )
    }
}
