package com.vld.mypocketrecipe.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.vld.mypocketrecipe.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores sensitive credentials (API keys) in AES-256-GCM encrypted
 * SharedPreferences backed by the Android Keystore system.
 *
 * On first launch the plain-text key from BuildConfig is written into
 * encrypted storage; every subsequent read comes exclusively from the
 * encrypted store, so the key is never kept in plain-text memory beyond
 * that single seed operation.
 */
@Singleton
class EncryptedKeyStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedPrefs = EncryptedSharedPreferences.create(
        context,
        PREFS_FILE_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    init {
        // Seed the key on first install; afterwards it lives only in encrypted storage.
        if (!encryptedPrefs.contains(KEY_API)) {
            encryptedPrefs.edit().putString(KEY_API, BuildConfig.API_KEY).apply()
        }
    }

    /** Returns the Spoonacular API key from encrypted storage. */
    val apiKey: String
        get() = encryptedPrefs.getString(KEY_API, "") ?: ""

    companion object {
        private const val PREFS_FILE_NAME = "secure_prefs"
        private const val KEY_API = "spoonacular_api_key"
    }
}
