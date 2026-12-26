/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.diag

import kotlinx.coroutines.CoroutineExceptionHandler
import java.io.File
import java.time.Instant
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext

class LeakedExceptionLogger :
    AbstractCoroutineContextElement(CoroutineExceptionHandler),
    CoroutineExceptionHandler {

    override fun handleException(context: CoroutineContext, exception: Throwable) {
        File("build/coroutine-leaks.txt").apply { parentFile?.mkdirs() }
            .appendText("${Instant.now()} ${Thread.currentThread().name} $context\n${exception.stackTraceToString()}\n")
    }
}
