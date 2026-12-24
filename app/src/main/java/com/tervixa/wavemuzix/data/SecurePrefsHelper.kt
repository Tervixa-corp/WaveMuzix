package com.tervixa.wavemuzix.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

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
                Log.w(TAG, "Keystore unavailable; using uncached temporary fallback", e)

                return@synchronized appCtx.getSharedPreferences("${SECURE_PREFS_NAME}_fallback", Context.MODE_PRIVATE)
            }
            cachedSecurePrefs = created
            created
        }
    }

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
            val saved = secure.edit().putString(key, legacyValue).commit()
            if (saved) {
                legacy.edit().remove(key).apply()
            }
            return legacyValue
        }
        return null
    }
}
