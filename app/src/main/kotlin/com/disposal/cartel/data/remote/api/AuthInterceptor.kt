package com.disposal.cartel.data.remote.api

import com.disposal.cartel.data.local.preferences.EncryptionManager
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject

private const val CODE_UNAUTHORIZED = 401

class AuthInterceptor @Inject constructor(
    private val encryptionManager: EncryptionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        // Adicionar token JWT no header recuperado de forma segura
        val token = encryptionManager.getToken()
        
        val request = if (token.isNotEmpty()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("Content-Type", "application/json")
                .header("X-API-Version", "2.0")
                .build()
        } else {
            originalRequest
        }

        @Suppress("TooGenericExceptionCaught")
        return try {
            chain.proceed(request).apply {
                if (code == CODE_UNAUTHORIZED) {
                    // Token expirou - Aqui futuramente implementaremos o refresh automático via Firebase
                    Timber.w("⚠️ Token expirado ou não autorizado (401)")
                }
            }
        } catch (e: Exception) {
            Timber.e("❌ Erro na interceptação: ${e.message}")
            throw e
        }
    }
}
