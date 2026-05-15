package com.suryashakti.solar.utils

import android.content.Context
import android.content.SharedPreferences

object ThemeManager {
    private const val PREFS_NAME = "surya_prefs"
    private const val KEY_THEME = "theme"
    const val THEME_DARK = "dark"
    const val THEME_LIGHT = "light"

    fun saveTheme(context: Context, theme: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    fun getSavedTheme(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_THEME, THEME_DARK) ?: THEME_DARK
    }

    fun isDark(context: Context): Boolean {
        return THEME_DARK == getSavedTheme(context)
    }
}
