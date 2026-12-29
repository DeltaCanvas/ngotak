package com.rafikhairullah.ngotak.data

import android.content.Context
import org.json.JSONObject

class PrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences("ngotak_prefs", Context.MODE_PRIVATE)

    fun getCuberName(): String = prefs.getString("cuber_name", "Rafi") ?: "Rafi"
    fun setCuberName(value: String) {
        prefs.edit().putString("cuber_name", value.take(24)).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", true)
    fun setDarkMode(value: Boolean) {
        prefs.edit().putBoolean("dark_mode", value).apply()
    }

    fun isStickerless(): Boolean = prefs.getBoolean("cube_stickerless", false)
    fun setStickerless(value: Boolean) {
        prefs.edit().putBoolean("cube_stickerless", value).apply()
    }

    fun getLang(): AppLang = AppLang.fromCode(prefs.getString("app_lang", "id"))
    fun setLang(lang: AppLang) {
        prefs.edit().putString("app_lang", lang.code).apply()
    }

    fun getBgPreset(): String = prefs.getString("bg_preset", "sapphire") ?: "sapphire"
    fun setBgPreset(id: String) {
        prefs.edit().putString("bg_preset", id).apply()
    }

    fun getBgHex(): String = ThemePresets.safeHex(prefs.getString("bg_hex", "#3872D6"))
    fun setBgHex(hex: String) {
        prefs.edit().putString("bg_hex", ThemePresets.safeHex(hex)).apply()
    }

    fun getBestStreak(): Int = prefs.getInt("best_streak", 0)
    fun setBestStreak(value: Int) {
        prefs.edit().putInt("best_streak", value).apply()
    }

    fun getCrossTimesMs(): List<Long> {
        val raw = prefs.getString("cross_times_ms", null) ?: return emptyList()
        return raw.split(",").mapNotNull { it.toLongOrNull() }.takeLast(100)
    }

    fun addCrossTimeMs(ms: Long): List<Long> {
        val next = (getCrossTimesMs() + ms).takeLast(100)
        prefs.edit().putString("cross_times_ms", next.joinToString(",")).apply()
        return next
    }

    fun getMasteredIds(): Set<String> {
        val saved = prefs.getStringSet("mastered_ids", null)
        return saved?.toSet() ?: emptySet()
    }

    fun setMasteredIds(ids: Set<String>) {
        prefs.edit().putStringSet("mastered_ids", ids).apply()
    }

    fun getCustomAlgs(): Map<String, CustomAlgMeta> {
        val raw = prefs.getString("custom_algs", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, CustomAlgMeta>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val item = obj.optJSONObject(k) ?: continue
                map[k] = CustomAlgMeta(
                    customName = item.optString("customName", ""),
                    note = item.optString("note", "")
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun setCustomAlgs(map: Map<String, CustomAlgMeta>) {
        val obj = JSONObject()
        map.forEach { (k, v) ->
            if (v.customName.isNotBlank() || v.note.isNotBlank()) {
                val item = JSONObject()
                item.put("customName", v.customName)
                item.put("note", v.note)
                obj.put(k, item)
            }
        }
        prefs.edit().putString("custom_algs", obj.toString()).apply()
    }

    fun resetAll() {
        prefs.edit()
            .remove("mastered_ids")
            .remove("custom_algs")
            .remove("best_streak")
            .remove("cross_times_ms")
            .apply()
    }
}
