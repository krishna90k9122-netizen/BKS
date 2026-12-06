package com.example.bks.network

import android.content.Context
import android.content.SharedPreferences

object SessionPreferences {
    private const val PREFS_NAME = "bks_session_prefs"
    private const val KEY_AUTH_TOKEN = "auth_token"
    private const val KEY_BASE_URL = "api_base_url"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    fun getToken(context: Context): String? {
        return prefs(context).getString(KEY_AUTH_TOKEN, null)?.takeIf { it.isNotBlank() }
    }

    fun clearToken(context: Context) {
        prefs(context).edit().remove(KEY_AUTH_TOKEN).apply()
    }

    fun saveBaseUrl(context: Context, url: String) {
        val normalized = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        prefs(context).edit().putString(KEY_BASE_URL, normalized).apply()
    }

    fun getBaseUrl(context: Context): String? {
        return prefs(context).getString(KEY_BASE_URL, null)?.takeIf { it.isNotBlank() }
    }
}
