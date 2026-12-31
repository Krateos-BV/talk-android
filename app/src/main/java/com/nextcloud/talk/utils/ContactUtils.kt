/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2021 Marcel Hibbe <dev@mhibbe.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.utils

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ContactUtils {
    private val TAG = ContactUtils::class.java.simpleName

    const val MAX_CONTACT_LIMIT = 50
    const val CACHE_MEMORY_SIZE_PERCENTAGE = 0.1
    const val CACHE_DISK_SIZE_PERCENTAGE = 0.02
    private const val FALLBACK_VCARD_NAME = "contact"
    private const val VCARD_LINE_END = "\r\n"

    /**
     * Writes the name and number of the picked phone number [phoneUri] as a vCard into the shared attachment cache,
     * off the main thread as the contacts provider lives in another process. Only that one row is readable without the
     * contacts permission. Null if it is gone or its name is unsafe as a file name.
     */
    suspend fun saveContactAsVcfFile(context: Context, phoneUri: Uri): File? =
        withContext(Dispatchers.IO) {
            val projection = arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER)
            context.contentResolver.query(phoneUri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                val name = cursor.getString(cursor.getColumnIndexOrThrow(Phone.DISPLAY_NAME))
                val number = cursor.getString(cursor.getColumnIndexOrThrow(Phone.NUMBER)).orEmpty()
                val fileName = vcfFileName(name, number)
                val file = FileUtils.resolveSharedAttachmentFile(context.cacheDir, fileName)
                if (file == null) {
                    Log.e(TAG, "Refused to save contact with unsafe name: $fileName")
                    return@use null
                }
                file.writeText(vCard(name?.takeIf { it.isNotBlank() } ?: number, number))
                file
            }
        }

    fun vCard(name: String, number: String): String {
        val escapedName = escapeVCardText(name)
        return listOf(
            "BEGIN:VCARD",
            "VERSION:3.0",
            "N:;$escapedName;;;",
            "FN:$escapedName",
            "TEL:${escapeVCardText(number)}",
            "END:VCARD"
        ).joinToString(separator = VCARD_LINE_END, postfix = VCARD_LINE_END)
    }

    private fun escapeVCardText(text: String): String =
        text.replace("\\", "\\\\")
            .replace(";", "\\;")
            .replace(",", "\\,")
            .replace("\r", "")
            .replace("\n", "\\n")

    /** The vCard file name for the first of [names] that is not blank, so a contact without a name still gets one. */
    fun vcfFileName(vararg names: String?): String =
        (names.firstOrNull { !it.isNullOrBlank() } ?: FALLBACK_VCARD_NAME) + ".vcf"
}
