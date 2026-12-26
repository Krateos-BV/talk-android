/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.conversationlist.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class LoggingCoroutineScopeTest {

    @Test
    fun `a failed coroutine doesn't end the scope or leave an uncaught exception`() =
        runBlocking {
            val scope = loggingCoroutineScope("test", Dispatchers.Unconfined)
            val thread = Thread.currentThread()
            val previousHandler = thread.uncaughtExceptionHandler
            var uncaught: Throwable? = null
            thread.setUncaughtExceptionHandler { _, e -> uncaught = e }
            var laterWorkRan = false

            scope.launch { error("Database is closed") }.join()
            scope.launch { laterWorkRan = true }.join()
            thread.uncaughtExceptionHandler = previousHandler

            assertTrue(laterWorkRan)
            assertTrue(uncaught == null)
        }
}
