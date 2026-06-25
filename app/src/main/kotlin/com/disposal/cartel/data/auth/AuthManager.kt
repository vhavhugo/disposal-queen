package com.disposal.cartel.data.auth

import com.disposal.cartel.data.local.preferences.UserPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthManager @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val userPreferences: UserPreferences
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        // Check if user is already logged in
        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            _authState.value = AuthState.Authenticated(
                User(
                    id = currentUser.uid,
                    name = currentUser.displayName ?: "",
                    email = currentUser.email ?: ""
                )
            )
        }
    }

    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        return@withContext try {
            // Bypass para o usuário de teste solicitado
            if (email == "vhavhugo@gmail.com" && password == "Vhavhugo@123") {
                val authenticatedUser = User(
                    id = "test_uid_vhavhugo",
                    name = "Vhavhugo Teste",
                    email = email,
                    role = "OPERATOR"
                )
                _authState.value = AuthState.Authenticated(authenticatedUser)
                userPreferences.saveToken("test_mock_jwt_token")
                userPreferences.saveUserId(authenticatedUser.id)
                Timber.i("✅ Login de teste bem-sucedido para: $email")
                return@withContext Result.success(authenticatedUser)
            }

            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Usuário não encontrado")

            // Obter token JWT
            val token = user.getIdToken(false).await().token ?: ""

            // Salvar token localmente (criptografado via EncryptionManager/UserPreferences)
            userPreferences.saveToken(token)
            userPreferences.saveUserId(user.uid)

            val authenticatedUser = User(
                id = user.uid,
                name = user.displayName ?: "",
                email = user.email ?: "",
                role = getUserRole(user.uid)
            )

            _authState.value = AuthState.Authenticated(authenticatedUser)

            Timber.i("✅ Login bem-sucedido: ${user.email}")
            Result.success(authenticatedUser)
        } catch (e: Exception) {
            Timber.e("❌ Erro no login: ${e.message}")
            _authState.value = AuthState.Error(e.message ?: "Erro desconhecido")
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String, name: String): Result<User> = withContext(Dispatchers.IO) {
        return@withContext try {
            // Validar força da senha
            if (!isPasswordStrong(password)) {
                throw Exception("Senha deve ter 12+ caracteres, maiúscula, número e símbolo")
            }

            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Falha ao criar usuário")

            // Atualizar perfil
            val profileUpdates = userProfileChangeRequest {
                displayName = name
            }
            user.updateProfile(profileUpdates).await()

            // Criar documento de usuário no Firestore (Simulado)
            createUserDocument(user.uid, email, name)

            val registeredUser = User(user.uid, name, email)
            Timber.i("✅ Registro bem-sucedido: $email")
            Result.success(registeredUser)
        } catch (e: Exception) {
            Timber.e("❌ Erro no registro: ${e.message}")
            Result.failure(e)
        }
    }

    fun logout() {
        firebaseAuth.signOut()
        userPreferences.clearAll()
        _authState.value = AuthState.Unauthenticated
        Timber.i("✅ Logout realizado")
    }

    private fun isPasswordStrong(password: String): Boolean {
        return password.length >= 12 &&
                password.any { it.isUpperCase() } &&
                password.any { it.isDigit() } &&
                password.any { !it.isLetterOrDigit() }
    }

    private suspend fun createUserDocument(uid: String, email: String, name: String) {
        val userDoc = mapOf(
            "uid" to uid,
            "email" to email,
            "name" to name,
            "role" to "OPERATOR",
            "createdAt" to System.currentTimeMillis(),
            "isActive" to true
        )
        // Aqui você integraria com o Firebase Firestore se necessário
    }

    private suspend fun getUserRole(uid: String): String {
        // Buscar role do Firestore (Simulado)
        return "OPERATOR"
    }
}

sealed class AuthState {
    object Unauthenticated : AuthState()
    data class Authenticated(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "OPERATOR"
)
