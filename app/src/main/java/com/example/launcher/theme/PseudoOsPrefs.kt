package com.example.launcher.theme

import android.content.Context
import org.json.JSONObject

/**
 * Persists PseudoOsConfig inside the exact SharedPreferences file Vyom uses
 * ("vyom_launcher_prefs") under key "launcher_config_json" -> "pseudoOsConfig",
 * never wiping any existing Vyom launcher keys, apps, folders, wallpaper, or backups.
 */
object PseudoOsPrefs {
    private const val PREFS_NAME = "vyom_launcher_prefs"
    private const val KEY_CONFIG_JSON = "launcher_config_json"
    private const val FIELD_PSEUDO_OS = "pseudoOsConfig"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context): PseudoOsConfig {
        val raw = prefs(context).getString(KEY_CONFIG_JSON, null) ?: return PseudoOsConfig()
        return runCatching {
            val root = JSONObject(raw)
            PseudoOsConfig.fromJson(root.optJSONObject(FIELD_PSEUDO_OS))
        }.getOrDefault(PseudoOsConfig())
    }

    fun save(context: Context, config: PseudoOsConfig) {
        val p = prefs(context)
        val root = runCatching {
            val existing = p.getString(KEY_CONFIG_JSON, null)
            if (existing.isNullOrBlank()) JSONObject() else JSONObject(existing)
        }.getOrDefault(JSONObject())
        root.put(FIELD_PSEUDO_OS, config.toJson())
        p.edit().putString(KEY_CONFIG_JSON, root.toString()).apply()
    }
}
