package com.disposal.cartel.data.local.preferences

import javax.inject.Inject
import javax.inject.Singleton

/**
 * High-level manager for user preferences that leverages EncryptionManager
 * for secure storage of sensitive information.
 */
@Singleton
class UserPreferences @Inject constructor(
    private val encryptionManager: EncryptionManager
) {
    fun saveToken(token: String) {
        encryptionManager.encryptToken(token)
    }

    fun getToken(): String? {
        val token = encryptionManager.getToken()
        return if (token.isEmpty()) null else token
    }

    fun saveUserId(userId: String) {
        encryptionManager.encryptString(KEY_USER_ID, userId)
    }

    fun getUserId(): String? {
        val userId = encryptionManager.decryptString(KEY_USER_ID)
        return if (userId.isEmpty()) null else userId
    }

    fun clearAll() {
        encryptionManager.clearAll()
    }

    companion object {
        private const val KEY_USER_ID = "user_id"
    }
}
