/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.logger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class LegacyLogPurgeTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val logDir: File get() = File(folder.root, "logs")

    @Test
    fun `deletes every file written by an earlier version`() {
        listOf(
            "nc_talk_log.txt",
            "nc_talk_log.txt.0",
            "nc_talk_log.txt.1",
            "nc_talk_log.txt.2",
            "nc_talk_log_export.json"
        ).forEach { write(it) }

        LegacyLogPurge.purgeOnce(logDir)

        assertEquals(listOf(LegacyLogPurge.MARKER_NAME), logDir.list()?.toList())
    }

    @Test
    fun `keeps log files written after the purge`() {
        LegacyLogPurge.purgeOnce(logDir)
        val log = write("nc_talk_log.txt")

        LegacyLogPurge.purgeOnce(logDir)

        assertTrue(log.exists())
    }

    @Test
    fun `tries again while an old file cannot be deleted`() {
        val stuck = File(logDir, "stuck").apply { mkdirs() }
        val child = File(stuck, "child").apply { writeText("x") }

        LegacyLogPurge.purgeOnce(logDir)
        child.delete()
        LegacyLogPurge.purgeOnce(logDir)

        assertEquals(listOf(LegacyLogPurge.MARKER_NAME), logDir.list()?.toList())
    }

    private fun write(name: String): File {
        logDir.mkdirs()
        return File(logDir, name).apply { writeText("appPassword") }
    }
}
