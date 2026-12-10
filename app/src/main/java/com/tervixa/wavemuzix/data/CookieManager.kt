package com.tervixa.wavemuzix.data

import android.content.Context
import android.content.SharedPreferences

class CookieManager(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = SecurePrefsHelper.getSecurePrefs(appContext)

    init {
        SecurePrefsHelper.migrateStringKey(appContext, "youtube_prefs", KEY_USER_COOKIES)
    }

    fun saveCookies(cookies: String) {
        prefs.edit().putString(KEY_USER_COOKIES, cookies).apply()
    }

    fun getCookies(): String? {
        return prefs.getString(KEY_USER_COOKIES, null)
    }

    fun clearCookies() {
        prefs.edit().remove(KEY_USER_COOKIES).apply()
    }

    fun isLoggedIn(): Boolean {
        return !getCookies().isNullOrBlank()
    }

    companion object {
        private const val KEY_USER_COOKIES = "user_cookies"
    }
}
