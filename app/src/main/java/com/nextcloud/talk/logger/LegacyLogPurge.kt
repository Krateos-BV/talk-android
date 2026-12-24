/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.logger

import android.util.Log
import java.io.File
import java.io.IOException

object LegacyLogPurge {
    const val MARKER_NAME = ".credentials-purged"
    private val TAG = LegacyLogPurge::class.java.simpleName

    /**
     * Log files written by earlier versions can hold the login app password. The marker lives next to the logs, so
     * log files restored from an older backup are purged too.
     */
    fun purgeOnce(logDir: File) {
        val marker = File(logDir, MARKER_NAME)
        if (marker.exists()) return
        logDir.mkdirs()
        val remaining = logDir.listFiles()?.filterNot { it.delete() }
        if (remaining == null || remaining.isNotEmpty()) {
            Log.w(TAG, "Could not delete old log files, retrying on next start")
            return
        }
        try {
            marker.createNewFile()
        } catch (e: IOException) {
            Log.w(TAG, "Could not mark old log files as deleted", e)
        }
    }
}
