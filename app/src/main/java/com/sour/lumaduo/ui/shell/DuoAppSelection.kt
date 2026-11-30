// SPDX-License-Identifier: GPL-3.0-only
package com.sour.lumaduo.ui.shell

import com.sour.lumaduo.nvstream.http.NvApp

/** Case-insensitive app filter shared by the app page and its unit tests. */
internal fun filterApps(apps: List<NvApp>, query: String): List<NvApp> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return apps
    return apps.filter { app ->
        app.appName.contains(trimmed, ignoreCase = true) ||
            app.appId.toString() == trimmed
    }
}

/** True when starting [targetAppId] would replace a different running host app. */
internal fun needsAppSwitchConfirmation(runningGameId: Int, targetAppId: Int): Boolean =
    runningGameId != 0 && runningGameId != targetAppId
