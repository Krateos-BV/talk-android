/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.utils

import android.accounts.AccountManager
import android.content.Context
import com.nextcloud.talk.BuildConfig

/**
 * The account that held the "Chat via" entries of phone number integration. Removing it deletes those entries, which
 * needs no contacts permission but does need the authenticator of its type to stay declared.
 */
object LegacyContactsAccount {
    fun remove(context: Context) {
        val accountManager = AccountManager.get(context)
        accountManager.getAccountsByType(BuildConfig.APPLICATION_ID).forEach(accountManager::removeAccountExplicitly)
    }
}
