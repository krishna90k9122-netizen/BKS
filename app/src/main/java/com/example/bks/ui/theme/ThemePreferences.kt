package com.example.bks.ui.theme

import android.content.Context

enum class BksThemeMode(val label: String, val description: String) {
    LIGHT("Light", "Clean bright white surfaces"),
    DARK("Dark", "Deep obsidian & gold contrast"),
    SYSTEM("System Default", "Follows your device display setting")
}

object ThemePreferences {
    private const val PREFS_NAME = "bks_theme_prefs"
    private const val KEY_THEME_MODE = "theme_mode"

    fun getThemeMode(context: Context): BksThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_THEME_MODE, BksThemeMode.LIGHT.name)
        return BksThemeMode.entries.firstOrNull { it.name == saved } ?: BksThemeMode.LIGHT
    }

    fun saveThemeMode(context: Context, mode: BksThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }
}
