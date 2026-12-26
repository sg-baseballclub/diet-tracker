package com.example.diettracker.util

import android.content.Context

/**
 * Gemini API のキーとモデルIDの保存(SharedPreferences)。
 * キーが空の場合、週間AI分析は端末内のルールベース分析にフォールバックします。
 */
object ApiKeyStore {

    private const val PREFS = "ai_settings"
    private const val KEY_API = "gemini_api_key"
    private const val KEY_MODEL = "gemini_model"

    fun apiKey(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_API, "")?.trim().orEmpty()

    fun model(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_MODEL, null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: com.example.diettracker.analysis.GeminiAnalyzer.DEFAULT_MODEL

    fun set(context: Context, apiKey: String, model: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_API, apiKey.trim())
            .putString(KEY_MODEL, model.trim().ifEmpty { com.example.diettracker.analysis.GeminiAnalyzer.DEFAULT_MODEL })
            .apply()
    }
}
