package com.example.data.local

import android.content.Context
import org.json.JSONArray
import java.util.Locale

class CategoryPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPresets(): List<String> {
        val raw = prefs.getString(KEY_PRESETS, null) ?: return DefaultCategories.preset
        return try {
            val array = JSONArray(raw)
            val items = buildList {
                for (i in 0 until array.length()) {
                    val value = array.optString(i, "").trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
            items.ifEmpty { DefaultCategories.preset }
        } catch (_: Exception) {
            DefaultCategories.preset
        }
    }

    fun savePresets(categories: List<String>) {
        val cleaned = categories.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { normalizeKey(it) }
        val array = JSONArray()
        cleaned.forEach { array.put(it) }
        prefs.edit().putString(KEY_PRESETS, array.toString()).apply()
    }

    fun renamePreset(oldName: String, newName: String): List<String> {
        val cleanOldKey = normalizeKey(oldName)
        val cleanNew = newName.trim()
        if (cleanNew.isEmpty()) return loadPresets()

        val current = loadPresets().toMutableList()
        val index = current.indexOfFirst { normalizeKey(it) == cleanOldKey }
        if (index >= 0) {
            current[index] = cleanNew
            // Deduplicate if somehow colliding while preserving order
            val deduped = LinkedHashMap<String, String>()
            current.forEach { cat -> deduped.putIfAbsent(normalizeKey(cat), cat) }
            val result = deduped.values.toList()
            savePresets(result)
            return result
        }
        return current
    }

    private fun normalizeKey(raw: String): String =
        raw.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

    companion object {
        private const val PREFS_NAME = "hisabati_category_prefs"
        private const val KEY_PRESETS = "preset_categories"
    }
}
