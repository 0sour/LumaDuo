// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import com.sour.lumaduo.nvstream.http.NvApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DuoAppSelectionTest {
    private val apps = listOf(
        NvApp("桌面", 100, false),
        NvApp("Steam Big Picture 模式", 200, true),
        NvApp("Xbox 游戏", 300, true),
    )

    @Test
    fun blankQueryReturnsAllApps() {
        assertEquals(apps, filterApps(apps, ""))
        assertEquals(apps, filterApps(apps, "   "))
    }

    @Test
    fun queryMatchesNameIgnoringCaseAndTrims() {
        assertEquals(listOf(apps[1]), filterApps(apps, "  steam "))
        assertEquals(listOf(apps[2]), filterApps(apps, "XBOX"))
    }

    @Test
    fun queryMatchesExactAppId() {
        assertEquals(listOf(apps[2]), filterApps(apps, "300"))
        assertTrue(filterApps(apps, "30").isEmpty())
    }

    @Test
    fun unmatchedQueryReturnsEmpty() {
        assertTrue(filterApps(apps, "no-such-app").isEmpty())
    }

    @Test
    fun confirmationOnlyForDifferentRunningApp() {
        assertTrue(needsAppSwitchConfirmation(runningGameId = 100, targetAppId = 200))
        assertFalse(needsAppSwitchConfirmation(runningGameId = 100, targetAppId = 100))
        assertFalse(needsAppSwitchConfirmation(runningGameId = 0, targetAppId = 100))
    }
}
