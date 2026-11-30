// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import android.view.MotionEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuoStickCalibrationTest {
    @Test
    fun onlyAnalogAxesAreKeptForCalibration() {
        val input = mapOf(
            MotionEvent.AXIS_X to 0.1f,
            MotionEvent.AXIS_Y to -0.1f,
            MotionEvent.AXIS_HAT_X to 1f,
            MotionEvent.AXIS_HAT_Y to -1f,
        )
        assertEquals(
            mapOf(MotionEvent.AXIS_X to 0.1f, MotionEvent.AXIS_Y to -0.1f),
            stickCenterValues(input),
        )
    }

    @Test
    fun neutralAxesCanBeSaved() {
        assertTrue(
            canSaveStickCenter(
                mapOf(
                    MotionEvent.AXIS_X to 0f,
                    MotionEvent.AXIS_Y to 0.05f,
                    MotionEvent.AXIS_RX to -0.1f,
                ),
            ),
        )
    }

    @Test
    fun emptyOrOffCenterAxesCannotBeSaved() {
        assertFalse(canSaveStickCenter(emptyMap()))
        assertFalse(canSaveStickCenter(mapOf(MotionEvent.AXIS_X to 0.95f)))
        assertFalse(canSaveStickCenter(mapOf(MotionEvent.AXIS_X to Float.NaN)))
    }
}
