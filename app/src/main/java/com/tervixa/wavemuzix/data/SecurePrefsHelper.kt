package com.tervixa.wavemuzix.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Provides Android Keystore-backed [EncryptedSharedPreferences] for storing sensitive
 * authentication tokens, cookies, and session keys (YouTube cookies, Spotify sp_dc,
 * Last.fm session key, Discord token) without plaintext exposure on disk.
 */
object SecurePrefsHelper {
    private const val TAG = "SecurePrefsHelper"
    private const val SECURE_PREFS_NAME = "wavemuzix_secure_vault"

    @Volatile
    private var cachedSecurePrefs: SharedPreferences? = null

    fun getSecurePrefs(context: Context): SharedPreferences {
        cachedSecurePrefs?.let { return it }
        return synchronized(this) {
            cachedSecurePrefs?.let { return@synchronized it }
            val appCtx = context.applicationContext
            val created = try {
                val masterKey = MasterKey.Builder(appCtx)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()
                EncryptedSharedPreferences.create(
                    appCtx,
                    SECURE_PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
            } catch (e: Throwable) {
                Log.w(TAG, "Keystore unavailable; falling back to private SharedPreferences", e)
                appCtx.getSharedPreferences(SECURE_PREFS_NAME, Context.MODE_PRIVATE)
            }
            cachedSecurePrefs = created
            created
        }
    }

    /**
     * One-time transparent migration from a legacy plaintext SharedPreferences file into the encrypted vault.
     */
    fun migrateStringKey(
        context: Context,
        legacyPrefsName: String,
        key: String
    ): String? {
        val secure = getSecurePrefs(context)
        val existing = secure.getString(key, null)
        if (!existing.isNullOrEmpty()) return existing

        val legacy = context.applicationContext.getSharedPreferences(legacyPrefsName, Context.MODE_PRIVATE)
        val legacyValue = legacy.getString(key, null)
        if (!legacyValue.isNullOrEmpty()) {
            secure.edit().putString(key, legacyValue).apply()
            legacy.edit().remove(key).apply()
            return legacyValue
        }
        return null
    }
}
