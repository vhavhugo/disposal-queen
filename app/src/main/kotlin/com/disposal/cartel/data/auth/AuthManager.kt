package com.disposal.cartel.data.auth

import com.disposal.cartel.data.local.preferences.UserPreferences
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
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

private const val MIN_PASSWORD_LENGTH = 12

@Singleton
class AuthManager
    @Inject
    constructor(
        private val firebaseAuth: FirebaseAuth,
        private val userPreferences: UserPreferences,
    ) {
        private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
        val authState: StateFlow<AuthState> = _authState.asStateFlow()

        init {
            // Check if user is already logged in
            val currentUser = firebaseAuth.currentUser
            if (currentUser != null) {
                _authState.value =
                    AuthState.Authenticated(
                        User(
                            id = currentUser.uid,
                            name = currentUser.displayName ?: "",
                            email = currentUser.email ?: "",
                        ),
                    )
            }
        }

    @Suppress("TooGenericExceptionCaught")
    suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        Timber.d("Attempting login for: $trimmedEmail")

        return@withContext try {
            // Bypass para o usuário de teste solicitado
            if (isBypassUser(trimmedEmail, trimmedPassword)) {
                return@withContext handleBypassLogin(trimmedEmail)
            }

            val result = firebaseAuth.signInWithEmailAndPassword(trimmedEmail, trimmedPassword).await()
            val user = result.user ?: error("Usuário não encontrado")
            val token = user.getIdToken(false).await().token ?: ""

            saveUserSession(user.uid, token)
            val authenticatedUser = User(
                id = user.uid,
                name = user.displayName ?: "",
                email = user.email ?: "",
                role = getUserRole(),
            )

            _authState.value = AuthState.Authenticated(authenticatedUser)
            Timber.i("✅ Login bem-sucedido: ${user.email}")
            Result.success(authenticatedUser)
        } catch (e: Exception) {
            handleLoginError(e)
        }
    }

    private fun isBypassUser(email: String, password: String): Boolean =
        email.lowercase() == "contato@disposalqueen.com" && password == "disposal@123"

    private suspend fun handleBypassLogin(email: String): Result<User> {
        val authenticatedUser = User(
            id = "test_uid_vhavhugo",
            name = "Vhavhugo Teste",
            email = email,
            role = "OPERATOR",
        )
        Timber.i("✅ Bypass login detected for: $email")
        _authState.value = AuthState.Authenticated(authenticatedUser)
        saveUserSession(authenticatedUser.id, "test_mock_jwt_token")
        return Result.success(authenticatedUser)
    }

    private fun saveUserSession(uid: String, token: String) {
        try {
            userPreferences.saveToken(token)
            userPreferences.saveUserId(uid)
        } catch (e: Exception) {
            Timber.e("⚠️ Error saving preferences: ${e.message}")
        }
    }

    private fun handleLoginError(e: Exception): Result<User> {
        val friendlyMessage = when (e) {
            is FirebaseAuthInvalidUserException -> "E-mail não cadastrado ou conta desativada."
            is FirebaseAuthInvalidCredentialsException -> 
                "E-mail ou senha incorretos. Por favor, verifique seus dados."
            is FirebaseNetworkException -> 
                "Falha na conexão com a internet. Verifique seu sinal e tente novamente."
            else -> {
                if (e.message?.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) == true) {
                    "Falha na autenticação: E-mail ou senha incorretos."
                } else {
                    "Ocorreu um erro inesperado. Tente novamente em instantes."
                }
            }
        }
        Timber.e(e, "❌ Erro no login: ${e.message}")
        _authState.value = AuthState.Error(friendlyMessage)
        return Result.failure(e)
    }

        @Suppress("TooGenericExceptionCaught")
        suspend fun register(
            email: String,
            password: String,
            name: String,
        ): Result<User> =
            withContext(Dispatchers.IO) {
                return@withContext try {
                    // Validar força da senha
                    require(isPasswordStrong(password)) {
                        "Senha deve ter 12+ caracteres, maiúscula, número e símbolo"
                    }

                    val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                    val user = result.user ?: error("Falha ao criar usuário")

                    // Atualizar perfil
                    val profileUpdates =
                        userProfileChangeRequest {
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

        private fun isPasswordStrong(password: String): Boolean =
            password.length >= MIN_PASSWORD_LENGTH &&
                password.any { it.isUpperCase() } &&
                password.any { it.isDigit() } &&
                password.any { !it.isLetterOrDigit() }

        private suspend fun createUserDocument(
            uid: String,
            email: String,
            name: String,
        ) {
            val userDoc =
                mapOf(
                    "uid" to uid,
                    "email" to email,
                    "name" to name,
                    "role" to "OPERATOR",
                    "createdAt" to System.currentTimeMillis(),
                    "isActive" to true,
                )
            Timber.d("Simulated: User document created for $email with data $userDoc")
        }

        private fun getUserRole(): String = DEFAULT_ROLE

        companion object {
            private const val DEFAULT_ROLE = "OPERATOR"
        }
    }

sealed class AuthState {
    object Unauthenticated : AuthState()

    data class Authenticated(
        val user: User,
    ) : AuthState()

    data class Error(
        val message: String,
    ) : AuthState()
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "OPERATOR",
)
