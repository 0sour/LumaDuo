// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import android.view.MotionEvent

/** The six analog stick axes; HAT_X/HAT_Y are D-pad state, not stick centres. */
internal val stickCenterAxes: Set<Int> = setOf(
    MotionEvent.AXIS_X,
    MotionEvent.AXIS_Y,
    MotionEvent.AXIS_Z,
    MotionEvent.AXIS_RZ,
    MotionEvent.AXIS_RX,
    MotionEvent.AXIS_RY,
)

internal fun stickCenterValues(axes: Map<Int, Float>): Map<Int, Float> =
    axes.filterKeys { it in stickCenterAxes }

/** Mirrors StickCenterStore's requirement: every axis must be near neutral. */
internal fun canSaveStickCenter(values: Map<Int, Float>): Boolean =
    values.isNotEmpty() && values.values.all { it.isFinite() && it in -0.9f..0.9f }
