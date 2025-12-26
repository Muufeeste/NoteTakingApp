package com.example.notetakingapp.util

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.os.Build
import java.util.Locale

object LocaleHelper {
    private const val PREFS_NAME = "app_prefs"
    private const val KEY_LANG = "pref_language"

    fun setLocale(context: Context, language: String): ContextWrapper {
        persistLanguage(context, language)
        var locale = Locale(language)
        Locale.setDefault(locale)

        val res = context.resources
        val config = res.configuration

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            val updatedContext = context.createConfigurationContext(config)
            return ContextWrapper(updatedContext)
        } else {
            @Suppress("DEPRECATION")
            config.locale = locale
            @Suppress("DEPRECATION")
            res.updateConfiguration(config, res.displayMetrics)
            return ContextWrapper(context)
        }
    }

    fun getPersistedLanguage(context: Context): String? {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANG, null)
    }

    private fun persistLanguage(context: Context, language: String) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, language).apply()
    }
}

