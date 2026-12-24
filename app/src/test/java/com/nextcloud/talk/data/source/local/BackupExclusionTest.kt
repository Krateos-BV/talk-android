/*
 * Nextcloud Talk - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.nextcloud.talk.data.source.local

import com.nextcloud.talk.utils.PushUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

class BackupExclusionTest {

    @Test
    fun fullBackupExcludesSecrets() {
        assertExcluded("backup_config.xml", "full-backup-content")
    }

    @Test
    fun cloudBackupExcludesSecrets() {
        assertExcluded("data_extraction_rules.xml", "cloud-backup")
    }

    @Test
    fun deviceTransferExcludesSecrets() {
        assertExcluded("data_extraction_rules.xml", "device-transfer")
    }

    private fun assertExcluded(rulesFile: String, section: String) {
        val excluded = parse("src/main/res/xml/$rulesFile")
            .getElementsByTagName(section)
            .elements()
            .single()
            .getElementsByTagName("exclude")
            .elements()
            .map { it.getAttribute("domain") to it.getAttribute("path") }

        assertEquals(emptyList<Pair<String, String>>(), requiredExclusions() - excluded.toSet())
    }

    private fun requiredExclusions(): List<Pair<String, String>> =
        listOf("main", "qa").flatMap { sourceSet ->
            val database = databaseName(sourceSet)
            listOf("", "-wal", "-shm", "-journal").map { "database" to database + it }
        } + ("sharedpref" to "${DatabaseKeyManager.PREFS_NAME}.xml") +
            ("root" to "app_${PushUtils.KEY_DIRECTORY}/")

    private fun databaseName(sourceSet: String): String =
        parse("src/$sourceSet/res/values/setup.xml")
            .getElementsByTagName("string")
            .elements()
            .single { it.getAttribute("name") == "nc_app_product_name" }
            .textContent
            .lowercase(Locale.ROOT)
            .replace(" ", "_")
            .trim() + ".sqlite"

    private fun parse(path: String) = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))

    private fun NodeList.elements(): List<Element> = (0 until length).map { item(it) as Element }
}
