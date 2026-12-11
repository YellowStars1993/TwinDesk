// TwinDesk — Copyright (C) 2026 inukaasith. GPL-3.0, see LICENSE.
package com.twindesk.tv

import android.content.Context
import org.json.JSONObject
import java.util.Locale

/** Language is local presentation state. Device names, paths, and protocol messages stay literal. */
internal class TvLocale(context: Context, private val store: Store) {
    private val app = context.applicationContext
    private val tvChinese by lazy { catalog("i18n-tv/zh-CN.json") }
    private val webChinese by lazy { catalog("i18n/zh-CN.json") }
    val language: String get() = resolveLanguage(store.language, app.resources.configuration.locales.get(0) ?: Locale.getDefault())

    fun text(key: String, vararg values: Pair<String, Any?>): String =
        format(if (language == "zh-CN") tvChinese[key] ?: key else key, values.toMap())

    fun webText(key: String, vars: JSONObject): String {
        val text = if (language == "zh-CN") webChinese[key] ?: key else key
        return format(text, vars.keys().asSequence().associateWith { vars.opt(it) })
    }

    private fun catalog(asset: String): Map<String, String> = runCatching {
        val value = JSONObject(app.assets.open(asset).bufferedReader().use { it.readText() })
        value.keys().asSequence().associateWith { value.getString(it) }
    }.getOrDefault(emptyMap())

    companion object {
        private val token = Regex("\\{(\\w+)\\}")

        fun resolveLanguage(choice: String, system: Locale): String = when {
            choice == "en" || choice == "zh-CN" -> choice
            system.language == "zh" && system.script != "Hant" && system.country !in setOf("HK", "MO", "TW") -> "zh-CN"
            else -> "en"
        }

        fun format(text: String, values: Map<String, Any?>): String =
            token.replace(text) { values[it.groupValues[1]]?.toString() ?: it.value }
    }
}
