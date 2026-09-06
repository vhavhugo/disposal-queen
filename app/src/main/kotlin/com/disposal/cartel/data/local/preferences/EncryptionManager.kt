package com.disposal.cartel.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager responsible for handling sensitive data encryption using Android's Security library.
 * It provides a secure way to store and retrieve strings like tokens using AES256 encryption.
 */
@Singleton
class EncryptionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedSharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "cartel_preferences",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun encryptString(key: String, value: String) {
        encryptedSharedPreferences.edit { putString(key, value) }
    }

    fun decryptString(key: String, defaultValue: String = ""): String {
        return encryptedSharedPreferences.getString(key, defaultValue) ?: defaultValue
    }

    fun encryptToken(token: String) {
        encryptString(KEY_JWT_TOKEN, token)
    }

    fun getToken(): String {
        return decryptString(KEY_JWT_TOKEN)
    }

    fun clearAll() {
        encryptedSharedPreferences.edit { clear() }
    }

    companion object {
        private const val KEY_JWT_TOKEN = "jwt_token"
    }
}
