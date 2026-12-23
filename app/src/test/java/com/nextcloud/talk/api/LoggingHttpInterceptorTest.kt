/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.api

import android.app.Application
import com.nextcloud.talk.logger.Level
import com.nextcloud.talk.logger.Logger
import com.nextcloud.talk.logger.LogsRepository
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [33])
class LoggingHttpInterceptorTest {

    private val server = MockWebServer()
    private val logger = mock<Logger>()
    private val logsRepository = mock<LogsRepository>()

    @Before
    fun setUp() {
        server.start()
        whenever(logsRepository.minimumLevel).thenReturn(Level.DEBUG)
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `login flow poll is logged without bodies, credentials or cookies`() {
        server.enqueue(
            MockResponse.Builder()
                .addHeader("Set-Cookie", "nc_session=session-secret")
                .body("""{"loginName":"alice","appPassword":"app-password-secret"}""")
                .build()
        )
        val client = OkHttpClient.Builder()
            .addInterceptor(LoggingHttpInterceptor(logger, logsRepository))
            .build()
        val request = Request.Builder()
            .url(server.url("/index.php/login/v2/poll"))
            .header("Authorization", "Basic basic-secret")
            .header("Cookie", "nc_token=cookie-secret")
            .post(FormBody.Builder().add("token", "poll-token-secret").build())
            .build()

        val body = client.newCall(request).execute().use { it.body.string() }

        val logged = argumentCaptor<String>()
        verify(logger).d(eq("HTTP"), logged.capture())
        val log = logged.firstValue
        assertTrue(log, log.contains("/index.php/login/v2/poll"))
        assertTrue(log, log.contains("<-- 200"))
        listOf("app-password-secret", "poll-token-secret", "basic-secret", "cookie-secret", "session-secret")
            .forEach { assertFalse(log, log.contains(it)) }
        assertEquals("""{"loginName":"alice","appPassword":"app-password-secret"}""", body)
    }
}
