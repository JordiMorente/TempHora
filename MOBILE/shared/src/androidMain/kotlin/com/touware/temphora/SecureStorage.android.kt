package com.touware.temphora

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

actual class SecureStorage(private val context: Context) {
    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
    
    private val sharedPreferences = EncryptedSharedPreferences.create(
        "secure_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    actual fun save(key: String, value: String) {
        sharedPreferences.edit().putString(key, value).apply()
    }

    actual fun get(key: String): String? {
        return sharedPreferences.getString(key, null)
    }

    actual fun delete(key: String) {
        sharedPreferences.edit().remove(key).apply()
    }
}

// Will be initialized from MainActivity
private var androidSecureStorage: SecureStorage? = null

fun initAndroidSecureStorage(context: Context) {
    androidSecureStorage = SecureStorage(context)
}

actual fun createSecureStorage(): SecureStorage {
    return androidSecureStorage ?: throw IllegalStateException("SecureStorage not initialized. Call initAndroidSecureStorage in MainActivity.")
}
