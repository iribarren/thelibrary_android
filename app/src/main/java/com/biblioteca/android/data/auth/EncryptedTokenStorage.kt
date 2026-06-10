package com.biblioteca.android.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * [TokenStorage] backed by EncryptedSharedPreferences (AES256_GCM) with a master
 * key in the Android Keystore.
 *
 * If the keystore entry is invalidated (device restore, biometric change), the
 * encrypted file can no longer be opened and throws on access. We catch that,
 * wipe the file, and start fresh — the user simply logs in again (US-1.3 risk).
 */
class EncryptedTokenStorage(private val context: Context) : TokenStorage {

    private val prefs: SharedPreferences by lazy { openOrReset() }

    private fun open(): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    private fun openOrReset(): SharedPreferences =
        try {
            open()
        } catch (_: Exception) {
            context.deleteSharedPreferences(PREFS_FILE)
            open()
        }

    override fun accessToken(): String? = prefs.getString(KEY_ACCESS, null)

    override fun refreshToken(): String? = prefs.getString(KEY_REFRESH, null)

    override fun save(accessToken: String?, refreshToken: String?) {
        prefs.edit().apply {
            // A null on either token leaves the existing value untouched so a
            // refresh response that omits a rotated refresh token keeps the old one.
            if (accessToken != null) putString(KEY_ACCESS, accessToken)
            if (refreshToken != null) putString(KEY_REFRESH, refreshToken)
            apply()
        }
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_FILE = "biblioteca_secure_prefs"
        const val KEY_ACCESS = "jwt_access_token"
        const val KEY_REFRESH = "jwt_refresh_token"
    }
}
