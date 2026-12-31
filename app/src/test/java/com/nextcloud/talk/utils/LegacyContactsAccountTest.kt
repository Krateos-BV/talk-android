/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.utils

import android.accounts.Account
import android.accounts.AccountManager
import android.app.Application
import com.nextcloud.talk.BuildConfig
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [33])
class LegacyContactsAccountTest {
    private val context = RuntimeEnvironment.getApplication()
    private val accountManager = AccountManager.get(context)

    @Test
    fun removesOnlyTheAccountsOfTheAppType() {
        val other = Account("Files", "eu.example.files")
        accountManager.addAccountExplicitly(Account("Talk", BuildConfig.APPLICATION_ID), "", null)
        accountManager.addAccountExplicitly(other, "", null)

        LegacyContactsAccount.remove(context)

        assertArrayEquals(arrayOf(other), accountManager.accounts)
    }
}
