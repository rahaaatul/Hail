package com.aistra.hail.ui.home

import com.aistra.hail.app.AppInfo
import org.json.JSONArray

/**
 * Legacy clipboard import/export text formats for the Home list (pure functions).
 *
 * Export: a single package name as plain text, or a JSON array of package names for
 * multiple apps. Import parses the same two shapes back into package names. The
 * clipboard read/write itself stays in the UI layer; [HomeViewModel.importPackages]
 * applies the parsed names.
 */
internal object HomeImportExport {
    fun exportText(apps: List<AppInfo>): String =
        if (apps.size <= 1) {
            apps.firstOrNull()?.packageName.orEmpty()
        } else {
            JSONArray().apply { apps.forEach { put(it.packageName) } }.toString()
        }

    fun parseImportText(text: String): List<String> {
        val trimmed = text.trim()
        return if (trimmed.isEmpty()) {
            emptyList()
        } else if (!trimmed.contains('[')) {
            listOf(trimmed)
        } else {
            runCatching {
                val start = trimmed.indexOf('[')
                val array = JSONArray(trimmed.substring(start..trimmed.indexOf(']', start)))
                (0 until array.length()).map { array.getString(it) }
            }.getOrDefault(emptyList())
        }
    }
}
